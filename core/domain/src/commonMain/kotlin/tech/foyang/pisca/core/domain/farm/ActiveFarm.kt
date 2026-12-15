package tech.foyang.pisca.core.domain.farm

import kotlinx.coroutines.flow.StateFlow
import tech.foyang.pisca.core.model.FarmId

/**
 * La ferme active (ADR-015 §1). Les écrans la lisent et la passent aux cas d'usage ; aucun dépôt ne
 * la lit. [state] distingue « pas encore lue » de « aucune ferme » : l'app n'ouvre l'accueil que sur
 * [ActiveFarmState.None], jamais pendant la lecture.
 */
public interface ActiveFarm {
    public val state: StateFlow<ActiveFarmState>

    /** La ferme active, après lecture du stockage ; `null` si aucune n'est choisie. */
    public suspend fun current(): FarmId?

    public suspend fun select(farmId: FarmId)
}
