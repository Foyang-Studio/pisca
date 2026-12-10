package tech.foyang.pisca.core.data

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Fts4
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

/** Table de sonde du spike : prouve Room 3 et KSP sur chaque cible (spike-m1.md, S3). */
@Entity(tableName = "probe")
public data class ProbeEntity(
    @PrimaryKey val id: String,
    val label: String,
)

/** Index plein texte du spike (S4, ADR-013). */
@Fts4
@Entity(tableName = "probe_fts")
public data class ProbeFtsEntity(
    val text: String,
)

@Dao
public interface ProbeDao {
    @Insert
    public suspend fun insert(probe: ProbeEntity)

    @Query("SELECT * FROM probe ORDER BY id")
    public suspend fun all(): List<ProbeEntity>

    @Insert
    public suspend fun index(entry: ProbeFtsEntity)

    @Query("SELECT text FROM probe_fts WHERE probe_fts MATCH :query")
    public suspend fun search(query: String): List<String>
}

@Database(entities = [ProbeEntity::class, ProbeFtsEntity::class], version = 1, exportSchema = true)
@ConstructedBy(PiscaDatabaseConstructor::class)
public abstract class PiscaDatabase : RoomDatabase() {
    public abstract fun probeDao(): ProbeDao
}

@Suppress("KotlinNoActualForExpect")
public expect object PiscaDatabaseConstructor : RoomDatabaseConstructor<PiscaDatabase> {
    override fun initialize(): PiscaDatabase
}
