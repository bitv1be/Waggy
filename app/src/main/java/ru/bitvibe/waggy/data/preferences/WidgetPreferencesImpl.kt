package ru.bitvibe.waggy.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences.Companion.MIN_UPDATE_PERIOD
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes

@Singleton
class WidgetPreferencesImpl @Inject constructor(
    @WidgetDataStore private val dataStore: DataStore<Preferences>,
) : WidgetPreferences {
    private class Keys(id: Int?) {
        private val suffix = id?.let { "_$it" }.orEmpty()
        val period = longPreferencesKey("update_period_minutes$suffix")
        val shape = stringPreferencesKey("shape$suffix")
        val breedName = booleanPreferencesKey("show_breed_name$suffix")
        val cutout = booleanPreferencesKey("show_cutout$suffix")
    }

    private val defaults = Keys(null)

    override fun settings(appWidgetId: Int?): Flow<WidgetSettings> {
        val keys = Keys(appWidgetId)
        return dataStore.data.map { prefs ->
            val initial = WidgetSettings()
            val minutes = prefs[keys.period] ?: prefs[defaults.period]
            WidgetSettings(
                shapeName = prefs[keys.shape] ?: prefs[defaults.shape] ?: initial.shapeName,
                showBreedName = prefs[keys.breedName] ?: prefs[defaults.breedName] ?: initial.showBreedName,
                showCutout = prefs[keys.cutout] ?: prefs[defaults.cutout] ?: initial.showCutout,
                // Older versions stored -1 for a temporary test interval.
                updatePeriod = minutes?.minutes?.coerceAtLeast(MIN_UPDATE_PERIOD) ?: initial.updatePeriod,
            )
        }.distinctUntilChanged()
    }

    override suspend fun save(appWidgetId: Int?, settings: WidgetSettings) {
        val keys = Keys(appWidgetId)
        dataStore.edit { prefs ->
            prefs[keys.period] = settings.updatePeriod.coerceAtLeast(MIN_UPDATE_PERIOD).inWholeMinutes
            prefs[keys.shape] = settings.shapeName
            prefs[keys.breedName] = settings.showBreedName
            prefs[keys.cutout] = settings.showCutout
        }
    }

    override suspend fun remove(appWidgetId: Int) {
        val keys = Keys(appWidgetId)
        dataStore.edit { prefs ->
            prefs.remove(keys.period)
            prefs.remove(keys.shape)
            prefs.remove(keys.breedName)
            prefs.remove(keys.cutout)
        }
    }
}
