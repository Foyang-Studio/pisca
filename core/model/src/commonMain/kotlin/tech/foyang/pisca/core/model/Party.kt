package tech.foyang.pisca.core.model

/**
 * Un contact, personne ou entreprise, partagé entre les fermes de l'installation. Ce qui est propre
 * à une ferme (prix habituel, reste dû) n'est jamais ici (ADR-015 §1).
 */
public data class Party(
    val id: PiscaId,
    val name: String,
    val phone: String?,
)
