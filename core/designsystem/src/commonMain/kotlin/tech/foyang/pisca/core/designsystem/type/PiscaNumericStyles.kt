package tech.foyang.pisca.core.designsystem.type

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Les styles des chiffres, nommés par importance, tous en chiffres tabulaires. Le symbole « F » ou
 * « FCFA » est posé par le formateur de la locale, jamais concaténé (tokens.md, ENF-6.3).
 */
@Immutable
public data class PiscaNumericStyles(
    val moneyHero: TextStyle,
    val moneyLarge: TextStyle,
    val moneyMedium: TextStyle,
    val moneySmall: TextStyle,
    val figureRange: TextStyle,
    val clock: TextStyle,
)
