package ru.bitvibe.waggy.presentation.widget

import androidx.annotation.StringRes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.graphics.shapes.RoundedPolygon
import ru.bitvibe.waggy.R

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal enum class WidgetShape(
    @StringRes val label: Int,
    polygon: () -> RoundedPolygon,
) {
    Circle(R.string.widget_shape_circle, { MaterialShapes.Circle }),
    Square(R.string.widget_shape_square, { MaterialShapes.Square }),
    Slanted(R.string.widget_shape_slanted, { MaterialShapes.Slanted }),
    Arch(R.string.widget_shape_arch, { MaterialShapes.Arch }),
    Fan(R.string.widget_shape_fan, { MaterialShapes.Fan }),
    Arrow(R.string.widget_shape_arrow, { MaterialShapes.Arrow }),
    SemiCircle(R.string.widget_shape_semi_circle, { MaterialShapes.SemiCircle }),
    Oval(R.string.widget_shape_oval, { MaterialShapes.Oval }),
    Pill(R.string.widget_shape_pill, { MaterialShapes.Pill }),
    Triangle(R.string.widget_shape_triangle, { MaterialShapes.Triangle }),
    Diamond(R.string.widget_shape_diamond, { MaterialShapes.Diamond }),
    ClamShell(R.string.widget_shape_clam_shell, { MaterialShapes.ClamShell }),
    Pentagon(R.string.widget_shape_pentagon, { MaterialShapes.Pentagon }),
    Gem(R.string.widget_shape_gem, { MaterialShapes.Gem }),
    Sunny(R.string.widget_shape_sunny, { MaterialShapes.Sunny }),
    VerySunny(R.string.widget_shape_very_sunny, { MaterialShapes.VerySunny }),
    Cookie4Sided(R.string.widget_shape_cookie_4_sided, { MaterialShapes.Cookie4Sided }),
    Cookie6Sided(R.string.widget_shape_cookie_6_sided, { MaterialShapes.Cookie6Sided }),
    Cookie7Sided(R.string.widget_shape_cookie_7_sided, { MaterialShapes.Cookie7Sided }),
    Cookie9Sided(R.string.widget_shape_cookie_9_sided, { MaterialShapes.Cookie9Sided }),
    Cookie12Sided(R.string.widget_shape_cookie_12_sided, { MaterialShapes.Cookie12Sided }),
    Ghostish(R.string.widget_shape_ghostish, { MaterialShapes.Ghostish }),
    Clover4Leaf(R.string.widget_shape_clover_4_leaf, { MaterialShapes.Clover4Leaf }),
    Clover8Leaf(R.string.widget_shape_clover_8_leaf, { MaterialShapes.Clover8Leaf }),
    Burst(R.string.widget_shape_burst, { MaterialShapes.Burst }),
    SoftBurst(R.string.widget_shape_soft_burst, { MaterialShapes.SoftBurst }),
    Boom(R.string.widget_shape_boom, { MaterialShapes.Boom }),
    SoftBoom(R.string.widget_shape_soft_boom, { MaterialShapes.SoftBoom }),
    Flower(R.string.widget_shape_flower, { MaterialShapes.Flower }),
    Puffy(R.string.widget_shape_puffy, { MaterialShapes.Puffy }),
    PuffyDiamond(R.string.widget_shape_puffy_diamond, { MaterialShapes.PuffyDiamond }),
    PixelCircle(R.string.widget_shape_pixel_circle, { MaterialShapes.PixelCircle }),
    PixelTriangle(R.string.widget_shape_pixel_triangle, { MaterialShapes.PixelTriangle }),
    Bun(R.string.widget_shape_bun, { MaterialShapes.Bun }),
    Heart(R.string.widget_shape_heart, { MaterialShapes.Heart });

    val polygon by lazy(polygon)

    companion object {
        fun fromName(name: String): WidgetShape = entries.firstOrNull { it.name == name } ?: SemiCircle
    }
}
