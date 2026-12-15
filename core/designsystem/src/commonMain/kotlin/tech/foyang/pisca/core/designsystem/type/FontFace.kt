package tech.foyang.pisca.core.designsystem.type

/**
 * Les six familles embarquées, sous SIL OFL 1.1 (identite.md §6.1). Chaque fichier est un sous-ensemble
 * de la police variable du dépôt google/fonts, produit par docs/02-design/outils/polices.py.
 *
 * @property file nom du fichier dans composeResources/font, lu par les tests (chiffres tabulaires, budget).
 */
internal enum class FontFace(
    val file: String,
) {
    Sora("sora.ttf"),
    Figtree("figtree.ttf"),
    AtkinsonHyperlegibleNext("atkinson_hyperlegible_next.ttf"),
    Manrope("manrope.ttf"),
    Inter("inter.ttf"),
    Fraunces("fraunces.ttf"),
}
