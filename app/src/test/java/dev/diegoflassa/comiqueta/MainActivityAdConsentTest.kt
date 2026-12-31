package dev.diegoflassa.comiqueta

import android.app.Activity
import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dev.diegoflassa.comiqueta.ads.AdConsent
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.settings.R as SettingsR

/**
 * How `MainActivity` wires the ad consent: it asks on every creation, and the state and the privacy options form reach
 * the screens. Without that wiring no ad and no privacy card ever shows, which is safe but silent. And that the session
 * recorder, the usage data and the crash reports follow the user's answers from every creation.
 *
 * The real Activity runs in Hilt's real graph with [AdConsent], [SessionRecording], [UsageData] and [CrashReports]
 * replaced, so nothing calls UMP, the ads SDK, Clarity or Firebase. What [AdConsent] does with an answer is pinned in `AdConsentTest`, and the card itself in `SettingsPrivacyCardTest`.
 *
 * The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class MainActivityAdConsentTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @BindValue
    @JvmField
    val adConsent: AdConsent = mock()

    @BindValue
    @JvmField
    val sessionRecording: SessionRecording = mock()

    @BindValue
    @JvmField
    val usageData: UsageData = mock()

    @BindValue
    @JvmField
    val crashReports: CrashReports = mock()

    // The theme is on hand at once: the screens are composed only once it is
    @BindValue
    @JvmField
    val observeAppTheme: ObserveAppThemeUseCase = mock { on { invoke() } doReturn flowOf(AppThemeMode.SYSTEM) }

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val consentState = MutableStateFlow(AdConsentState.NotGathered)
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        // MyApplication starts WorkManager in the app; HiltTestApplication stands in for it here
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        whenever(adConsent.state).thenReturn(consentState)
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    @Test
    fun `every creation of the Activity asks for consent, over itself`() {
        val first = currentActivity()

        scenario.recreate()
        val second = currentActivity()

        assertThat(second).isNotSameInstanceAs(first)
        val askedOver = argumentCaptor<Activity>()
        runBlocking { verify(adConsent, times(2)).gather(askedOver.capture()) }
        assertThat(askedOver.allValues).containsExactly(first, second).inOrder()
    }

    @Test
    fun `every creation of the Activity follows the user's answer about recording`() {
        val first = currentActivity()

        scenario.recreate()

        val followedOver = argumentCaptor<Activity>()
        runBlocking { verify(sessionRecording, times(2)).follow(followedOver.capture()) }
        assertThat(followedOver.allValues).containsExactly(first, currentActivity()).inOrder()
    }

    @Test
    fun `every creation of the Activity follows the user's answer about usage data`() {
        scenario.recreate()

        runBlocking { verify(usageData, times(2)).follow() }
    }

    @Test
    fun `every creation of the Activity follows the user's answer about crash reports`() {
        scenario.recreate()

        runBlocking { verify(crashReports, times(2)).follow() }
    }

    @Test
    fun `the privacy card follows the consent state while the app runs`() {
        openTheEndOfSettings()
        privacyCard().assertDoesNotExist()

        consentState.value = AdConsentState(canRequestAds = false, privacyOptionsRequired = true)
        scrollToTheEnd()

        privacyCard().assertIsDisplayed()
    }

    @Test
    fun `a tap on the privacy card opens the consent's form over the Activity`() {
        consentState.value = AdConsentState(canRequestAds = false, privacyOptionsRequired = true)
        openTheEndOfSettings()

        privacyCard().performClick()
        composeRule.waitForIdle()

        verify(adConsent).showPrivacyOptionsForm(eq(currentActivity()), any())
    }

    private fun privacyCard(): SemanticsNodeInteraction =
        composeRule.onNodeWithText(context.getString(SettingsR.string.settings_privacy_title))

    private fun openTheEndOfSettings() {
        scenario.onActivity { ViewModelProvider(it)[NavigationViewModel::class.java].navigateTo(Screen.Settings) }
        composeRule.waitForIdle()
        scrollToTheEnd()
        // The item before the card: without this, "absent" could mean that the list never got that far
        composeRule.onNodeWithText(context.getString(SettingsR.string.settings_session_recording_title)).assertExists()
    }

    private fun scrollToTheEnd() {
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST)
            .performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy -> scrollBy(0f, PAST_THE_END_PX) }
        composeRule.waitForIdle()
    }

    private fun currentActivity(): MainActivity {
        lateinit var activity: MainActivity
        scenario.onActivity { activity = it }
        return activity
    }

    private companion object {
        const val PAST_THE_END_PX = 100_000f
    }
}
