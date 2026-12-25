package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.wheneverBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.IOException

/** Far more than the list is long: a scroll by this much ends at its last item. */
private const val PAST_THE_END_PX = 100_000f

/**
 * The switch by which the user lets the app's screens be recorded, on the real screen: it is off until they say yes,
 * it shows the saved answer and not the tap, and an answer that cannot be saved is told.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SessionRecordingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val saved = MutableStateFlow(false)
    private val setAllowed: SetSessionRecordingAllowedUseCase = mock()

    @Test
    fun `it is off until the user turns it on, and can be turned off again`() {
        whenSaving { saved.value = it }
        show()
        recordingSwitch().assertIsOff()

        tapRow()
        recordingSwitch().assertIsOn()
        assertThat(saved.value).isTrue()

        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MS)
        tapRow()
        recordingSwitch().assertIsOff()
        assertThat(saved.value).isFalse()
    }

    @Test
    fun `an answer that cannot be saved leaves it off and says so`() {
        whenSaving { throw IOException("disk full") }
        show()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            tapRow()
        }

        recordingSwitch().assertIsOff()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    private fun whenSaving(save: (Boolean) -> Unit) {
        wheneverBlocking { setAllowed.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
    }

    private fun tapRow() {
        composeRule.onNodeWithText(context.getString(R.string.settings_session_recording_title)).performClick()
        composeRule.waitForIdle()
    }

    /** The last switch of the list, which has been scrolled to its end. */
    private fun recordingSwitch() = composeRule.onAllNodes(isToggleable()).let { switches ->
        switches[switches.fetchSemanticsNodes().lastIndex]
    }

    private fun show() {
        val settings: SettingsViewModel = mock {
            on { uiState } doReturn MutableStateFlow(SettingsUIState(isLoading = false))
            on { effect } doReturn emptyFlow()
        }
        val observe: ObserveSessionRecordingAllowedUseCase = mock { on { invoke() } doReturn saved }
        val recording = SessionRecordingViewModel(observe, setAllowed)
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreen(navigationViewModel = null, settingsViewModel = settings, sessionRecordingViewModel = recording)
            }
        }
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST)
            .performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy -> scrollBy(0f, PAST_THE_END_PX) }
        composeRule.waitForIdle()
    }

    private companion object {
        /** Longer than a guard keeps its control off after a tap. */
        const val BOUNCE_WINDOW_MS = 2_000L
    }
}
