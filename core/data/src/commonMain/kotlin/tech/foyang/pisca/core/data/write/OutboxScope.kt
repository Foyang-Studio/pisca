package tech.foyang.pisca.core.data.write

import tech.foyang.pisca.core.model.FarmId

/** Portée d'une opération d'outbox (ADR-009 §1, ADR-015 §1). Le code est la valeur stockée. */
public sealed interface OutboxScope {
    public val code: String

    public data class Farm(
        val farmId: FarmId,
    ) : OutboxScope {
        override val code: String get() = "farm:${farmId.value}"
    }

    /** Ce qui appartient au compte, pas à une ferme : les contacts (`party`). */
    public data object Account : OutboxScope {
        override val code: String = "account"
    }
}
