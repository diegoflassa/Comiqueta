package dev.diegoflassa.comiqueta

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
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
 * Firebase Crashlytics sends reports of the app's failures until the user says no, and what it wrote after a no is never
 * sent, not even once they say yes again.
 *
 * Crashlytics is reached through a static entry point and stubbed, so nothing leaves the machine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = android.app.Application::class)
class CrashReportsTest {

    private val crashlytics = mock<FirebaseCrashlytics>()
    private val isAllowed = MutableStateFlow(true)
    private lateinit var entryPoint: MockedStatic<FirebaseCrashlytics>

    @Before
    fun setUp() {
        entryPoint = Mockito.mockStatic(FirebaseCrashlytics::class.java).apply {
            `when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
        }
    }

    @After
    fun tearDown() = entryPoint.close()

    @Test
    fun `reports are sent while the user has not said no`() = runTest {
        follow()

        verify(crashlytics).setCrashlyticsCollectionEnabled(true)
        verify(crashlytics, never()).deleteUnsentReports()
    }

    @Test
    fun `a no stops the reports and drops the ones waiting, before a later yes`() = runTest {
        follow()

        isAllowed.value = false
        isAllowed.value = true

        inOrder(crashlytics) {
            verify(crashlytics).setCrashlyticsCollectionEnabled(false)
            verify(crashlytics).deleteUnsentReports()
            verify(crashlytics).setCrashlyticsCollectionEnabled(true)
        }
    }

    @Test
    fun `an answer that cannot be read changes nothing`() = runTest {
        follow(answer = flow { throw IOException("disk") })

        verify(crashlytics, never()).setCrashlyticsCollectionEnabled(any<Boolean>())
        verify(crashlytics, never()).deleteUnsentReports()
        verify(crashlytics).recordException(any())
    }

    /** Follows the user's answer until the test ends, reacting to each change at once. */
    private fun TestScope.follow(answer: Flow<Boolean> = isAllowed) {
        val crashReports = CrashReports(mock<ObserveCrashReportsAllowedUseCase> { on { invoke() } doReturn answer })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { crashReports.follow() }
    }
}
