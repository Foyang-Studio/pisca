package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

@Preview
@Composable
internal fun TypographyPreview(
    @PreviewParameter(TypePairingProvider::class) pairing: PiscaTypePairing,
) {
    TypographyIn(pairing, systemFontScale = 1f)
}

/** À 200 % (taille système × taille de l'app, plafonnée) : rien n'est coupé, les lignes passent à la suivante. */
@Preview
@Composable
internal fun TypographyLargestPreview(
    @PreviewParameter(TypePairingProvider::class) pairing: PiscaTypePairing,
) {
    TypographyIn(pairing, systemFontScale = TextScaleTokens.MAX_COMBINED)
}

@Composable
private fun TypographyIn(
    pairing: PiscaTypePairing,
    systemFontScale: Float,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, systemFontScale)) {
        ConfiguredPiscaTheme(
            palette = PiscaPalette.Default,
            typePairing = pairing,
            darkTheme = false,
            textScale = TextScaleTokens.DEFAULT,
            reducedMotion = false,
            dynamicSeed = null,
        ) {
            TypographyGallery(title = pairing.name)
        }
    }
}
