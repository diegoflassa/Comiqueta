package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.SettingsPermissions
import kotlinx.coroutines.flow.flowOf
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * A [SettingsViewModel] over mocks that answer with an empty Settings: no folder, no permission, default preferences.
 * A suite stubs what it is about, and builds as many ViewModels over the same mocks as it needs.
 */
internal class SettingsViewModelFixture(private val context: Context) {
    val getMonitoredFolders: GetMonitoredFoldersUseCase = mock()
    val removeMonitoredFolder: RemoveMonitoredFolderUseCase = mock()
    val getRelevantOsPermissions: IGetRelevantOsPermissionsUseCase = mock()
    val refreshPermissionDisplayStatus: RefreshPermissionDisplayStatusUseCase = mock()
    val clearLibrary: ClearLibraryUseCase = mock()
    val enqueueScan: IEnqueueSafFolderScanWorkerUseCase = mock()
    val getViewerPreferences: GetViewerPreferencesUseCase = mock()
    val updateViewerPreference: UpdateViewerPreferenceUseCase = mock()

    init {
        whenever(getMonitoredFolders.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getRelevantOsPermissions.invoke()).thenReturn(emptyList())
        whenever(refreshPermissionDisplayStatus.invoke(any())).thenReturn(emptyMap())
        whenever(getViewerPreferences.invoke()).thenReturn(flowOf(ViewerPreferences()))
    }

    fun create(savedState: SavedStateHandle = SavedStateHandle()) = SettingsViewModel(
        context,
        SettingsLibraryActions(
            context,
            getMonitoredFolders,
            mock<AddMonitoredFolderUseCase>(),
            removeMonitoredFolder,
            clearLibrary,
            enqueueScan
        ),
        SettingsPermissions(context, getRelevantOsPermissions, refreshPermissionDisplayStatus),
        getViewerPreferences,
        updateViewerPreference,
        savedState
    )
}
