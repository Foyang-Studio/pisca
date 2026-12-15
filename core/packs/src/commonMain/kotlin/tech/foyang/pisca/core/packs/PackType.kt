package tech.foyang.pisca.core.packs

/** Les trois types de pack (packs/README.md) et leur dossier. */
public enum class PackType(
    public val code: String,
    public val folder: String,
) {
    Species("SpeciesPack", "species"),
    Country("CountryPack", "country"),
    Rule("RulePack", "rules"),
    ;

    public companion object {
        public fun of(code: String): PackType? = entries.firstOrNull { it.code == code }
    }
}
