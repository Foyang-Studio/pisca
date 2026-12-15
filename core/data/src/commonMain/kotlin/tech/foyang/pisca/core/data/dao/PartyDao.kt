package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity

@Dao
public interface PartyDao {
    @Insert
    public suspend fun insert(party: PartyEntity)

    @Insert
    public suspend fun insert(link: PartyFarmEntity)

    @Query("SELECT * FROM party WHERE id = :partyId")
    public suspend fun party(partyId: String): PartyEntity?

    @Query(
        "SELECT party.* FROM party INNER JOIN party_farm ON party_farm.partyId = party.id " +
            "WHERE party_farm.farmId = :farmId AND party_farm.deletedAt IS NULL AND party.deletedAt IS NULL " +
            "ORDER BY party.name, party.seq",
    )
    public suspend fun partiesOf(farmId: String): List<PartyEntity>

    @Query("SELECT * FROM party_farm WHERE farmId = :farmId AND partyId = :partyId")
    public suspend fun link(
        partyId: String,
        farmId: String,
    ): PartyFarmEntity?

    /** Purge (ENF-7.6), seulement par `FarmPurge` : les liens de la ferme partent avec elle. */
    @Query("DELETE FROM party_farm WHERE farmId = :farmId")
    public suspend fun purgeLinks(farmId: String)

    /** Purge (ENF-7.6) : un contact lié à aucune ferme est supprimé (ADR-015 §1). */
    @Query("DELETE FROM party WHERE NOT EXISTS (SELECT 1 FROM party_farm WHERE party_farm.partyId = party.id)")
    public suspend fun purgeOrphans()
}
