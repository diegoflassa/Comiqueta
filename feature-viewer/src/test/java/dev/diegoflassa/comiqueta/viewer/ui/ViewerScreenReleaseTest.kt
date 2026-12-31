package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * When the viewer gives up the open comic's local copy (KI-07). Its view model is the Activity's and outlives the screen,
 * so the screen says when it is left. A rotation also takes the screen down, and there the copy is wanted again at once.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerScreenReleaseTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val intents = mutableListOf<ViewerIntent>()
    private val viewModel: ViewerViewModel = mock()
    private var isShown by mutableStateOf(true)

    private companion object {
        val COMIC: Uri = Uri.parse("content://comics/akira.cbz")
    }

    @Before
    fun setUp() {
        whenever(viewModel.uiState).thenReturn(MutableStateFlow(ViewerUIState()))
        whenever(viewModel.effect).thenReturn(emptyFlow())
        whenever(viewModel.reduce(any())).thenAnswer { intents += it.getArgument<ViewerIntent>(0) }
        val readingModeViewModel = ReadingModeViewModel(mock())
        composeRule.setContent {
            ComiquetaThemeContent {
                if (isShown) {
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

    @Test
    fun `leaving the viewer releases the comic`() {
        assertThat(intents.filterIsInstance<ViewerIntent.ReleaseComic>()).isEmpty()

        isShown = false
        composeRule.waitForIdle()

        val opened = intents.filterIsInstance<ViewerIntent.LoadComic>().single()
        assertThat(opened.screenId).isNotEmpty()
        assertThat(intents)
            .containsAtLeast(ViewerIntent.ViewerClosed, ViewerIntent.ReleaseComic(opened.screenId)).inOrder()
    }

    @Test
    fun `the app going to the background and coming back is told, and is no closing`() {
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        assertThat(intents.last()).isEqualTo(ViewerIntent.InBackground(true))

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        assertThat(intents.last()).isEqualTo(ViewerIntent.InBackground(false))
        assertThat(intents.filterIsInstance<ViewerIntent.ReleaseComic>()).isEmpty()
    }

    @Test
    fun `a rotation closes the screen and keeps the comic`() {
        composeRule.activityRule.scenario.recreate()

        assertThat(intents).contains(ViewerIntent.ViewerClosed)
        assertThat(intents.filterIsInstance<ViewerIntent.ReleaseComic>()).isEmpty()
        assertThat(intents).doesNotContain(ViewerIntent.InBackground(true))
    }
}
