package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val PAGES = 10
private const val VOLUME = 70

/** When the page sound plays: on a turn the reader makes, once, and on nothing else that moves the page. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CurlPagesSoundTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var uiState by mutableStateOf(
        ViewerUIState(
            pageCount = PAGES,
            loadedPages = (0 until PAGES).associateWith { ImageBitmap(width = 4, height = 8) },
            isPageFlipSoundEnabled = true,
            pageFlipSoundVolume = VOLUME
        )
    )
    private val played = mutableListOf<Int>()

    private fun show() = composeRule.setContent {
        CurlPages(
            uiState = uiState,
            isNavigationLocked = false,
            onIntent = { if (it is ViewerIntent.GoToPage) uiState = uiState.copy(currentPage = it.pageNumber) },
            onGestureOwnershipChange = {},
            turnSound = { played += it }
        )
    }

    private fun tapAcross(share: Float) {
        composeRule.onRoot().performTouchInput { click(Offset(width * share, height / 2f)) }
        composeRule.waitForIdle()
    }

    @Test
    fun `each turn, forward or back, sounds once at the chosen volume`() {
        show()

        tapAcross(0.9f)
        assertThat(uiState.currentPage).isEqualTo(1)
        assertThat(played).containsExactly(VOLUME)

        tapAcross(0.1f)
        assertThat(uiState.currentPage).isEqualTo(0)
        assertThat(played).containsExactly(VOLUME, VOLUME)
    }

    @Test
    fun `opening on a saved page and jumping to another are silent`() {
        uiState = uiState.copy(currentPage = 4)
        show()
        composeRule.waitForIdle()

        uiState = uiState.copy(currentPage = 8)
        composeRule.waitForIdle()

        assertThat(played).isEmpty()
    }

    @Test
    fun `with the sound off a turn is silent`() {
        uiState = uiState.copy(isPageFlipSoundEnabled = false)
        show()

        tapAcross(0.9f)

        assertThat(uiState.currentPage).isEqualTo(1)
        assertThat(played).isEmpty()
    }
}
