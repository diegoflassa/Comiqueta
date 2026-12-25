package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.runtime.compositionLocalOf

/** The privacy switches as Settings draws them. Every one is off where nothing gives an answer. */
internal data class PrivacySwitches(
    val usageData: SwitchAnswer = SwitchAnswer(),
    val recording: SwitchAnswer = SwitchAnswer(),
)

/** Given by `SettingsScreen`, as the consent state beside it is by the Activity. */
internal val LocalPrivacySwitches = compositionLocalOf { PrivacySwitches() }
