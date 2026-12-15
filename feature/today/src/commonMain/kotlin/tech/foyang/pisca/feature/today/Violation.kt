package tech.foyang.pisca.feature.today

import androidx.compose.ui.graphics.Color

/** Violation volontaire de detekt (MagicNumber) : doit casser check, donc la CI. Retirée au commit suivant. */
internal fun schoolSize(fish: Int): Int = fish * 37

/** Violation volontaire de R4 (Konsist) : couleur littérale hors des tokens. Retirée au commit suivant. */
internal val leaf: Color = Color(0xFF2E7D32)
