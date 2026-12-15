package tech.foyang.pisca.core.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.Test
import kotlin.test.assertEquals

/** Le pilote embarqué porte FTS5 et son tokenizer trigramme (spike-m1.md S4, ADR-013). */
class SqliteBundledTest {
    @Test
    fun `FTS5 est disponible dans sqlite-bundled`() {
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
