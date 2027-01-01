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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicReadingDirectionUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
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
import kotlinx.coroutines.awaitCancellation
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
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.IOException

/**
 * The direction of the open comic in the reader's own menu, on the real screen and view model: what the item shows,
 * that choosing it turns the pages the other way at once, and when there is no such item.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ViewerScreenReadingDirectionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferences = MutableStateFlow(ViewerPreferences())

    // What the library holds for each comic, as chosen in the menu
    private val chosen = mutableMapOf<String, ReadingDirection>()
    private var isFileRightToLeft = false
    private var isStillOpening = false
    private var savesFail = false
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
    fun `the item is on for a comic the default reads right to left`() {
        preferences.value = ViewerPreferences(readingDirection = ReadingDirection.RIGHT_TO_LEFT)
        openComic()

        openMenu()

        item().assertIsOn()
    }

    @Test
    fun `the item is on for a comic whose file says right to left`() {
        isFileRightToLeft = true
        openComic()

        openMenu()

        item().assertIsOn()
    }

    @Test
    fun `the item shows what was chosen for the comic, over its file and the default`() {
        preferences.value = ViewerPreferences(readingDirection = ReadingDirection.RIGHT_TO_LEFT)
        isFileRightToLeft = true
        chosen[COMIC.toString()] = ReadingDirection.LEFT_TO_RIGHT
        openComic()

        openMenu()

        item().assertIsOff()
    }

    @Test
    fun `chosen, the page stays and the next tap turns the other way`() {
        openComic()
        tapAt(RIGHT_SIDE)
        assertThat(state.currentPage).isEqualTo(1)

        switchDirection()

        item().assertDoesNotExist()
        assertThat(chosen[COMIC.toString()]).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.currentPage).isEqualTo(1)
        tapAt(LEFT_SIDE)
        assertThat(state.currentPage).isEqualTo(2)
        tapAt(RIGHT_SIDE)
        assertThat(state.currentPage).isEqualTo(1)
    }

    @Test
    fun `turned off on a comic whose file says right to left, it stays off when opened again`() {
        isFileRightToLeft = true
        openComic()

        switchDirection()
        viewModel.reduce(ViewerIntent.LoadComic(OTHER_COMIC.toString(), "again"))
        composeRule.waitForIdle()
        assertThat(state.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), "again"))
        composeRule.waitForIdle()

        assertThat(state.readingDirection).isEqualTo(ReadingDirection.LEFT_TO_RIGHT)
        tapAt(RIGHT_SIDE)
        assertThat(state.currentPage).isEqualTo(1)
    }

    @Test
    fun `a direction that cannot be saved is told, and the pages stay as they were`() {
        savesFail = true
        openComic()

        switchDirection()

        composeRule.onNodeWithText(context.getString(R.string.viewer_error_reading_direction_not_saved)).assertIsDisplayed()
        assertThat(state.readingDirection).isEqualTo(ReadingDirection.LEFT_TO_RIGHT)
    }

    @Test
    fun `a webtoon has no such item`() {
        preferences.value = ViewerPreferences(readingMode = ReadingMode.WEBTOON)
        openComic()

        openMenu()

        composeRule.onNodeWithTag(ViewerScreenTestTags.SET_AS_COVER_ITEM).assertIsDisplayed()
        item().assertDoesNotExist()
    }

    @Test
    fun `a comic still opening has no such item`() {
        isStillOpening = true
        openComic()

        openMenu()

        composeRule.onNodeWithTag(ViewerScreenTestTags.SET_AS_COVER_ITEM).assertIsDisplayed()
        item().assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w800dp-h360dp-mdpi")
    fun `set as cover can still be reached in a window 360 dp tall`() {
        window = WindowLayout(WidthClass.MEDIUM, HeightClass.COMPACT, isLandscape = true)
        openComic()

        openMenu()

        composeRule.onNodeWithTag(ViewerScreenTestTags.SET_AS_COVER_ITEM).performScrollTo().assertIsDisplayed()
    }

    /** With the bars out of the way or not: the menu is reached by its button either way. */
    private fun switchDirection() {
        if (!state.isUiVisible) {
            composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(center) }
            composeRule.waitForIdle()
        }
        openMenu()
        item().performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun openMenu() {
        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).performClick()
        composeRule.waitForIdle()
    }

    private fun item() = composeRule.onNodeWithTag(ViewerScreenTestTags.READING_DIRECTION_ITEM)

    private fun tapAt(share: Float) {
        composeRule.onNodeWithTag(ViewerScreenTestTags.PAGE_AREA).performTouchInput { click(Offset(width * share, height / 2f)) }
        composeRule.waitForIdle()
    }

    private fun openComic() {
        val info: GetComicInfoUseCase = mock {
            on { invoke(any()) } doSuspendableAnswer {
                if (isStillOpening) awaitCancellation()
                ComicInfo("Akira", PAGES, List(PAGES) { "$it.png" }, ComicFileType.CBZ, isRightToLeft = isFileRightToLeft)
            }
        }
        val decode: DecodeComicPageUseCase = mock {
            on { invoke(any(), any(), any(), any(), anyOrNull()) } doReturn
                Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
        val comics: GetComicUseCase = mock {
            on { invoke(any()) } doSuspendableAnswer {
                val path = it.getArgument<String>(0)
                Comic(filePath = path, readingDirection = chosen[path])
            }
        }
        val save: SetComicReadingDirectionUseCase = mock {
            on { invoke(any(), any()) } doSuspendableAnswer {
                if (savesFail) throw IOException("disk full")
                chosen[it.getArgument<String>(0)] = it.getArgument<ReadingDirection>(1)
                true
            }
        }
        val observe: GetViewerPreferencesUseCase = mock { on { invoke() } doReturn preferences }
        viewModel = ViewerViewModel(
            info,
            decode,
            comics,
            mock(),
            mock(),
            mock(),
            ApplicationProvider.getApplicationContext(),
            observe,
            save
        )
        val readingModeViewModel = ReadingModeViewModel(mock())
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
        val OTHER_COMIC: Uri = Uri.parse("content://comics/monster.cbz")
        const val PAGES = 10
        const val PAGE_WIDTH = 100
        const val PAGE_HEIGHT = 150
        const val LEFT_SIDE = 0.1f
        const val RIGHT_SIDE = 0.9f
    }
}
