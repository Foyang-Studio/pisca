// Module KMP avec Room 3 (KSP) ; schémas exportés et versionnés.
plugins {
    id("pisca.kmp.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    // Room génère un `actual object` pour le constructeur de la base : classes expect/actual (bêta).
    compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.room3.runtime)
            implementation(libs.sqlite.bundled)
        }
    }
}

dependencies {
    add("kspAndroid", libs.room3.compiler)
    add("kspJvm", libs.room3.compiler)
}
