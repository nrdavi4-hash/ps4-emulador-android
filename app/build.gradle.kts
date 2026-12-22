android {
    namespace = "com.exemplo.ps4emu"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.exemplo.ps4emu"

        minSdk = 23
        targetSdk = 35

        versionCode = 1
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
