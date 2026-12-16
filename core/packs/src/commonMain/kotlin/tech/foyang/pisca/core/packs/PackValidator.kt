package tech.foyang.pisca.core.packs

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * Validation d'un pack au chargement (ADR-007 §1 et §5). Elle reprend, pour un pack seul, les règles de
 * `docs/01-spec/packs/outils/verifier.py` : enveloppe, schéma lisible, grades des sources, sources
 * citées, HYPOTHÈSES modifiables et sourcées d'une confiance, INVARIANTS figés. Les règles entre packs
 * (références croisées, liste fermée des invariants) restent à la CI, qui voit tous les packs.
 */
public object PackValidator {
    /** Schémas que ce code sait lire (ADR-007 §3) ; un pack d'un autre schéma est refusé. */
    public val SUPPORTED_SCHEMAS: IntRange = 2..2

    private val STATUSES = setOf("SOURCED", "CALCULATED", "HYPOTHESIS", "TO_CONFIRM", "INVARIANT")
    private val GRADES = setOf("official", "primary", "secondary")
    private val SEMVER = Regex("""^\d+\.\d+\.\d+$""")
    private val SOURCE_KEY = Regex("""[:§]""")

    /** Préfixes de source qui désignent un document du dépôt, pas une entrée de `sources`. */
    private val DOCUMENT_SOURCES = listOf("prd", "conformite", "research", "golden")

    public fun validate(pack: JsonObject): List<String> =
        buildList {
            val sources = pack["sources"] as? JsonObject ?: JsonObject(emptyMap())
            envelope(pack)
            grades(sources)
            walk(pack, "") { path, node ->
                if (!path.startsWith("sources")) node(path, node, sources)
            }
        }

    /** Type, identifiant, version SemVer et schéma que l'app sait lire. */
    private fun MutableList<String>.envelope(pack: JsonObject) {
        val type = pack.text("packType")
        if (type == null || PackType.of(type) == null) add("packType inconnu : $type")
        if (pack.text("id").isNullOrBlank()) add("id absent")
        if (pack.text("version")?.let(SEMVER::matches) != true) add("version hors SemVer : ${pack.text("version")}")
        val schema = (pack["schemaVersion"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
        if (schema == null || schema !in SUPPORTED_SCHEMAS) add("schemaVersion $schema non lu par cette version de l'app")
    }

    /** Chaque entrée de `sources` a un grade connu. */
    private fun MutableList<String>.grades(sources: JsonObject) {
        sources.forEach { (key, source) ->
            if ((source as? JsonObject)?.text("sourceGrade") !in GRADES) add("sources.$key : sourceGrade absent ou inconnu")
        }
    }

    /** Un nœud du pack : sa source citée existe ; s'il est un objet valeur, son statut est respecté. */
    private fun MutableList<String>.node(
        path: String,
        node: JsonObject,
        sources: JsonObject,
    ) {
        node.text("source")?.let { source ->
            val key = source.split(SOURCE_KEY, limit = 2).first()
            if (key !in sources && DOCUMENT_SOURCES.none(key::startsWith)) add("$path : source « $source » absente de sources")
        }
        if (!isValueObject(node)) return
        val editable = node.flag("editable")
        when (node.text("status")) {
            "HYPOTHESIS" -> if (editable != true || "confidence" !in node) add("$path : HYPOTHÈSE sans editable:true ou sans confidence")
            "INVARIANT" -> if (editable != false) add("$path : INVARIANT modifiable")
        }
    }

    private fun isValueObject(node: JsonObject): Boolean = node.text("status") in STATUSES && ("value" in node || "terms" in node)

    private fun walk(
        element: JsonElement,
        path: String,
        visit: (String, JsonObject) -> Unit,
    ) {
        if (element is JsonObject) {
            visit(path, element)
            element.forEach { (key, child) -> walk(child, if (path.isEmpty()) key else "$path.$key", visit) }
        }
        if (element is JsonArray) element.forEachIndexed { index, child -> walk(child, "$path[$index]", visit) }
    }

    private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

    private fun JsonObject.flag(key: String): Boolean? = (this[key] as? JsonPrimitive)?.takeUnless { it.isString }?.booleanOrNull
}
