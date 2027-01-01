package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.ads.PrivacyOptionsError
import dev.diegoflassa.comiqueta.ads.ShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/** Far more than the list is long: a scroll by this much ends at its last item. */
private const val PAST_THE_END_PX = 100_000f

/**
 * Settings offers the privacy options only where Google requires them and something can open the form. A tap opens it
 * once, over the screen's Activity, and an error answer is told to the user in the app's own words.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsPrivacyCardTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val openedOver = mutableListOf<Activity>()
    private val open: ShowPrivacyOptions = { activity, _ -> openedOver += activity }
    private var isScreenShown by mutableStateOf(true)

    @Test
    fun `the card is absent while UMP does not require it`() {
        show(required = false, opener = open)

        card().assertDoesNotExist()
    }

    @Test
    fun `the card shows when UMP requires it`() {
        show(required = true, opener = open)

        card().assertIsDisplayed()
    }

    @Test
    fun `the card is absent when nothing is provided to open the form`() {
        show(required = true, opener = null)

        card().assertDoesNotExist()
    }

    @Test
    fun `two quick taps open the form once, over the screen's Activity`() {
        show(required = true, opener = open)
        composeRule.mainClock.autoAdvance = false

        card().performTouchInput {
            click()
            click()
        }

        assertThat(openedOver).containsExactly(composeRule.activity)
    }

    @Test
    fun `an error from the form is told in a snackbar, without the library's text`() {
        show(required = true, opener = { _, onDismissed -> onDismissed(PrivacyOptionsError(3, "No form")) })

        card().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(couldNotOpen()).assertIsDisplayed()
        composeRule.onNodeWithText("No form", substring = true).assertDoesNotExist()
        assertThat(ShadowToast.shownToastCount()).isEqualTo(0)
    }

    @Test
    fun `an error that comes after the screen is gone is told in a toast`() {
        var answer: ((PrivacyOptionsError?) -> Unit)? = null
        show(required = true, opener = { _, onDismissed -> answer = onDismissed })
        card().performClick()
        isScreenShown = false
        composeRule.waitForIdle()

        composeRule.runOnUiThread { checkNotNull(answer)(PrivacyOptionsError(3, "No form")) }

        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(couldNotOpen())
    }

    private fun couldNotOpen() = context.getString(R.string.settings_error_could_not_open_privacy_settings)

    private fun card() = composeRule.onNodeWithText(context.getString(R.string.settings_privacy_title))

    /** Composes the screen and scrolls to the end of its lazy list, where the privacy card is when there is one. */
    private fun show(required: Boolean, opener: ShowPrivacyOptions?) {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAdConsentState provides AdConsentState(canRequestAds = false, privacyOptionsRequired = required),
                LocalShowPrivacyOptions provides opener,
            ) {
                ComiquetaThemeContent {
                    if (isScreenShown) {
                        SettingsScreenContent(uiState = SettingsUIState(isLoading = false), onBack = {})
                    }
                }
            }
        }
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST)
            .performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
                assertThat(scrollBy(0f, PAST_THE_END_PX)).isTrue()
            }
        composeRule.waitForIdle()
        // The item before the card: without this, "absent" could mean that the list never got that far
        composeRule.onNodeWithText(context.getString(R.string.settings_session_recording_title)).assertExists()
    }
}
