package dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.PageCurlConfig
import dev.diegoflassa.comiqueta.viewer.ui.anim.pageFlip.config.rememberPageCurlConfig

private const val TAG = "PageFlip"

/**
 * A Composable that provides a page-flipping animation effect for a given set of content pages.
 * This version of PageFlip manages page state based on simple integer indices.
 *
 * @param modifier Modifier to be applied to the layout.
 * @param count The total number of pages.
 * @param state The state object to control and observe the PageFlip's current page and animation state.
 *              Defaults to a remembered [PageCurlState].
 * @param config The configuration for the page curl animation, including gesture interactions and physics.
 *               Defaults to a remembered [PageCurlConfig].
 * @param content A lambda that provides the Composable content for a given page index.
 */
@Composable
fun PageFlip(
    modifier: Modifier = Modifier,
    count: Int,
    state: PageCurlState = rememberPageCurlState(),
    config: PageCurlConfig = rememberPageCurlConfig(),
    content: @Composable (index: Int) -> Unit
) {
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier) {
        state.setup(count, constraints)

        val updatedCurrent by rememberUpdatedState(state.current)
        val internalState by rememberUpdatedState(state.internalState ?: return@BoxWithConstraints)

        val updatedConfig by rememberUpdatedState(config)

        val dragGestureModifier = when (val interaction = updatedConfig.dragInteraction) {
            is PageCurlConfig.GestureDragInteraction ->
                Modifier
                    .dragGesture(
                        dragInteraction = interaction,
                        state = internalState,
                        enabledForward = updatedConfig.dragForwardEnabled && updatedCurrent < state.max - 1,
                        enabledBackward = updatedConfig.dragBackwardEnabled && updatedCurrent > 0,
                        dragThreshold = updatedConfig.dragThreshold,
                        scope = scope,
                        onChange = { delta ->
                            state.current = updatedCurrent + delta
                        }
                    )

            is PageCurlConfig.StartEndDragInteraction ->
                Modifier
                    .dragStartEnd(
                        dragInteraction = interaction,
                        state = internalState,
                        enabledForward = updatedConfig.dragForwardEnabled && updatedCurrent < state.max - 1,
                        enabledBackward = updatedConfig.dragBackwardEnabled && updatedCurrent > 0,
                        dragThreshold = updatedConfig.dragThreshold,
                        scope = scope,
                        onChange = { delta ->
                            state.current = updatedCurrent + delta
                        }
                    )
        }

        Box(
            Modifier
                .then(dragGestureModifier)
                .tapGesture(
                    config = updatedConfig,
                    scope = scope,
                    onTapForward = state::next,
                    onTapBackward = state::prev,
                )
        ) {
            // Wrap in key to synchronize state updates
            key(updatedCurrent, internalState.forward.value, internalState.backward.value) {
                // The pages either side are composed to be turned to, not to be read: accessibility is told about
                // the page on screen only. It would otherwise read the one on top, which is the previous page.
                if (updatedCurrent + 1 < state.max) {
                    Box(Modifier.clearAndSetSemantics {}) {
                        content(updatedCurrent + 1)
                    }
                }

                if (updatedCurrent < state.max) {
                    val forward = internalState.forward.value
                    Box(Modifier.drawCurl(updatedConfig, forward.top, forward.bottom)) {
                        content(updatedCurrent)
                    }
                }

                if (updatedCurrent > 0) {
                    val backward = internalState.backward.value
                    Box(
                        Modifier
                            .drawCurl(updatedConfig, backward.top, backward.bottom)
                            .clearAndSetSemantics {}
                    ) {
                        content(updatedCurrent - 1)
                    }
                }
            }
        }
    }
}
