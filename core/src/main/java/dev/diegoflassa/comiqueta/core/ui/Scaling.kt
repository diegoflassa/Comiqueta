package dev.diegoflassa.comiqueta.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import dev.diegoflassa.comiqueta.core.ui.extensions.toDp
import kotlin.math.sqrt

private const val DEFAULT_REFERENCE_WIDTH_DP = 360
private const val DEFAULT_REFERENCE_HEIGHT_DP = 640

/** The screen the app's dimensions were drawn for. */
private val referenceResolution = Resolution(DEFAULT_REFERENCE_WIDTH_DP, DEFAULT_REFERENCE_HEIGHT_DP)

/**
 * Provide the current resolution for the platform.
 * You should implement this on each target platform (e.g., Android, iOS, Web, Desktop).
 */
@Composable
fun getCurrentResolution(): Resolution {
    val containerSize = LocalWindowInfo.current.containerSize
    return Resolution(containerSize.width.toDp().value.toInt(), containerSize.height.toDp().value.toInt())
}

/**
 * Resolution scale factor between the reference and [alvo].
 */
fun calculateScale(alvo: Resolution): Float {
    val porcentagemLargura = alvo.largura.toFloat() / referenceResolution.largura
    val porcentagemAltura = alvo.altura.toFloat() / referenceResolution.altura
    return sqrt(porcentagemLargura * porcentagemAltura)
}
