package tech.foyang.pisca.core.designsystem.color

import androidx.compose.ui.graphics.Color
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin

/*
 * Conversions OKLab (Björn Ottosson) et sRGB (IEC 61966-2-1), portées de docs/02-design/outils/tokens.py
 * ligne à ligne : mêmes coefficients, mêmes racines cubiques (pow, et non cbrt), même arrondi au
 * pair le plus proche. Le test de parité compare les couleurs produites à celles du script.
 */

/** Une couleur en OKLCH : clarté, chroma, teinte en radians. */
internal class Oklch(
    val lightness: Double,
    val chroma: Double,
    val hue: Double,
)

private const val ONE_THIRD = 1.0 / 3.0
private const val CHANNEL_MAX = 255.0
private const val GAMUT_TOLERANCE = 0.0005
private const val BISECTION_STEPS = 48
private const val CHROMA_SEARCH_MAX = 0.5

// Seuils et pentes de la courbe de transfert sRGB.
private const val SRGB_LINEAR_LIMIT = 0.04045
private const val LINEAR_SRGB_LIMIT = 0.0031308
private const val SRGB_SLOPE = 12.92
private const val SRGB_OFFSET = 0.055
private const val SRGB_SCALE = 1.055
private const val SRGB_GAMMA = 2.4

// Ton Material (L* CIELAB) vers luminance relative.
private const val LSTAR_KNEE = 8.0
private const val LSTAR_OFFSET = 16.0
private const val LSTAR_SCALE = 116.0
private const val LSTAR_LINEAR = 903.3

internal fun srgbToLinear(c: Double): Double =
    if (c <= SRGB_LINEAR_LIMIT) c / SRGB_SLOPE else ((c + SRGB_OFFSET) / SRGB_SCALE).pow(SRGB_GAMMA)

internal fun linearToSrgb(c: Double): Double =
    if (c <= LINEAR_SRGB_LIMIT) SRGB_SLOPE * c else SRGB_SCALE * c.pow(1 / SRGB_GAMMA) - SRGB_OFFSET

/** Canaux sRGB 8 bits d'une couleur, ramenés à [0, 1] comme dans le script (hex_to_rgb). */
internal fun Color.channels(): DoubleArray =
    doubleArrayOf(
        round(red * CHANNEL_MAX) / CHANNEL_MAX,
        round(green * CHANNEL_MAX) / CHANNEL_MAX,
        round(blue * CHANNEL_MAX) / CHANNEL_MAX,
    )

internal fun Color.toOklch(): Oklch {
    val (r, g, b) = channels().map(::srgbToLinear)
    val l = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b).pow(ONE_THIRD)
    val m = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b).pow(ONE_THIRD)
    val s = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b).pow(ONE_THIRD)
    val lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
    val a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    val bb = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    return Oklch(lightness, hypot(a, bb), atan2(bb, a))
}

/** sRGB non borné : une valeur hors de [0, 1] signale une couleur hors du gamut. */
internal fun oklchToRgb(
    lightness: Double,
    chroma: Double,
    hue: Double,
): DoubleArray {
    val a = chroma * cos(hue)
    val bb = chroma * sin(hue)
    val l = (lightness + 0.3963377774 * a + 0.2158037573 * bb).pow(3)
    val m = (lightness - 0.1055613458 * a - 0.0638541728 * bb).pow(3)
    val s = (lightness - 0.0894841775 * a - 1.2914855480 * bb).pow(3)
    val linear =
        doubleArrayOf(
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        )
    return DoubleArray(linear.size) { i ->
        val v = linear[i]
        if (v >= 0) linearToSrgb(v) else -linearToSrgb(-v)
    }
}

internal fun inGamut(
    lightness: Double,
    chroma: Double,
    hue: Double,
): Boolean = oklchToRgb(lightness, chroma, hue).all { it in -GAMUT_TOLERANCE..1 + GAMUT_TOLERANCE }

/** La couleur 8 bits livrée : chaque canal borné à [0, 1], puis arrondi au pair le plus proche (round de Python). */
internal fun oklchToColor(
    lightness: Double,
    chroma: Double,
    hue: Double,
): Color {
    val rgb = oklchToRgb(lightness, chroma, hue).map { round(it.coerceIn(0.0, 1.0) * CHANNEL_MAX).toInt() }
    return Color(red = rgb[0], green = rgb[1], blue = rgb[2])
}

/** Plus grande chroma dans le gamut sRGB à cette clarté et cette teinte (dichotomie, 48 pas). */
internal fun maxChroma(
    lightness: Double,
    hue: Double,
): Double {
    var lo = 0.0
    var hi = CHROMA_SEARCH_MAX
    repeat(BISECTION_STEPS) {
        val mid = (lo + hi) / 2
        if (inGamut(lightness, mid, hue)) lo = mid else hi = mid
    }
    return lo
}

/** Ton Material (L* CIELAB) vers clarté OKLab, par la luminance relative. */
internal fun toneToOklabLightness(tone: Int): Double {
    val t = tone.toDouble()
    val y = if (t > LSTAR_KNEE) ((t + LSTAR_OFFSET) / LSTAR_SCALE).pow(3) else t / LSTAR_LINEAR
    return y.pow(ONE_THIRD)
}
