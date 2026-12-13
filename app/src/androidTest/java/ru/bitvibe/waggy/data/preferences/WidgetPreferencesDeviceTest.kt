package ru.bitvibe.waggy.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import kotlin.time.Duration.Companion.hours

@RunWith(AndroidJUnit4::class)
class WidgetPreferencesDeviceTest {
    @get:Rule
    val folder = TemporaryFolder(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir)

    @Test
    fun remove_clearsOnlyTheDeletedWidgetAndRestoresDefaults() = runBlocking {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            folder.root.resolve("widgets.preferences_pb")
        }
        try {
            val preferences = WidgetPreferencesImpl(store)
            val defaults = WidgetSettings("Pill", updatePeriod = 1.hours)
            val custom = WidgetSettings("Heart", showCutout = false, showBreedName = false)
            preferences.save(null, defaults)
            preferences.save(1, custom)
            preferences.save(2, custom)
            preferences.remove(1)
            assertEquals(defaults, preferences.settings(1).first())
            assertEquals(custom, preferences.settings(2).first())
        } finally {
            job.cancelAndJoin()
        }
    }
}
