package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Update
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity

/** Écritures des contacts et de leurs liens, joignables seulement depuis `WriteScope`. */
@Dao
public interface PartyWriteDao {
    @Insert
    public suspend fun insert(party: PartyEntity)

    @Insert
    public suspend fun insert(link: PartyFarmEntity)

    /** Un lien effacé puis relié : même ligne, nouvelles colonnes communes, `deletedAt` vidé. */
    @Update
    public suspend fun update(link: PartyFarmEntity)
}
