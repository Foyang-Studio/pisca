// Cible web (M6) : au spike, compilée seulement. Elle n'utilise pas encore core:data (sqlite-web en M6).
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":core:designsystem"))
            implementation(project(":feature:today"))
            implementation(libs.compose.ui)
        }
    }
}
