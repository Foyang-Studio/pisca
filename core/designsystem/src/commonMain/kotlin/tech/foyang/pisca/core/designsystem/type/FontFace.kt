package tech.foyang.pisca.core.designsystem.type

/**
 * Les six familles embarquées, sous SIL OFL 1.1 (identite.md §6.1). Chaque famille est livrée en
 * instances statiques, une par graisse que l'échelle lui demande (tokens/EmbeddedFonts.kt), produites
 * par docs/02-design/outils/polices.py depuis la police variable du dépôt google/fonts.
 *
 * @property stem début du nom de ses fichiers dans composeResources/font : `<stem>_<graisse>.ttf` et
 *   `OFL-<stem>.txt`, lus par les tests (chiffres tabulaires, licence, poids total).
 */
internal enum class FontFace(
    val stem: String,
) {
    Sora("sora"),
    Figtree("figtree"),
    AtkinsonHyperlegibleNext("atkinson_hyperlegible_next"),
    Manrope("manrope"),
    Inter("inter"),
    Fraunces("fraunces"),
}
