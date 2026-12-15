package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import tech.foyang.pisca.core.data.entity.InstallationEntity
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity

/** Ce qui est propre à l'appareil : le `deviceId` et le compteur `seq` (ADR-006 §2). */
@Dao
public interface DeviceDao {
    @Query("SELECT * FROM installation WHERE id = 1")
    public suspend fun installation(): InstallationEntity?

    @Insert
    public suspend fun insert(installation: InstallationEntity)

    @Query("SELECT value FROM local_sequence WHERE name = :name")
    public suspend fun sequence(name: String): Long?

    @Upsert
    public suspend fun save(sequence: LocalSequenceEntity)
}
