package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Un contact partagé entre fermes : seule table d'entité sans `farmId` (ADR-015 §1, amendement de
 * l'ADR-006 §2). Tout ce qui est propre à une ferme vit dans `party_farm`.
 */
@Entity(tableName = "party")
public data class PartyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String?,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
)
