package dev.diegoflassa.comiqueta

import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.io.IOException

/** What the start screen waits for: the user's theme, or the phone's when the choice cannot be had in time. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppThemeTest {

    private val stored = MutableSharedFlow<AppThemeMode>()

    @Test
    fun `there is no theme until the choice is read, and then every change is followed`() = runTest {
        val theme = appTheme(stored)
        val following = launch { theme.follow() }
        runCurrent()
        assertThat(theme.mode.value).isNull()

        stored.emit(AppThemeMode.DARK)
        runCurrent()
        assertThat(theme.mode.value).isEqualTo(AppThemeMode.DARK)

        stored.emit(AppThemeMode.LIGHT)
        runCurrent()
        assertThat(theme.mode.value).isEqualTo(AppThemeMode.LIGHT)
        following.cancel()
    }

    @Test
    fun `a store that does not answer is given up on after a second, and obeyed when it does`() = runTest {
        val theme = appTheme(stored)
        val following = launch { theme.follow() }

        advanceTimeBy(ONE_SECOND_MS)
        assertThat(theme.mode.value).isNull()
        runCurrent()
        assertThat(theme.mode.value).isEqualTo(AppThemeMode.SYSTEM)

        stored.emit(AppThemeMode.DARK)
        runCurrent()
        assertThat(theme.mode.value).isEqualTo(AppThemeMode.DARK)
        following.cancel()
    }

    @Test
    fun `a choice that cannot be read follows the phone at once`() = runTest {
        val theme = appTheme(flow { throw IOException("unreadable") })

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val following = launch { theme.follow() }
            runCurrent()
            assertThat(theme.mode.value).isEqualTo(AppThemeMode.SYSTEM)
            following.cancel()
        }
    }

    private fun appTheme(source: Flow<AppThemeMode>): AppTheme {
        val observe: ObserveAppThemeUseCase = mock { on { invoke() } doReturn source }
        return AppTheme(observe)
    }

    private companion object {
        const val ONE_SECOND_MS = 1_000L
    }
}
