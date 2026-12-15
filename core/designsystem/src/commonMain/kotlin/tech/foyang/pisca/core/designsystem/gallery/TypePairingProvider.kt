package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing

/** Les quatre accords typographiques. */
internal class TypePairingProvider : PreviewParameterProvider<PiscaTypePairing> {
    override val values: Sequence<PiscaTypePairing> = PiscaTypePairing.entries.asSequence()
}
