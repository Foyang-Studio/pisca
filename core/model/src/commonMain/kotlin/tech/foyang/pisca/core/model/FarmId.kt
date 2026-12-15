package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline

/**
 * Identifiant d'une ferme (UUIDv7). La ferme n'est jamais implicite : chaque lecture et chaque
 * écriture la reçoit en paramètre (ADR-015 §1).
 */
@JvmInline
public value class FarmId private constructor(
    public val value: String,
) {
    public companion object {
        public fun new(): FarmId = FarmId(PiscaId.new().value)

        public fun of(value: String): FarmId = FarmId(PiscaId.of(value).value)
    }
}
