package tech.foyang.pisca.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.model.PiscaId
import kotlin.test.Test
import kotlin.test.assertEquals

class PiscaDatabaseTest {
    private val db =
        Room
            .inMemoryDatabaseBuilder<PiscaDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

    @Test
    fun `insertion puis lecture`() =
        runTest {
            val id = PiscaId.new().value
            db.probeDao().insert(ProbeEntity(id, "bonjour"))
            assertEquals(listOf(ProbeEntity(id, "bonjour")), db.probeDao().all())
        }

    @Test
    fun `recherche plein texte FTS4 par préfixe`() =
        runTest {
            db.probeDao().index(ProbeFtsEntity("mama ngo"))
            db.probeDao().index(ProbeFtsEntity("papa ekane"))
            assertEquals(listOf("mama ngo"), db.probeDao().search("ng*"))
        }

    @Test
    fun `FTS5 est disponible dans sqlite-bundled`() =
        runTest {
            val connection = BundledSQLiteDriver().open(":memory:")
            connection.prepare("CREATE VIRTUAL TABLE t USING fts5(x, tokenize = 'trigram')").use { it.step() }
            connection.prepare("INSERT INTO t VALUES ('coleurs et couleurs')").use { it.step() }
            val found =
                connection.prepare("SELECT count(*) FROM t WHERE t MATCH 'ouleu'").use {
                    it.step()
                    it.getLong(0)
                }
            connection.close()
            assertEquals(1L, found)
        }
}
