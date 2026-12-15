package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/** Vrai quand le mouvement est réduit (réglage système ou interrupteur de l'app). Fourni par PiscaTheme. */
public val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/**
 * Le réglage système « Supprimer les animations » : échelle d'animation à 0 sur Android,
 * `prefers-reduced-motion` sur le web. Le desktop n'en expose pas : faux.
 */
@Composable
internal expect fun rememberSystemReducedMotion(): Boolean
