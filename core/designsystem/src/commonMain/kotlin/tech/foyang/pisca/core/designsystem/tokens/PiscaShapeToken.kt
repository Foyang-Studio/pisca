// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Échelle des formes de Material 3 Expressive. Un rayon nul pour [Full] : la pilule. */
public enum class PiscaShapeToken(
    public val radius: Dp?,
) {
    None(0.dp),
    ExtraSmall(4.dp),
    Small(8.dp),
    Medium(12.dp),
    Large(16.dp),
    LargeIncreased(20.dp),
    ExtraLarge(28.dp),
    ExtraLargeIncreased(32.dp),
    ExtraExtraLarge(48.dp),
    Full(null),
}
