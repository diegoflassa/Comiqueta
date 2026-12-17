package dev.diegoflassa.comiqueta.core.ui.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.ui.calculateScale
import dev.diegoflassa.comiqueta.core.ui.getCurrentResolution

/**
 * Scales [Dp] using the current screen resolution against the reference resolution.
 */
@Composable
fun Dp.scaled(): Dp {
    val currentResolution = getCurrentResolution()
    val escala = calculateScale(currentResolution)
    val ret = (value * escala).dp
    return ret
}
