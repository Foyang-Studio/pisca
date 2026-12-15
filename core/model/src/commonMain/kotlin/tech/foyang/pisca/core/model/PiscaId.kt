package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Identifiant UUIDv7, généré sur l'appareil et ordonné dans le temps (ADR-006 §2). */
@OptIn(ExperimentalUuidApi::class)
@JvmInline
public value class PiscaId private constructor(
    public val value: String,
) {
    public companion object {
        public fun new(): PiscaId = PiscaId(Uuid.generateV7().toString())

        /** Un UUIDv7 daté par l'horloge injectée (R7), pas par celle du système. */
        public fun at(instant: Instant): PiscaId = PiscaId(Uuid.generateV7NonMonotonicAt(instant).toString())

        public fun of(value: String): PiscaId = PiscaId(Uuid.parse(value).toString())
    }
}
