package tech.foyang.pisca.core.designsystem.type

import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.embeddedFonts
import java.io.File
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Les polices embarquées, lues dans leurs fichiers (tokens.md §3, identite.md §6.1) :
 * - la face des chiffres et la face du texte de chaque accord ont la fonction OpenType « tnum » ;
 * - chaque police a sa licence OFL à côté d'elle ;
 * - les fichiers présents sont exactement ceux que charge tokens/EmbeddedFonts.kt ;
 * - le poids total tient sous le seuil décidé par le fondateur.
 */
class EmbeddedFontsTest {
    private val fontDir = File("src/commonMain/composeResources/font")

    @Test
    fun `les faces qui portent des chiffres ont des chiffres tabulaires`() {
        PiscaTypePairing.entries.forEach { pairing ->
            val num = if (pairing.num == FontRole.Display) pairing.display else pairing.text
            listOf(num, pairing.text).flatMap { it.files() }.forEach { file ->
                assertTrue("tnum" in gsubFeatures(File(fontDir, file)), "${pairing.name} : $file sans « tnum »")
            }
        }
    }

    @Test
    fun `chaque police embarquée a sa licence OFL`() {
        FontFace.entries.forEach { face ->
            val licence = File(fontDir, "OFL-${face.stem}.txt")
            assertTrue(licence.isFile && "SIL OPEN FONT LICENSE" in licence.readText().uppercase(), "licence absente : ${licence.name}")
        }
    }

    @Test
    fun `les fichiers sont ceux que le code charge et leur poids tient sous le seuil`() {
        val files = fontDir.listFiles { f -> f.extension == "ttf" }.orEmpty()
        val expected = FontFace.entries.flatMap { it.files() }.toSet()
        assertTrue(files.map { it.name }.toSet() == expected, "polices : ${files.map { it.name }.sorted()}, attendu $expected")
        val total = files.sumOf { it.length() }
        assertTrue(total <= MAX_TOTAL_BYTES, "polices : $total octets, au-delà du seuil de $MAX_TOTAL_BYTES")
    }

    /** Les fichiers d'une famille, un par graisse chargée. */
    private fun FontFace.files(): List<String> = embeddedFonts.getValue(this).keys.map { "${stem}_$it.ttf" }

    /** Les étiquettes de la FeatureList de la table GSUB (spécification OpenType). */
    private fun gsubFeatures(file: File): Set<String> {
        val font = ByteBuffer.wrap(file.readBytes())
        val tableCount = font.getShort(TABLE_COUNT_OFFSET).toInt() and U16
        val gsub =
            (0 until tableCount)
                .map { TABLE_DIRECTORY_OFFSET + it * TABLE_RECORD_SIZE }
                .firstOrNull { tag(font, it) == "GSUB" }
                ?.let { font.getInt(it + TABLE_RECORD_OFFSET_FIELD) }
                ?: return emptySet()
        val featureList = gsub + (font.getShort(gsub + GSUB_FEATURE_LIST_FIELD).toInt() and U16)
        val count = font.getShort(featureList).toInt() and U16
        return (0 until count).map { tag(font, featureList + U16_SIZE + it * FEATURE_RECORD_SIZE) }.toSet()
    }

    private fun tag(
        font: ByteBuffer,
        at: Int,
    ): String = String(ByteArray(TAG_SIZE) { font.get(at + it) }, Charsets.US_ASCII)

    private companion object {
        /**
         * Décision du fondateur du 2026-12-15 (journal M1a), qui remplace celle du 2026-12-10 (1 Mo,
         * identite.md §6.1) : instances statiques pour Android 7, et seuil porté à 1,1 Mo.
         */
        const val MAX_TOTAL_BYTES = 1_100_000L
        const val U16 = 0xFFFF
        const val U16_SIZE = 2
        const val TAG_SIZE = 4
        const val TABLE_COUNT_OFFSET = 4
        const val TABLE_DIRECTORY_OFFSET = 12
        const val TABLE_RECORD_SIZE = 16
        const val TABLE_RECORD_OFFSET_FIELD = 8
        const val GSUB_FEATURE_LIST_FIELD = 6
        const val FEATURE_RECORD_SIZE = 6
    }
}
