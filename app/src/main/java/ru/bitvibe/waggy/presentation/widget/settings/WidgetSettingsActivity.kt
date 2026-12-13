package ru.bitvibe.waggy.presentation.widget.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import dagger.hilt.android.AndroidEntryPoint
import ru.bitvibe.waggy.domain.preferences.ThemePreferences
import ru.bitvibe.waggy.presentation.widget.BreedWidgetReceiver
import ru.bitvibe.waggy.setWaggyContent
import javax.inject.Inject

@AndroidEntryPoint
class WidgetSettingsActivity : ComponentActivity() {
    @Inject
    lateinit var themePreferences: ThemePreferences

    private val viewModel: WidgetSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        )
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        setResult(RESULT_CANCELED, result)
        val defaults = !intent.hasExtra(AppWidgetManager.EXTRA_APPWIDGET_ID) &&
            intent.action != AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        val provider = ComponentName(this, BreedWidgetReceiver::class.java)
        if (!defaults && AppWidgetManager.getInstance(this).getAppWidgetInfo(id)?.provider != provider) {
            finish()
            return
        }

        setWaggyContent(themePreferences) {
            val state = viewModel.state
            LaunchedEffect(state.saved) {
                if (state.saved) {
                    setResult(RESULT_OK, result)
                    finish()
                }
            }
            WidgetSettingsScreen(
                state = state,
                editingDefaults = defaults,
                onChange = viewModel::edit,
                onSave = viewModel::save,
                onBack = ::finish,
            )
        }
    }
}
