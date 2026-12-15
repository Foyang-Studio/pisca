package tech.foyang.pisca.core.designsystem.color

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * Android 12 (S) et plus. La configuration sert de clé : un changement de fond d'écran la renouvelle.
 * Le seuil est celui de `DynamicColorTokens.MIN_SDK` ; un test vérifie qu'ils restent égaux.
 */
@Composable
internal actual fun rememberWallpaperSeed(): Color? {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(context, configuration) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) accentOf(context) else null
    }
}

/** system_accent1_600 : l'accent du fond d'écran près du ton 40, le ton de la clé de la primaire dans le générateur. */
@RequiresApi(Build.VERSION_CODES.S)
private fun accentOf(context: Context): Color = Color(context.getColor(android.R.color.system_accent1_600))
