plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.exemplo.ps4emu"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.exemplo.ps4emu"
        minSdk = 29
        targetSdk = 35
        versionCode = 2
        versionName = "0.12"
        ndk { abiFilters += "arm64-v8a" }
    }
    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt") } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
