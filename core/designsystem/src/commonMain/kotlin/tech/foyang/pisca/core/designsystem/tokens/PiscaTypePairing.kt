// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import tech.foyang.pisca.core.designsystem.type.FontFace
import tech.foyang.pisca.core.designsystem.type.FontRole

/**
 * Les accords typographiques, dans l'ordre du sélecteur (identite.md §6.1). Les rôles de l'échelle
 * ne changent pas ; seules les familles s'échangent. [num] porte tous les chiffres : il a des chiffres tabulaires.
 */
public enum class PiscaTypePairing(
    internal val display: FontFace,
    internal val text: FontFace,
    internal val num: FontRole,
) {
    Pisca(display = FontFace.Sora, text = FontFace.Figtree, num = FontRole.Display),
    Lisible(display = FontFace.AtkinsonHyperlegibleNext, text = FontFace.AtkinsonHyperlegibleNext, num = FontRole.Display),
    Net(display = FontFace.Manrope, text = FontFace.Inter, num = FontRole.Text),
    Chaleureux(display = FontFace.Fraunces, text = FontFace.Figtree, num = FontRole.Text),
    ;

    public companion object {
        public val Default: PiscaTypePairing = Pisca
    }
}
