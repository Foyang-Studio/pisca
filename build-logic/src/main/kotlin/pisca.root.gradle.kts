// Projet racine : tâches transverses.
tasks.register<VersionsAgainstAdrTask>("checkVersionsAgainstAdr") {
    group = "verification"
    description = "Compare gradle/libs.versions.toml à docs/adr/ADR-001 (modules.md §5)"
    catalog.set(layout.projectDirectory.file("gradle/libs.versions.toml"))
    adr.set(layout.projectDirectory.file("docs/adr/ADR-001-versions-et-socle.md"))
    wrapper.set(layout.projectDirectory.file("gradle/wrapper/gradle-wrapper.properties"))
}

// Les outils web sont téléchargés depuis les dépôts déclarés dans settings.gradle.kts,
// pas depuis des dépôts ajoutés par le plugin Kotlin au projet racine.
plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsRootPlugin> {
    extensions.getByType<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec>().downloadBaseUrl.set(null as String?)
}
plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnPlugin> {
    extensions.getByType<org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootEnvSpec>().downloadBaseUrl.set(null as String?)
}
plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.binaryen.BinaryenPlugin> {
    extensions.getByType<org.jetbrains.kotlin.gradle.targets.wasm.binaryen.BinaryenEnvSpec>().downloadBaseUrl.set(null as String?)
}
