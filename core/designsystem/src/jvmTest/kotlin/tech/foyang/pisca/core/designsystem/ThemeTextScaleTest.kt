package tech.foyang.pisca.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import tech.foyang.pisca.core.designsystem.tokens.TypeScaleTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/**
 * La taille du texte telle que le thème l'applique (tokens.md §6.2) : taille de l'app × taille
 * système, plafonnée à 200 %, et la densité de la plateforme jamais remplacée.
 */
@OptIn(ExperimentalTestApi::class)
class ThemeTextScaleTest {
    @Test
    fun `le produit des deux tailles est plafonné à 200 pour cent`() {
        // Taille système 2,0 et taille de l'app 1,3 : sans plafond, le texte courant serait à 260 %.
        val px = bodyLargePx(systemDensity = Density(density = 1f, fontScale = 2f), textScale = 1.3f)
        assertEquals(TypeScaleTokens.bodyLarge.size * TextScaleTokens.MAX_COMBINED, px, TOLERANCE)
    }

    @Test
    fun `sous le plafond, la taille de l'app multiplie la taille système`() {
        val px = bodyLargePx(systemDensity = Density(density = 1f, fontScale = 1.2f), textScale = 1.3f)
        assertEquals(TypeScaleTokens.bodyLarge.size * 1.2f * 1.3f, px, TOLERANCE)
    }

    @Test
    fun `la densité de la plateforme, et sa conversion non linéaire, traverse le thème`() {
        // Une densité qui réduit les grandes tailles, comme celle d'Android 14 à 200 %.
        val nonLinear = NonLinearDensity()
        var inside: Density? = null
        var titlePx = 0f
        render(nonLinear, TextScaleTokens.DEFAULT) {
            inside = LocalDensity.current
            titlePx =
                with(LocalDensity.current) {
                    MaterialTheme.typography.displayMedium.fontSize
                        .toPx()
                }
        }
        assertSame(nonLinear, inside)
        assertEquals(TypeScaleTokens.displayMedium.size * NonLinearDensity.LARGE_TEXT_FACTOR, titlePx, TOLERANCE)
    }

    private fun bodyLargePx(
        systemDensity: Density,
        textScale: Float,
    ): Float {
        var px = 0f
        render(systemDensity, textScale) {
            px =
                with(LocalDensity.current) {
                    MaterialTheme.typography.bodyLarge.fontSize
                        .toPx()
                }
        }
        return px
    }

    private fun render(
        systemDensity: Density,
        textScale: Float,
        probe: @Composable () -> Unit,
    ) = runDesktopComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides systemDensity) {
                ConfiguredPiscaTheme(
                    palette = PiscaPalette.Default,
                    typePairing = PiscaTypePairing.Default,
                    darkTheme = false,
                    textScale = textScale,
                    reducedMotion = false,
                    dynamicSeed = null,
                    content = probe,
                )
            }
        }
        waitForIdle()
    }

    /** Taille système 2,0 ; au-delà de 30 sp, le texte n'est agrandi que de 1,5 (courbe d'Android 14, simplifiée). */
    private class NonLinearDensity : Density {
        override val density: Float = 1f
        override val fontScale: Float = 2f

        override fun TextUnit.toDp(): Dp = (value * if (value > LARGE_TEXT_SP) LARGE_TEXT_FACTOR else fontScale).dp

        companion object {
            const val LARGE_TEXT_SP = 30f
            const val LARGE_TEXT_FACTOR = 1.5f
        }
    }

    private companion object {
        const val TOLERANCE = 0.01f
    }
}
