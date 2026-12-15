package tech.foyang.pisca.core.designsystem.type

import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/**
 * La taille du texte de l'app, appliquée aux tailles des styles (tokens.md §6.2).
 *
 * Elle est bornée aux pas des tokens, puis réduite pour que le produit avec la taille système ne
 * dépasse pas [TextScaleTokens.MAX_COMBINED]. La taille système n'est pas réappliquée ici : la densité
 * de la plateforme s'en charge, avec sa conversion non linéaire sur Android 14 et après (les grands
 * titres y grossissent moins que le texte courant). C'est pourquoi le thème ne remplace jamais la densité.
 */
internal fun appTextScale(
    textScale: Float,
    systemFontScale: Float,
): Float {
    val app = textScale.coerceIn(TextScaleTokens.steps.first(), TextScaleTokens.steps.last())
    return minOf(app, TextScaleTokens.MAX_COMBINED / systemFontScale)
}
