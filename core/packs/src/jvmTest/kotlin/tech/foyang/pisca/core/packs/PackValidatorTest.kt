package tech.foyang.pisca.core.packs

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import tech.foyang.pisca.core.packs.PackFixtures.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Chaque règle de validation, éprouvée sur une copie abîmée d'un pack réel. */
class PackValidatorTest {
    private val country = PackFixtures.json(EmbeddedPacks.COUNTRY_CM)
    private val species = PackFixtures.json(EmbeddedPacks.SPECIES_CLARIAS)

    private fun assertRefused(
        pack: kotlinx.serialization.json.JsonObject,
        expected: String,
    ) {
        val errors = PackValidator.validate(pack)
        assertTrue(errors.any { expected in it }, "« $expected » attendu dans $errors")
    }

    @Test
    fun `les packs réels sont valides`() {
        EmbeddedPacks.ALL.forEach { assertEquals(emptyList(), PackValidator.validate(PackFixtures.json(it)), it) }
    }

    @Test
    fun `un schéma que l'app ne sait pas lire est refusé`() {
        assertRefused(country.with("schemaVersion", JsonPrimitive(3)), "schemaVersion 3")
        assertRefused(country.with("schemaVersion", null), "schemaVersion null")
    }

    @Test
    fun `une enveloppe incomplète est refusée`() {
        assertRefused(country.with("packType", JsonPrimitive("WeatherPack")), "packType inconnu")
        assertRefused(country.with("version", JsonPrimitive("2.0")), "version hors SemVer")
        assertRefused(country.with("id", null), "id absent")
    }

    @Test
    fun `un INVARIANT rendu modifiable est refusé`() {
        assertRefused(species.with("health.blacklist.editable", JsonPrimitive(true)), "health.blacklist : INVARIANT modifiable")
    }

    @Test
    fun `une HYPOTHÈSE figée ou sans confiance est refusée`() {
        val path = hypothesis()
        assertRefused(species.with("$path.editable", JsonPrimitive(false)), "$path : HYPOTHÈSE")
        assertRefused(species.with("$path.confidence", null), "$path : HYPOTHÈSE")
    }

    @Test
    fun `une source citée absente, ou un grade inconnu, est refusé`() {
        val path = hypothesis()
        assertRefused(species.with("$path.source", JsonPrimitive("inconnue:p1")), "source « inconnue:p1 » absente")
        val key = species.getValue("sources").let { (it as kotlinx.serialization.json.JsonObject).keys.first() }
        assertRefused(species.with("sources.$key.sourceGrade", JsonPrimitive("blog")), "sources.$key : sourceGrade")
    }

    @Test
    fun `le chargeur refuse un pack invalide et ne le garde pas`() =
        runTest {
            val broken = country.with("schemaVersion", JsonPrimitive(3)).toString().encodeToByteArray()
            val loader = PackLoader { broken }
            val error = assertFailsWith<InvalidPackException> { loader.load(EmbeddedPacks.COUNTRY_CM) }
            assertEquals(EmbeddedPacks.COUNTRY_CM, error.path)
            assertFailsWith<InvalidPackException> { PackLoader { "{".encodeToByteArray() }.load("x.json") }
        }

    @Test
    fun `un champ du mauvais type est refusé, pas converti`() {
        assertRefused(country.with("schemaVersion", JsonPrimitive("2")), "schemaVersion null")
        assertRefused(country.with("packType", JsonPrimitive(2)), "packType inconnu")
        assertRefused(species.with("health.blacklist.editable", JsonPrimitive("false")), "health.blacklist : INVARIANT modifiable")
        assertRefused(species.with("${hypothesis()}.editable", JsonPrimitive("true")), "HYPOTHÈSE")
    }

    @Test
    fun `un pack mal formé est refusé au chargement`() =
        runTest {
            val malformed =
                listOf(
                    "",
                    "{",
                    "[]",
                    "\"CountryPack\"",
                    country.toString().dropLast(1),
                    "{}",
                )
            malformed.forEach { text ->
                assertFailsWith<InvalidPackException>(text.take(20)) { PackLoader { text.encodeToByteArray() }.load("x.json") }
            }
        }

    /** Le chemin d'une HYPOTHÈSE réelle du pack de l'espèce, pour ne dépendre d'aucune clé précise. */
    private fun hypothesis(): String {
        fun find(
            node: kotlinx.serialization.json.JsonObject,
            path: String,
        ): String? {
            if ((node["status"] as? JsonPrimitive)?.content == "HYPOTHESIS" && "value" in node) return path
            return node.entries.firstNotNullOfOrNull { (k, v) ->
                (v as? kotlinx.serialization.json.JsonObject)?.let { find(it, if (path.isEmpty()) k else "$path.$k") }
            }
        }
        return find(species, "") ?: error("aucune HYPOTHÈSE dans le pack de l'espèce")
    }
}
