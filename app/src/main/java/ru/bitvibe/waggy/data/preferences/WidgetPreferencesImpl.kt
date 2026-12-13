package ru.bitvibe.waggy.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences.Companion.DEFAULT_UPDATE_PERIOD
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences.Companion.MIN_UPDATE_PERIOD
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Singleton
class WidgetPreferencesImpl @Inject constructor(
    @WidgetDataStore private val dataStore: DataStore<Preferences>
) : WidgetPreferences {
    private companion object {
        val UPDATE_PERIOD_MINUTES = longPreferencesKey("update_period_minutes")
    }

    override val updatePeriod: Flow<Duration> = dataStore.data
        .map { prefs ->
            // Older versions stored -1 for the temporary 30-second test option.
            prefs[UPDATE_PERIOD_MINUTES]?.minutes?.coerceAtLeast(MIN_UPDATE_PERIOD)
                ?: DEFAULT_UPDATE_PERIOD
        }
        .distinctUntilChanged()

    override suspend fun setUpdatePeriod(period: Duration) {
        dataStore.edit { prefs ->
            prefs[UPDATE_PERIOD_MINUTES] = period.coerceAtLeast(MIN_UPDATE_PERIOD).inWholeMinutes
        }
    }
}
