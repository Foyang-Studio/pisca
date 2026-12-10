// Ajoute la cible web (Wasm). Le web arrive en M6 ; au spike, il est compilé seulement.
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            // Pas de tests web avant M6 : ils exigent Node.js, téléchargé depuis nodejs.org,
            // ce que le mode de dépôts du build refuse. Écart consigné au rapport du spike.
            testTask { enabled = false }
        }
    }
}

// Même raison : la vérification de configuration des tests d'UI web n'a pas d'objet avant M6.
tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach { enabled = false }
