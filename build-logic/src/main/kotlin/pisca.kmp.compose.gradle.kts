// Module KMP avec Compose Multiplatform et ses ressources.
plugins {
    id("pisca.kmp.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    // Sans ressources Android, les fichiers de composeResources ne sont pas mis dans l'APK
    // (« Missing resource with path » au lancement : constaté au spike sur l'émulateur).
    android {
        androidResources { enable = true }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
        }
    }
}
