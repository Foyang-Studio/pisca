package tech.foyang.pisca.core.packs

import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** Les packs embarqués sont la copie exacte de la source relue, docs/01-spec/packs (ADR-007 §1). */
class PackSyncTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").exists() }
    private val source = File(root, "docs/01-spec/packs")
    private val embedded = File(root, "core/packs/src/commonMain/composeResources/files/packs")

    private fun packs(dir: File): List<String> =
        PackType.entries
            .flatMap { type ->
                File(dir, type.folder).listFiles { f -> f.extension == "json" }.orEmpty().map { "${type.folder}/${it.name}" }
            }.sorted()

    @Test
    fun `chaque pack embarqué est identique à sa source, octet pour octet, sinon lancer syncPacks`() {
        assertEquals(packs(source), packs(embedded))
        packs(source).forEach { assertContentEquals(File(source, it).readBytes(), File(embedded, it).readBytes(), it) }
    }

    @Test
    fun `la liste des packs embarqués suit le dossier source`() {
        assertEquals(packs(source), EmbeddedPacks.ALL.sorted())
    }
}
