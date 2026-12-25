package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.runtime.compositionLocalOf

/** The recording switch as Settings draws it: what the user answered, and where a new answer goes. */
internal data class SessionRecordingSwitch(val isOn: Boolean = false, val onChange: (Boolean) -> Unit = {})

/** Given by `SettingsScreen`, as the consent state beside it is by the Activity. Off where nothing gives it. */
internal val LocalSessionRecordingSwitch = compositionLocalOf { SessionRecordingSwitch() }
