package tech.foyang.pisca.core.designsystem.type

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource
import tech.foyang.pisca.core.designsystem.resources.Res
import tech.foyang.pisca.core.designsystem.resources.atkinson_hyperlegible_next
import tech.foyang.pisca.core.designsystem.resources.figtree
import tech.foyang.pisca.core.designsystem.resources.fraunces
import tech.foyang.pisca.core.designsystem.resources.inter
import tech.foyang.pisca.core.designsystem.resources.manrope
import tech.foyang.pisca.core.designsystem.resources.sora
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.fontWeights

private val FontFace.resource: FontResource
    get() =
        when (this) {
            FontFace.Sora -> Res.font.sora
            FontFace.Figtree -> Res.font.figtree
            FontFace.AtkinsonHyperlegibleNext -> Res.font.atkinson_hyperlegible_next
            FontFace.Manrope -> Res.font.manrope
            FontFace.Inter -> Res.font.inter
            FontFace.Fraunces -> Res.font.fraunces
        }

/** Une police variable déclinée en une instance par graisse de l'échelle, sur l'axe « wght ». */
@Composable
private fun FontFace.family(): FontFamily {
    val fonts =
        fontWeights.map { weight ->
            Font(
                resource = resource,
                weight = FontWeight(weight),
                variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
            )
        }
    return remember(fonts) { FontFamily(fonts) }
}

/** Les familles de l'accord choisi. Les chiffres prennent la face que l'accord désigne. */
@Composable
internal fun rememberFontFamilies(pairing: PiscaTypePairing): PiscaFontFamilies {
    val display = pairing.display.family()
    val text = pairing.text.family()
    return remember(pairing, display, text) {
        PiscaFontFamilies(display = display, text = text, num = if (pairing.num == FontRole.Display) display else text)
    }
}
