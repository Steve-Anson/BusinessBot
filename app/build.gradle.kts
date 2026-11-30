plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.businessbot"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.businessbot"
        minSdk = 30
        targetSdk = 35
        versionCode = 3
        versionName = "0.3-screen-reader"
    }

    // Keep Java and Kotlin bytecode targets aligned for Gradle validation.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    // Bundled Latin text-recognition model; OCR runs on-device.
    implementation("com.google.mlkit:text-recognition:16.0.1")
}
