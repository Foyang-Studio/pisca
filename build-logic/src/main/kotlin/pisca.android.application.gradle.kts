// Point d'entrée Android. AGP 9 compile Kotlin lui-même : pas de plugin kotlin-android.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("pisca.quality")
}

android {
    namespace = "tech.foyang.pisca"
    compileSdk {
        version = release(Android.COMPILE_SDK) { minorApiLevel = Android.COMPILE_SDK_MINOR }
    }
    defaultConfig {
        applicationId = "tech.foyang.pisca"
        minSdk = Android.MIN_SDK
        targetSdk = Android.TARGET_SDK
        versionCode = 1
        versionName = "0.1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signature de développement au spike ; la clé de publication viendra des secrets (ci.md §4).
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
