package dev.diegoflassa.comiqueta

import android.content.Context
import android.os.Looper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onRoot
import androidx.core.view.WindowCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dev.diegoflassa.comiqueta.ads.AdConsent
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.IOException
import java.time.Duration
import javax.inject.Inject

/**
 * The page `MainActivity` draws and the icons it asks of the system bars, for each theme the user can choose on a light
 * and on a dark phone, and when the choice cannot be had. The page is read from the pixels of the first screen.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MainActivityThemeTest {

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

    @BindValue
    @JvmField
    val observeAppTheme: ObserveAppThemeUseCase = mock()

    @Inject
    lateinit var appTheme: AppTheme

    @Before
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ApplicationProvider.getApplicationContext<Context>())
        whenever(adConsent.state).thenReturn(MutableStateFlow(AdConsentState.NotGathered))
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `the phone's theme on a light phone is light`() = assertDraws(flowOf(AppThemeMode.SYSTEM), isDark = false)

    @Test
    @Config(qualifiers = "night")
    fun `the phone's theme on a dark phone is dark`() = assertDraws(flowOf(AppThemeMode.SYSTEM), isDark = true)

    @Test
    @Config(qualifiers = "notnight")
    fun `Light on a light phone is light`() = assertDraws(flowOf(AppThemeMode.LIGHT), isDark = false)

    @Test
    @Config(qualifiers = "night")
    fun `Light on a dark phone is light`() = assertDraws(flowOf(AppThemeMode.LIGHT), isDark = false)

    @Test
    @Config(qualifiers = "notnight")
    fun `Dark on a light phone is dark`() = assertDraws(flowOf(AppThemeMode.DARK), isDark = true)

    @Test
    @Config(qualifiers = "night")
    fun `Dark on a dark phone is dark`() = assertDraws(flowOf(AppThemeMode.DARK), isDark = true)

    @Test
    @Config(qualifiers = "night")
    fun `a choice that cannot be read draws the phone's theme`() {
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            assertDraws(flow { throw IOException("unreadable") }, isDark = true)
        }
    }

    @Test
    @Config(qualifiers = "night")
    fun `a choice that never comes holds the screens for one second only`() {
        whenever(observeAppTheme()).thenReturn(flow { awaitCancellation() })
        hiltRule.inject()

        // Not shown yet: a held start screen redraws at every frame, so a launch would never come to rest
        Robolectric.buildActivity(MainActivity::class.java).create().use { controller ->
            assertThat(appTheme.mode.value).isNull()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
            assertThat(appTheme.mode.value).isEqualTo(AppThemeMode.SYSTEM)

            controller.start().resume().visible()
            composeRule.waitForIdle()

            assertThat(page()).isEqualTo(DARK_PAGE)
            assertThat(hasDarkBarIcons(controller.get())).isFalse()
        }
    }

    private fun assertDraws(choice: Flow<AppThemeMode>, isDark: Boolean) {
        whenever(observeAppTheme()).thenReturn(choice)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.waitForIdle()

            assertThat(page()).isEqualTo(if (isDark) DARK_PAGE else LIGHT_PAGE)
            scenario.onActivity { activity ->
                // Light bars take dark icons, which only a light page wants
                assertThat(hasDarkBarIcons(activity)).isEqualTo(!isDark)
                assertThat(activity.window.isNavigationBarContrastEnforced).isFalse()
            }
        }
    }

    /** A corner of the first screen, where only its page is drawn. */
    private fun page(): Color = composeRule.onRoot().captureToImage().toPixelMap()[2, 2]

    private fun hasDarkBarIcons(activity: MainActivity): Boolean =
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).isAppearanceLightStatusBars

    private companion object {
        val LIGHT_PAGE = Color(0xFFF7F5F4)
        val DARK_PAGE = Color(0xFF121111)
    }
}
