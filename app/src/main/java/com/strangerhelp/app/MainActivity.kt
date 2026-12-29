package com.strangerhelp.app

import com.google.firebase.messaging.FirebaseMessaging
import android.os.Build
import android.Manifest
import android.content.Intent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.strangerhelp.app.data.api.ApiClient
import com.strangerhelp.app.data.model.User
import com.strangerhelp.app.navigation.AppNavigation
import com.strangerhelp.app.navigation.DeepLinkHandler
import com.strangerhelp.app.ui.screens.auth.LoginScreen
import com.strangerhelp.app.ui.screens.LandingScreen
import com.strangerhelp.app.ui.theme.StrangerHelpTheme
import com.strangerhelp.app.utils.AppLogger
import kotlinx.coroutines.launch
import coil.ImageLoader
import coil.decode.ImageSource
import coil.decode.DataSource
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.request.Options
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayInputStream
import okio.buffer
import okio.source
import coil.Coil

class DataUriFetcher(
    private val data: Uri,
    private val options: Options
) : Fetcher {
    override suspend fun fetch(): FetchResult {
        val base64 = data.toString().substringAfter("base64,")
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val mimeType = data.toString().substringAfter("data:").substringBefore(";")

        return SourceResult(
            source = ImageSource(
                ByteArrayInputStream(bytes).source().buffer(),
                options.context
            ),
            mimeType = mimeType,
            dataSource = coil.decode.DataSource.MEMORY
        )
    }

    class Factory : Fetcher.Factory<Uri> {
        override fun create(
            data: Uri,
            options: Options,
            loader: ImageLoader
        ): Fetcher? {
            return if (data.scheme == "data") {
                DataUriFetcher(data, options)
            } else null
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeepLinkHandler.handleIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        DeepLinkHandler.handleIntent(intent)

        intent?.getStringExtra("deep_link")?.let { link ->
            // In a real app we would pass this to the Compose navigator
            com.strangerhelp.app.utils.AppLogger.d("FCM", "Deep link: $link")
        }
        
        val imageLoader = ImageLoader.Builder(this)
            .components {
                add(DataUriFetcher.Factory())
            }
            .build()
        Coil.setImageLoader(imageLoader)

        try {
            
        } catch (e: Exception) {
            AppLogger.e("MainActivity", "Failed to initialize ApiClient during app launch", e)
        }
        
        setContent {
            StrangerHelpTheme {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize().systemBarsPadding()
                ) {
                    var currentUser by remember { mutableStateOf<User?>(null) }
                    var isGuestMode by remember { mutableStateOf(false) }
                    var isLoading by remember { mutableStateOf(true) }
                    val scope = rememberCoroutineScope()

                    // Ask for notification access after sign-in, not over the first-run screen.
                    LaunchedEffect(currentUser?.id) {
                        if (currentUser != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
                        }
                    }

                    // Check if already logged in
                    LaunchedEffect(Unit) {
                        try {
                            if (ApiClient.hasSession()) {
                                kotlinx.coroutines.withTimeoutOrNull(8_000) {
                                    val res = ApiClient.api.getMe()
                                    if (res.isSuccessful) currentUser = res.body()?.user
                                }
                            }
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            AppLogger.w("MainActivity", "Session restore unavailable")
                        } finally {
                            isLoading = false
                        }
                    }

                    when {
                        isLoading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        else -> {
                            val user = currentUser
                            if (user == null && !isGuestMode) {
                                com.strangerhelp.app.navigation.AuthNavigation(
                                    onLoginSuccess = { loggedInUser ->
                                        currentUser = loggedInUser
                                    },
                                    onExploreGuest = {
                                        isGuestMode = true
                                    }
                                )
                            } else {
                                val deepLink = intent?.getStringExtra("deep_link")
                                val activeUser = user ?: User(id = "guest", name = "Guest", email = "guest@strangerhelp.com")
                                AppNavigation(
                                    user = activeUser,
                                    initialDeepLink = deepLink,
                                    onLogout = {
                                        scope.launch {
                                            try { ApiClient.api.logout() } catch (_: Exception) {}
                                            ApiClient.clearSession()
                                            currentUser = null
                                            isGuestMode = false
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
