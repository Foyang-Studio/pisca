// Plugins de convention de Pisca (docs/03-architecture/modules.md §4).
plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.compose.compiler.gradle.plugin)
    implementation(libs.compose.gradle.plugin)
    implementation(libs.android.gradle.plugin)
    implementation(libs.ksp.gradle.plugin)
    implementation(libs.room3.gradle.plugin)
    implementation(libs.roborazzi.gradle.plugin)
    implementation(libs.kover.gradle.plugin)
    implementation(libs.spotless.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    // Accès typé au catalogue depuis les plugins précompilés.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}
