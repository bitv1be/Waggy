package ru.bitvibe.waggy.presentation.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import androidx.glance.Button
import androidx.glance.GlanceComposable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.CircularProgressIndicator
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.graphics.shapes.toPath
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import ru.bitvibe.waggy.R
import ru.bitvibe.waggy.domain.preferences.WidgetPreferences
import ru.bitvibe.waggy.domain.preferences.WidgetSettings
import ru.bitvibe.waggy.presentation.common.createPhotoTones
import ru.bitvibe.waggy.presentation.common.extractDominantPhotoColor

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetPreferencesEntryPoint {
    fun widgetPreferences(): WidgetPreferences
}

object BreedAppWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = BreedWidgetStateDefinition

    private fun preferences(context: Context) = EntryPointAccessors.fromApplication(
        context,
        WidgetPreferencesEntryPoint::class.java,
    ).widgetPreferences()

    override suspend fun onDelete(context: Context, glanceId: GlanceId) {
        preferences(context).remove(GlanceAppWidgetManager(context).getAppWidgetId(glanceId))
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val settingsFlow = preferences(context).settings(widgetId)
        val initialSettings = settingsFlow.first()
        BreedWidgetWorker.enqueuePeriodicWork(context, widgetId, initialSettings.updatePeriod)

        provideContent {
            val settings by settingsFlow.collectAsState(initialSettings)
            GlanceTheme {
                when (val widgetState = currentState<BreedWidgetState>()) {
                    is BreedWidgetState.Loaded -> BreedWidgetContent(context, widgetState, settings)

                    is BreedWidgetState.Loading -> {
                        Box(
                            modifier = GlanceModifier.fillMaxSize()
                                .background(GlanceTheme.colors.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = GlanceTheme.colors.onPrimaryContainer)
                        }
                    }

                    is BreedWidgetState.Error -> {
                        Column(
                            modifier = GlanceModifier.fillMaxSize()
                                .background(GlanceTheme.colors.primaryContainer),
                            verticalAlignment = Alignment.Vertical.CenterVertically,
                            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                        ) {
                            Text(
                                widgetState.message, style = TextStyle(
                                    color = GlanceTheme.colors.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                            )
                            Spacer(modifier = GlanceModifier.height(12.dp))
                            Button(
                                text =
                                    context.getString(R.string.try_again),
                                onClick = actionRunCallback<RefreshAction>(),
                                modifier = GlanceModifier.padding(16.dp, 8.dp)
                                    .background(GlanceTheme.colors.primary),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    textAlign = TextAlign.Center,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    @GlanceComposable
    @Composable
    fun BreedWidgetContent(
        context: Context,
        state: BreedWidgetState.Loaded,
        settings: WidgetSettings = WidgetSettings(),
    ) {
        val photo = remember(state.backgroundImage) { state.backgroundImage.decodePhoto() }
        val background = remember(photo, state.isFullPhoto, settings.shapeName) {
            if (state.isFullPhoto) {
                WidgetShape.fromName(settings.shapeName).mask(photo)
            } else {
                photo
            }
        }
        val photoScale = ContentScale.Fit
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(24.dp)
                .clickable(onClick = actionRunCallback<RefreshAction>()),
        ) {
            Image(
                provider = ImageProvider(background),
                contentDescription = context.getString(R.string.breed_photo_description, state.displayName),
                modifier = GlanceModifier.fillMaxSize(),
                contentScale = photoScale,
            )
            if (settings.showCutout && state.foregroundImage != null) {
                val foreground = remember(state.foregroundImage) { state.foregroundImage.decodePhoto() }
                Image(
                    provider = ImageProvider(foreground),
                    contentDescription = null,
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = photoScale,
                )
            }
            if (settings.showBreedName) {
                BreedLabel(context, photo, state.displayName)
            }
        }
    }

    @GlanceComposable
    @Composable
    private fun BreedLabel(context: Context, photo: Bitmap, displayName: String) {
        val darkTheme = context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val tones = remember(photo, darkTheme) {
            extractDominantPhotoColor(photo)?.let { createPhotoTones(it, darkTheme) }
        }
        val container = tones?.containerArgb?.let(::Color)
            ?: GlanceTheme.colors.primaryContainer.getColor(context)
        val content = tones?.contentArgb?.let(::Color)
            ?: GlanceTheme.colors.onPrimaryContainer.getColor(context)
        Column(
            modifier = GlanceModifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalAlignment = Alignment.Start,
        ) {
            Box(
                modifier = GlanceModifier
                    .padding(8.dp)
                    .cornerRadius(16.dp)
                    .background(container.copy(alpha = 0.9f)),
            ) {
                Text(
                    text = displayName,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ColorProvider(content),
                    ),
                )
            }
        }
    }
}

internal fun ByteArray.decodePhoto(): Bitmap = BitmapFactory.decodeByteArray(this, 0, size)

internal fun WidgetShape.mask(photo: Bitmap): Bitmap {
    val result = createBitmap(photo.width, photo.height)
    val mask = polygon.toPath()
    mask.transform(Matrix().apply { setScale(photo.width.toFloat(), photo.height.toFloat()) })
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }
    Canvas(result).drawPath(mask, paint)
    return result
}
