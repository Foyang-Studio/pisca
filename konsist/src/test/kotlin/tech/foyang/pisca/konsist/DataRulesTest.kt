package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Gardes de la base multi-fermes (ADR-015 §1, tests.md §2.4). Elles lisent le texte des sources : la
 * garde des requêtes est lexicale (`farmId = :farmId OR …` la trompe). C'est le test de comportement
 * à deux fermes, `FarmIsolationTest`, qui prouve l'isolation ; la dernière garde l'oblige à appeler
 * toute lecture nouvelle.
 */
class DataRulesTest {
    private val production = Konsist.scopeFromProduction()
    private val entities = production.classes().filter { it.hasAnnotationWithName("Entity") }
    private val daoFunctions = production.interfaces().filter { it.hasAnnotationWithName("Dao") }.flatMap { dao -> dao.functions().map { dao.name to it } }

    @Test
    fun `chaque table a farmId, sauf les exceptions justifiées`() {
        val tables = entities.map { tableName(it.text) to it.text.contains(FARM_ID_PROPERTY) }
        assertTrue(tables.isNotEmpty(), "aucune entité trouvée : la garde ne lit plus rien")
        val missing = tables.filter { (table, hasFarm) -> !hasFarm && table !in WITHOUT_FARM_ID }.map { it.first }
        assertEquals(emptyList(), missing, "tables sans farmId, hors des exceptions de l'ADR-015 §1")
    }

    @Test
    fun `aucune requête brute`() {
        assertEquals(emptyList(), daoFunctions.filter { (_, f) -> f.hasAnnotationWithName("RawQuery") }.map { label(it) })
    }

    @Test
    fun `chaque requête qui cite une table de ferme filtre sur farmId = farmId`() {
        val farmTables = entities.filter { it.text.contains(FARM_ID_PROPERTY) }.map { tableName(it.text) }
        assertTrue("farm" in farmTables && "party_farm" in farmTables, "tables de ferme non reconnues : $farmTables")
        val queries = daoFunctions.filter { (_, f) -> f.hasAnnotationWithName("Query") }
        assertTrue(queries.size >= MIN_QUERIES, "trop peu de requêtes lues : ${queries.size}")
        val leaks =
            queries.filter { entry ->
                val (_, function) = entry
                val sql = sql(entry)
                val cites = farmTables.any { Regex("""\b$it\b""").containsMatchIn(sql) }
                cites && label(entry) !in EXEMPT &&
                    (!FARM_FILTER.containsMatchIn(sql) || function.parameters.none { it.name == "farmId" })
            }
        assertEquals(emptyList(), leaks.map { label(it) }, "requêtes sans filtre farmId = :farmId")
    }

    @Test
    fun `chaque lecture qui prend farmId est appelée par le test à deux fermes`() {
        val isolation =
            Konsist.scopeFromTest().files.singleOrNull { it.name == "FarmIsolationTest" }
                ?: fail("FarmIsolationTest introuvable")
        val reads =
            daoFunctions.filter { entry ->
                val (_, function) = entry
                function.hasAnnotationWithName("Query") &&
                    function.parameters.any { it.name == "farmId" } &&
                    sql(entry).trimStart().startsWith("SELECT", ignoreCase = true)
            }
        assertTrue(reads.isNotEmpty(), "aucune lecture par ferme trouvée")
        val uncovered = reads.filterNot { (_, function) -> isolation.text.contains(".${function.name}(") }
        assertEquals(emptyList(), uncovered.map { label(it) }, "lectures absentes de FarmIsolationTest")
    }

    private fun label(entry: Pair<String, KoFunctionDeclaration>): String = "${entry.first}.${entry.second.name}"

    /** Le SQL d'un `@Query` : des littéraux seulement, concaténés par `+`. Tout autre forme est refusée. */
    private fun sql(entry: Pair<String, KoFunctionDeclaration>): String {
        val annotation = entry.second.annotations.first { it.name == "Query" }.text
        val body = annotation.substringAfter("(").substringBeforeLast(")").trim().removeSuffix(",")
        if (!LITERALS.matches(body)) fail("${label(entry)} : SQL hors littéral, interdit (ADR-015 §1)")
        return LITERAL.findAll(body).joinToString("") { it.groupValues[1] }
    }

    private fun tableName(text: String): String =
        Regex("""tableName\s*=\s*"(\w+)"""").find(text)?.groupValues?.get(1) ?: fail("entité sans tableName : ${text.take(80)}")

    private companion object {
        const val FARM_ID_PROPERTY = "val farmId:"
        const val MIN_QUERIES = 5
        val FARM_FILTER = Regex("""\b(\w+\.)?farmId\s*=\s*:farmId\b""")
        val LITERAL = Regex(""""((?:[^"\\]|\\.)*)"""")
        val LITERALS = Regex("""(\s*"(?:[^"\\]|\\.)*"\s*\+?)+\s*""")

        /** Tables sans farmId, et pourquoi (ADR-006 §2, ADR-015 §1). */
        val WITHOUT_FARM_ID =
            mapOf(
                "party" to "contacts partagés entre fermes ; vus à travers party_farm",
                "outbox" to "sa portée (farm:<id> ou account) remplace farmId",
                "local_sequence" to "compteur seq propre à l'appareil",
                "installation" to "deviceId propre à l'appareil",
            )

        /** Requêtes qui traversent les fermes, et pourquoi (ADR-015 §1). */
        val EXEMPT =
            mapOf(
                "FarmDao.farms" to "sélecteur de fermes",
                "PartyDao.purgeOrphans" to "purge (ENF-7.6) : contacts liés à aucune ferme",
            )
    }
}
