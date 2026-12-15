package tech.foyang.pisca.core.designsystem.type

import androidx.compose.ui.text.font.FontFamily
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TypeTokensTest {
    private val families = PiscaFontFamilies(display = FontFamily.Serif, text = FontFamily.SansSerif)

    @Test
    fun `tous les styles de chiffres sont en chiffres tabulaires`() {
        val n = piscaNumericStyles(families)
        listOf(n.moneyHero, n.moneyLarge, n.moneyMedium, n.moneySmall, n.figureRange, n.clock).forEach {
            assertEquals("tnum", it.fontFeatureSettings)
        }
    }

    @Test
    fun `les titres prennent la face d'affichage et le texte courant l'autre`() {
        val t = piscaTypography(families)
        assertEquals(FontFamily.Serif, t.headlineMedium.fontFamily)
        assertEquals(FontFamily.SansSerif, t.bodyLarge.fontFamily)
    }

    @Test
    fun `la taille du texte par défaut est un des pas proposés et le plus grand tient sous le plafond combiné`() {
        assertTrue(TextScaleTokens.DEFAULT in TextScaleTokens.steps)
        assertTrue(TextScaleTokens.steps.last() <= TextScaleTokens.MAX_COMBINED)
        assertEquals(TextScaleTokens.steps.sorted(), TextScaleTokens.steps)
    }
}
