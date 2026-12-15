package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun rememberSystemReducedMotion(): Boolean = remember { prefersReducedMotion() }

// Interopérabilité JavaScript de Kotlin/Wasm, encore expérimentale : une seule ligne, lue au premier rendu.
@OptIn(ExperimentalWasmJsInterop::class)
private fun prefersReducedMotion(): Boolean = js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")
