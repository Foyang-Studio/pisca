package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.model.FarmId

/**
 * Suppression d'une ferme demandée par l'utilisatrice (ENF-7.6) : seul effacement physique permis
 * (ADR-006 §1). Ses liens de contact partent avec elle, et un contact qui n'est plus lié à aucune
 * ferme est supprimé (ADR-015 §1).
 */
public fun interface FarmPurge {
    public suspend fun purge(farmId: FarmId)
}
