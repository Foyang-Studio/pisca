plugins {
    id("pisca.kmp.compose")
    id("pisca.kmp.web")
    id("io.github.takahirom.roborazzi")
}

compose.resources {
    publicResClass = true
    packageOfResClass = "tech.foyang.pisca.core.designsystem.resources"
}

kotlin {
    sourceSets {
        jvmTest.dependencies {
            implementation(libs.roborazzi.compose.desktop)
            implementation(libs.compose.ui.test)
            implementation(libs.junit4)
        }
    }
}
