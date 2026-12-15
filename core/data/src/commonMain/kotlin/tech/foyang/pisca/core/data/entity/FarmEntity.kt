package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Une ferme. Sa clé est son `farmId` : la table a donc `farmId` comme toutes les tables propres à
 * une ferme (ADR-006 §2). Les instants sont des millisecondes UTC.
 */
@Entity(tableName = "farm")
public data class FarmEntity(
    @PrimaryKey val farmId: String,
    val name: String,
    val countryCode: String,
    val timeZone: String,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val deletedAt: Long?,
)
