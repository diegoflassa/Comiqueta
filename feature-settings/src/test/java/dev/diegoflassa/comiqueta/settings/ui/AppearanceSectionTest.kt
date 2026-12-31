package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetAppThemeUseCase
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verifyBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.IOException

/**
 * The theme choice on the real screen: it shows the saved choice and not the tap, says which option is chosen, stacks
 * the options once their words no longer share a row, and tells when a choice cannot be saved.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h960dp-xhdpi")
class AppearanceSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val theme = MutableStateFlow(AppThemeMode.SYSTEM)
    private val set: SetAppThemeUseCase = mock()

    @Test
    fun `the phone's theme is chosen until the user picks another, and the choice is announced as selected`() {
        whenSaving { theme.value = it }
        show()
        option(AppThemeMode.SYSTEM).assertIsSelected()
        option(AppThemeMode.DARK).assertIsNotSelected()

        pick(AppThemeMode.DARK)

        option(AppThemeMode.DARK).assertIsSelected()
        option(AppThemeMode.SYSTEM).assertIsNotSelected()
        assertThat(theme.value).isEqualTo(AppThemeMode.DARK)
    }

    @Test
    fun `picking the theme in use writes nothing`() {
        show()

        pick(AppThemeMode.SYSTEM)

        verifyBlocking(set, never()) { invoke(any()) }
    }

    @Test
    fun `a choice that cannot be saved leaves the saved one chosen and says so`() {
        whenSaving { throw IOException("disk full") }
        show()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            pick(AppThemeMode.LIGHT)
        }

        option(AppThemeMode.SYSTEM).assertIsSelected()
        assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo(context.getString(R.string.error_updating_setting))
    }

    @Test
    fun `at twice the text size the three options share a row`() {
        show(fontScale = 2f)

        assertThat(topOf(AppThemeMode.DARK)).isEqualTo(topOf(AppThemeMode.SYSTEM))
    }

    @Test
    fun `past twice the text size the options are stacked, and still choose`() {
        whenSaving { theme.value = it }
        show(fontScale = 2.5f)

        assertThat(topOf(AppThemeMode.LIGHT)).isGreaterThan(topOf(AppThemeMode.SYSTEM))
        assertThat(topOf(AppThemeMode.DARK)).isGreaterThan(topOf(AppThemeMode.LIGHT))

        pick(AppThemeMode.DARK)

        option(AppThemeMode.DARK).assertIsSelected()
    }

    private fun whenSaving(save: (AppThemeMode) -> Unit) {
        set.stub { onBlocking { invoke(any()) } doSuspendableAnswer { save(it.getArgument(0)) } }
    }

    private fun option(mode: AppThemeMode): SemanticsNodeInteraction =
        composeRule.onNodeWithTag(SettingsScreenTestTags.themeOption(mode))

    private fun topOf(mode: AppThemeMode): Float = option(mode).getUnclippedBoundsInRoot().top.value

    private fun pick(mode: AppThemeMode) {
        option(mode).performClick()
        composeRule.waitForIdle()
    }

    private fun show(fontScale: Float = 1f) {
        val settings: SettingsViewModel = mock {
            on { uiState } doReturn MutableStateFlow(SettingsUIState(isLoading = false))
            on { effect } doReturn emptyFlow()
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ComiquetaThemeContent {
                    SettingsScreen(
                        navigationViewModel = null,
                        settingsViewModel = settings,
                        privacyViewModel = privacyViewModel(),
                        appChoicesViewModel = appChoicesViewModel(theme = theme, setTheme = set)
                    )
                }
            }
        }
        // The last option, so that all three are on screen when stacked
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST)
            .performScrollToNode(hasTestTag(SettingsScreenTestTags.themeOption(AppThemeMode.DARK)))
        composeRule.waitForIdle()
    }
}
