package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * How one destination of the bottom bar is drawn: what it shows, and its sizes, which follow the bar's scale.
 * [selectedIcon] is the filled one, so that the destination shown is told by more than its colour.
 */
data class BottomNavItemLook(
    val icon: ImageVector,
    val label: String,
    val iconSize: Dp,
    val textStyle: TextStyle,
    val selectedIcon: ImageVector = icon
)
