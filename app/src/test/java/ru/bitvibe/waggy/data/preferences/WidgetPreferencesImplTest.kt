package ru.bitvibe.waggy.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import kotlin.time.Duration.Companion.minutes

class WidgetPreferencesImplTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val job = Job()
    private val store = PreferenceDataStoreFactory.create(
        scope = CoroutineScope(Dispatchers.IO + job),
    ) { folder.root.resolve("widget_prefs.preferences_pb") }
    private val preferences = WidgetPreferencesImpl(store)
    private val periodKey = longPreferencesKey("update_period_minutes")

    @After
    fun closeStore() = runBlocking {
        job.cancelAndJoin()
    }

    @Test
    fun updatePeriod_defaultsToFifteenMinutes() = runBlocking {
        assertEquals(15.minutes, preferences.settings(null).first().updatePeriod)
    }

    @Test
    fun updatePeriod_readsExistingMinutes() = runBlocking {
        store.edit { it[periodKey] = 180L }
        assertEquals(180.minutes, preferences.settings(null).first().updatePeriod)
    }

    @Test
    fun updatePeriod_replacesLegacyTestIntervalWithMinimum() = runBlocking {
        store.edit { it[periodKey] = -1L }
        assertEquals(15.minutes, preferences.settings(null).first().updatePeriod)
    }

    @Test
    fun setUpdatePeriod_savesMinutes() = runBlocking {
        preferences.save(null, WidgetSettings(updatePeriod = 30.minutes))
        assertEquals(30L, store.data.first()[periodKey])
    }

    @Test
    fun setUpdatePeriod_enforcesMinimum() = runBlocking {
        preferences.save(null, WidgetSettings(updatePeriod = 5.minutes))
        assertEquals(15L, store.data.first()[periodKey])
    }

    @Test
    fun settings_newWidgetsInheritDefaults() = runBlocking {
        val defaults = WidgetSettings("Heart", showBreedName = false, updatePeriod = 60.minutes)
        preferences.save(null, defaults)
        assertEquals(defaults, preferences.settings(1).first())
    }

    @Test
    fun settings_keepsWidgetChangesSeparate() = runBlocking {
        val custom = WidgetSettings("Flower", showCutout = false, updatePeriod = 180.minutes)
        preferences.save(1, custom)
        assertEquals(custom, preferences.settings(1).first())
        assertEquals(WidgetSettings(), preferences.settings(2).first())
        assertEquals(WidgetSettings(), preferences.settings(null).first())
    }

    @Test
    fun settings_keepsLegacyPeriodAndOriginalAppearance() = runBlocking {
        store.edit { it[periodKey] = 720L }
        val settings = preferences.settings(42).first()
        assertEquals(720.minutes, settings.updatePeriod)
        assertEquals("SemiCircle", settings.shapeName)
        assertEquals(true, settings.showCutout)
        assertEquals(true, settings.showBreedName)
    }
}
