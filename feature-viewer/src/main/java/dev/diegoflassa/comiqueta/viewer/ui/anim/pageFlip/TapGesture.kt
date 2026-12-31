package dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.PageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.utils.multiply
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val TAG = "TapGesture"

/**
 * A [Modifier] that handles tap gestures for page navigation (forward/backward) in a page curl animation.
 * It allows defining specific tap targets for forward and backward navigation, and also supports a custom
 * tap handler.
 *
 * @param config The [PageCurlConfig] containing tap interaction settings, including enabled states,
 *               tap targets, and custom tap callbacks.
 * @param scope The [CoroutineScope] in which to launch the navigation actions.
 * @param onTapForward A suspend function to be invoked when a tap occurs in the forward navigation target area.
 * @param onTapBackward A suspend function to be invoked when a tap occurs in the backward navigation target area.
 * @return A [Modifier] that listens for tap gestures and triggers the appropriate navigation actions.
 */
internal fun Modifier.tapGesture(
    config: PageCurlConfig,
    scope: CoroutineScope,
    onTapForward: suspend () -> Unit,
    onTapBackward: suspend () -> Unit,
): Modifier = pointerInput(config) {
    val tapInteraction = config.tapInteraction as? PageCurlConfig.TargetTapInteraction ?: return@pointerInput

    awaitEachGesture {
        // Use Initial pass to see events before Zoom logic consumes them
        val down = awaitFirstDown(pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial, requireUnconsumed = false)

        // The loop ends only by finding the release or by leaving the gesture entirely, so `up` is
        // non-null on every path that reaches the code below. Looping on the null check rather than
        // on `true` is what lets the compiler see that: the old `while (true)` + `break` shape needed
        // a follow-up `if (up == null)` that could never fire, which the compiler flagged as a
        // condition that is always false.
        var up: androidx.compose.ui.input.pointer.PointerInputChange? = null
        // Wait for up using the Initial pass manually. A cancellation is left to awaitEachGesture, which waits
        // for every pointer to lift when only the gesture was cancelled and rethrows when the whole handler was:
        // awaitPointerEvent throws nothing else, so catching here only ever swallowed a cancellation.
        while (up == null) {
            val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null) {
                // Pointer lost (cancelled?)
                return@awaitEachGesture
            }

            if (!change.pressed) {
                up = change
            }
            // A consumed change is deliberately not treated as a cancellation: the zoom
            // handler consumes on the slightest wobble, and the distance check below is
            // what separates a tap from a drag.
        }

        // Consume the UP event if we handle it appropriately?
        // If we consume UP in Initial, Zoom logic won't see UP.
        // But Zoom logic consumes Move.
        // If we consume Up, it's fine.

        // A control under the finger took the press - Retry on a page that failed - so the tap is its own, not a turn.
        // It took it in the Main pass, which this handler's Initial pass of the press came before
        if (down.isConsumed) return@awaitEachGesture

        // Check if it was a real tap (not a drag)
        // Increased tolerance for "wobble" especially when zoomed
        if ((down.position - up.position).getDistance() > viewConfiguration.touchSlop * 6) {
            return@awaitEachGesture
        }

        // Handle custom tap first if enabled
        if (config.tapCustomEnabled && config.onCustomTap(this, size, up.position)) {
            up.consume() // Consume UP to prevent others from handling it
            return@awaitEachGesture
        }

        // Handle forward tap
        if (config.tapForwardEnabled && tapInteraction.forward.target.multiply(size).contains(up.position)) {
            scope.launch {
                onTapForward()
            }
            up.consume()
            return@awaitEachGesture
        }

        // Handle backward tap
        if (config.tapBackwardEnabled && tapInteraction.backward.target.multiply(size).contains(up.position)) {
            scope.launch {
                onTapBackward()
            }
            up.consume()
            return@awaitEachGesture
        }
    }
}
