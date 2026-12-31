package dev.diegoflassa.comiqueta.core.ui.widgets

/** A button under a state view. [guardName] is the log filter its taps are recorded under. */
data class StateAction(val label: String, val guardName: String, val onClick: () -> Unit)
