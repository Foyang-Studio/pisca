package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Un token de domaine qui porte un sens (argent, succès, attention) : sa couleur, son conteneur et leurs textes. */
@Immutable
public data class PiscaDomainRole(
    val color: Color,
    val onColor: Color,
    val container: Color,
    val onContainer: Color,
)
