package ru.bitvibe.waggy.presentation.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View.MeasureSpec
import android.widget.FrameLayout
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.core.view.drawToBitmap
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
class BreedAppWidgetTest {
    @Test
    fun resize_keepsCutoutAlignedWithPhoto() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val state = BreedWidgetState.Loaded(
            breedName = "Pug",
            subBreedName = null,
            backgroundImage = photoLayer(Color.BLUE, Color.RED),
            foregroundImage = photoLayer(Color.TRANSPARENT, Color.GREEN),
        )
        val views = GlanceRemoteViews().compose(context, DpSize(180.dp, 180.dp)) {
            GlanceTheme { BreedAppWidget.BreedWidgetContent(context, state) }
        }.remoteViews

        withContext(Dispatchers.Main) {
            val widget = views.apply(context, FrameLayout(context))
            val side = (180 * context.resources.displayMetrics.density).toInt()
            for ((width, height) in listOf(side to side, 2 * side to side, side to 2 * side)) {
                widget.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
                )
                widget.layout(0, 0, width, height)
                val image = widget.drawToBitmap()
                val left = (width - side) / 2
                val top = (height - side) / 2

                // The green cutout must cover the red marker and leave the blue border visible.
                assertEquals(Color.GREEN, image.getPixel(left + side / 4, top + side / 4))
                assertEquals(Color.BLUE, image.getPixel(left + side / 16, top + side / 4))
                assertEquals(Color.BLUE, image.getPixel(left + side / 4, top + side / 16))
            }
        }
    }

    private fun photoLayer(background: Int, marker: Int): ByteArray {
        val bitmap = createBitmap(16, 16)
        bitmap.eraseColor(background)
        Canvas(bitmap).drawRect(3f, 3f, 5f, 5f, Paint().apply { color = marker })
        return ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.toByteArray()
        }
    }
}
