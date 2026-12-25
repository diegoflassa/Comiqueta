package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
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

/**
 * The switch that says whether the app returns to the comic after Android closed it, on the real screen: on until the
 * user turns it off, showing the saved choice and not the tap, and a choice that cannot be saved is told.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppStartSwitchTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val title = context.getString(R.string.settings_return_to_last_screen_title)
    private val returns = MutableStateFlow(true)
    private val set: SetReturnToLastScreenUseCase = mock()

    @Test
    fun `returning is on until the user turns it off, and can be turned on again`() {
        whenSaving { returns.value = it }
        show()
        switch().assertIsOn()

        tapRow()
        switch().assertIsOff()
        assertThat(returns.value).isFalse()

        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MS)
        tapRow()
        switch().assertIsOn()
        assertThat(returns.value).isTrue()
    }

    @Test
    fun `a choice that cannot be saved leaves it on and says so`() {
        whenSaving { throw IOException("disk full") }
        show()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            tapRow()
        }

        switch().assertIsOn()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    private fun whenSaving(save: (Boolean) -> Unit) {
        wheneverBlocking { set.invoke(any()) }.doSuspendableAnswer { save(it.getArgument(0)) }
    }

    private fun tapRow() {
        composeRule.onNodeWithText(title).performClick()
        composeRule.waitForIdle()
    }

    private fun switch(): SemanticsNodeInteraction =
        composeRule.onNode(isToggleable() and hasAnyAncestor(hasText(title)))

    private fun show() {
        val settings: SettingsViewModel = mock {
            on { uiState } doReturn MutableStateFlow(SettingsUIState(isLoading = false))
            on { effect } doReturn emptyFlow()
        }
        val privacy = PrivacyViewModel(
            mock<ObserveUsageDataAllowedUseCase> { on { invoke() } doReturn flowOf(false) },
            mock(),
            mock<ObserveSessionRecordingAllowedUseCase> { on { invoke() } doReturn flowOf(false) },
            mock()
        )
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreen(
                    navigationViewModel = null,
                    settingsViewModel = settings,
                    privacyViewModel = privacy,
                    appStartViewModel = appStartViewModel(returns, set)
                )
            }
        }
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST).performScrollToNode(hasText(title))
        composeRule.waitForIdle()
    }

    private companion object {
        /** Longer than a guard keeps its control off after a tap. */
        const val BOUNCE_WINDOW_MS = 2_000L
    }
}
