package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.core.ui.extensions.folderLabel
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import dev.diegoflassa.comiqueta.core.R as CoreR

@HiltViewModel
open class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getMonitoredFoldersUseCase: GetMonitoredFoldersUseCase,
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase,
    private val removeMonitoredFolderUseCase: RemoveMonitoredFolderUseCase,
    getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase,
    private val refreshPermissionDisplayStatusUseCase: RefreshPermissionDisplayStatusUseCase,
    private val clearLibraryUseCase: ClearLibraryUseCase,
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase,
    getViewerPreferencesUseCase: GetViewerPreferencesUseCase,
    private val updateViewerPreferenceUseCase: UpdateViewerPreferenceUseCase
) : ViewModel() {

    companion object {
        private val tag = SettingsViewModel::class.simpleName
    }

    private val _uiState = MutableStateFlow(SettingsUIState(isLoading = true))
    open val uiState: StateFlow<SettingsUIState> = _uiState.asStateFlow()

    private val _effect = Channel<SettingsEffect>(Channel.BUFFERED)
    open val effect: Flow<SettingsEffect> = _effect.receiveAsFlow()

    private val viewerPreferences = getViewerPreferencesUseCase()

    // UI_RULES §19: a guard for each action that takes time to reach its outcome, mirrored into the state flag its
    // control reads `enabled` from. Removing a folder and a rescan have none - each returns at once, without
    // suspending, so a guard would be given back before a second tap could reach it. Their confirmation dialog holds
    // them instead: the first Confirm closes it.
    private val addFolderGuard = ActionGuard()
    private val clearLibraryGuard = ActionGuard()

    init {
        processIntent(SettingsIntent.LoadInitialData)
        // Initial permission status setup
        val initialPermissions = getRelevantOsPermissionsUseCase()
        val initialGrantStatuses = initialPermissions.associateWith { permission ->
            PermissionDisplayStatus(
                isGranted = ContextCompat.checkSelfPermission(
                    context,
                    permission
                ) == PackageManager.PERMISSION_GRANTED,
                shouldShowRationale = false
            )
        }
        _uiState.update { it.copy(permissionDisplayStatuses = initialGrantStatuses) }

        // Observe settings
        viewModelScope.launch {
            launch {
                viewerPreferences
                    .map { it.pagesToPreloadAhead }
                    .catch { e ->
                        TimberLogger.logE(
                            "SettingsViewModel",
                            "[Comiqueta][Settings] Error observing viewerPagesToPreloadAhead",
                            e
                        )
                    }
                    .collect { preloadCount ->
                        _uiState.update { it.copy(viewerPagesToPreloadAhead = preloadCount) }
                    }
            }
            launch {
                viewerPreferences.collect { preferences ->
                    _uiState.update {
                        it.copy(
                            isWebtoonMode = preferences.isWebtoonMode,
                            isDoublePageView = preferences.isDoublePageMode,
                            isPageFlipSoundEnabled = preferences.isPageFlipSoundEnabled
                        )
                    }
                }
            }
        }
    }

    private fun loadPersistedFolders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) } // Keep this for folder loading part
            try {
                val persistedUris = getMonitoredFoldersUseCase().first().map { it.toUri() }
                _uiState.update { currentState ->
                    currentState.copy(comicsFolders = persistedUris, isLoading = false)
                }
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(
                    "SettingsViewModel",
                    "[Comiqueta][Settings] Error loading persisted folders via UseCase",
                    ex
                )
                _uiState.update { it.copy(isLoading = false) }
                viewModelScope.launch { _effect.send(SettingsEffect.ShowToast(context.getString(R.string.error_loading_folders))) }
            }
        }
    }

    open fun processIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.LoadInitialData -> {
                    loadPersistedFolders()
                    // Preload pages setting is already being observed from init
                }

                is SettingsIntent.RefreshPermissionStatuses -> {
                    refreshOsPermissionDisplayStatuses(intent.activity)
                }

                is SettingsIntent.RequestPermission -> {
                    _effect.send(SettingsEffect.LaunchPermissionRequest(listOf(intent.permission)))
                }

                is SettingsIntent.PermissionResults -> {
                    handleOsPermissionResults(intent.results, intent.activity)
                }

                is SettingsIntent.RemoveFolderClicked -> {
                    _effect.send(
                        SettingsEffect.ShowConfirmationDialog(
                            title = context.getString(R.string.confirm_remove_folder_title),
                            message = context.getString(
                                R.string.confirm_remove_folder_message,
                                context.folderLabel(intent.folderUri)
                            ),
                            confirmIntent = SettingsIntent.ConfirmRemoveFolder(intent.folderUri)
                        )
                    )
                }

                is SettingsIntent.ConfirmRemoveFolder -> {
                    removeFolder(intent.folderUri)
                }

                is SettingsIntent.OpenAppSettingsClicked -> {
                    _effect.send(SettingsEffect.NavigateToAppSettingsScreen)
                }

                is SettingsIntent.AddFolderClicked -> {
                    // Held from here until the picker answers: a folder picked, or FolderPickerCancelled.
                    if (!claim(addFolderGuard, "Add folder") { it.copy(isAddFolderInFlight = true) }) return@launch
                    _effect.send(SettingsEffect.LaunchFolderPicker)
                }

                is SettingsIntent.FolderPickerCancelled -> {
                    release(addFolderGuard, "Add folder") { it.copy(isAddFolderInFlight = false) }
                }

                is SettingsIntent.FolderSelected -> {
                    try {
                        addFolder(intent.uri)
                    } finally {
                        release(addFolderGuard, "Add folder") { it.copy(isAddFolderInFlight = false) }
                    }
                }

                is SettingsIntent.OpenFolder -> {
                    _effect.send(SettingsEffect.LaunchViewFolderIntent(intent.uri))
                }

                is SettingsIntent.NavigateToCategoriesClicked -> {
                    _effect.send(SettingsEffect.NavigateToCategoriesScreen)
                }

                is SettingsIntent.UpdateViewerPagesToPreloadAhead -> {
                    val isSaved = save("pages to preload") {
                        updateViewerPreferenceUseCase(ViewerPreferenceUpdate.PagesToPreloadAhead(intent.count))
                    }
                    if (isSaved) _effect.send(SettingsEffect.ShowToast(context.getString(R.string.viewer_prefetch_updated)))
                }

                is SettingsIntent.ClearLocalDatabaseClicked -> {
                    _effect.send(
                        SettingsEffect.ShowConfirmationDialog(
                            title = context.getString(R.string.confirm_clear_database_title),
                            message = context.getString(R.string.confirm_clear_database_message),
                            confirmIntent = SettingsIntent.ConfirmClearLocalDatabase
                        )
                    )
                }

                is SettingsIntent.ConfirmClearLocalDatabase -> {
                    if (!claim(clearLibraryGuard, "Clear library") { it.copy(isClearingLibrary = true) }) return@launch
                    try {
                        clearLibraryUseCase()
                        TimberLogger.logI(
                            "SettingsViewModel",
                            "[Comiqueta][Settings] Database cleared by user confirmation"
                        )
                        _effect.send(SettingsEffect.ShowToast(context.getString(R.string.database_cleared)))
                    } finally {
                        release(clearLibraryGuard, "Clear library") { it.copy(isClearingLibrary = false) }
                    }
                }

                is SettingsIntent.RescanComicFoldersClicked -> {
                    _effect.send(
                        SettingsEffect.ShowConfirmationDialog(
                            title = context.getString(R.string.confirm_rescan_folders_title),
                            message = context.getString(R.string.confirm_rescan_folders_message),
                            confirmIntent = SettingsIntent.ConfirmRescanComicFolders
                        )
                    )
                }

                is SettingsIntent.ConfirmRescanComicFolders -> {
                    triggerGeneralScan()
                    TimberLogger.logI(
                        "SettingsViewModel",
                        "[Comiqueta][Settings] Folder rescan started by user confirmation"
                    )
                    _effect.send(SettingsEffect.ShowToast(context.getString(R.string.rescan_started)))
                }

                is SettingsIntent.UpdateWebtoonMode -> {
                    save("webtoon mode") { updateViewerPreferenceUseCase(ViewerPreferenceUpdate.WebtoonMode(intent.enabled)) }
                }

                is SettingsIntent.UpdateDoublePageView -> {
                    save("double page") { updateViewerPreferenceUseCase(ViewerPreferenceUpdate.DoublePageMode(intent.enabled)) }
                }

                is SettingsIntent.UpdatePageFlipSoundEnabled -> {
                    save("page flip sound") { updateViewerPreferenceUseCase(ViewerPreferenceUpdate.PageFlipSound(intent.enabled)) }
                }
            }
        }
    }

    /**
     * Saves one setting with [write], and answers whether it was saved. The screen follows the saved value, so a
     * switch that could not be saved goes back by itself, and the user is told.
     */
    private suspend fun save(setting: String, write: suspend () -> Unit): Boolean = try {
        write()
        TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] Saved: $setting")
        true
    } catch (cex: CancellationException) {
        throw cex
    } catch (ex: Exception) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] Could not be saved: $setting", ex)
        _effect.send(SettingsEffect.ShowToast(context.getString(R.string.error_updating_setting)))
        false
    }

    private fun refreshOsPermissionDisplayStatuses(activity: Activity) {
        val newStatuses = refreshPermissionDisplayStatusUseCase(activity)
        _uiState.update { currentState ->
            currentState.copy(permissionDisplayStatuses = newStatuses)
        }
    }

    private fun handleOsPermissionResults(
        results: Map<String, PermissionDisplayStatus>,
        activity: Activity
    ) {
        _uiState.update { currentState ->
            val refreshedStatuses = refreshPermissionDisplayStatusUseCase(activity)
            currentState.copy(permissionDisplayStatuses = refreshedStatuses)
        }
    }

    private suspend fun removeFolder(folderUri: Uri) {
        try {
            val success = removeMonitoredFolderUseCase(folderUri.toString())
            if (success) {
                TimberLogger.logD(
                    "SettingsViewModel",
                    "[Comiqueta][Settings] Successfully removed folder via UseCase: $folderUri"
                )
                _effect.send(
                    SettingsEffect.ShowToast(
                        context.getString(R.string.folder_access_removed, context.folderLabel(folderUri))
                    )
                )
            } else {
                TimberLogger.logW(
                    "SettingsViewModel",
                    "[Comiqueta][Settings] Failed to remove folder via UseCase: ${LogRedaction.uri(folderUri)}"
                )
                _effect.send(
                    SettingsEffect.ShowToast(
                        context.getString(R.string.folder_access_remove_failed, context.folderLabel(folderUri))
                    )
                )
            }
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(
                "SettingsViewModel",
                "[Comiqueta][Settings] Error removing folder ${LogRedaction.uri(folderUri)} via UseCase",
                ex
            )
            _effect.send(SettingsEffect.ShowToast(context.getString(R.string.error_removing_folder)))
        } finally {
            loadPersistedFolders()
        }
    }

    private suspend fun addFolder(uri: Uri) {
        try {
            val result = addMonitoredFolderUseCase(uri.toString())
            TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] add folder result=$result uri=${LogRedaction.uri(uri)}")
            val message = when (result) {
                AddFolderResult.ADDED -> context.getString(R.string.folder_added, context.folderLabel(uri))
                AddFolderResult.ALREADY_INCLUDED -> context.getString(CoreR.string.common_folder_already_included)
                AddFolderResult.REFUSED -> context.getString(R.string.folder_add_failed, context.folderLabel(uri))
            }
            _effect.send(SettingsEffect.ShowToast(message))
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] error adding folder uri=${LogRedaction.uri(uri)}", ex)
            _effect.send(SettingsEffect.ShowToast(context.getString(R.string.error_adding_folder)))
        } finally {
            loadPersistedFolders()
        }
    }

    /** Takes [guard] for [action] and raises its state flag, or logs the activation it drops (UI_RULES §19). */
    private fun claim(guard: ActionGuard, action: String, raise: (SettingsUIState) -> SettingsUIState): Boolean {
        if (!guard.claim()) {
            TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] $action blocked")
            return false
        }
        _uiState.update(raise)
        TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] $action claimed")
        return true
    }

    /**
     * Gives [guard] back and lowers its state flag. A guard nobody took is left alone: a folder can arrive with no Add
     * folder before it, when the picker answers a ViewModel recreated while the picker was open.
     */
    private fun release(guard: ActionGuard, action: String, lower: (SettingsUIState) -> SettingsUIState) {
        if (!guard.release()) return
        _uiState.update(lower)
        TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] $action released")
    }

    private fun triggerGeneralScan() {
        viewModelScope.launch {
            try {
                enqueueSafFolderScanWorkerUseCase.invoke(null)
                _effect.send(SettingsEffect.ShowToast(context.getString(R.string.general_scan_enqueued)))
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(tag ?: "SettingsViewModel", "[Comiqueta][Settings] Failed to enqueue general folder scan worker", ex)
                _effect.send(SettingsEffect.ShowToast(context.getString(R.string.error_starting_scan)))
            }
        }
    }
}
