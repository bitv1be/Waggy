package ru.bitvibe.waggy.presentation.widget.settings.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.bitvibe.waggy.R
import ru.bitvibe.waggy.presentation.widget.WidgetShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ShapePicker(shapeName: String, onSelect: (String) -> Unit) {
    val selected = WidgetShape.fromName(shapeName)
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.widget_shape), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(selected.label),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 6.dp
            val columns = ((maxWidth + gap) / (48.dp + gap)).toInt().coerceIn(1, 7)
            val cellSize = (maxWidth - gap * (columns - 1)) / columns
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(gap)) {
                WidgetShape.entries.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { shape ->
                            val checked = shape == selected
                            val label = stringResource(shape.label)
                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(if (checked) colors.primary else colors.surfaceContainer)
                                    .selectable(
                                        selected = checked,
                                        role = Role.RadioButton,
                                        onClick = { onSelect(shape.name) },
                                    )
                                    .semantics { contentDescription = label },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    Modifier.padding(8.dp).aspectRatio(1f)
                                        .background(
                                            if (checked) colors.onPrimary else colors.onSurfaceVariant,
                                            shape.polygon.toShape(),
                                        ),
                                )
                                if (checked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = colors.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
