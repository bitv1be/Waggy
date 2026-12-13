package ru.bitvibe.waggy.presentation.widget.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.bitvibe.waggy.R
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import ru.bitvibe.waggy.presentation.common.WaggyTheme
import kotlin.time.Duration.Companion.hours

@RunWith(AndroidJUnit4::class)
class WidgetSettingsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun editor_previewsChangesAndSavesOnlyOnConfirmation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var draft by mutableStateOf(WidgetSettings())
        var saved: WidgetSettings? = null
        compose.setContent {
            WaggyTheme {
                WidgetSettingsScreen(
                    state = WidgetSettingsUiState(settings = draft),
                    editingDefaults = true,
                    onChange = { draft = it },
                    onSave = { saved = draft },
                    onBack = {},
                )
            }
        }

        compose.onNodeWithContentDescription(context.getString(R.string.widget_shape_heart))
            .performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText(context.getString(R.string.widget_show_breed))
            .performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.widget_show_cutout))
            .performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.widget_refresh_title))
            .performScrollTo().performClick()
        compose.onNodeWithText(context.getString(R.string.widget_period_3_hours)).performClick()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithText(context.getString(R.string.widget_save)).performClick()
        compose.runOnIdle {
            assertEquals(
                WidgetSettings("Heart", showBreedName = false, showCutout = false, updatePeriod = 3.hours),
                saved,
            )
        }
    }
}
