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

// En KMP, la tâche `detekt` ne voit aucune source : ce sont les tâches par jeu de sources principal
// (detektCommonMainSourceSet, detektJvmMainSourceSet…) qui analysent le code. On les branche sur check.
tasks.named("check") {
    dependsOn(tasks.matching { it.name.startsWith("detekt") && !it.name.startsWith("detektBaseline") && it.name.endsWith("MainSourceSet") })
}

// Le code généré (ressources Compose, Room) n'est pas le nôtre : detekt ne l'analyse pas.
tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    exclude { it.file.invariantSeparatorsPath.contains("/build/") }
}
