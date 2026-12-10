plugins {
    id("pisca.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            implementation(project(":core:data"))
            implementation(project(":core:designsystem"))
            implementation(project(":feature:today"))
            implementation(libs.navigation3.ui)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
        }
        jvmTest.dependencies {
            implementation(libs.koin.test)
        }
    }
}
