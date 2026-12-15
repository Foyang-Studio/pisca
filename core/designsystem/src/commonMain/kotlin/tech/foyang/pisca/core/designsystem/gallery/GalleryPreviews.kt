package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

@Preview
@Composable
internal fun GalleryLightPreview(
    @PreviewParameter(PaletteProvider::class) palette: PiscaPalette,
) {
    GalleryIn(palette, dark = false)
}

@Preview
@Composable
internal fun GalleryDarkPreview(
    @PreviewParameter(PaletteProvider::class) palette: PiscaPalette,
) {
    GalleryIn(palette, dark = true)
}

@Composable
private fun GalleryIn(
    palette: PiscaPalette,
    dark: Boolean,
) {
    ConfiguredPiscaTheme(
        palette = palette,
        typePairing = PiscaTypePairing.Default,
        darkTheme = dark,
        textScale = TextScaleTokens.DEFAULT,
        reducedMotion = false,
        dynamicSeed = DynamicColorTokens.previewSeed,
    ) {
        DesignSystemGallery(title = palette.name)
    }
}
