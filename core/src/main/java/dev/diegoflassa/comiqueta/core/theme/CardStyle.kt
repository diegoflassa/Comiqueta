package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// A card is almost the page's own tone, so it is its border that shows where it starts and ends.

@Composable
fun comiquetaCardColors(): CardColors =
    CardDefaults.cardColors(containerColor = ComiquetaTheme.colorScheme.surfaceContainerLow)

@Composable
fun comiquetaCardBorder(): BorderStroke = BorderStroke(1.dp, ComiquetaTheme.colorScheme.outlineVariant)
