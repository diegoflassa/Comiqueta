package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.home.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The home screen on its own inputs: no Hilt, no ViewModel and no ad. HomeScreenTest holds its geometry. */
@RunWith(AndroidJUnit4::class)
class HomeScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val targetContext get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val intents = mutableListOf<HomeIntent>()

    @Test
    fun loadingShowsTheIndicator() {
        render(HomeUIState(), listState = HomeListState.LOADING)

        composeRule.onNodeWithTag(HomeScreenTestTags.LOADING).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertDoesNotExist()
    }

    @Test
    fun anEmptyLibraryInvitesToAddAFolder() {
        render(HomeUIState())

        composeRule.onNodeWithTag(HomeScreenTestTags.ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()
    }

    @Test
    fun theComicsOfAPageAreShown() {
        render(HomeUIState(), comics = listOf(comic("Akira"), comic("Monster")))
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertDoesNotExist()
        listOf("Akira", "Monster").forEach { title ->
            val shown = composeRule.onAllNodesWithText(title, useUnmergedTree = true).fetchSemanticsNodes() +
                composeRule.onAllNodesWithContentDescription(title, useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue("$title is not shown", shown.isNotEmpty())
        }
    }

    @Test
    fun theStatisticsButtonOpensStatistics() {
        render(HomeUIState())

        composeRule.onNodeWithTag(HomeScreenTestTags.STATISTICS_BUTTON)
            .assertContentDescriptionEquals(targetContext.getString(R.string.statistics_title))
            .performClick()

        composeRule.runOnIdle { assertEquals(listOf<HomeIntent>(HomeIntent.NavigateTo(Screen.Statistics)), intents) }
    }

    @Test
    fun theSettingsButtonOpensSettings() {
        render(HomeUIState())

        composeRule.onNodeWithTag(HomeScreenTestTags.SETTINGS_BUTTON)
            .assertContentDescriptionEquals(targetContext.getString(R.string.top_bar_settings_icon_desc))
            .performClick()

        composeRule.runOnIdle { assertEquals(listOf<HomeIntent>(HomeIntent.NavigateTo(Screen.Settings)), intents) }
    }

    @Test
    fun aRunningScanShowsItsProgress() {
        render(HomeUIState(isScanningFolders = true, scanProgress = 40))

        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_PROGRESS, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun dismissingAFinishedScanSendsItsIntent() {
        render(HomeUIState(scanFinished = true))

        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_PROGRESS, useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithTag(HomeScreenTestTags.SCAN_DISMISS).performClick()

        composeRule.runOnIdle { assertEquals(listOf<HomeIntent>(HomeIntent.DismissScanResult), intents) }
    }

    private fun render(uiState: HomeUIState, comics: List<Comic> = emptyList(), listState: HomeListState? = null) {
        composeRule.setContent {
            val page = rememberPreviewLazyPagingItems(comics)
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            // The window the phone is held in: sideways, Home is the rail and one row on top
            CompositionLocalProvider(LocalWindowLayout provides rememberWindowLayout()) {
                ComiquetaThemeContent {
                    val state = HomeContentState(uiState, page, none, none)
                    HomeScreenContent(
                        state = if (listState != null) state.copy(listState = listState) else state,
                        snackbarHostState = remember { SnackbarHostState() },
                        onIntent = { intents += it }
                    )
                }
            }
        }
    }

    private fun comic(title: String) = Comic(filePath = "content://comics/$title.cbz", title = title, pageCount = 22)
}
