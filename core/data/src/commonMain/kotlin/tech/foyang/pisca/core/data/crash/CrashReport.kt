package tech.foyang.pisca.core.data.crash

/** Un plantage : pile, version de l'app, écran ouvert (ENF-4.2). `occurredAt` en millisecondes UTC. */
public data class CrashReport(
    val id: String,
    val occurredAt: Long,
    val appVersion: String,
    val screen: String?,
    val stack: String,
)
