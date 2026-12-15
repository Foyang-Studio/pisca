package tech.foyang.pisca.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import tech.foyang.pisca.core.data.entity.OutboxEntity

/** Écriture de l'outbox, seulement par `WriteScope.outbox`. */
@Dao
public interface OutboxWriteDao {
    @Insert
    public suspend fun insert(operation: OutboxEntity)
}
