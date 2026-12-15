package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.OutboxEntity

@Dao
public interface OutboxDao {
    @Insert
    public suspend fun insert(operation: OutboxEntity)

    @Query("SELECT * FROM outbox WHERE scope = :scope ORDER BY opId")
    public suspend fun forScope(scope: String): List<OutboxEntity>

    /** Purge (ENF-7.6) : les opérations d'une ferme supprimée ne partent jamais. */
    @Query("DELETE FROM outbox WHERE scope = :scope")
    public suspend fun purge(scope: String)

    /** Purge (ENF-7.6) : les opérations d'un contact supprimé ne partent jamais. */
    @Query("DELETE FROM outbox WHERE scope = 'account' AND entityType = 'party' AND entityId NOT IN (SELECT id FROM party)")
    public suspend fun purgeOrphanParties()
}
