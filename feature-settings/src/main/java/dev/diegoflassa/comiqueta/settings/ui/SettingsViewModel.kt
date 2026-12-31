package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.permission.SettingsPermissions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val library: SettingsLibraryActions,
    private val permissions: SettingsPermissions,
    getViewerPreferencesUseCase: GetViewerPreferencesUseCase,
    private val updateViewerPreferenceUseCase: UpdateViewerPreferenceUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val savedState = SettingsSavedState(savedStateHandle)
    private val _uiState =
        MutableStateFlow(SettingsUIState(isLoading = true, pendingConfirmation = savedState.pendingConfirmation))
    open val uiState: StateFlow<SettingsUIState> = _uiState.asStateFlow()

    private val _effect = Channel<SettingsEffect>(Channel.BUFFERED)
    open val effect: Flow<SettingsEffect> = _effect.receiveAsFlow()

    private val viewerPreferences = getViewerPreferencesUseCase()
    private val confirmations = ConfirmationHolder(savedState, _uiState)

    // UI_RULES §19: a guard for each action that takes time to reach its outcome, mirrored into the state flag its
    // control reads `enabled` from. Removing a folder and a rescan have none - each returns at once, without
    // suspending, so a guard would be given back before a second tap could reach it. Their confirmation holds them
    // instead: the first Confirm takes the pending question, and a second one finds none.
    private val addingFolder = GuardedFlag("Add folder", _uiState) { copy(isAddFolderInFlight = it) }
    private val clearingLibrary = GuardedFlag("Clear library", _uiState) { copy(isClearingLibrary = it) }

    init {
        processIntent(SettingsIntent.LoadInitialData)
        // Initial permission status setup
        val initialStatuses = permissions.initialStatuses(savedState.refusedPermissions)
        _uiState.update { it.copy(permissionDisplayStatuses = initialStatuses) }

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
                viewerPreferences
                    .catch { e ->
                        FirebaseCrashlytics.getInstance().recordException(e)
                        TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] Error observing the reading preferences", e)
                    }
                    .collect { preferences ->
                        _uiState.update {
                            it.copy(
                                readingMode = preferences.readingMode,
                                isPageFlipSoundEnabled = preferences.isPageFlipSoundEnabled,
                                pageFlipSoundVolume = preferences.pageFlipSoundVolume,
                                isEdgeMatchingEnabled = preferences.isEdgeMatchingEnabled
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
                val folders = library.folders()
                _uiState.update { it.copy(comicsFolders = folders, isLoading = false) }
                confirmations.dropIfFolderGone(folders)
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] Error loading persisted folders", ex)
                _uiState.update { it.copy(isLoading = false) }
                showToast(context.getString(R.string.error_loading_folders))
            }
        }
    }

    open fun processIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.Permission -> onPermissionIntent(intent)
                is SettingsIntent.Confirmation -> onConfirmationIntent(intent)
                is SettingsIntent.FolderPicker -> onFolderPickerIntent(intent)
                is SettingsIntent.ViewerPreference -> savePreference(intent)
                // Preload pages setting is already being observed from init
                is SettingsIntent.LoadInitialData -> loadPersistedFolders()
                is SettingsIntent.OpenAppSettingsClicked -> _effect.send(SettingsEffect.NavigateToAppSettingsScreen)
                is SettingsIntent.OpenFolder -> _effect.send(SettingsEffect.LaunchViewFolderIntent(intent.uri))
                is SettingsIntent.NavigateToCategoriesClicked -> _effect.send(SettingsEffect.NavigateToCategoriesScreen)
            }
        }
    }

    private suspend fun onPermissionIntent(intent: SettingsIntent.Permission) {
        when (intent) {
            is SettingsIntent.RefreshPermissionStatuses -> refreshPermissionStatuses(intent.activity)
            is SettingsIntent.RequestPermission ->
                _effect.send(SettingsEffect.LaunchPermissionRequest(listOf(intent.permission)))

            is SettingsIntent.PermissionResults -> {
                savedState.refusedPermissions =
                    permissions.refusedAfter(savedState.refusedPermissions, intent.results)
                refreshPermissionStatuses(intent.activity)
            }
        }
    }

    private fun refreshPermissionStatuses(activity: Activity) {
        val statuses = permissions.statuses(activity, savedState.refusedPermissions)
        // A refusal Android no longer holds to, after a grant in system settings, is forgotten.
        savedState.refusedPermissions = statuses.filterValues { it.isRefusedForGood }.keys
        _uiState.update { it.copy(permissionDisplayStatuses = statuses) }
    }

    private suspend fun onConfirmationIntent(intent: SettingsIntent.Confirmation) {
        when (intent) {
            is SettingsIntent.RemoveFolderClicked ->
                confirmations.ask(PendingConfirmation.RemoveFolder(intent.folderUri))

            is SettingsIntent.ClearLocalDatabaseClicked -> confirmations.ask(PendingConfirmation.ClearLibrary)
            is SettingsIntent.RescanComicFoldersClicked -> confirmations.ask(PendingConfirmation.RescanFolders)
            is SettingsIntent.DismissConfirmation -> confirmations.dismiss()
            is SettingsIntent.ConfirmPending -> confirmPending()
        }
    }

    private suspend fun confirmPending() {
        when (val confirmed = confirmations.confirm() ?: return) {
            is PendingConfirmation.RemoveFolder -> {
                showToast(library.remove(confirmed.folder))
                loadPersistedFolders()
            }

            PendingConfirmation.RescanFolders -> showToast(library.rescan())
            PendingConfirmation.ClearLibrary -> if (clearingLibrary.claim()) {
                try {
                    showToast(library.clear())
                } finally {
                    clearingLibrary.release()
                }
            }
        }
    }

    private suspend fun onFolderPickerIntent(intent: SettingsIntent.FolderPicker) {
        when (intent) {
            // Held from here until the picker answers: a folder picked, or FolderPickerCancelled.
            is SettingsIntent.AddFolderClicked ->
                if (addingFolder.claim()) _effect.send(SettingsEffect.LaunchFolderPicker)

            is SettingsIntent.FolderPickerCancelled -> addingFolder.release()
            is SettingsIntent.FolderSelected -> try {
                showToast(library.add(intent.uri))
                loadPersistedFolders()
            } finally {
                addingFolder.release()
            }
        }
    }

    /**
     * Saves the one setting [intent] changes. The screen follows the saved value, so a switch that could not be saved
     * goes back by itself, and the user is told.
     */
    private suspend fun savePreference(intent: SettingsIntent.ViewerPreference) {
        val (setting, update) = when (intent) {
            is SettingsIntent.UpdateViewerPagesToPreloadAhead ->
                "pages to preload" to ViewerPreferenceUpdate.PagesToPreloadAhead(intent.count)

            is SettingsIntent.UpdateReadingMode ->
                "reading mode ${intent.mode}" to ViewerPreferenceUpdate.Reading(intent.mode)

            is SettingsIntent.UpdatePageFlipSoundEnabled ->
                "page flip sound" to ViewerPreferenceUpdate.PageFlipSound(intent.enabled)

            is SettingsIntent.UpdatePageFlipSoundVolume ->
                "page flip sound volume ${intent.percent}" to ViewerPreferenceUpdate.PageFlipSoundVolume(intent.percent)

            is SettingsIntent.UpdateEdgeMatching ->
                "edge matching" to ViewerPreferenceUpdate.EdgeMatching(intent.enabled)
        }
        // The slider already stands on the new level, so the state says it too: putting the old one back after a failed
        // save is then a change the slider follows.
        val savedVolume = _uiState.value.pageFlipSoundVolume
        if (intent is SettingsIntent.UpdatePageFlipSoundVolume) {
            _uiState.update { it.copy(pageFlipSoundVolume = intent.percent) }
        }
        try {
            updateViewerPreferenceUseCase(update)
            TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] Saved: $setting")
            if (intent is SettingsIntent.UpdateViewerPagesToPreloadAhead) {
                showToast(context.getString(R.string.viewer_prefetch_updated))
            }
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] Could not be saved: $setting", ex)
            if (intent is SettingsIntent.UpdatePageFlipSoundVolume) {
                _uiState.update { it.copy(pageFlipSoundVolume = savedVolume) }
            }
            showToast(context.getString(R.string.error_updating_setting))
        }
    }

    private suspend fun showToast(message: String) = _effect.send(SettingsEffect.ShowToast(message))
}
