package dev.diegoflassa.comiqueta.settings.ui.components

/** One switch of Settings: what the user answered, and where a new answer goes. */
internal data class SwitchAnswer(val isOn: Boolean = false, val onChange: (Boolean) -> Unit = {})
