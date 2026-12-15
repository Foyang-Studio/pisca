package tech.foyang.pisca.core.model

/** D'où vient une écriture (ADR-006 §2, CA-10.4). Le code est la valeur stockée en base. */
public enum class RecordSource(
    public val code: String,
) {
    Entry("saisie"),
    Takeover("reprise"),
    Notification("notification"),
    Sms("sms"),
    Sync("sync"),
    Restore("restauration"),
    Import("import"),
    ;

    public companion object {
        public fun of(code: String): RecordSource = entries.first { it.code == code }
    }
}
