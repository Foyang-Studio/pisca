package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Le lien entre un contact et une ferme : c'est à travers lui qu'une ferme voit un contact
 * (ADR-015 §1). Le reste dû n'est jamais une colonne : c'est une projection des événements.
 */
@Entity(
    tableName = "party_farm",
    foreignKeys = [
        ForeignKey(entity = PartyEntity::class, parentColumns = ["id"], childColumns = ["partyId"]),
        ForeignKey(entity = FarmEntity::class, parentColumns = ["farmId"], childColumns = ["farmId"]),
    ],
    indices = [Index(value = ["partyId", "farmId"], unique = true), Index(value = ["farmId"])],
)
public data class PartyFarmEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val farmId: String,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
)
