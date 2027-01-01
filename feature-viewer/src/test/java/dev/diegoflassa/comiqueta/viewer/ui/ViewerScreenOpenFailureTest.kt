package dev.diegoflassa.comiqueta.viewer.ui

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * A comic that does not open leaves its reason on the screen, with a way to try again and a way out. The reason used to
 * be erased by the screen's own answer to the message, which left the reader on an empty page with no visible Back.
 *
 * Runs the real screen on the real view model, because the two together were the fault.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerScreenOpenFailureTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var isCardIn = false
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    @Before
    fun setUp() {
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
    }

    @After
    fun tearDown() = crashlytics.close()

    @Test
    fun `a comic that does not open says why, with the way back in sight`() {
        openAComicThatFails()

        composeRule.onNodeWithTag(ViewerScreenTestTags.ERROR_TEXT)
            .assertIsDisplayed()
            .assertTextEquals(context.getString(R.string.viewer_error_open_comic))
        composeRule.onNodeWithTag(ViewerScreenTestTags.NO_COMIC).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(context.getString(R.string.back_icon_description)).assertIsDisplayed()
    }

    @Test
    fun `retry opens the comic once its file is back`() {
        openAComicThatFails()

        isCardIn = true
        composeRule.onNodeWithTag(ViewerScreenTestTags.RETRY_BUTTON).assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(ViewerScreenTestTags.ERROR_TEXT).assertDoesNotExist()
        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).assertIsDisplayed()
    }

    @Test
    fun `the button under the reason goes back, once for two taps`() {
        val navigation = NavigationViewModel().apply {
            navigateToCategories()
            navigateToViewer(COMIC)
        }
        openAComicThatFails(navigation)
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithTag(ViewerScreenTestTags.LEAVE_BUTTON).performTouchInput {
            click()
            click()
        }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `a comic that is not open has no menu of its own`() {
        openAComicThatFails()

        composeRule.onNodeWithTag(ViewerScreenTestTags.MENU_BUTTON).assertDoesNotExist()
    }

    private fun openAComicThatFails(navigation: NavigationViewModel? = null) {
        val info = mock<GetComicInfoUseCase> {
            onBlocking { invoke(any()) } doAnswer { if (isCardIn) COMIC_INFO else throw IOException("gone") }
        }
        val preferences = mock<GetViewerPreferencesUseCase> { on { invoke() } doReturn flowOf(ViewerPreferences()) }
        val viewModel = ViewerViewModel(
            info, mock(), mock(), mock(), mock(), mock(), ApplicationProvider.getApplicationContext(), preferences,
            mock()
        )
        val readingModeViewModel = ReadingModeViewModel(mock())
        composeRule.setContent {
            ComiquetaThemeContent {
                ViewerScreen(
                    comicPath = COMIC,
                    navigationViewModel = navigation,
                    viewerViewModel = viewModel,
                    readingModeViewModel = readingModeViewModel
                )
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        val COMIC: Uri = Uri.parse("content://comics/akira.cbz")
        val COMIC_INFO = ComicInfo("Akira", 3, listOf("1.png", "2.png", "3.png"), ComicFileType.CBZ)
    }
}
