package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Party
import tech.foyang.pisca.core.model.PiscaId

/** Contacts partagés entre fermes, vus toujours à travers une ferme (ADR-015 §1). */
public interface PartyRepository {
    /** Crée un contact et le lie à la ferme. */
    public suspend fun add(
        farmId: FarmId,
        name: String,
        phone: String?,
    ): Party

    /** Lie un contact existant à une autre ferme. */
    public suspend fun link(
        partyId: PiscaId,
        farmId: FarmId,
    )

    public suspend fun partiesOf(farmId: FarmId): List<Party>
}
