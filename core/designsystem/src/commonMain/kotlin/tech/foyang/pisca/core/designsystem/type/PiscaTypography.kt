package tech.foyang.pisca.core.designsystem.type

import androidx.compose.material3.Typography
import tech.foyang.pisca.core.designsystem.tokens.NumericTokens
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import tech.foyang.pisca.core.designsystem.tokens.TypeScaleTokens

/** L'échelle Material 3, entièrement tirée des tokens, à la taille de l'app [scale] (voir [appTextScale]). */
internal fun piscaTypography(
    families: PiscaFontFamilies,
    scale: Float = TextScaleTokens.DEFAULT,
): Typography {
    val t = TypeScaleTokens
    return Typography(
        displayLarge = t.displayLarge.toTextStyle(families, scale),
        displayMedium = t.displayMedium.toTextStyle(families, scale),
        displaySmall = t.displaySmall.toTextStyle(families, scale),
        headlineLarge = t.headlineLarge.toTextStyle(families, scale),
        headlineMedium = t.headlineMedium.toTextStyle(families, scale),
        headlineSmall = t.headlineSmall.toTextStyle(families, scale),
        titleLarge = t.titleLarge.toTextStyle(families, scale),
        titleMedium = t.titleMedium.toTextStyle(families, scale),
        titleSmall = t.titleSmall.toTextStyle(families, scale),
        bodyLarge = t.bodyLarge.toTextStyle(families, scale),
        bodyMedium = t.bodyMedium.toTextStyle(families, scale),
        bodySmall = t.bodySmall.toTextStyle(families, scale),
        labelLarge = t.labelLarge.toTextStyle(families, scale),
        labelMedium = t.labelMedium.toTextStyle(families, scale),
        labelSmall = t.labelSmall.toTextStyle(families, scale),
    )
}

internal fun piscaNumericStyles(
    families: PiscaFontFamilies,
    scale: Float = TextScaleTokens.DEFAULT,
): PiscaNumericStyles {
    val n = NumericTokens
    return PiscaNumericStyles(
        moneyHero = n.moneyHero.toTextStyle(families, scale),
        moneyLarge = n.moneyLarge.toTextStyle(families, scale),
        moneyMedium = n.moneyMedium.toTextStyle(families, scale),
        moneySmall = n.moneySmall.toTextStyle(families, scale),
        figureRange = n.figureRange.toTextStyle(families, scale),
        clock = n.clock.toTextStyle(families, scale),
    )
}
