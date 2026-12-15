package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette

/** Les cinq palettes. La Dynamique est simulée avec le fond d'écran d'exemple des maquettes. */
internal class PaletteProvider : PreviewParameterProvider<PiscaPalette> {
    override val values: Sequence<PiscaPalette> = PiscaPalette.entries.asSequence()
}
