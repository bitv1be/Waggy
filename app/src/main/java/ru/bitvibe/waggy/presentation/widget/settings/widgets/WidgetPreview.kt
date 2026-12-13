package ru.bitvibe.waggy.presentation.widget.settings.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.bitvibe.waggy.R
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import ru.bitvibe.waggy.presentation.common.photoPalette
import ru.bitvibe.waggy.presentation.widget.WidgetShape
import ru.bitvibe.waggy.presentation.widget.settings.WidgetPreviewPhoto

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun WidgetPreview(
    settings: WidgetSettings,
    photo: WidgetPreviewPhoto?,
    modifier: Modifier = Modifier,
) {
    val shape = WidgetShape.fromName(settings.shapeName).polygon.toShape()
    val colors = MaterialTheme.colorScheme
    val palette = photoPalette(photo?.dominantColor)
    val description = stringResource(R.string.widget_preview)
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(colors.secondaryContainer, colors.tertiaryContainer)))
            .drawBehind {
                val step = 18.dp.toPx()
                for (x in 0..(size.width / step).toInt()) {
                    for (y in 0..(size.height / step).toInt()) {
                        drawCircle(colors.onSurface.copy(alpha = 0.1f), 1.dp.toPx(), Offset(x * step, y * step))
                    }
                }
            }
            .clearAndSetSemantics { contentDescription = description }
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(184.dp)) {
            if (photo != null) {
                Image(
                    bitmap = photo.background.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(shape),
                )
                if (settings.showCutout && photo.foreground != null) {
                    Image(
                        bitmap = photo.foreground.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Box(Modifier.fillMaxSize().background(colors.primary, shape))
                Icon(
                    painter = painterResource(R.mipmap.ic_launcher_foreground),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.fillMaxSize().clip(shape),
                )
            }
            if (settings.showBreedName) {
                Text(
                    text = photo?.name ?: stringResource(R.string.app_name),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(palette.container.copy(alpha = 0.9f), MaterialTheme.shapes.medium)
                        .padding(8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.content,
                    maxLines = 2,
                )
            }
        }
    }
}
