package dev.diegoflassa.comiqueta

import android.app.Activity
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import com.microsoft.clarity.SessionStartedCallback
import dev.diegoflassa.comiqueta.core.data.config.Config
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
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
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import timber.log.Timber
import java.io.IOException
import org.robolectric.annotation.Config as RobolectricConfig

/**
 * Clarity records the app's screens only while the user allows it. Until they do it is not even started; once allowed
 * it starts, one time per process, and follows every change of mind. Its session's address goes to the crash reports
 * whole and to a release's log without the part that names the session.
 *
 * Clarity and Crashlytics are reached through static entry points and stubbed, so nothing leaves the machine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@RobolectricConfig(sdk = [36], application = android.app.Application::class)
class SessionRecordingTest {

    private val crashlytics = mock<FirebaseCrashlytics>()
    private val activity = mock<Activity>()
    private val isAllowed = MutableStateFlow(false)
    private lateinit var clarity: MockedStatic<Clarity>
    private lateinit var crashlyticsEntry: MockedStatic<FirebaseCrashlytics>

    private val logged = mutableListOf<String>()
    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    @Before
    fun setUp() {
        clarity = Mockito.mockStatic(Clarity::class.java)
        crashlyticsEntry = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlyticsEntry.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
        LogRedaction.configure(isDebugBuild = false)
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
        LogRedaction.configure(isDebugBuild = false)
        crashlyticsEntry.close()
        clarity.close()
    }

    @Test
    fun `Clarity is never called for a user who has not said yes`() = runTest {
        follow(recording())

        clarity.verifyNoInteractions()
    }

    @Test
    fun `a yes starts Clarity on the project, over the open Activity`() = runTest {
        follow(recording())

        isAllowed.value = true

        val config = argumentCaptor<ClarityConfig>()
        clarity.verify { Clarity.initialize(eq(activity), config.capture()) }
        assertThat(config.firstValue.projectId).isEqualTo(PROJECT_ID)
        assertThat(logged.filter { PROJECT_ID in it }).isEmpty()
    }

    @Test
    fun `a change of mind pauses the recording, and another yes resumes it`() = runTest {
        isAllowed.value = true
        follow(recording())

        isAllowed.value = false
        clarity.verify { Clarity.pause() }
        clarity.verify({ Clarity.resume() }, never())

        isAllowed.value = true
        clarity.verify { Clarity.resume() }
        clarity.verify { Clarity.initialize(any<Activity>(), any()) }
    }

    @Test
    fun `a new Activity does not start Clarity a second time`() = runTest {
        isAllowed.value = true
        val recording = recording()

        follow(recording)
        follow(recording)

        clarity.verify { Clarity.initialize(any<Activity>(), any()) }
    }

    @Test
    fun `an answer that cannot be read is not a yes`() = runTest {
        follow(recording(answer = flow { throw IOException("disk") }))

        clarity.verifyNoInteractions()
        verify(crashlytics).recordException(any())
    }

    @Test
    fun `with no project id Clarity is never called`() = runTest {
        isAllowed.value = true

        follow(recording(clarityId = ""))

        clarity.verifyNoInteractions()
    }

    @Test
    fun `a session's address is kept with the crash reports, and out of a release's log`() = runTest {
        isAllowed.value = true
        follow(recording())
        clarity.`when`<String> { Clarity.getCurrentSessionUrl() }.thenReturn(SESSION_URL)

        sessionStarted().invoke("session-1")

        verify(crashlytics).setCustomKey("clarity_session_url", SESSION_URL)
        assertThat(logged.filter { "session-1" in it }).isEmpty()
        assertThat(logged.single { "https://clarity.example/" in it }).endsWith("[REDACTED len=10]")
    }

    @Test
    fun `a debuggable app logs a session's address whole`() = runTest {
        LogRedaction.configure(isDebugBuild = true)
        isAllowed.value = true
        follow(recording())
        clarity.`when`<String> { Clarity.getCurrentSessionUrl() }.thenReturn(SESSION_URL)

        sessionStarted().invoke("session-1")

        assertThat(logged.single { "https://clarity.example/" in it }).endsWith(SESSION_URL)
    }

    @Test
    fun `a session with no address adds nothing to the crash reports`() = runTest {
        isAllowed.value = true
        follow(recording())
        clarity.`when`<String> { Clarity.getCurrentSessionUrl() }.thenReturn("")

        sessionStarted().invoke("session-1")

        verify(crashlytics, never()).setCustomKey(eq("clarity_session_url"), any<String>())
    }

    /** Follows the user's answer until the test ends, reacting to each change at once. */
    private fun TestScope.follow(recording: SessionRecording) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { recording.follow(activity) }
    }

    private fun recording(clarityId: String = PROJECT_ID, answer: Flow<Boolean> = isAllowed) = SessionRecording(
        config = mock<Config> { on { this.clarityId } doReturn clarityId },
        observeSessionRecordingAllowed = mock<ObserveSessionRecordingAllowedUseCase> { on { invoke() } doReturn answer },
    )

    /** The callback the app gave Clarity for a new session. */
    private fun sessionStarted(): SessionStartedCallback {
        val callback = argumentCaptor<SessionStartedCallback>()
        clarity.verify { Clarity.setOnSessionStartedCallback(callback.capture()) }
        return callback.firstValue
    }

    private companion object {
        const val PROJECT_ID = "test-project"
        const val SESSION_URL = "https://clarity.example/session-1"
    }
}
