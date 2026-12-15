package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Une opération à envoyer en M6 (ADR-009 §1). Elle est écrite dans la même transaction que la
 * donnée. Sa portée remplace `farmId` : `farm:<farmId>`, ou `account` pour `party` (ADR-015 §1).
 * Elle se lit par `seq`, compteur de l'appareil qui ne recule jamais : `opId` est un UUIDv7, pris sur
 * l'horloge, et se désordonne quand l'horloge recule (ADR-006 §2).
 */
@Entity(tableName = "outbox", indices = [Index(value = ["scope", "seq"]), Index(value = ["seq"], unique = true)])
public data class OutboxEntity(
    @PrimaryKey val opId: String,
    val seq: Long,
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
