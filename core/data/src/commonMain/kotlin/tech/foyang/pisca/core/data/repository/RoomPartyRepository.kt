package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.PartyEntity
import tech.foyang.pisca.core.data.entity.PartyFarmEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.data.write.WriteScope
import tech.foyang.pisca.core.domain.farm.PartyRepository
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Party
import tech.foyang.pisca.core.model.PiscaId

/**
 * Le contact part dans l'outbox du compte, le lien dans celle de la ferme (ADR-015 §1) : en M6, un
 * contact n'est servi qu'à travers un lien d'une ferme où l'on a un rôle.
 */
public class RoomPartyRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : PartyRepository {
    override suspend fun add(
        farmId: FarmId,
        name: String,
        phone: String?,
    ): Party =
        writer.write {
            requireFarm(farmId)
            val party = Party(PiscaId.new(), name, phone)
            val stamp = stamp()
            partyWrites.insert(
                PartyEntity(
                    id = party.id.value,
                    name = name,
                    phone = phone,
                    recordedAt = stamp.recordedAt,
                    seq = stamp.seq,
                    deviceId = stamp.deviceId,
                    source = stamp.source.code,
                    importBatchId = null,
                    deletedAt = null,
                ),
            )
            outbox(
                scope = OutboxScope.Account,
                entityType = PARTY,
                entityId = party.id.value,
                kind = OutboxKind.UpsertEntity,
                payload =
                    buildJsonObject {
                        put("v", PAYLOAD_VERSION)
                        put("id", party.id.value)
                        put("name", name)
                        put("phone", phone)
                        put("seq", stamp.seq)
                    },
            )
            insertLink(party.id, farmId)
            party
        }

    override suspend fun link(
        partyId: PiscaId,
        farmId: FarmId,
    ) {
        writer.write {
            requireFarm(farmId)
            requireNotNull(db.partyDao().party(partyId.value)) { "Contact inconnu : ${partyId.value}" }
            val existing = db.partyDao().link(partyId.value, farmId.value)
            when {
                existing == null -> insertLink(partyId, farmId)
                existing.deletedAt != null -> reviveLink(existing)
            }
        }
    }

    override suspend fun partiesOf(farmId: FarmId): List<Party> =
        db.partyDao().partiesOf(farmId.value).map { Party(PiscaId.of(it.id), it.name, it.phone) }

    private suspend fun WriteScope.requireFarm(farmId: FarmId) {
        requireNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }
    }

    private suspend fun WriteScope.insertLink(
        partyId: PiscaId,
        farmId: FarmId,
    ) {
        val stamp = stamp()
        val id = PiscaId.new().value
        partyWrites.insert(
            PartyFarmEntity(
                id = id,
                partyId = partyId.value,
                farmId = farmId.value,
                recordedAt = stamp.recordedAt,
                seq = stamp.seq,
                deviceId = stamp.deviceId,
                source = stamp.source.code,
                importBatchId = null,
                deletedAt = null,
            ),
        )
        linkOutbox(id, partyId, farmId, stamp.seq)
    }

    private suspend fun WriteScope.linkOutbox(
        id: String,
        partyId: PiscaId,
        farmId: FarmId,
        seq: Long,
    ) {
        outbox(
            scope = OutboxScope.Farm(farmId),
            entityType = LINK,
            entityId = id,
            kind = OutboxKind.UpsertEntity,
            payload =
                buildJsonObject {
                    put("v", PAYLOAD_VERSION)
                    put("id", id)
                    put("partyId", partyId.value)
                    put("farmId", farmId.value)
                    put("seq", seq)
                },
        )
    }

    /** Un lien effacé puis relié : la même ligne revit, l'index unique (partyId, farmId) l'impose. */
    private suspend fun WriteScope.reviveLink(link: PartyFarmEntity) {
        val stamp = stamp()
        partyWrites.update(
            link.copy(
                recordedAt = stamp.recordedAt,
                seq = stamp.seq,
                deviceId = stamp.deviceId,
                source = stamp.source.code,
                deletedAt = null,
            ),
        )
        linkOutbox(link.id, PiscaId.of(link.partyId), FarmId.of(link.farmId), stamp.seq)
    }

    private companion object {
        const val PARTY = "party"
        const val LINK = "party_farm"
        const val PAYLOAD_VERSION = 1
    }
}
