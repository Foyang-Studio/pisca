// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

/** Les palettes, dans l'ordre du sélecteur (tokens.md §2.4). Le choix est enregistré par appareil. */
public enum class PiscaPalette {
    EauProfonde,
    Lagune,
    Basalte,
    Argile,
    Dynamic,
    ;

    public companion object {
        /** La palette appliquée par défaut, et à la place de la Dynamique quand l'appareil ne la permet pas. */
        public val Default: PiscaPalette = EauProfonde
    }
}
