package dev.diegoflassa.comiqueta.core.ui.widgets

/**
 * What a [ConfirmDialog] asks. The title asks, the text says the result, [confirmLabel] is the verb of what confirming
 * does, and [guardName] is the log filter its taps are recorded under.
 */
data class ConfirmQuestion(
    val title: String,
    val text: String,
    val confirmLabel: String,
    val guardName: String,
    val isDangerous: Boolean = false
)
