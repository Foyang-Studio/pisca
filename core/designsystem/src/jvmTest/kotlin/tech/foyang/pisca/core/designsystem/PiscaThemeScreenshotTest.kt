package tech.foyang.pisca.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PiscaThemeScreenshotTest {
    @Test
    fun theme() =
        runDesktopComposeUiTest(width = 320, height = 120) {
            setContent {
                PiscaTheme {
                    Box(Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        Text("Bonjour, Pisca", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            onRoot().captureRoboImage("src/jvmTest/snapshots/theme.png")
        }
}
