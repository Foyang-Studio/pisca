package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * La couleur source de la Dynamique : l'accent du fond d'écran (Material You, Android 12 et plus).
 * `null` quand la plateforme n'en donne pas : Android 11 et moins, desktop, web.
 */
@Composable
internal expect fun rememberWallpaperSeed(): Color?
