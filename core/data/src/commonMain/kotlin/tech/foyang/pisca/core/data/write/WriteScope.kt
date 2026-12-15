package tech.foyang.pisca.core.data.write

import kotlinx.serialization.json.JsonObject
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.LocalSequenceEntity
import tech.foyang.pisca.core.data.entity.OutboxEntity
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource

/**
 * Ce qu'une écriture peut faire dans sa transaction : tirer ses colonnes communes et ajouter sa
 * ligne d'outbox. Il n'existe qu'à l'intérieur de [LocalWriter.write].
 */
public class WriteScope internal constructor(
    public val db: PiscaDatabase,
    private val now: Long,
    private val deviceId: String,
) {
    /** Colonnes communes ; `seq` est incrémenté dans la transaction et ne recule jamais. */
    public suspend fun stamp(source: RecordSource = RecordSource.Entry): Stamp {
        val seq = (db.deviceDao().sequence(SEQUENCE) ?: 0L) + 1
        db.deviceDao().save(LocalSequenceEntity(SEQUENCE, seq))
        return Stamp(recordedAt = now, seq = seq, deviceId = deviceId, source = source)
    }

    /** La ligne d'outbox de cette écriture ; son `payload` porte la version de son schéma. */
    public suspend fun outbox(
        scope: OutboxScope,
        entityType: String,
        entityId: String,
        kind: OutboxKind,
        payload: JsonObject,
    ) {
        db.outboxDao().insert(
            OutboxEntity(
                opId = PiscaId.new().value,
                scope = scope.code,
                entityType = entityType,
                entityId = entityId,
                kind = kind.code,
                payload = payload.toString(),
                occurredAt = now,
                attempts = 0,
                lastError = null,
                sentAt = null,
            ),
        )
    }

    private companion object {
        const val SEQUENCE = "history"
    }
}
