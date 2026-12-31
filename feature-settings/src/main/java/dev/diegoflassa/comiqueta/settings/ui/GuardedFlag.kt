package dev.diegoflassa.comiqueta.settings.ui

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * An action that takes time to reach its outcome (UI_RULES §19): its guard, and the state flag its control reads
 * `enabled` from, taken and given back together.
 */
internal class GuardedFlag(
    private val action: String,
    private val state: MutableStateFlow<SettingsUIState>,
    private val mark: SettingsUIState.(Boolean) -> SettingsUIState
) {
    private val guard = ActionGuard()

    /** Takes the guard and raises the flag; false, and logged, for an activation that is dropped. */
    fun claim(): Boolean {
        if (!guard.claim()) {
            TimberLogger.logI("GuardedFlag", "[Comiqueta][Settings] $action blocked")
            return false
        }
        state.update { it.mark(true) }
        TimberLogger.logI("GuardedFlag", "[Comiqueta][Settings] $action claimed")
        return true
    }

    /**
     * Gives the guard back and lowers the flag. A guard nobody took is left alone: a folder can arrive with no Add
     * folder before it, when the picker answers a ViewModel recreated while the picker was open.
     */
    fun release() {
        if (!guard.release()) return
        state.update { it.mark(false) }
        TimberLogger.logI("GuardedFlag", "[Comiqueta][Settings] $action released")
    }
}
