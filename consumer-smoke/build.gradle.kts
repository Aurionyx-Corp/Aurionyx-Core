plugins {
    id("com.android.application") version "8.13.2"
    id("org.jetbrains.kotlin.android") version "2.2.10"
}

android {
    namespace = "com.aurionyx.core.consumersmoke"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aurionyx.core.consumersmoke"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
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
    implementation("com.github.Aurionyx-Corp.Aurionyx-Core:core-contract:0.1.0")
}
