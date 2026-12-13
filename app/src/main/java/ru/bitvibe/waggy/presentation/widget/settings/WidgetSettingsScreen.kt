package ru.bitvibe.waggy.presentation.widget.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.bitvibe.waggy.R
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import ru.bitvibe.waggy.presentation.widget.settings.widgets.DisplayOptions
import ru.bitvibe.waggy.presentation.widget.settings.widgets.ShapePicker
import ru.bitvibe.waggy.presentation.widget.settings.widgets.WidgetPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetSettingsScreen(
    state: WidgetSettingsUiState,
    editingDefaults: Boolean,
    onChange: (WidgetSettings) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = state.saving) {}
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.widget_settings_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !state.saving) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.navigate_back))
                    }
                },
                actions = {
                    Button(
                        onClick = onSave,
                        enabled = state.settings != null && !state.saving,
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(stringResource(R.string.widget_save))
                    }
                },
            )
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val settings = state.settings
            if (settings == null) {
                if (state.error) {
                    Text(
                        text = stringResource(R.string.widget_load_failed),
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                return@BoxWithConstraints
            }
            val scroll = rememberScrollState()
            val options: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier.padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.error) {
                        Text(stringResource(R.string.widget_save_failed), color = MaterialTheme.colorScheme.error)
                    }
                    if (editingDefaults) {
                        Text(
                            stringResource(R.string.widget_defaults_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ShapePicker(settings.shapeName) { onChange(settings.copy(shapeName = it)) }
                    DisplayOptions(settings, onChange)
                }
            }

            if (maxWidth >= 680.dp) {
                Row(
                    modifier = Modifier.widthIn(max = 960.dp).padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    WidgetPreview(settings, state.photo, Modifier.weight(0.85f))
                    options(Modifier.weight(1f).verticalScroll(scroll))
                }
            } else {
                val pinPreview = maxHeight >= 520.dp
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .padding(horizontal = 16.dp)
                        .then(if (pinPreview) Modifier else Modifier.verticalScroll(scroll)),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    WidgetPreview(settings, state.photo, Modifier.fillMaxWidth())
                    options(if (pinPreview) Modifier.verticalScroll(scroll) else Modifier)
                }
            }
        }
    }
}
