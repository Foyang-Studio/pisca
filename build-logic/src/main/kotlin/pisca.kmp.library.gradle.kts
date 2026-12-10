// Module KMP partagé : Android (plugin de bibliothèque KMP d'AGP 9) et JVM.
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("pisca.quality")
}

kotlin {
    jvmToolchain(21)
    explicitApi()
    android {
        namespace = piscaNamespace
        compileSdk {
            version = release(Android.COMPILE_SDK) { minorApiLevel = Android.COMPILE_SDK_MINOR }
        }
        minSdk = Android.MIN_SDK
        withHostTest { isIncludeAndroidResources = true }
    }
    jvm()
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
