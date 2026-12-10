plugins {
    id("pisca.desktop.application")
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.kotlinx.coroutines.swing)
}
