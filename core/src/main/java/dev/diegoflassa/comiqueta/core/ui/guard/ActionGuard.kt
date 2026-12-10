package dev.diegoflassa.comiqueta.core.ui.guard

import java.util.concurrent.atomic.AtomicBoolean

/**
 * UI_RULES §19's guard for an action with an observable outcome - a write, a scan: held by the ViewModel, claimed by
 * compare-and-set before anything suspends, and released by compare-and-set when the outcome is known, in a `finally`.
 * In memory only, so it can never outlive the process as a dead control. The caller logs both edges under its own log
 * filter, and mirrors [isHeld] into its UI state, which is where the control reads `enabled` from.
 */
class ActionGuard {

    private val inFlight = AtomicBoolean(false)

    val isHeld: Boolean get() = inFlight.get()

    /** True when this call took the guard; false when the action is already in flight. */
    fun claim(): Boolean = inFlight.compareAndSet(false, true)

    /** True when this call gave the guard back; false when it was not held. */
    fun release(): Boolean = inFlight.compareAndSet(true, false)
}
