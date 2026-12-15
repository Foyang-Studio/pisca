package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Une opération à envoyer en M6 (ADR-009 §1). Elle est écrite dans la même transaction que la
 * donnée. Sa portée remplace `farmId` : `farm:<farmId>`, ou `account` pour `party` (ADR-015 §1).
 */
@Entity(tableName = "outbox", indices = [Index(value = ["scope"])])
public data class OutboxEntity(
    @PrimaryKey val opId: String,
    val scope: String,
    val entityType: String,
    val entityId: String,
    val kind: String,
    val payload: String,
    val occurredAt: Long,
    val attempts: Int,
    val lastError: String?,
    val sentAt: Long?,
)
