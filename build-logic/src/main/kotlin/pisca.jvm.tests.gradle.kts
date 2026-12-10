// Module de tests JVM seulement (gardes Konsist).
plugins {
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.konsist)
}

tasks.withType<Test>().configureEach {
    // Konsist lit les sources du dépôt : le résultat dépend de tous les fichiers .kt.
    inputs.files(rootProject.fileTree(rootProject.projectDir) {
        include("**/src/**/*.kt")
        exclude("**/build/**", "build-logic/**")
    }).withPropertyName("sources")
}
