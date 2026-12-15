package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test

/**
 * R9 : les deux previews de la galerie, pour chacune des cinq palettes, en clair et en sombre.
 * Images de référence enregistrées sous Ubuntu par le workflow roborazzi-record (ci.md §2).
 */
@OptIn(ExperimentalTestApi::class)
class GalleryScreenshotTest {
    @Test
    fun galleryLight() = PaletteProvider().values.forEach { palette -> capture(palette, "light") { GalleryLightPreview(palette) } }

    @Test
    fun galleryDark() = PaletteProvider().values.forEach { palette -> capture(palette, "dark") { GalleryDarkPreview(palette) } }

    private fun capture(
        palette: PiscaPalette,
        mode: String,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) = runDesktopComposeUiTest(width = WIDTH, height = HEIGHT) {
        setContent(content)
        onRoot().captureRoboImage("src/jvmTest/snapshots/gallery/${palette.name}-$mode.png")
    }

    private companion object {
        const val WIDTH = 400
        const val HEIGHT = 540
    }
}
