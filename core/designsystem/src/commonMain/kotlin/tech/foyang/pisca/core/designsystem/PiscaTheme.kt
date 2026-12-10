package tech.foyang.pisca.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.compose.resources.Font
import tech.foyang.pisca.core.designsystem.resources.Res
import tech.foyang.pisca.core.designsystem.resources.sora

/**
 * Thème du spike : prouve Material3 1.5 et une police embarquée (spike-m1.md, S2 et S6).
 * Les vrais tokens (palettes, accords, mouvement) sont générés en M1 depuis docs/02-design/tokens.json.
 */
@Composable
public fun PiscaTheme(content: @Composable () -> Unit) {
    val sora = FontFamily(Font(Res.font.sora))
    val base = Typography()
    MaterialTheme(
        colorScheme = lightColorScheme(primary = SpikeTokens.primary, background = SpikeTokens.background),
        typography =
            base.copy(
                displayLarge = base.displayLarge.copy(fontFamily = sora),
                headlineMedium = base.headlineMedium.copy(fontFamily = sora),
            ),
        content = content,
    )
}

/** Deux couleurs de la palette Eau profonde, claire (tokens.json : primary #1B6C67, neutre 98 #F6FBFA), en attendant la génération des tokens en M1. */
public object SpikeTokens {
    public val primary: Color = Color(0xFF1B6C67)
    public val background: Color = Color(0xFFF6FBFA)
}
