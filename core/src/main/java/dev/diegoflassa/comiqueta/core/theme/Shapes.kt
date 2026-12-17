package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

val LocalComiquetaShapes = staticCompositionLocalOf { ComiquetaShapes() }

data class ComiquetaShapes(
    val bottomBarShape: Shape = BottomBarShape(),
)

/**
 * The bar's body, flat with a cut-out for the action in the middle. The design is 360 x 56 and takes its scale from the
 * height, so a bar wider than the design keeps the cut-out's size and only its flat ends grow.
 */
private class BottomBarShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val s = size.height / 56f
        // Where the design starts, to sit in the middle of the bar.
        val x = (size.width - 360f * s) / 2f

        path.moveTo(0f, 0.02f * s)
        path.lineTo(x + 131.79f * s, 0.02f * s)
        path.cubicTo(
            x + 140.18f * s, -0.08f * s,
            x + 147.96f * s, -0.39f * s,
            x + 149.52f * s, 14.88f * s
        )
        path.cubicTo(
            x + 154.08f * s, 47.7f * s,
            x + 201.98f * s, 51.73f * s,
            x + 211f * s, 15.92f * s
        )
        path.cubicTo(
            x + 214.45f * s, 2.22f * s,
            x + 212.56f * s, -0.08f * s,
            x + 228.84f * s, 0.02f * s
        )
        path.lineTo(size.width, 0.02f * s)
        path.lineTo(size.width, size.height)
        path.lineTo(0f, size.height)
        path.lineTo(0f, 0.02f * s)
        path.close()

        return Outline.Generic(path)
    }
}
