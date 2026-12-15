package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Pas de couleurs de fond d'écran sur cette plateforme : la Dynamique retombe sur la palette par défaut. */
@Composable
internal actual fun rememberWallpaperSeed(): Color? = null
