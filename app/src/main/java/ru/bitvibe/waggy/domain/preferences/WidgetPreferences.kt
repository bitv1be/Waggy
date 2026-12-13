package ru.bitvibe.waggy.domain.preferences

import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

interface WidgetPreferences {
    companion object {
        val DEFAULT_UPDATE_PERIOD = 15.minutes
        val MIN_UPDATE_PERIOD = 15.minutes
    }

    val updatePeriod: Flow<Duration>
    suspend fun setUpdatePeriod(period: Duration)
}
