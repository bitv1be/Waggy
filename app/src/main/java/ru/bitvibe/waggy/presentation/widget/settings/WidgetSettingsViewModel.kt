package ru.bitvibe.waggy.presentation.widget.settings

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import ru.bitvibe.waggy.presentation.common.extractDominantPhotoColor
import ru.bitvibe.waggy.presentation.widget.BreedAppWidget
import ru.bitvibe.waggy.presentation.widget.BreedWidgetState
import ru.bitvibe.waggy.presentation.widget.BreedWidgetStateDefinition
import ru.bitvibe.waggy.presentation.widget.BreedWidgetWorker
import ru.bitvibe.waggy.presentation.widget.RefreshAction
import ru.bitvibe.waggy.presentation.widget.WidgetShape
import ru.bitvibe.waggy.presentation.widget.decodePhoto
import javax.inject.Inject

internal data class WidgetPreviewPhoto(
    val name: String,
    val background: Bitmap,
    val foreground: Bitmap?,
    val dominantColor: Int?,
)

internal data class WidgetSettingsUiState(
    val settings: WidgetSettings? = null,
    val photo: WidgetPreviewPhoto? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: Boolean = false,
)

@HiltViewModel
internal class WidgetSettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: WidgetPreferences,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val widgetId = savedStateHandle.get<Int>(AppWidgetManager.EXTRA_APPWIDGET_ID)
    private val manager = GlanceAppWidgetManager(context)

    var state by mutableStateOf(WidgetSettingsUiState())
        private set

    init {
        viewModelScope.launch {
            try {
                val settings = preferences.settings(widgetId).first()
                state = state.copy(settings = settings)
                if (widgetId != null) {
                    val photo = loadPreview(widgetId)
                    state = state.copy(photo = photo)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WidgetSettings", "Could not load widget settings or preview", e)
                // A missing preview should not prevent editing the saved settings.
                if (state.settings == null) state = state.copy(error = true)
            }
        }
    }

    private suspend fun loadPreview(id: Int) = withContext(Dispatchers.IO) {
        val current = currentPhoto(id)?.takeIf { it.isFullPhoto } ?: return@withContext null
        val background = current.backgroundImage.decodePhoto()
        WidgetPreviewPhoto(
            name = current.displayName,
            background = background,
            foreground = current.foregroundImage?.decodePhoto(),
            dominantColor = extractDominantPhotoColor(background),
        )
    }

    private suspend fun currentPhoto(id: Int) = getAppWidgetState(
        context,
        BreedWidgetStateDefinition,
        manager.getGlanceIdBy(id),
    ) as? BreedWidgetState.Loaded

    fun edit(settings: WidgetSettings) {
        if (!state.saving) state = state.copy(settings = settings, error = false)
    }

    fun save() {
        val settings = state.settings ?: return
        if (state.saving || state.saved) return
        state = state.copy(saving = true, error = false)
        viewModelScope.launch {
            try {
                preferences.save(widgetId, settings)
                if (widgetId != null) updateWidget(widgetId, settings)
                state = state.copy(saved = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WidgetSettings", "Could not apply widget settings", e)
                state = state.copy(saving = false, error = true)
            }
        }
    }

    private suspend fun updateWidget(id: Int, settings: WidgetSettings) {
        val glanceId = manager.getGlanceIdBy(id)
        BreedWidgetWorker.enqueuePeriodicWork(context, id, settings.updatePeriod, force = true)
        if (WidgetShape.fromName(settings.shapeName) != WidgetShape.SemiCircle &&
            currentPhoto(id)?.isFullPhoto == false
        ) {
            RefreshAction.enqueue(context, id)
        }
        BreedAppWidget.update(context, glanceId)
    }
}
