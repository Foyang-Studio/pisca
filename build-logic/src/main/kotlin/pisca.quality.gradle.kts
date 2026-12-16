// Outils de qualité communs : Kover (couverture), detekt, Spotless + ktlint (ADR-001 §3.3).
plugins {
    id("org.jetbrains.kotlinx.kover")
    id("dev.detekt")
    id("com.diffplug.spotless")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    // Bloquant depuis le 2026-12-16 : une remarque casse `check`, donc la CI. Une garde qui ne casse
    // rien est une garde morte (décision de la coordination, ADR-001 §3.3).
    ignoreFailures = false
    // Baseline du module, hors de ses sources, si elle existe ; chaque entrée y porte son motif écrit.
    // Les tâches typées du code principal lisent `<module>-main.xml` : detekt ajoute le suffixe lui-même.
    if (rootProject.file("config/detekt/baseline/${project.name}-main.xml").exists()) {
        baseline = rootProject.file("config/detekt/baseline/${project.name}.xml")
    }
}

spotless {
    kotlin {
        target("src/**/*.kt")
        ktlint(libs.versions.ktlint.get())
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

// La tâche `detekt` ne voit aucune source en KMP, et les tâches par jeu de sources (detektCommonMainSourceSet…)
// analysent sans résolution de types : les règles qui ont besoin des types, comme ForbiddenMethodCall (R6),
// n'y relèvent rien. On branche donc sur check les tâches avec résolution de types du code principal :
// detektMain (module JVM), detektMainJvm et detektMainAndroid (module KMP, commonMain compris).
// Pour Wasm, detekt n'a pas de tâche typée : wasmJsMain et webMain gardent leur tâche par jeu de sources,
// sans types (ADR-001 §8).
tasks.named("check") {
    dependsOn(tasks.matching { it.name in TYPED_DETEKT_TASKS })
}

// Le code généré (ressources Compose, Room) n'est pas le nôtre : detekt ne l'analyse pas.
tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    exclude { it.file.invariantSeparatorsPath.contains("/build/") }
}

val TYPED_DETEKT_TASKS =
    setOf("detektMain", "detektMainJvm", "detektMainAndroid", "detektWasmJsMainSourceSet", "detektWebMainSourceSet")
