package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.write.OutboxScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/**
 * L'outbox est écrite dans la transaction de la donnée : tout ou rien (ENF-2.2, ADR-009 §1). La panne
 * est provoquée dans SQLite même, par un déclencheur qui refuse l'insertion dans l'outbox.
 */
class OutboxAtomicityTest {
    private val base = TestBase()

    private suspend fun breakOutbox() {
        base.exec("CREATE TRIGGER coupure BEFORE INSERT ON outbox BEGIN SELECT RAISE(ABORT, 'coupure'); END")
    }

    @Test
    fun `une ferme dont l'outbox échoue n'est pas écrite`() =
        runTest {
            breakOutbox()
            assertFails { base.farms.create("Ferme A", "CM", "Africa/Douala") }
            assertTrue(base.farms.farms().isEmpty())
            assertEquals(null, base.db.deviceDao().sequence("history"))
        }

    @Test
    fun `un contact dont l'outbox échoue n'est pas écrit, ni son lien`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val before = base.db.deviceDao().sequence("history")
            breakOutbox()
            assertFails { base.parties.add(farm.id, "Mama Ngo", null) }
            // Lu dans les tables mêmes : `partiesOf` serait vide même si la ligne `party` avait survécu.
            assertEquals(0, base.count("party"))
            assertEquals(0, base.count("party_farm"))
            assertEquals(
                1,
                base.db
                    .outboxDao()
                    .forScope(OutboxScope.Farm(farm.id).code)
                    .size,
            )
            assertEquals(before, base.db.deviceDao().sequence("history"))
        }
}
