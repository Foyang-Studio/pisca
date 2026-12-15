package tech.foyang.pisca.core.model

/**
 * Une ferme. Le pays désigne le pack pays (devise, fiscalité) ; le fuseau horaire sert à dater
 * les gestes à l'heure de la ferme (ADR-006 §2).
 */
public data class Farm(
    val id: FarmId,
    val name: String,
    val countryCode: String,
    val timeZone: String,
)
