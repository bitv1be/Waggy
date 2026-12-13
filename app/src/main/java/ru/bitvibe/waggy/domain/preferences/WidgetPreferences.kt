package ru.bitvibe.waggy.domain.preferences

import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

data class WidgetSettings(
    val shapeName: String = "SemiCircle",
    val showBreedName: Boolean = true,
    val showCutout: Boolean = true,
    val updatePeriod: Duration = WidgetPreferences.DEFAULT_UPDATE_PERIOD,
)

interface WidgetPreferences {
    companion object {
        val DEFAULT_UPDATE_PERIOD = 15.minutes
        val MIN_UPDATE_PERIOD = 15.minutes
    }

    /** A null ID addresses the defaults inherited by newly placed widgets. */
    fun settings(appWidgetId: Int?): Flow<WidgetSettings>
    suspend fun save(appWidgetId: Int?, settings: WidgetSettings)
    suspend fun remove(appWidgetId: Int)
}
