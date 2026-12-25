package dev.diegoflassa.comiqueta

import android.os.Bundle
import androidx.core.net.toUri
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.navigation.Screen
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** The screens the app was on are saved for its return only while the user wants to return there. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = android.app.Application::class)
class LastScreenTest {

    private val returns = MutableStateFlow(true)
    private val saved = Bundle()

    @Test
    fun `the comic that was open is what the app goes back to`() = runTest {
        val lastScreen = following(returns)

        lastScreen.save(saved, READING)

        assertThat(lastScreen.restore(saved)).isEqualTo(READING)
    }

    @Test
    fun `with the setting off nothing is saved, and the app starts on Home`() = runTest {
        returns.value = false
        val lastScreen = following(returns)

        lastScreen.save(saved, READING)

        assertThat(saved.isEmpty).isTrue()
        assertThat(lastScreen.restore(saved)).isNull()
    }

    @Test
    fun `turning the setting off counts from then on`() = runTest {
        val lastScreen = following(returns)

        returns.value = false
        runCurrent()
        lastScreen.save(saved, READING)

        assertThat(saved.isEmpty).isTrue()
    }

    @Test
    fun `a first start has nothing to go back to`() = runTest {
        assertThat(following(returns).restore(null)).isNull()
    }

    @Test
    fun `saved screens that cannot be read start the app on Home, and are reported`() = runTest {
        val lastScreen = following(returns)
        lastScreen.save(saved, READING)
        saved.keySet().forEach { key -> saved.putBundle(key, Bundle()) }

        reporting { crashlytics ->
            assertThat(lastScreen.restore(saved)).isNull()
            verify(crashlytics).recordException(any())
        }
    }

    @Test
    fun `a choice that cannot be read counts as the default, which returns`() = runTest {
        reporting { crashlytics ->
            val lastScreen = following(flow { throw IOException("disk") })
            verify(crashlytics).recordException(any())

            lastScreen.save(saved, READING)
            assertThat(lastScreen.restore(saved)).isEqualTo(READING)
        }
    }

    private fun TestScope.following(choice: Flow<Boolean>): LastScreen {
        val observe: ObserveReturnToLastScreenUseCase = mock { on { invoke() } doReturn choice }
        return LastScreen(observe).also { lastScreen ->
            backgroundScope.launch { lastScreen.follow() }
            runCurrent()
        }
    }

    private fun reporting(block: (FirebaseCrashlytics) -> Unit) {
        val crashlytics = mock<FirebaseCrashlytics>()
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            block(crashlytics)
        }
    }

    private companion object {
        val READING = listOf(Screen.Home, Screen.Viewer("content://comics/Issue%201.cbz".toUri()))
    }
}
