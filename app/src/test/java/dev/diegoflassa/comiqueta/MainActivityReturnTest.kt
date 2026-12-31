package dev.diegoflassa.comiqueta

import android.content.Context
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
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
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

/**
 * What `MainActivity` does when Android closes the app in the background and the user comes back: a new Activity, with
 * new ViewModels, is handed the state the old one saved. A rotation is not that: it keeps the ViewModels.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = HiltTestApplication::class)
class MainActivityReturnTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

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
    val observeReturnToLastScreen: ObserveReturnToLastScreenUseCase = mock()

    // The theme is on hand at once: the screens are composed only once it is
    @BindValue
    @JvmField
    val observeAppTheme: ObserveAppThemeUseCase = mock { on { invoke() } doReturn flowOf(AppThemeMode.SYSTEM) }

    private val returns = MutableStateFlow(true)

    @Before
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(ApplicationProvider.getApplicationContext<Context>())
        whenever(adConsent.state).thenReturn(MutableStateFlow(AdConsentState.NotGathered))
        whenever(observeReturnToLastScreen()).thenReturn(returns)
    }

    @Test
    fun `the app comes back to the screen it was on`() {
        assertThat(backStackAfterAndroidClosesTheAppOn(Screen.Settings))
            .containsExactly(Screen.Home, Screen.Settings).inOrder()
    }

    @Test
    fun `with the setting off the app comes back on Home`() {
        returns.value = false

        assertThat(backStackAfterAndroidClosesTheAppOn(Screen.Settings)).containsExactly(Screen.Home)
    }

    private fun backStackAfterAndroidClosesTheAppOn(screen: Screen): List<Screen> {
        val saved = Bundle()
        val closed = Robolectric.buildActivity(MainActivity::class.java).setup()
        navigation(closed).navigateTo(screen)
        shadowOf(android.os.Looper.getMainLooper()).idle()
        closed.pause().stop().saveInstanceState(saved).destroy()

        val reopened = Robolectric.buildActivity(MainActivity::class.java).setup(saved)
        shadowOf(android.os.Looper.getMainLooper()).idle()
        return navigation(reopened).state.value.backStack.also { reopened.pause().stop().destroy() }
    }

    private fun navigation(activity: ActivityController<MainActivity>): NavigationViewModel =
        ViewModelProvider(activity.get())[NavigationViewModel::class.java]
}
