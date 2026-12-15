package tech.foyang.pisca.core.designsystem.type

import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import java.io.File
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Les polices embarquées, lues dans leurs fichiers (tokens.md §3, identite.md §6.1) :
 * - la face des chiffres et la face du texte de chaque accord ont la fonction OpenType « tnum » ;
 * - chaque police a sa licence OFL à côté d'elle ;
 * - le poids total tient sous le seuil au-delà duquel on retire l'accord Net.
 */
class EmbeddedFontsTest {
    private val fontDir = File("src/commonMain/composeResources/font")

    @Test
    fun `les faces qui portent des chiffres ont des chiffres tabulaires`() {
        PiscaTypePairing.entries.forEach { pairing ->
            val num = if (pairing.num == FontRole.Display) pairing.display else pairing.text
            listOf(num, pairing.text).forEach { face ->
                assertTrue("tnum" in gsubFeatures(File(fontDir, face.file)), "${pairing.name} : ${face.file} sans « tnum »")
            }
        }
    }

    @Test
    fun `chaque police embarquée a sa licence OFL`() {
        FontFace.entries.forEach { face ->
            val licence = File(fontDir, "OFL-${face.file.removeSuffix(".ttf")}.txt")
            assertTrue(licence.isFile && "SIL OPEN FONT LICENSE" in licence.readText().uppercase(), "licence absente : ${licence.name}")
        }
    }

    @Test
    fun `aucune police orpheline et le poids total tient sous le seuil de retrait`() {
        val files = fontDir.listFiles { f -> f.extension == "ttf" }.orEmpty()
        assertTrue(files.map { it.name }.toSet() == FontFace.entries.map { it.file }.toSet(), "polices : ${files.map { it.name }}")
        val total = files.sumOf { it.length() }
        assertTrue(total <= WITHDRAWAL_THRESHOLD_BYTES, "polices : $total octets, au-delà du seuil de retrait de Net")
    }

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
        /** identite.md §6.1 : au-delà de 1 Mo de polices, l'accord Net est retiré. Budget visé : 700 Ko. */
        const val WITHDRAWAL_THRESHOLD_BYTES = 1_000_000L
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
