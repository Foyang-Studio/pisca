package tech.foyang.pisca.core.data.write

import tech.foyang.pisca.core.model.RecordSource

/** Colonnes communes d'une écriture (ADR-006 §2), tirées dans la transaction. */
public data class Stamp(
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: RecordSource,
)
