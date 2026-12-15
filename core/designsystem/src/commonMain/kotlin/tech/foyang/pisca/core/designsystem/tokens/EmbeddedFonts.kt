// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import org.jetbrains.compose.resources.FontResource
import tech.foyang.pisca.core.designsystem.resources.Res
import tech.foyang.pisca.core.designsystem.resources.atkinson_hyperlegible_next_400
import tech.foyang.pisca.core.designsystem.resources.atkinson_hyperlegible_next_500
import tech.foyang.pisca.core.designsystem.resources.atkinson_hyperlegible_next_600
import tech.foyang.pisca.core.designsystem.resources.atkinson_hyperlegible_next_700
import tech.foyang.pisca.core.designsystem.resources.figtree_400
import tech.foyang.pisca.core.designsystem.resources.figtree_500
import tech.foyang.pisca.core.designsystem.resources.figtree_600
import tech.foyang.pisca.core.designsystem.resources.figtree_700
import tech.foyang.pisca.core.designsystem.resources.fraunces_600
import tech.foyang.pisca.core.designsystem.resources.inter_400
import tech.foyang.pisca.core.designsystem.resources.inter_500
import tech.foyang.pisca.core.designsystem.resources.inter_600
import tech.foyang.pisca.core.designsystem.resources.inter_700
import tech.foyang.pisca.core.designsystem.resources.manrope_600
import tech.foyang.pisca.core.designsystem.resources.sora_600
import tech.foyang.pisca.core.designsystem.resources.sora_700
import tech.foyang.pisca.core.designsystem.type.FontFace

/**
 * Les polices embarquées : une instance statique par famille et par graisse que l'échelle lui demande
 * (fichiers produits par docs/02-design/outils/polices.py). Statiques, et non variables, pour qu'Android 7
 * (API 24 et 25), qui ignore les réglages de variation, rende les mêmes graisses que les autres plateformes.
 */
internal val embeddedFonts: Map<FontFace, Map<Int, FontResource>> =
    mapOf(
        FontFace.Sora to
            mapOf(
                600 to Res.font.sora_600,
                700 to Res.font.sora_700,
            ),
        FontFace.Figtree to
            mapOf(
                400 to Res.font.figtree_400,
                500 to Res.font.figtree_500,
                600 to Res.font.figtree_600,
                700 to Res.font.figtree_700,
            ),
        FontFace.AtkinsonHyperlegibleNext to
            mapOf(
                400 to Res.font.atkinson_hyperlegible_next_400,
                500 to Res.font.atkinson_hyperlegible_next_500,
                600 to Res.font.atkinson_hyperlegible_next_600,
                700 to Res.font.atkinson_hyperlegible_next_700,
            ),
        FontFace.Manrope to
            mapOf(
                600 to Res.font.manrope_600,
            ),
        FontFace.Inter to
            mapOf(
                400 to Res.font.inter_400,
                500 to Res.font.inter_500,
                600 to Res.font.inter_600,
                700 to Res.font.inter_700,
            ),
        FontFace.Fraunces to
            mapOf(
                600 to Res.font.fraunces_600,
            ),
    )
