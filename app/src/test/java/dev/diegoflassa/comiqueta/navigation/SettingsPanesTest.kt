package dev.diegoflassa.comiqueta.navigation

import android.content.Context
import android.view.ViewGroup
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dev.diegoflassa.comiqueta.CrashReports
import dev.diegoflassa.comiqueta.MainActivity
import dev.diegoflassa.comiqueta.SessionRecording
import dev.diegoflassa.comiqueta.UsageData
import dev.diegoflassa.comiqueta.ads.AdConsent
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.categories.R as CategoriesR
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.core.data.preferences.ViewerPreferencesRepository
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.guard.BOUNCE_WINDOW_MILLIS
import dev.diegoflassa.comiqueta.settings.R as SettingsR
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import javax.inject.Inject

/**
 * Settings and Categories share the window from 840 dp and take turns below it, over one back stack: one back leaves
 * one screen at every width. Runs the real screens in the real `MainActivity`.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class SettingsPanesTest {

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

    @Inject
    lateinit var viewerPreferences: ViewerPreferencesRepository

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        hiltRule.inject()
        whenever(adConsent.state).thenReturn(MutableStateFlow(AdConsentState.NotGathered))
        scenario = ActivityScenario.launch(MainActivity::class.java)
        open(Screen.Settings)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    @Test
    @Config(qualifiers = NARROW)
    fun `at 839 dp the two screens take turns, and one back leaves one of them`() {
        settings().assertIsDisplayed()
        invitation().assertDoesNotExist()

        open(Screen.Categories)

        settings().assertDoesNotExist()
        categories().assertIsDisplayed()
        composeRule.onNodeWithTag(CategoriesScreenTestTags.BACK_BUTTON).assertIsDisplayed()

        pressBack()

        settings().assertIsDisplayed()
        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings).inOrder()

        pressBack()

        assertThat(backStack()).containsExactly(Screen.Home)
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `at 840 dp Categories opens beside Settings, and one back leaves one of them`() {
        settings().assertIsDisplayed()
        invitation().assertIsDisplayed()

        open(Screen.Categories)

        settings().assertIsDisplayed()
        categories().assertIsDisplayed()
        invitation().assertDoesNotExist()

        pressBack()

        settings().assertIsDisplayed()
        categories().assertDoesNotExist()
        invitation().assertIsDisplayed()
        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings).inOrder()

        pressBack()

        assertThat(backStack()).containsExactly(Screen.Home)
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `side by side there is one back arrow, and it closes Categories first`() {
        open(Screen.Categories)

        composeRule.onNodeWithTag(CategoriesScreenTestTags.BACK_BUTTON).assertDoesNotExist()
        composeRule.onNodeWithTag(SettingsScreenTestTags.BACK_BUTTON).performClick()
        composeRule.waitForIdle()

        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `side by side the arrow and the system back in one gesture leave one screen`() {
        open(Screen.Categories)
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithTag(SettingsScreenTestTags.BACK_BUTTON).performClick()
        withSystemBack { onBackPressed() }
        settle()

        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `after the Activity is recreated side by side, two quick system backs leave one screen`() {
        open(Screen.Categories)
        scenario.recreate()
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        withSystemBack {
            onBackPressed()
            onBackPressed()
        }
        settle()

        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `opening Categories again while it is beside Settings adds nothing`() {
        open(Screen.Categories)
        open(Screen.Categories)

        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings, Screen.Categories).inOrder()
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `a window made narrow with Categories open keeps Categories on top`() {
        open(Screen.Categories)

        RuntimeEnvironment.setQualifiers(NARROW)
        scenario.recreate()
        composeRule.waitForIdle()

        settings().assertDoesNotExist()
        categories().assertIsDisplayed()
        assertThat(backStack()).containsExactly(Screen.Home, Screen.Settings, Screen.Categories).inOrder()
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `the camera moves only Settings, and the side buttons only Categories`() {
        open(Screen.Categories)
        val title = { composeRule.onNodeWithText(context.getString(CategoriesR.string.manage_categories_title)) }
        val add = { composeRule.onNodeWithTag(CategoriesScreenTestTags.ADD_FAB) }
        val arrow = { composeRule.onNodeWithTag(SettingsScreenTestTags.BACK_BUTTON) }
        val list = { composeRule.onNodeWithTag(SettingsScreenTestTags.LIST) }
        val before = listOf(arrow, list, title, add).map { it().getUnclippedBoundsInRoot() }

        scenario.onActivity {
            ViewCompat.dispatchApplyWindowInsets(
                it.findViewById<ViewGroup>(android.R.id.content).getChildAt(0),
                WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(CAMERA, 0, 0, 0))
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, BUTTONS, 0))
                    .build()
            )
        }
        composeRule.waitForIdle()

        val after = listOf(arrow, list, title, add).map { it().getUnclippedBoundsInRoot() }
        assertThat(after[0].left - before[0].left).isEqualTo(CAMERA.dp)
        assertThat(after[1].right).isEqualTo(before[1].right)
        assertThat(after[2].left).isEqualTo(before[2].left)
        assertThat(before[3].right - after[3].right).isEqualTo(BUTTONS.dp)
    }

    /**
     * The panes ask for the keyboard focus on Settings as they appear. In touch mode a button takes none, so it used to
     * go to the volume slider, and the list scrolled away from its top.
     */
    @Test
    @Config(qualifiers = WIDE)
    fun `side by side Settings stays at its top with the page sound on`() {
        runBlocking { viewerPreferences.update(ViewerPreferenceUpdate.PageFlipSound(true)) }
        scenario.recreate()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(context.getString(SettingsR.string.settings_section_monitored_folders_title))
            .assertIsDisplayed()
    }

    private fun settings(): SemanticsNodeInteraction = composeRule.onNodeWithTag(SettingsScreenTestTags.ROOT)

    private fun categories(): SemanticsNodeInteraction = composeRule.onNodeWithTag(CategoriesScreenTestTags.ROOT)

    /** What stands beside Settings until Categories is opened. */
    private fun invitation(): SemanticsNodeInteraction =
        composeRule.onNodeWithText(context.getString(SettingsR.string.settings_detail_placeholder))

    private fun open(screen: Screen) {
        scenario.onActivity { navigation(it).navigateTo(screen) }
        composeRule.waitForIdle()
    }

    private fun backStack(): List<Screen> {
        lateinit var backStack: List<Screen>
        scenario.onActivity { backStack = navigation(it).state.value.backStack }
        return backStack
    }

    private fun pressBack() {
        withSystemBack { onBackPressed() }
        settle()
    }

    private fun withSystemBack(press: OnBackPressedDispatcher.() -> Unit) {
        scenario.onActivity { it.onBackPressedDispatcher.press() }
    }

    /** Categories goes back through its view model's effect, and the guard needs its window to lapse. */
    private fun settle() {
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(BOUNCE_WINDOW_MILLIS)
        composeRule.waitForIdle()
    }

    private fun navigation(activity: MainActivity) = ViewModelProvider(activity)[NavigationViewModel::class.java]

    private companion object {
        const val NARROW = "w839dp-h700dp"
        const val WIDE = "w840dp-h700dp"
        const val CAMERA = 40
        const val BUTTONS = 48
    }
}
