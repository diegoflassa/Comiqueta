package dev.diegoflassa.comiqueta.core.ui.guard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.delay

/** How long a bounce guard stays locked after an activation - the same window as the Home bottom bar's own bounce. */
const val BOUNCE_WINDOW_MILLIS = 350L

/**
 * UI_RULES §19's guard for an action that completes synchronously - navigation, opening a menu - and so has no outcome
 * to release on. The first activation runs and locks the guard; any other while it is locked is dropped; the window
 * lapsing unlocks it. Every edge is logged under [name], which carries the caller's log filter (KI-04).
 *
 * [isLocked] is the phase: a control reads its `enabled` from it, so a locked guard behind an enabled control cannot
 * happen. Two controls firing the same action share one guard (§19.6). An action with an outcome - a write, a scan -
 * takes an [ActionGuard] held by its ViewModel instead.
 */
@Stable
class BounceGuard(private val name: String) {

    var isLocked by mutableStateOf(false)
        private set

    /** Runs [action] unless the guard is locked, and locks it. */
    fun run(action: () -> Unit) {
        if (isLocked) {
            TimberLogger.logI(TAG, "$name bounce blocked")
            return
        }
        isLocked = true
        TimberLogger.logI(TAG, "$name bounce claimed")
        action()
    }

    /** Unlocks the guard; a guard already unlocked is left as it is. */
    fun release() {
        if (!isLocked) return
        isLocked = false
        TimberLogger.logI(TAG, "$name bounce released")
    }

    private companion object {
        const val TAG = "BounceGuard"
    }
}

/** A [BounceGuard] kept for the composition, unlocked [windowMillis] after each activation. */
@Composable
fun rememberBounceGuard(name: String, windowMillis: Long = BOUNCE_WINDOW_MILLIS): BounceGuard {
    val guard = remember(name) { BounceGuard(name) }
    LaunchedEffect(guard, guard.isLocked) {
        if (guard.isLocked) {
            delay(windowMillis)
            guard.release()
        }
    }
    return guard
}
