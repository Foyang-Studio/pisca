package tech.foyang.pisca.core.designsystem.type

import androidx.compose.material3.Typography
import tech.foyang.pisca.core.designsystem.tokens.NumericTokens
import tech.foyang.pisca.core.designsystem.tokens.TypeScaleTokens

/** L'échelle Material 3, entièrement tirée des tokens. */
internal fun piscaTypography(families: PiscaFontFamilies): Typography {
    val t = TypeScaleTokens
    return Typography(
        displayLarge = t.displayLarge.toTextStyle(families),
        displayMedium = t.displayMedium.toTextStyle(families),
        displaySmall = t.displaySmall.toTextStyle(families),
        headlineLarge = t.headlineLarge.toTextStyle(families),
        headlineMedium = t.headlineMedium.toTextStyle(families),
        headlineSmall = t.headlineSmall.toTextStyle(families),
        titleLarge = t.titleLarge.toTextStyle(families),
        titleMedium = t.titleMedium.toTextStyle(families),
        titleSmall = t.titleSmall.toTextStyle(families),
        bodyLarge = t.bodyLarge.toTextStyle(families),
        bodyMedium = t.bodyMedium.toTextStyle(families),
        bodySmall = t.bodySmall.toTextStyle(families),
        labelLarge = t.labelLarge.toTextStyle(families),
        labelMedium = t.labelMedium.toTextStyle(families),
        labelSmall = t.labelSmall.toTextStyle(families),
    )
}

internal fun piscaNumericStyles(families: PiscaFontFamilies): PiscaNumericStyles {
    val n = NumericTokens
    return PiscaNumericStyles(
        moneyHero = n.moneyHero.toTextStyle(families),
        moneyLarge = n.moneyLarge.toTextStyle(families),
        moneyMedium = n.moneyMedium.toTextStyle(families),
        moneySmall = n.moneySmall.toTextStyle(families),
        figureRange = n.figureRange.toTextStyle(families),
        clock = n.clock.toTextStyle(families),
    )
}
