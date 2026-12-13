package ru.bitvibe.waggy.presentation.widget.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ru.bitvibe.waggy.R
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

internal val widgetPeriods = mapOf(
    15.minutes to R.string.widget_period_15_minutes,
    30.minutes to R.string.widget_period_30_minutes,
    1.hours to R.string.widget_period_1_hour,
    3.hours to R.string.widget_period_3_hours,
    12.hours to R.string.widget_period_12_hours,
    1.days to R.string.widget_period_1_day,
)

@Composable
internal fun periodLabel(period: Duration): String = widgetPeriods[period]?.let { stringResource(it) }
    ?: stringResource(R.string.widget_custom_minutes, period.inWholeMinutes)
