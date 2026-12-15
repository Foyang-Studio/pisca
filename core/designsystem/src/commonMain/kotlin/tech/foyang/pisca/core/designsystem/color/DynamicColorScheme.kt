package tech.foyang.pisca.core.designsystem.color

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.RampName
import tech.foyang.pisca.core.designsystem.tokens.schemeFromRamps
import tech.foyang.pisca.core.designsystem.tokens.sharedErrorRamp
import tech.foyang.pisca.core.designsystem.tokens.sharedTertiaryRamp
import kotlin.math.min

/**
 * La palette Dynamique (tokens.md §2.4) : Pisca n'applique pas le schéma du système tel quel. Il
 * prend la teinte et la chroma de la couleur source (le fond d'écran) et régénère les tons avec
 * le générateur des palettes statiques et la même table de rôles. tertiary, error et le domaine
 * ne bougent pas : ils portent un sens.
 */
internal fun dynamicColorScheme(
    seed: Color,
    dark: Boolean,
): ColorScheme {
    val source = seed.toOklch()
    return dynamicColorScheme(hue = source.hue, chroma = source.chroma, dark = dark)
}

/** Même calcul depuis une teinte (radians) et une chroma : c'est la forme qu'emploie le balayage. */
internal fun dynamicColorScheme(
    hue: Double,
    chroma: Double,
    dark: Boolean,
): ColorScheme {
    val ramps = dynamicRamps(hue, chroma)
    return schemeFromRamps(dark) { ramp, tone -> ramps.getValue(ramp).getValue(tone) }
}

internal fun dynamicRamps(
    hue: Double,
    chroma: Double,
): Map<RampName, Map<Int, Color>> {
    val t = DynamicColorTokens
    val keyLightness = toneToOklabLightness(t.KEY_TONE)
    val key = oklchToColor(keyLightness, min(chroma, maxChroma(keyLightness, hue)), hue)
    val secondaryKey = oklchToColor(keyLightness, min(chroma, t.SECONDARY_MAX_CHROMA), hue)
    val neutralKey = oklchToColor(toneToOklabLightness(t.NEUTRAL_KEY_TONE), t.NEUTRAL_KEY_CHROMA, hue)
    return mapOf(
        RampName.Primary to tonalRamp(key, t.primary),
        RampName.Secondary to tonalRamp(secondaryKey, t.secondary),
        RampName.Tertiary to sharedTertiaryRamp,
        RampName.Error to sharedErrorRamp,
        RampName.Neutral to neutralRamp(neutralKey, t.NEUTRAL_CHROMA),
        RampName.NeutralVariant to neutralRamp(neutralKey, t.NEUTRAL_VARIANT_CHROMA),
    )
}
