package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.SettingsPermissions
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A short snackbar stays four seconds. */
private const val WHILE_THE_FIRST_SHOWS_MILLIS = 1_000L
private const val UNTIL_A_SECOND_WOULD_SHOW_MILLIS = 5_000L

/**
 * The Settings screen's own controls fire once per deliberate activation (UI_RULES §19). Back pops one screen whether
 * the arrow is tapped twice or the arrow and the system back land together; the cards that leave the screen - the
 * categories, the privacy form - open once; and the confirmation dialog's Confirm commits once, because the tap that
 * commits closes the dialog first. That is the only guard a rescan has, because its enqueue returns at once.
 *
 * Runs Compose under Robolectric on a real [NavigationViewModel], three screens deep so that a second pop shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val navigation = NavigationViewModel().apply {
        navigateToCategories()
        navigateTo(Screen.Settings)
    }
    private val intents = mutableListOf<SettingsIntent>()

    @Test
    fun `two quick taps on the back arrow go back one screen`() {
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(context.getString(R.string.action_back)).performTouchInput {
            click()
            click()
        }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `the back arrow and the system back inside one window go back one screen`() {
        lateinit var systemBack: OnBackPressedDispatcher
        composeRule.setContent {
            systemBack = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            // The app's own back, which MainActivity registers before any screen past Home is shown, so the
            // screen's handler is the later one and answers first.
            BackHandler { navigation.goBack() }
            ComiquetaThemeContent {
                SettingsScreenContent(uiState = READY, onBack = { navigation.goBack() }, onIntent = { intents += it })
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithContentDescription(context.getString(R.string.action_back)).performClick()
        composeRule.runOnUiThread { systemBack.onBackPressed() }

        assertThat(navigation.state.value.backStack).containsExactly(Screen.Home, Screen.Categories).inOrder()
    }

    @Test
    fun `two quick taps on Manage categories open it once`() {
        show()
        val card = scrollTo(R.string.settings_manage_categories_title)
        composeRule.mainClock.autoAdvance = false

        card.performTouchInput {
            click()
            click()
        }

        assertThat(intents.filterIsInstance<SettingsIntent.NavigateToCategoriesClicked>()).hasSize(1)
    }

    @Test
    fun `two quick taps on the privacy card open it once`() {
        // With no Activity behind the screen the card answers with a snackbar. One that was queued behind it would show
        // after the first has left, so the test looks again then.
        composeRule.setContent {
            ComiquetaThemeContent {
                CompositionLocalProvider(
                    LocalContext provides context,
                    LocalAdConsentState provides AdConsentState(canRequestAds = false, privacyOptionsRequired = true),
                    LocalShowPrivacyOptions provides { _, _ -> },
                ) {
                    SettingsScreenContent(uiState = READY, onBack = {}, onIntent = { intents += it })
                }
            }
        }
        composeRule.waitForIdle()
        val card = scrollTo(R.string.settings_privacy_title)
        composeRule.mainClock.autoAdvance = false

        card.performTouchInput {
            click()
            click()
        }

        val message = context.getString(R.string.settings_error_could_not_open_privacy_settings)
        composeRule.mainClock.advanceTimeBy(WHILE_THE_FIRST_SHOWS_MILLIS)
        composeRule.onNodeWithText(message).assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(UNTIL_A_SECOND_WOULD_SHOW_MILLIS)
        composeRule.onNodeWithText(message).assertDoesNotExist()
    }

    @Test
    fun `the clear entry is off while the library is being cleared`() {
        show(READY.copy(isClearingLibrary = true))

        scrollTo(R.string.settings_data_clear_db_title).assertIsNotEnabled()
    }

    @Test
    fun `two quick taps on Scan again start one rescan`() {
        val enqueue: IEnqueueSafFolderScanWorkerUseCase = mock()
        val viewModel = settingsViewModel(enqueue)
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreen(
                    navigationViewModel = null,
                    settingsViewModel = viewModel,
                    privacyViewModel = privacyViewModel(),
                    appChoicesViewModel = appChoicesViewModel()
                )
            }
        }
        composeRule.waitForIdle()
        scrollTo(R.string.settings_data_rescan_folders_title).performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText(context.getString(R.string.confirm_rescan_folders_action)).performTouchInput {
            click()
            click()
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        verify(enqueue, times(1)).invoke(null)
    }

    private fun show(state: SettingsUIState = READY) {
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreenContent(uiState = state, onBack = { navigation.goBack() }, onIntent = { intents += it })
            }
        }
        composeRule.waitForIdle()
    }

    /** The settings list is lazy, so an entry below the fold is not composed until it is scrolled to. */
    private fun scrollTo(textId: Int) = context.getString(textId).let { text ->
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        composeRule.onNodeWithText(text)
    }

    private fun settingsViewModel(enqueue: IEnqueueSafFolderScanWorkerUseCase): SettingsViewModel {
        val getMonitoredFolders: GetMonitoredFoldersUseCase = mock()
        val getRelevantOsPermissions: IGetRelevantOsPermissionsUseCase = mock()
        val refreshPermissionDisplayStatus: RefreshPermissionDisplayStatusUseCase = mock()
        val getViewerPreferences: GetViewerPreferencesUseCase = mock()
        whenever(getMonitoredFolders.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getRelevantOsPermissions.invoke()).thenReturn(emptyList())
        whenever(refreshPermissionDisplayStatus.invoke(any())).thenReturn(emptyMap())
        whenever(getViewerPreferences.invoke()).thenReturn(flowOf(ViewerPreferences()))
        return SettingsViewModel(
            context,
            SettingsLibraryActions(
                context,
                getMonitoredFolders,
                mock<AddMonitoredFolderUseCase>(),
                mock<RemoveMonitoredFolderUseCase>(),
                mock<ClearLibraryUseCase>(),
                enqueue
            ),
            SettingsPermissions(context, getRelevantOsPermissions, refreshPermissionDisplayStatus),
            getViewerPreferences,
            mock<UpdateViewerPreferenceUseCase>(),
            SavedStateHandle()
        )
    }

    private companion object {
        /** Nothing loading, no folders and no permissions, so every section shows its controls. */
        val READY = SettingsUIState(isLoading = false)
    }
}
