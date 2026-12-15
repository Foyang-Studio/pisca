package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.model.FarmId

/** L'état de la ferme active : la lecture du stockage n'est pas instantanée (ADR-015 §1). */
public sealed interface ActiveFarmState {
    /** Le stockage n'est pas encore lu : ni l'accueil ni une ferme ne s'affichent. */
    public data object Loading : ActiveFarmState

    /** Aucune ferme choisie, ou la ferme choisie n'existe plus : l'app ouvre l'accueil ou le choix. */
    public data object None : ActiveFarmState

    public data class Selected(
        val farmId: FarmId,
    ) : ActiveFarmState
}
