package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** A Settings row stands on its card, whose colour it lets through. */
@Composable
internal fun settingsRowColors(): ListItemColors = ListItemDefaults.colors(containerColor = Color.Transparent)
