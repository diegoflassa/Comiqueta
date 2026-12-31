package dev.diegoflassa.comiqueta.home.ui.stats

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The statistics screen on its own inputs: no Hilt and no ViewModel. */
@RunWith(AndroidJUnit4::class)
class StatisticsScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var backCount = 0

    @Test
    fun loadingShowsTheIndicatorAndNoContent() {
        render(StatisticsUIState.Loading)

        composeRule.onNodeWithTag(StatisticsScreenTestTags.ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(StatisticsScreenTestTags.LOADING).assertIsDisplayed()
        composeRule.onNodeWithTag(StatisticsScreenTestTags.CONTENT).assertDoesNotExist()
    }

    @Test
    fun errorShowsItsMessage() {
        render(StatisticsUIState.Error)
        val message = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.statistics_error_loading)

        composeRule.onNodeWithTag(StatisticsScreenTestTags.ERROR).assertIsDisplayed()
        composeRule.onNodeWithText(message).assertIsDisplayed()
        composeRule.onNodeWithTag(StatisticsScreenTestTags.LOADING).assertDoesNotExist()
    }

    @Test
    fun loadedStatisticsShowTheirFigures() {
        render(StatisticsUIState.Success(CollectionStats(totalComics = 42)))

        composeRule.onNodeWithTag(StatisticsScreenTestTags.CONTENT).assertIsDisplayed()
        // The row is one spoken item, so the figure is read from under it
        composeRule.onNodeWithTag(StatisticsScreenTestTags.TOTAL_COMICS_VALUE, useUnmergedTree = true).assertTextEquals("42")
    }

    @Test
    fun theBackArrowCallsOnBackOnce() {
        render(StatisticsUIState.Success(CollectionStats()))
        val description = InstrumentationRegistry.getInstrumentation().targetContext.getString(CoreR.string.back_button_desc)

        composeRule.onNodeWithTag(StatisticsScreenTestTags.BACK_BUTTON)
            .assertContentDescriptionEquals(description)
            .performClick()

        composeRule.runOnIdle { assertEquals(1, backCount) }
    }

    private fun render(uiState: StatisticsUIState) {
        composeRule.setContent {
            ComiquetaThemeContent { StatisticsScreenContent(uiState = uiState, onBack = { backCount++ }, onRetry = {}) }
        }
    }
}
