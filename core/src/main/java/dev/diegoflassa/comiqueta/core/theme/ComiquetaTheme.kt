package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

@Suppress("unused")
object ComiquetaTheme {
    val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme

    val baselineTypography: Typography
        @Composable @ReadOnlyComposable get() = LocalBaselineTypography.current

    val typography: ComiquetaTypography
        @Composable @ReadOnlyComposable get() = LocalComiquetaTypography.current

    val shapes: ComiquetaShapes
        @Composable @ReadOnlyComposable get() = LocalComiquetaShapes.current

    val dimen: ComiquetaDimen
        @Composable @ReadOnlyComposable get() = LocalComiquetaDimen.current
}

@Composable
fun ComiquetaThemeContent(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    // dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val typography: Typography = LocalComiquetaTypography.current.typography
    val colorScheme = when {
        // dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        //    val context = LocalContext.current
        //    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        // }

        darkTheme -> comiquetaDarkColorScheme
        else -> comiquetaLightColorScheme
    }
    // The system bars are the activity's: enableEdgeToEdge() draws the app behind them and picks their icon colours.
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
