package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * How long the result of a scan stays over the search box: a good one leaves by itself, a failure waits to be read
 * (KI-TBD #67).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScanBannerResultTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun `a scan that went well closes by itself, once`() {
        show(HomeUIState(scanFinished = true, scanResultMessage = "Done"))

        composeRule.mainClock.advanceTimeBy(1_000)
        assertThat(intents).isEmpty()

        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)
        composeRule.waitForIdle()
        assertThat(intents).containsExactly(HomeIntent.DismissScanResult)
    }

    @Test
    fun `a scan that failed stays until the user taps OK`() {
        show(HomeUIState(scanFinished = true, scanFailed = true, scanResultMessage = "Not read"))

        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)
        composeRule.waitForIdle()
        assertThat(intents).isEmpty()

        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_DISMISS).assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertThat(intents).containsExactly(HomeIntent.DismissScanResult)
    }

    @Test
    fun `a scan still running is never closed`() {
        show(HomeUIState(isScanningFolders = true, scanProgress = 40))

        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)
        composeRule.waitForIdle()

        assertThat(intents).isEmpty()
    }

    private fun show(state: HomeUIState) {
        composeRule.mainClock.autoAdvance = true
        composeRule.setContent { ComiquetaThemeContent { ScanBanner(uiState = state, onIntent = { intents += it }) } }
    }

    private companion object {
        const val LONG_ENOUGH = 30_000L
    }
}
