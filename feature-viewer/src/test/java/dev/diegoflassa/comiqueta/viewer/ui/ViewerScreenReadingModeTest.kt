package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.IOException

/**
 * The reading mode chosen in the reader's own menu, on the real screen and view models: it applies at once, and from
 * then on the taps, the zoom and the page are the new layout's.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ViewerScreenReadingModeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferences = MutableStateFlow(ViewerPreferences())
    private var savesFail = false
    private val update: UpdateViewerPreferenceUseCase = mock {
        onBlocking { invoke(any()) } doSuspendableAnswer {
            if (savesFail) throw IOException("disk full")
            preferences.value = preferences.value.copy(readingMode = it.getArgument<ViewerPreferenceUpdate.Reading>(0).mode)
        }
    }
    private var window by mutableStateOf(WindowLayout(WidthClass.COMPACT, HeightClass.MEDIUM, isLandscape = false))
    private lateinit var viewModel: ViewerViewModel
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    private val state: ViewerUIState get() = viewModel.uiState.value

    @Before
    fun setUp() {
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
    }

    @After
    fun tearDown() = crashlytics.close()

    @Test
    fun `the menu shows the mode in use, and another one applies at once`() {
        openComic()
        openMenu()
        option(ReadingMode.SINGLE).assertIsSelected()
        option(ReadingMode.DOUBLE).assertIsNotSelected()

        option(ReadingMode.DOUBLE).performClick()
        composeRule.waitForIdle()

        option(ReadingMode.DOUBLE).assertDoesNotExist()
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_NUMBER)
            .assertTextEquals(context.getString(R.string.viewer_components_page_range_format, 1, 2, PAGES))
        openMenu()
        option(ReadingMode.DOUBLE).assertIsSelected()
    }

    @Test
    fun `the mode in use, chosen again, only closes the menu`() {
        openComic()
        openMenu()

        option(ReadingMode.SINGLE).performClick()
        composeRule.waitForIdle()

        option(ReadingMode.SINGLE).assertDoesNotExist()
        verifyBlocking(update, never()) { invoke(any()) }
    }

    @Test
    fun `a mode that cannot be saved is told, and the pages stay as they were`() {
        savesFail = true
        openComic()

        choose(ReadingMode.WEBTOON)

        composeRule.onNodeWithText(context.getString(R.string.viewer_error_reading_mode_not_saved)).assertIsDisplayed()
        assertThat(state.pageLayout).isEqualTo(PageLayout.SINGLE)
    }

    @Test
    fun `after a change of mode a tap turns by the new layout's step`() {
        openComic()
        tapTheRightSide()
        assertThat(state.currentPage).isEqualTo(1)

        choose(ReadingMode.DOUBLE)
        tapTheRightSide()
        assertThat(state.currentPage).isEqualTo(2)

        choose(ReadingMode.SINGLE)
        tapTheRightSide()
        assertThat(state.currentPage).isEqualTo(3)
    }

    @Test
    fun `a first page zoomed in one layout is at fit in the next`() {
        openComic()
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput {
            pinch(
                start0 = center - Offset(20f, 0f),
                end0 = center - Offset(150f, 0f),
                start1 = center + Offset(20f, 0f),
                end1 = center + Offset(150f, 0f)
            )
        }
        composeRule.waitForIdle()
        assertThat(state.zoomScale).isGreaterThan(2f)

        choose(ReadingMode.DOUBLE)

        assertThat(state.zoomScale).isEqualTo(1f)
        // Half the window each, and not a pixel of it zoomed
        assertThat(boundsOfPage(1)).isEqualTo(Rect(0f, 250f, 200f, 550f))
        assertThat(boundsOfPage(2)).isEqualTo(Rect(200f, 250f, 400f, 550f))
    }

    @Test
    fun `the automatic mode shows two pages once the window has room for them, on the page being read`() {
        preferences.value = ViewerPreferences(readingMode = ReadingMode.AUTOMATIC)
        openComic()
        tapTheRightSide()
        assertThat(state.pageLayout).isEqualTo(PageLayout.SINGLE)

        window = WindowLayout(WidthClass.EXPANDED, HeightClass.COMPACT, isLandscape = true)
        composeRule.waitForIdle()
        assertThat(state.pageLayout).isEqualTo(PageLayout.DOUBLE)
        assertThat(state.currentPage).isEqualTo(1)

        window = WindowLayout(WidthClass.COMPACT, HeightClass.MEDIUM, isLandscape = false)
        composeRule.waitForIdle()
        assertThat(state.pageLayout).isEqualTo(PageLayout.SINGLE)
        assertThat(state.currentPage).isEqualTo(1)
    }

    /** With the bars out of the way or not: the menu is reached by its button either way. */
    private fun choose(mode: ReadingMode) {
        if (!state.isUiVisible) {
            composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(center) }
            composeRule.waitForIdle()
        }
        openMenu()
        option(mode).performClick()
        composeRule.waitForIdle()
    }

    private fun openMenu() {
        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).performClick()
        composeRule.waitForIdle()
    }

    private fun option(mode: ReadingMode) = composeRule.onNodeWithTag(ViewerScreenTestTags.readingModeItem(mode))

    private fun tapTheRightSide() {
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(Offset(width * 0.9f, height / 2f)) }
        composeRule.waitForIdle()
    }

    private fun boundsOfPage(number: Int): Rect =
        composeRule.onNodeWithContentDescription(context.getString(R.string.comic_page_description, number.toString()))
            .fetchSemanticsNode().boundsInRoot

    private fun openComic() {
        val info: GetComicInfoUseCase = mock {
            onBlocking { invoke(any()) } doReturn ComicInfo("Akira", PAGES, List(PAGES) { "$it.png" }, ComicFileType.CBZ)
        }
        val decode: DecodeComicPageUseCase = mock {
            onBlocking { invoke(any(), any(), any(), any(), anyOrNull()) } doReturn
                Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
        val observe: GetViewerPreferencesUseCase = mock { on { invoke() } doReturn preferences }
        viewModel = ViewerViewModel(info, decode, mock(), mock(), mock(), mock(), ApplicationProvider.getApplicationContext(), observe, mock())
        val readingModeViewModel = ReadingModeViewModel(update)
        composeRule.setContent {
            CompositionLocalProvider(LocalWindowLayout provides window) {
                ComiquetaThemeContent {
                    ViewerScreen(
                        comicPath = COMIC,
                        navigationViewModel = null,
                        viewerViewModel = viewModel,
                        readingModeViewModel = readingModeViewModel
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        val COMIC: Uri = Uri.parse("content://comics/akira.cbz")
        const val PAGES = 10
        const val PAGE_WIDTH = 100
        const val PAGE_HEIGHT = 150
    }
}
