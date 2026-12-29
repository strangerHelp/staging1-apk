# ==============================================================================
# StrangerHelp ProGuard / R8 Rules
# Package: com.strangerhelp.app
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Core Attributes & Crash Stacktrace Readability
# ------------------------------------------------------------------------------
-keepattributes Signature
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin metadata for reflection & serialization
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }

# ------------------------------------------------------------------------------
# 2. App Data Models, API Interfaces & Custom Components (com.strangerhelp.app)
# ------------------------------------------------------------------------------
# Keep all data models (fields, constructors, getters/setters) for Gson & Room
-keep class com.strangerhelp.app.data.model.** { *; }
-keepclassmembers class com.strangerhelp.app.data.model.** { *; }

# Keep Retrofit API interfaces & custom TypeAdapters
-keep interface com.strangerhelp.app.data.api.** { *; }
-keep class com.strangerhelp.app.data.api.** { *; }

# Keep Services, Receivers, Activities, ViewModels & Application class
-keep class com.strangerhelp.app.StrangerHelpApp { *; }
-keep class com.strangerhelp.app.MainActivity { *; }
-keep class com.strangerhelp.app.ui.screens.auth.OAuthWebViewActivity { *; }
-keep class com.strangerhelp.app.service.** { *; }
-keep class com.strangerhelp.app.worker.** { *; }
-keep class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(...);
    <init>(...);
}

# ------------------------------------------------------------------------------
# 3. Gson Serialization & Deserialization
# ------------------------------------------------------------------------------
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep fields annotated with @SerializedName and any classes containing them
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers class * {
    @com.google.gson.annotations.* <fields>;
}
-dontwarn com.google.gson.**

# ------------------------------------------------------------------------------
# 4. Retrofit 2 & OkHttp 4
# ------------------------------------------------------------------------------
# Retain generic parameters & suspend Continuation for Retrofit
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keepclassmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# ------------------------------------------------------------------------------
# 5. Hilt & Dagger Dependency Injection
# ------------------------------------------------------------------------------
-keep class dagger.hilt.** { *; }
-keep class dagger.internal.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep @dagger.hilt.InstallIn class * { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }
-keepclasseswithmembers class * {
    @javax.inject.Inject <init>(...);
}
-keepclassmembers class * {
    @dagger.hilt.EntryPoint <methods>;
}
-dontwarn dagger.**
-dontwarn dagger.hilt.**
-dontwarn javax.inject.**

# ------------------------------------------------------------------------------
# 6. Firebase & Google Play Services (Messaging, Auth, Location)
# ------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
}
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ------------------------------------------------------------------------------
# 7. Room Database & WorkManager
# ------------------------------------------------------------------------------
# Room loads generated implementations by reflection before Application.onCreate.
# Keep the generated WorkManager database constructor in optimized release builds.
# Without it, InitializationProvider crashes with WorkDatabase_Impl.<init>().
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class com.strangerhelp.app.data.local.AppDatabase_Impl { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep class com.strangerhelp.app.data.local.** { *; }
-keepclassmembers class * {
    @androidx.room.TypeConverter <methods>;
}
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ------------------------------------------------------------------------------
# 8. Coroutines, MapLibre, CameraX & Coil
# ------------------------------------------------------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

-keep class org.maplibre.** { *; }
-dontwarn org.maplibre.**
-dontwarn org.slf4j.**

-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

-keep class coil.** { *; }
-dontwarn coil.**
