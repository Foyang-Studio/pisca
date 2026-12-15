package tech.foyang.pisca.core.designsystem.color

import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.tokens.rampTones
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/*
 * Rampes tonales, portées de tokens.py (`ramp`, `neutral_ramp`). La teinte de la couleur clé est
 * conservée ; la clarté suit les tons Material ; la chroma vise une part de la limite du gamut,
 * plafonnée en absolu. Le contraste WCAG ne dépend que du ton : il est donc le même quelle que
 * soit la teinte, ce que le balayage de tokens.py et le test du balayage Kotlin vérifient.
 */

private const val TONE_BLACK = 0
private const val TONE_WHITE = 100
private const val TONE_MIDDLE = 50.0
private const val SATURATION_CENTER = 55.0
private const val TAPER_START = 60.0
private const val TAPER_SPAN = 40.0
private const val TAPER_HALF = 0.5
private const val NEUTRAL_FADE_START = 92.0
private const val NEUTRAL_FADE_SPAN = 8.0

/** Degrés vers radians, calculés comme math.radians de Python (x × (π / 180)). */
internal fun radians(degrees: Double): Double = degrees * (PI / 180.0)

private fun saturationAt(
    tone: Double,
    peak: Double,
    floor: Double,
): Double {
    val d = abs(tone - SATURATION_CENTER) / SATURATION_CENTER
    return peak * (floor + (1.0 - floor) * max(0.0, 1.0 - d.pow(2)))
}

private fun capTaper(
    tone: Double,
    strength: Double,
): Double = if (tone <= TAPER_START) 1.0 else 1.0 - TAPER_HALF * strength * ((tone - TAPER_START) / TAPER_SPAN)

/** Rampe d'une couleur porteuse (primaire, secondaire) : ton → couleur. */
internal fun tonalRamp(
    key: Color,
    spec: RampSpec,
): Map<Int, Color> {
    val baseHue = key.toOklch().hue
    return rampTones.associateWith { tone ->
        when (tone) {
            TONE_BLACK -> {
                Color.Black
            }

            TONE_WHITE -> {
                Color.White
            }

            else -> {
                val t = tone.toDouble()
                val lightness = toneToOklabLightness(tone)
                val hue = baseHue + radians(spec.shiftDegrees) * ((t - TONE_MIDDLE) / TONE_MIDDLE)
                val chroma =
                    min(
                        saturationAt(t, spec.peak, spec.floor) * maxChroma(lightness, hue),
                        spec.cap * capTaper(t, spec.taper),
                    )
                oklchToColor(lightness, chroma, hue)
            }
        }
    }
}

/** Rampe neutre teintée : chroma faible mais réelle, effacée vers le blanc. */
internal fun neutralRamp(
    key: Color,
    chroma: Double,
): Map<Int, Color> {
    val hue = key.toOklch().hue
    return rampTones.associateWith { tone ->
        if (tone == TONE_WHITE) {
            Color.White
        } else {
            val lightness = toneToOklabLightness(tone)
            val fade = 1.0 - max(0.0, (tone - NEUTRAL_FADE_START) / NEUTRAL_FADE_SPAN).pow(2)
            oklchToColor(lightness, min(chroma * fade, maxChroma(lightness, hue)), hue)
        }
    }
}
