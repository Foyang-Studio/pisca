package tech.foyang.pisca.core.designsystem.type

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Un style de l'échelle : face, graisse, taille et interligne (sp), interlettrage (sp), chiffres tabulaires. */
internal class TypeToken(
    val font: FontRole,
    val weight: Int,
    val size: Int,
    val line: Int,
    val tracking: Float,
    val tabular: Boolean,
) {
    fun toTextStyle(families: PiscaFontFamilies): TextStyle =
        TextStyle(
            fontFamily = if (font == FontRole.Display) families.display else families.text,
            fontWeight = FontWeight(weight),
            fontSize = size.sp,
            lineHeight = line.sp,
            letterSpacing = tracking.sp,
            fontFeatureSettings = if (tabular) TABULAR_FIGURES else null,
        )

    private companion object {
        /** OpenType « tnum » : les chiffres ont tous la même chasse, les colonnes de montants s'alignent. */
        const val TABULAR_FIGURES = "tnum"
    }
}
