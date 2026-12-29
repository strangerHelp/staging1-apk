plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.strangerhelp.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.strangerhelp.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 7
        versionName = "1.0.5"

        vectorDrawables.useSupportLibrary = true
    }

    // Release credentials stay outside the repository. Set environment variables locally.
    signingConfigs {
        if (System.getenv("STRANGERHELP_KEYSTORE") != null) {
            create("releaseUpload") {
                storeFile = file(System.getenv("STRANGERHELP_KEYSTORE"))
                storePassword = System.getenv("STRANGERHELP_STORE_PASSWORD")
                keyAlias = System.getenv("STRANGERHELP_KEY_ALIAS")
                keyPassword = System.getenv("STRANGERHELP_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug { }

        release {
            signingConfig = signingConfigs.findByName("releaseUpload")
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "FULL"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    val cameraxVersion = "1.4.2"
    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")

    // Compose
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.animation:animation-core")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Image loading
    implementation("io.coil-kt:coil-compose:2.5.0")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // Accompanist (swipe, permissions)
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    // Maps
    implementation("org.maplibre.gl:android-sdk:11.11.0")

    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    
    // Vico Charts
    implementation("com.patrykandpatrick.vico:compose:1.12.0")
    implementation("com.patrykandpatrick.vico:compose-m3:1.12.0")
    implementation("com.patrykandpatrick.vico:core:1.12.0")
    
    // Room
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    ksp("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
}

ksp {
    arg("room.generateKotlin", "true")
}
dependencies {
    implementation("com.google.android.gms:play-services-location:21.1.0")
}
dependencies { implementation("com.google.firebase:firebase-messaging-ktx:23.4.0") }
dependencies {
    testImplementation("junit:junit:4.13.2")
}
