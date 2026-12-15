package tech.foyang.pisca.core.packs

import tech.foyang.pisca.core.packs.resources.Res

/** Les packs embarqués dans l'app, lus dans les ressources Compose (`files/packs/`). */
public object EmbeddedPacks {
    public const val SPECIES_CLARIAS: String = "species/clarias-gariepinus.json"
    public const val COUNTRY_CM: String = "country/CM.json"
    public const val RULES_ADVISOR: String = "rules/advisor-rules.json"

    /** Tous les packs embarqués : `PackSyncTest` vérifie que la liste suit le dossier source. */
    public val ALL: List<String> = listOf(SPECIES_CLARIAS, COUNTRY_CM, RULES_ADVISOR)

    public val loader: PackLoader = PackLoader { path -> Res.readBytes("files/packs/$path") }
}
