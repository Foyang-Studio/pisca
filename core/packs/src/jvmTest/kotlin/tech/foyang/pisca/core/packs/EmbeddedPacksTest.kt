package tech.foyang.pisca.core.packs

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class EmbeddedPacksTest {
    @Test
    fun `les packs embarqués se chargent depuis les ressources et sont valides`() =
        runTest {
            val loaded = EmbeddedPacks.ALL.map { EmbeddedPacks.loader.load(it) }
            assertEquals(listOf(PackType.Species, PackType.Country, PackType.Rule), loaded.map { it.type })
            assertEquals(listOf("clarias-gariepinus", "CM", "advisor-core"), loaded.map { it.id })
            loaded.forEach { assertEquals(2, it.schemaVersion) }
        }

    @Test
    fun `un pack est lu une fois, puis gardé en mémoire`() =
        runTest {
            var reads = 0
            val loader =
                PackLoader { path ->
                    reads++
                    PackFixtures.file(path)
                }
            assertSame(loader.load(EmbeddedPacks.COUNTRY_CM), loader.load(EmbeddedPacks.COUNTRY_CM))
            assertEquals(1, reads)
        }
}
