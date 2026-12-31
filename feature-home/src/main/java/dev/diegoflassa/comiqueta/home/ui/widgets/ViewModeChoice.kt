package dev.diegoflassa.comiqueta.home.ui.widgets

import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode

/** The view the comics are shown in, and what choosing the other one does. */
data class ViewModeChoice(val current: ViewMode, val onChange: ((ViewMode) -> Unit)? = null)
