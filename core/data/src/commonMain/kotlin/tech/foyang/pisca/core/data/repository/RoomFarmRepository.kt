package tech.foyang.pisca.core.data.repository

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.FarmEntity
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.data.write.OutboxKind
import tech.foyang.pisca.core.data.write.OutboxScope
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId

public class RoomFarmRepository(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
) : FarmRepository {
    override suspend fun create(
        name: String,
        countryCode: String,
        timeZone: String,
    ): Farm =
        writer.write {
            val farm = Farm(FarmId.new(), name, countryCode, timeZone)
            val stamp = stamp()
            db.farmDao().insert(
                FarmEntity(
                    farmId = farm.id.value,
                    name = name,
                    countryCode = countryCode,
                    timeZone = timeZone,
                    recordedAt = stamp.recordedAt,
                    seq = stamp.seq,
                    deviceId = stamp.deviceId,
                    source = stamp.source.code,
                    importBatchId = null,
                    deletedAt = null,
                ),
            )
            outbox(
                scope = OutboxScope.Farm(farm.id),
                entityType = ENTITY,
                entityId = farm.id.value,
                kind = OutboxKind.UpsertEntity,
                payload =
                    buildJsonObject {
                        put("v", PAYLOAD_VERSION)
                        put("farmId", farm.id.value)
                        put("name", name)
                        put("countryCode", countryCode)
                        put("timeZone", timeZone)
                        put("seq", stamp.seq)
                    },
            )
            farm
        }

    override suspend fun farm(farmId: FarmId): Farm? = db.farmDao().farm(farmId.value)?.toFarm()

    override suspend fun farms(): List<Farm> = db.farmDao().farms().map { it.toFarm() }

    private fun FarmEntity.toFarm(): Farm = Farm(FarmId.of(farmId), name, countryCode, timeZone)

    private companion object {
        const val ENTITY = "farm"
        const val PAYLOAD_VERSION = 1
    }
}
