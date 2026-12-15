package tech.foyang.pisca.core.domain.farm

import kotlinx.coroutines.flow.StateFlow
import tech.foyang.pisca.core.model.FarmId

/**
 * La ferme active (ADR-015 §1). Les écrans la lisent et la passent aux cas d'usage ; aucun dépôt ne
 * la lit. Elle vaut `null` tant qu'aucune ferme n'existe, avant l'accueil.
 */
public interface ActiveFarm {
    public val farmId: StateFlow<FarmId?>

    public suspend fun select(farmId: FarmId)
}
