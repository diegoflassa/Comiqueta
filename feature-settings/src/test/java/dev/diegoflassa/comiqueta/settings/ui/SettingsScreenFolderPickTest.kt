package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A folder picked on the Settings screen is handed to the ViewModel and nothing else: the screen keeps no access of
 * its own, because `AddMonitoredFolderUseCase` is the one place that does (ARCHITECTURE.md, "persisted URI
 * permissions are taken and released through ComicsFolderRepository"). The screen used to take the permission
 * itself and then the use case took it again.
 *
 * The folder picker is answered by a fake activity-result registry, and the use cases are mocks, so any persisted
 * permission found afterwards on the screen's content resolver was taken by the screen. Runs Compose under
 * Robolectric, whose content resolver records persisted permissions.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenFolderPickTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase = mock()
    private val getMonitoredFoldersUseCase: GetMonitoredFoldersUseCase = mock()
    private val getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase = mock()
    private val refreshPermissionDisplayStatusUseCase: RefreshPermissionDisplayStatusUseCase = mock()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()

    @Before
    fun setUp() {
        whenever(getMonitoredFoldersUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getRelevantOsPermissionsUseCase.invoke()).thenReturn(emptyList())
        whenever(refreshPermissionDisplayStatusUseCase.invoke(any())).thenReturn(emptyMap())
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences()))
        whenever(addMonitoredFolderUseCase.invoke(FOLDER)).thenReturn(AddFolderResult.ADDED)
    }

    @Test
    fun `a picked folder goes to the use case once and the screen keeps no access itself`() {
        val viewModel = SettingsViewModel(
            ApplicationProvider.getApplicationContext(),
            getMonitoredFoldersUseCase,
            addMonitoredFolderUseCase,
            mock<RemoveMonitoredFolderUseCase>(),
            getRelevantOsPermissionsUseCase,
            refreshPermissionDisplayStatusUseCase,
            mock<ClearLibraryUseCase>(),
            mock<IEnqueueSafFolderScanWorkerUseCase>(),
            getViewerPreferencesUseCase,
            mock<UpdateViewerPreferenceUseCase>()
        )
        val privacyViewModel = PrivacyViewModel(
            mock<ObserveUsageDataAllowedUseCase> { on { invoke() } doReturn flowOf(false) },
            mock<SetUsageDataAllowedUseCase>(),
            mock<ObserveSessionRecordingAllowedUseCase> { on { invoke() } doReturn flowOf(false) },
            mock<SetSessionRecordingAllowedUseCase>()
        )
        lateinit var screenContext: Context
        composeRule.setContent {
            screenContext = LocalContext.current
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides PickerAnswering(FOLDER)) {
                ComiquetaThemeContent {
                    SettingsScreen(
                        navigationViewModel = null,
                        settingsViewModel = viewModel,
                        privacyViewModel = privacyViewModel,
                        appStartViewModel = appStartViewModel()
                    )
                }
            }
        }

        composeRule.runOnIdle { viewModel.processIntent(SettingsIntent.AddFolderClicked) }
        composeRule.waitForIdle()

        verify(addMonitoredFolderUseCase).invoke(FOLDER)
        assertThat(screenContext.contentResolver.persistedUriPermissions).isEmpty()
    }

    /** Answers every launch at once, as the folder picker does when the user picks [folder]. */
    private class PickerAnswering(folder: String) : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?
            ) {
                val result = Intent().setData(folder.toUri())
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                dispatchResult(requestCode, Activity.RESULT_OK, result)
            }
        }
    }

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
    }
}
