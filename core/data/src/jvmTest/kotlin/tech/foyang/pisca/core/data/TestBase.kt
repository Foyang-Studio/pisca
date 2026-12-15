package tech.foyang.pisca.core.data

import androidx.room3.Room
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import tech.foyang.pisca.core.data.repository.RoomFarmPurge
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomPartyRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.testing.FixedClock

/** Une base réelle en mémoire, avec ses dépôts réels : aucune doublure entre l'écriture et la lecture. */
class TestBase {
    val clock = FixedClock()
    val db: PiscaDatabase =
        Room
            .inMemoryDatabaseBuilder<PiscaDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
    val writer = LocalWriter(db, clock)
    val farms = RoomFarmRepository(db, writer)
    val parties = RoomPartyRepository(db, writer)
    val purge = RoomFarmPurge(db)

    /** Exécute un ordre SQL brut, pour préparer une panne dans un test. */
    suspend fun exec(sql: String) {
        db.useWriterConnection { connection -> connection.usePrepared(sql) { it.step() } }
    }
}
