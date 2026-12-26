package dev.diegoflassa.comiqueta.viewer.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The viewer screen on its own inputs: no Hilt and no ViewModel. Its gestures are ViewerZoomPanGestureTest's subject.
 */
@RunWith(AndroidJUnit4::class)
class ViewerScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val targetContext get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val intents = mutableListOf<ViewerIntent>()
    private var backCount = 0

    @Test
    fun withNoComicItSaysSo() {
        render(ViewerUIState())

        composeRule.onNodeWithTag(ViewerScreenTestTags.ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(ViewerScreenTestTags.NO_COMIC).assertIsDisplayed()
        composeRule.onNodeWithText(targetContext.getString(R.string.no_comic_loaded_title)).assertIsDisplayed()
    }

    @Test
    fun anOpeningComicShowsTheIndicator() {
        render(ViewerUIState(comicPath = "content://comics/saga.cbz".toUri()))

        composeRule.onNodeWithTag(ViewerScreenTestTags.LOADING).assertIsDisplayed()
        composeRule.onNodeWithTag(ViewerScreenTestTags.NO_COMIC).assertDoesNotExist()
    }

    @Test
    fun anErrorShowsItsMessage() {
        render(ViewerUIState(openError = "Failed to load comic file."))

        composeRule.onNodeWithTag(ViewerScreenTestTags.ERROR_TEXT).assertTextEquals("Failed to load comic file.")
    }

    @Test
    fun setAsCoverSendsItsIntent() {
        render(SHOWN)

        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).performClick()
        composeRule.onNodeWithTag(ViewerScreenTestTags.SET_AS_COVER_ITEM).performClick()

        composeRule.runOnIdle { assertEquals(listOf<ViewerIntent>(ViewerIntent.SetAsCover), intents) }
    }

    @Test
    fun setAsCoverIsOffWhileACoverIsBeingSet() {
        render(SHOWN.copy(isSettingCover = true))

        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).performClick()

        composeRule.onNodeWithTag(ViewerScreenTestTags.SET_AS_COVER_ITEM).assertIsNotEnabled()
    }

    @Test
    fun hiddenBarsLeaveNoTopBar() {
        render(SHOWN.copy(isUiVisible = false))

        composeRule.onNodeWithTag(ViewerScreenTestTags.TOP_BAR).assertDoesNotExist()
    }

    @Test
    fun theBackArrowCallsOnBackOnce() {
        render(SHOWN)

        composeRule.onNodeWithTag(ViewerScreenTestTags.BACK_BUTTON)
            .assertContentDescriptionEquals(targetContext.getString(R.string.back_icon_description))
            .performClick()

        composeRule.runOnIdle { assertEquals(1, backCount) }
    }

    @Test
    fun aThumbnailIsAButtonThatNamesItsPageAndOpensIt() {
        val image = Bitmap.createBitmap(THUMBNAIL_PIXELS, THUMBNAIL_PIXELS, Bitmap.Config.ARGB_8888).asImageBitmap()
        render(SHOWN.copy(pageCount = PAGES, loadedThumbnails = (0 until PAGES).associateWith { image }))

        composeRule.onNodeWithContentDescription(thumbnailDescription(page = 1)).assertIsSelected()
        composeRule.onNodeWithContentDescription(thumbnailDescription(page = 2))
            .assertIsNotSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()

        composeRule.runOnIdle {
            assertEquals(listOf(ViewerIntent.GoToPage(1)), intents.filterIsInstance<ViewerIntent.GoToPage>())
        }
    }

    private fun thumbnailDescription(page: Int) =
        targetContext.getString(R.string.viewer_components_thumbnail_page_desc, page)

    private fun render(uiState: ViewerUIState) {
        composeRule.setContent {
            ComiquetaThemeContent {
                ViewerScreenContent(uiState = uiState, onBack = { backCount++ }, onIntent = { intents += it })
            }
        }
    }

    private companion object {
        const val PAGES = 3
        const val THUMBNAIL_PIXELS = 8

        /** The bars are up; with no pages, nothing under them sends an intent of its own. */
        val SHOWN = ViewerUIState(comicTitle = "Saga, Vol. 1", isUiVisible = true)
    }
}
