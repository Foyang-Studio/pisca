package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import tech.foyang.pisca.core.data.entity.OutboxEntity

/** Lecture de l'outbox, dans l'ordre d'écriture sur l'appareil (`seq`), jamais dans celui de l'horloge. */
@Dao
public interface OutboxDao {
    @Query("SELECT * FROM outbox WHERE scope = :scope ORDER BY seq")
    public suspend fun forScope(scope: String): List<OutboxEntity>
}
