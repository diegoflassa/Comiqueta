package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.runtime.compositionLocalOf

/** The privacy switches as Settings draws them. Where nothing gives an answer, only the crash reports are on. */
internal data class PrivacySwitches(
    val usageData: SwitchAnswer = SwitchAnswer(),
    val recording: SwitchAnswer = SwitchAnswer(),
    val crashReports: SwitchAnswer = SwitchAnswer(isOn = true),
)

/** Given by `SettingsScreen`, as the consent state beside it is by the Activity. */
internal val LocalPrivacySwitches = compositionLocalOf { PrivacySwitches() }
