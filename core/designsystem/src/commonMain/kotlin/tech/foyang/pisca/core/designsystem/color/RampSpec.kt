package tech.foyang.pisca.core.designsystem.color

/**
 * Paramètres d'une rampe tonale (tokens.py, `ramp`) : part de la limite du gamut visée au milieu
 * ([peak]) et aux extrêmes ([floor]), rotation de teinte entre le ton 0 et le ton 100
 * ([shiftDegrees]), plafond absolu de chroma ([cap]) et sa décroissance dans les tons clairs ([taper]).
 */
internal class RampSpec(
    val peak: Double,
    val floor: Double,
    val shiftDegrees: Double,
    val cap: Double,
    val taper: Double,
)
