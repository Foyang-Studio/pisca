package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity

/**
 * Lectures des contacts. Une ferme ne voit un contact qu'à travers `party_farm` (ADR-015 §1) ; seule
 * [party], par identifiant, est exemptée, pour vérifier un contact avant de le relier.
 */
@Dao
public interface PartyDao {
    @Query("SELECT * FROM party WHERE id = :partyId")
    public suspend fun party(partyId: String): PartyEntity?

    @Query(
        "SELECT party.* FROM party INNER JOIN party_farm ON party_farm.partyId = party.id " +
            "WHERE party_farm.farmId = :farmId AND party_farm.deletedAt IS NULL AND party.deletedAt IS NULL " +
            "ORDER BY party.name, party.seq",
    )
    public suspend fun partiesOf(farmId: String): List<PartyEntity>

    /** Le lien, vivant ou effacé : un lien effacé se relie (il n'y en a qu'un par couple). */
    @Query("SELECT * FROM party_farm WHERE farmId = :farmId AND partyId = :partyId")
    public suspend fun link(
        partyId: String,
        farmId: String,
    ): PartyFarmEntity?
}
