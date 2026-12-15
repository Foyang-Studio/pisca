package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import kotlin.test.Test

/**
 * R9 : les previews des accords typographiques, chacun à 100 % et à 200 % (tokens.md §6.2).
 * Images de référence enregistrées sous Ubuntu par le workflow roborazzi-record (ci.md §2).
 */
@OptIn(ExperimentalTestApi::class)
class TypographyScreenshotTest {
    @Test
    fun typography() =
        TypePairingProvider().values.forEach { pairing ->
            capture(pairing, "100", HEIGHT) { TypographyPreview(pairing) }
        }

    @Test
    fun typographyLargest() =
        TypePairingProvider().values.forEach { pairing ->
            capture(pairing, "200", HEIGHT_LARGEST) { TypographyLargestPreview(pairing) }
        }

    private fun capture(
        pairing: PiscaTypePairing,
        scale: String,
        height: Int,
        content: @Composable () -> Unit,
    ) = runDesktopComposeUiTest(width = WIDTH, height = height) {
        setContent(content)
        onRoot().captureRoboImage("src/jvmTest/snapshots/typography/${pairing.name}-$scale.png")
    }

    private companion object {
        const val WIDTH = 400
        const val HEIGHT = 640
        const val HEIGHT_LARGEST = 1400
    }
}
