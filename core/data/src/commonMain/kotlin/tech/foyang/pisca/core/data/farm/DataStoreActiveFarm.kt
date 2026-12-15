package tech.foyang.pisca.core.data.farm

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import okio.Path.Companion.toPath
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.model.FarmId

/**
 * La ferme active, persistée dans DataStore (ADR-015 §1). Une valeur stockée qui ne désigne plus une
 * ferme existante (illisible, ou ferme purgée) se lit `null` : l'app revient alors au choix de ferme.
 */
public class DataStoreActiveFarm(
    private val store: DataStore<Preferences>,
    private val farms: FarmRepository,
    scope: CoroutineScope,
) : ActiveFarm {
    override val farmId: StateFlow<FarmId?> =
        store.data
            .map { preferences -> preferences[KEY]?.let { resolve(it) } }
            .stateIn(scope, SharingStarted.Eagerly, null)

    /** La ferme active telle que stockée, sans attendre la première émission du [StateFlow]. */
    public suspend fun current(): FarmId? = store.data.first()[KEY]?.let { resolve(it) }

    /** @throws IllegalArgumentException si la ferme n'existe pas : la ferme n'est jamais implicite. */
    override suspend fun select(farmId: FarmId) {
        require(farms.farm(farmId) != null) { "Ferme inconnue : ${farmId.value}" }
        store.edit { it[KEY] = farmId.value }
    }

    private suspend fun resolve(stored: String): FarmId? = runCatching { FarmId.of(stored) }.getOrNull()?.takeIf { farms.farm(it) != null }

    public companion object {
        private val KEY = stringPreferencesKey("activeFarmId")

        /** Le fichier DataStore de la ferme active, à inclure dans la sauvegarde (ADR-015 §3). */
        public const val FILE_NAME: String = "active_farm.preferences_pb"

        /**
         * Le DataStore vit dans [scope] : un seul par fichier tant que [scope] n'est pas annulé. L'app le
         * crée une fois, dans la portée de l'application.
         */
        public fun store(
            directory: String,
            scope: CoroutineScope,
        ): DataStore<Preferences> =
            PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { "$directory/$FILE_NAME".toPath() })
    }
}
