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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
    private val stepPagesToPreload = Mutex()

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
                                readingDirection = preferences.readingDirection,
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
                showMessage(context.getString(R.string.error_loading_folders))
            }
        }
    }

    open fun processIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.Permission -> onPermissionIntent(intent)
                is SettingsIntent.Confirmation -> onConfirmationIntent(intent)
                is SettingsIntent.FolderPicker -> onFolderPickerIntent(intent)
                is SettingsIntent.ViewerPreference -> save(intent.toUpdate())
                is SettingsIntent.StepViewerPagesToPreload -> stepPagesToPreload.withLock {
                    // Taps queue here, each counting from what the one before it saved
                    val shown = _uiState.value.viewerPagesToPreloadAhead
                    val pages = (shown + intent.step).coerceIn(0, MAX_PRELOAD_PAGES)
                    if (pages != shown && save(ViewerPreferenceUpdate.PagesToPreloadAhead(pages))) {
                        _uiState.update { it.copy(viewerPagesToPreloadAhead = pages) }
                    }
                }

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
                showMessage(library.remove(confirmed.folder))
                loadPersistedFolders()
            }

            PendingConfirmation.RescanFolders -> showMessage(library.rescan())
            PendingConfirmation.ClearLibrary -> if (clearingLibrary.claim()) {
                try {
                    showMessage(library.clear())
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
                showMessage(library.add(intent.uri))
                loadPersistedFolders()
            } finally {
                addingFolder.release()
            }
        }
    }

    /**
     * Saves one setting. The screen follows the saved value, so a switch that could not be saved goes back by itself,
     * and the user is told. False when it could not be saved.
     */
    private suspend fun save(update: ViewerPreferenceUpdate): Boolean {
        // The slider already stands on the new level, so the state says it too: putting the old one back after a failed
        // save is then a change the slider follows.
        val savedVolume = _uiState.value.pageFlipSoundVolume
        if (update is ViewerPreferenceUpdate.PageFlipSoundVolume) {
            _uiState.update { it.copy(pageFlipSoundVolume = update.percent) }
        }
        return try {
            updateViewerPreferenceUseCase(update)
            TimberLogger.logI("SettingsViewModel", "[Comiqueta][Settings] Saved: $update")
            true
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE("SettingsViewModel", "[Comiqueta][Settings] Could not be saved: $update", ex)
            if (update is ViewerPreferenceUpdate.PageFlipSoundVolume) {
                _uiState.update { it.copy(pageFlipSoundVolume = savedVolume) }
            }
            showMessage(context.getString(R.string.error_updating_setting))
            false
        }
    }

    private suspend fun showMessage(message: String) = _effect.send(SettingsEffect.ShowMessage(message))
}

private fun SettingsIntent.ViewerPreference.toUpdate(): ViewerPreferenceUpdate = when (this) {
    is SettingsIntent.UpdateReadingMode -> ViewerPreferenceUpdate.Reading(mode)
    is SettingsIntent.UpdateReadingDirection -> ViewerPreferenceUpdate.Direction(direction)
    is SettingsIntent.UpdatePageFlipSoundEnabled -> ViewerPreferenceUpdate.PageFlipSound(enabled)
    is SettingsIntent.UpdatePageFlipSoundVolume -> ViewerPreferenceUpdate.PageFlipSoundVolume(percent)
    is SettingsIntent.UpdateEdgeMatching -> ViewerPreferenceUpdate.EdgeMatching(enabled)
}
