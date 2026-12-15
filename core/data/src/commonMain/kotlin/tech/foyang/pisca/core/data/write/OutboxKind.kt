package tech.foyang.pisca.core.data.write

/** Nature d'une opération d'outbox (ADR-009 §1). Le code est la valeur stockée. */
public enum class OutboxKind(
    public val code: String,
) {
    InsertEvent("insert-event"),
    UpsertEntity("upsert-entity"),
}
