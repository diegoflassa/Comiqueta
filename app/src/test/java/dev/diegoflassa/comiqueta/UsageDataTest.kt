package dev.diegoflassa.comiqueta

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertWithMessage
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * Firebase Analytics and Performance collect only while the user allows it. Both start by themselves with the app,
 * before any of its code runs, so the manifest has to say no first; the answer is then handed to each.
 *
 * Firebase is reached through static entry points and stubbed, so nothing leaves the machine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = android.app.Application::class)
class UsageDataTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val analytics = mock<FirebaseAnalytics>()
    private val performance = mock<FirebasePerformance>()
    private val crashlytics = mock<FirebaseCrashlytics>()
    private val isAllowed = MutableStateFlow(false)
    private val entryPoints = mutableListOf<MockedStatic<*>>()

    @Before
    fun setUp() {
        entryPoints += Mockito.mockStatic(FirebaseAnalytics::class.java).apply {
            `when`<FirebaseAnalytics> { FirebaseAnalytics.getInstance(any()) }.thenReturn(analytics)
        }
        entryPoints += Mockito.mockStatic(FirebasePerformance::class.java).apply {
            `when`<FirebasePerformance> { FirebasePerformance.getInstance() }.thenReturn(performance)
        }
        entryPoints += Mockito.mockStatic(FirebaseCrashlytics::class.java).apply {
            `when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
        }
    }

    @After
    fun tearDown() = entryPoints.forEach { it.close() }

    @Test
    fun `the manifest turns both collectors off, and leaves them able to be turned on`() {
        val declared = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA).metaData

        listOf("firebase_analytics_collection_enabled", "firebase_performance_collection_enabled").forEach { flag ->
            assertWithMessage(flag).that(declared.containsKey(flag)).isTrue()
            assertWithMessage(flag).that(declared.getBoolean(flag, true)).isFalse()
        }
        // Either of these would win over the user's yes
        listOf("firebase_analytics_collection_deactivated", "firebase_performance_collection_deactivated").forEach { flag ->
            assertWithMessage(flag).that(declared.getBoolean(flag, false)).isFalse()
        }
    }

    @Test
    fun `nothing is collected for a user who has not said yes`() = runTest {
        follow()

        verifyCollecting(false)
        verify(analytics, never()).setAnalyticsCollectionEnabled(true)
        verify(performance, never()).isPerformanceCollectionEnabled = true
    }

    @Test
    fun `a yes turns both on, and a change of mind turns both off`() = runTest {
        isAllowed.value = true
        follow()
        verifyCollecting(true)

        isAllowed.value = false

        inOrder(analytics) {
            verify(analytics).setAnalyticsCollectionEnabled(true)
            verify(analytics).setAnalyticsCollectionEnabled(false)
        }
        inOrder(performance) {
            verify(performance).isPerformanceCollectionEnabled = true
            verify(performance).isPerformanceCollectionEnabled = false
        }
    }

    @Test
    fun `an answer that cannot be read is not a yes`() = runTest {
        follow(answer = flow { throw IOException("disk") })

        verifyCollecting(false)
        verify(crashlytics).recordException(any())
    }

    private fun verifyCollecting(enabled: Boolean) {
        verify(analytics).setAnalyticsCollectionEnabled(enabled)
        verify(performance).isPerformanceCollectionEnabled = enabled
    }

    /** Follows the user's answer until the test ends, reacting to each change at once. */
    private fun TestScope.follow(answer: Flow<Boolean> = isAllowed) {
        val usageData = UsageData(context, mock<ObserveUsageDataAllowedUseCase> { on { invoke() } doReturn answer })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { usageData.follow() }
    }
}
