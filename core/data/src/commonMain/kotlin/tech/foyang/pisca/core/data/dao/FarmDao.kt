package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.FarmEntity

@Dao
public interface FarmDao {
    @Insert
    public suspend fun insert(farm: FarmEntity)

    @Query("SELECT * FROM farm WHERE farmId = :farmId AND deletedAt IS NULL")
    public suspend fun farm(farmId: String): FarmEntity?

    /** Le sélecteur de fermes : seule lecture qui traverse les fermes (exemption de la garde). */
    @Query("SELECT * FROM farm WHERE deletedAt IS NULL ORDER BY seq")
    public suspend fun farms(): List<FarmEntity>

    /** Purge (ENF-7.6), seulement par `FarmPurge`. */
    @Query("DELETE FROM farm WHERE farmId = :farmId")
    public suspend fun purge(farmId: String)
}
