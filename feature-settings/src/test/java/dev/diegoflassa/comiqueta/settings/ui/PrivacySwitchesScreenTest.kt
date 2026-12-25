package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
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
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetUsageDataAllowedUseCase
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
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.wheneverBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.IOException

/** Far more than the list is long: a scroll by this much ends at its last item. */
private const val PAST_THE_END_PX = 100_000f

/**
 * The switches by which the user lets the app send data about its use and record its screens, on the real screen: each
 * is off until they say yes, shows its own saved answer and not the tap, and an answer that cannot be saved is told.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrivacySwitchesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val recording = MutableStateFlow(false)
    private val usageData = MutableStateFlow(false)
    private val setRecording: SetSessionRecordingAllowedUseCase = mock()
    private val setUsageData: SetUsageDataAllowedUseCase = mock()

    @Test
    fun `recording is off until the user turns it on, and can be turned off again`() {
        whenSaving { recording.value = it }
        show()

        assertTurnsOnAndOff(R.string.settings_session_recording_title, recording)
    }

    @Test
    fun `usage data is off until the user turns it on, and can be turned off again`() {
        whenSaving { usageData.value = it }
        show()

        assertTurnsOnAndOff(R.string.settings_usage_data_title, usageData)
    }

    @Test
    fun `turning one on leaves the other off`() {
        wheneverBlocking { setUsageData.invoke(any()) }.doSuspendableAnswer { usageData.value = it.getArgument(0) }
        show()

        tapRow(R.string.settings_usage_data_title)

        switch(R.string.settings_usage_data_title).assertIsOn()
        switch(R.string.settings_session_recording_title).assertIsOff()
        verifyBlocking(setRecording, never()) { invoke(any()) }
    }

    @Test
    fun `an answer about recording that cannot be saved leaves it off and says so`() =
        assertFailureIsTold(R.string.settings_session_recording_title)

    @Test
    fun `an answer about usage data that cannot be saved leaves it off and says so`() =
        assertFailureIsTold(R.string.settings_usage_data_title)

    private fun assertTurnsOnAndOff(@StringRes title: Int, saved: MutableStateFlow<Boolean>) {
        switch(title).assertIsOff()

        tapRow(title)
        switch(title).assertIsOn()
        assertThat(saved.value).isTrue()

        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MS)
        tapRow(title)
        switch(title).assertIsOff()
        assertThat(saved.value).isFalse()
    }

    private fun assertFailureIsTold(@StringRes title: Int) {
        whenSaving { throw IOException("disk full") }
        show()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            tapRow(title)
        }

        switch(title).assertIsOff()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    private fun whenSaving(save: (Boolean) -> Unit) {
        wheneverBlocking { setRecording.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
        wheneverBlocking { setUsageData.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
    }

    private fun tapRow(@StringRes title: Int) {
        composeRule.onNodeWithText(context.getString(title)).performClick()
        composeRule.waitForIdle()
    }

    /** The switch in the row called [title]. */
    private fun switch(@StringRes title: Int) =
        composeRule.onNode(isToggleable() and hasAnyAncestor(hasText(context.getString(title))))

    private fun show() {
        val settings: SettingsViewModel = mock {
            on { uiState } doReturn MutableStateFlow(SettingsUIState(isLoading = false))
            on { effect } doReturn emptyFlow()
        }
        val observeUsageData: ObserveUsageDataAllowedUseCase = mock { on { invoke() } doReturn usageData }
        val observeRecording: ObserveSessionRecordingAllowedUseCase = mock { on { invoke() } doReturn recording }
        val privacy = PrivacyViewModel(observeUsageData, setUsageData, observeRecording, setRecording)
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreen(
                    navigationViewModel = null,
                    settingsViewModel = settings,
                    privacyViewModel = privacy,
                    appStartViewModel = appStartViewModel()
                )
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
