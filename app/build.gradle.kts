
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.exemplo.ps4emu"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.exemplo.ps4emu"
        minSdk = 23
        targetSdk = 35

        versionCode = 2
        versionName = "2.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Firebase
    implementation(
        platform("com.google.firebase:firebase-bom:33.7.0")
    )
    implementation("com.google.firebase:firebase-auth")

    // Login Google
    implementation("androidx.credentials:credentials:1.3.0")
    implementation(
        "androidx.credentials:credentials-play-services-auth:1.3.0"
    )
    implementation(
        "com.google.android.libraries.identity.googleid:googleid:1.1.1"
    )

    // Lifecycle
    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.8.7"
    )
}
