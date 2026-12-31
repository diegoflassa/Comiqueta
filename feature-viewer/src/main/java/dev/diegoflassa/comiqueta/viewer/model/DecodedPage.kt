package dev.diegoflassa.comiqueta.viewer.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

/**
 * A page as it was read: its artwork, and the colour of its border where that was asked for. The colour cannot be had
 * from [bitmap] later: a page to read is in graphics memory, where no pixel can be.
 */
data class DecodedPage(val bitmap: ImageBitmap, val edgeColor: Color? = null)
