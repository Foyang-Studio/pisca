package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.runtime.Composable

/** Le desktop (Compose sur la JVM) n'expose pas de réglage de réduction des animations : seul l'interrupteur de l'app compte. */
@Composable
internal actual fun rememberSystemReducedMotion(): Boolean = false
