package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** L'eau du jumeau de bac : elle reste de l'eau, quelle que soit la palette. */
@Immutable
public data class PiscaWaterColors(
    val color: Color,
    val band: Color,
    val deep: Color,
)
