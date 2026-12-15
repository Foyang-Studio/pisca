plugins {
    id("pisca.desktop.application")
}

dependencies {
    implementation(project(":composeApp"))
    implementation(project(":core:designsystem"))
    implementation(libs.compose.components.resources)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.kotlinx.coroutines.swing)
}
