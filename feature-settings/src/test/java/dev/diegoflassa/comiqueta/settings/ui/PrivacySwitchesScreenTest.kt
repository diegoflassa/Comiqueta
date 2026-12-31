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
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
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
 * The switches by which the user lets the app send reports of its failures and data about its use, and record its
 * screens, on the real screen. The reports are on until they say no, and the others off until they say yes; each shows
 * its own saved answer and not the tap, and an answer that cannot be saved is told.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrivacySwitchesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val recording = MutableStateFlow(false)
    private val usageData = MutableStateFlow(false)
    private val crashReports = MutableStateFlow(true)
    private val setRecording: SetSessionRecordingAllowedUseCase = mock()
    private val setUsageData: SetUsageDataAllowedUseCase = mock()
    private val setCrashReports: SetCrashReportsAllowedUseCase = mock()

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
    fun `crash reports are on until the user turns them off, and can be turned on again`() {
        // Only this answer can be saved: a tap that saved another one would leave the switch as it was
        wheneverBlocking { setCrashReports.invoke(any()) }.doSuspendableAnswer { crashReports.value = it.getArgument(0) }
        show()
        switch(R.string.settings_crash_reports_title).assertIsOn()

        tapRow(R.string.settings_crash_reports_title)
        switch(R.string.settings_crash_reports_title).assertIsOff()
        assertThat(crashReports.value).isFalse()

        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MS)
        tapRow(R.string.settings_crash_reports_title)
        switch(R.string.settings_crash_reports_title).assertIsOn()
        assertThat(crashReports.value).isTrue()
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

    @Test
    fun `an answer about crash reports that cannot be saved leaves them on and says so`() {
        failToSave(R.string.settings_crash_reports_title)

        switch(R.string.settings_crash_reports_title).assertIsOn()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    @Test
    fun `an answer about crash reports that cannot be read shows them on, as one never given`() {
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            show(crashReportsAnswer = flow { throw IOException("disk") })
        }

        switch(R.string.settings_crash_reports_title).assertIsOn()
    }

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
        failToSave(title)

        switch(title).assertIsOff()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    private fun failToSave(@StringRes title: Int) {
        whenSaving { throw IOException("disk full") }
        show()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            tapRow(title)
        }
    }

    private fun whenSaving(save: (Boolean) -> Unit) {
        wheneverBlocking { setRecording.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
        wheneverBlocking { setUsageData.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
        wheneverBlocking { setCrashReports.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
    }

    private fun tapRow(@StringRes title: Int) {
        composeRule.onNodeWithText(context.getString(title)).performClick()
        composeRule.waitForIdle()
    }

    /** The switch in the row called [title]. */
    private fun switch(@StringRes title: Int) =
        composeRule.onNode(isToggleable() and hasAnyAncestor(hasText(context.getString(title))))

    private fun show(crashReportsAnswer: Flow<Boolean> = crashReports) {
        val settings: SettingsViewModel = mock {
            on { uiState } doReturn MutableStateFlow(SettingsUIState(isLoading = false))
            on { effect } doReturn emptyFlow()
        }
        val observeUsageData: ObserveUsageDataAllowedUseCase = mock { on { invoke() } doReturn usageData }
        val observeRecording: ObserveSessionRecordingAllowedUseCase = mock { on { invoke() } doReturn recording }
        val observeCrashReports: ObserveCrashReportsAllowedUseCase = mock { on { invoke() } doReturn crashReportsAnswer }
        val privacy = PrivacyViewModel(
            observeUsageData, setUsageData, observeRecording, setRecording, observeCrashReports, setCrashReports
        )
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreen(
                    navigationViewModel = null,
                    settingsViewModel = settings,
                    privacyViewModel = privacy,
                    appChoicesViewModel = appChoicesViewModel()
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
