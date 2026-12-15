package tech.foyang.pisca.core.designsystem.type

import androidx.compose.ui.text.font.FontFamily

/**
 * Les familles d'un accord typographique (identite.md §6.1) : titres, texte courant, et la face qui
 * porte tous les chiffres. Celle-ci est l'une des deux autres, choisie parce qu'elle a des chiffres tabulaires.
 */
internal class PiscaFontFamilies(
    val display: FontFamily,
    val text: FontFamily,
    val num: FontFamily,
)
