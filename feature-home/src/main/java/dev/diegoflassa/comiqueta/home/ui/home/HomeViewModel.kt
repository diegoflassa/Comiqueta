package dev.diegoflassa.comiqueta.home.ui.home

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.config.Config
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.domain.usecase.GetPaginatedComicsUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.LoadCategoriesUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.PaginatedComicsParams
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val applicationContext: Application,
    private val config: Config,
    private val getPaginatedComicsUseCase: GetPaginatedComicsUseCase,
    private val loadCategoriesUseCase: LoadCategoriesUseCase,
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase,
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase,
    private val observeLibraryScanUseCase: IObserveLibraryScanUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "HomeViewModel"
    }

    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    /** The AdMob unit of Home's banner, so the screen never holds the data layer's [Config]. */
    val bannerAdUnitId: String get() = config.addBannerId

    // ... (rest of init block if any, truncated in diff but logical content remains same)

    // ...

    private val _comicsFlow = MutableStateFlow<PagingData<Comic>>(PagingData.empty())
    val comicsFlow = _comicsFlow.asStateFlow()

    private val _latestComicsFlow = MutableStateFlow<PagingData<Comic>>(PagingData.empty())
    val latestComicsFlow = _latestComicsFlow.asStateFlow()

    private val _favoriteComicsFlow = MutableStateFlow<PagingData<Comic>>(PagingData.empty())
    val favoriteComicsFlow = _favoriteComicsFlow.asStateFlow()

    private var lastRetryAction: (() -> Unit)? = null

    private var comicsLoadJob: Job? = null

    private val addFolderGuard = ActionGuard()

    init {
        observeSearchField()
        loadCategories()
        viewModelScope.observeHomeScan(
            libraryScan = observeLibraryScanUseCase(),
            applicationContext = applicationContext,
            uiState = _uiState,
            loadPaginatedComics = { loadPaginatedComics() },
        )
    }

    private fun hasGeneralStoragePermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES // Or READ_MEDIA_VIDEO / READ_MEDIA_AUDIO as needed
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(
            applicationContext,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun reduce(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                is HomeIntent.LoadComics -> {
                    loadPaginatedComics()
                }

                is HomeIntent.NavigateTo -> _effect.send(HomeEffect.NavigateTo(intent.screen))

                is HomeIntent.SearchComics -> {
                    val currentQuery = _uiState.value.searchQuery
                    if (currentQuery != intent.query) {
                        _uiState.update { it.copy(searchQuery = intent.query) }
                        loadPaginatedComics(
                            categoryId = _uiState.value.selectedCategory?.id,
                            flags = _uiState.value.flags
                        )
                    }
                }

                is HomeIntent.SetComicFilters -> {
                    _uiState.update { it.copy(flags = intent.flags) }
                    loadPaginatedComics(flags = _uiState.value.flags)
                }

                is HomeIntent.ToggleFlag -> {
                    _uiState.update { currentState ->
                        val newFlags = if (currentState.flags.contains(intent.flag)) {
                            currentState.flags - intent.flag
                        } else {
                            currentState.flags + intent.flag
                        }
                        currentState.copy(flags = newFlags)
                    }
                    loadPaginatedComics(flags = _uiState.value.flags)
                }

                is HomeIntent.AddFlag -> {
                    if (intent.clearAndSet) {
                        _uiState.update { it.copy(flags = setOf(intent.flag)) }
                    } else {
                        _uiState.update { it.copy(flags = it.flags + intent.flag) }
                    }
                    loadPaginatedComics(flags = _uiState.value.flags)
                }

                is HomeIntent.RemoveFlag -> {
                    _uiState.update { it.copy(flags = it.flags - intent.flag) }
                    loadPaginatedComics(flags = _uiState.value.flags)
                }

                is HomeIntent.ShowAllComics -> {
                    clearSearchField()
                    _uiState.update {
                        it.copy(
                            flags = emptySet(),
                            selectedCategory = null,
                            currentBottomNavItem = BottomNavItems.HOME,
                            searchQuery = ""
                        )
                    }
                    loadPaginatedComics(flags = emptySet(), categoryId = null, searchQuery = "")
                }

                is HomeIntent.ShowFavoriteComics -> {
                    clearSearchField()
                    _uiState.update {
                        it.copy(
                            flags = setOf(ComicFlags.FAVORITE),
                            selectedCategory = null,
                            currentBottomNavItem = BottomNavItems.FAVORITES,
                            searchQuery = ""
                        )
                    }
                    loadPaginatedComics(
                        flags = setOf(ComicFlags.FAVORITE),
                        categoryId = null,
                        searchQuery = ""
                    )
                }

                is HomeIntent.ShowNewComics -> {
                    clearSearchField()
                    _uiState.update {
                        it.copy(
                            flags = setOf(ComicFlags.NEW),
                            selectedCategory = null,
                            currentBottomNavItem = BottomNavItems.BOOKMARKS,
                            searchQuery = ""
                        )
                    }
                    loadPaginatedComics(
                        flags = setOf(ComicFlags.NEW),
                        categoryId = null,
                        searchQuery = ""
                    )
                }

                is HomeIntent.ShowReadComics -> {
                    clearSearchField()
                    _uiState.update {
                        it.copy(
                            flags = setOf(ComicFlags.READ),
                            selectedCategory = null,
                            currentBottomNavItem = BottomNavItems.CATALOG,
                            searchQuery = ""
                        )
                    }
                    loadPaginatedComics(
                        flags = setOf(ComicFlags.READ),
                        categoryId = null,
                        searchQuery = ""
                    )
                }

                is HomeIntent.ViewModeChanged -> {
                    _uiState.update { it.copy(viewMode = intent.viewMode) }
                }

                is HomeIntent.CategorySelected -> {
                    clearSearchField()
                    _uiState.update {
                        it.copy(
                            selectedCategory = intent.category,
                            flags = emptySet(),
                            searchQuery = ""
                        )
                    }
                    loadPaginatedComics(
                        categoryId = intent.category?.id,
                        flags = _uiState.value.flags,
                        searchQuery = _uiState.value.searchQuery
                    )
                }

                is HomeIntent.ComicSelected -> {
                    _effect.send(HomeEffect.NavigateToComicDetail(intent.comic?.filePath?.let { it.toUri() }))
                }

                is HomeIntent.ClearSearch -> {
                    clearSearchField()
                    if (_uiState.value.searchQuery.isNotEmpty()) {
                        _uiState.update { it.copy(searchQuery = "") }
                        loadPaginatedComics()
                    }
                }

                is HomeIntent.RequestStoragePermission -> {
                    TimberLogger.logD(TAG, "[Comiqueta][Home] Intent: RequestStoragePermission received.")
                    _effect.send(HomeEffect.RequestGeneralStoragePermission)
                }

                is HomeIntent.ScanComicsFolders -> {
                    triggerGeneralScan()
                }

                is HomeIntent.AddFolderClicked -> {
                    TimberLogger.logD(TAG, "[Comiqueta][Home] Intent: AddFolderClicked received.")
                    if (!addFolderGuard.claim()) {
                        TimberLogger.logI(TAG, "[Comiqueta][Home] Add folder blocked")
                        return@launch
                    }
                    _uiState.update { it.copy(isAddFolderInFlight = true) }
                    TimberLogger.logI(TAG, "[Comiqueta][Home] Add folder claimed")
                    if (!hasGeneralStoragePermission()) {
                        _effect.send(
                            HomeEffect.ShowToast(
                                applicationContext.getString(
                                    R.string.storage_permission_needed_add_folders
                                )
                            )
                        )
                        _effect.send(HomeEffect.RequestGeneralStoragePermission)
                        return@launch
                    }
                    _effect.send(HomeEffect.OpenFolderPicker)
                }

                is HomeIntent.FolderPickerCancelled -> {
                    releaseAddFolder()
                }

                is HomeIntent.CheckInitialFolderPermission -> {
                    TimberLogger.logD(TAG, "[Comiqueta][Home] Intent: CheckInitialFolderPermission received.")
                    val isGranted = hasGeneralStoragePermission()
                    _uiState.update { it.copy(generalStoragePermissionGranted = isGranted) }
                    if (!isGranted) {
                        TimberLogger.logI(TAG, "[Comiqueta][Home] Initial storage permission check: NOT granted.")
                        _effect.send(
                            HomeEffect.ShowToast(
                                applicationContext.getString(R.string.storage_permission_recommended)
                            )
                        )
                    } else {
                        TimberLogger.logI(TAG, "[Comiqueta][Home] Initial storage permission check: GRANTED.")
                    }
                }

                is HomeIntent.FlagSelected -> {
                    TimberLogger.logD(
                        TAG,
                        "[Comiqueta][Home] Intent: FlagSelected received with flag: ${intent.flag}"
                    )
                    _uiState.update { currentState ->
                        currentState.copy(flags = setOf(intent.flag))
                    }
                    loadPaginatedComics(flags = _uiState.value.flags)
                }

                is HomeIntent.FolderPermissionResult -> {
                    TimberLogger.logD(
                        TAG,
                        "[Comiqueta][Home] Intent: FolderPermissionResult received. Granted: ${intent.isGranted}"
                    )
                    _uiState.update { it.copy(generalStoragePermissionGranted = intent.isGranted) }
                    if (intent.isGranted) {
                        _effect.send(
                            HomeEffect.ShowToast(
                                applicationContext.getString(R.string.storage_permission_granted)
                            )
                        )
                        _effect.send(HomeEffect.OpenFolderPicker)
                    } else {
                        _effect.send(
                            HomeEffect.ShowToast(
                                applicationContext.getString(R.string.storage_permission_denied_limited)
                            )
                        )
                        releaseAddFolder()
                    }
                }
                is HomeIntent.FolderSelected -> {
                    try {
                        handleFolderSelected(intent.uri)
                    } finally {
                        releaseAddFolder()
                    }
                }

                is HomeIntent.RetryLoadComics -> {
                    lastRetryAction?.invoke()
                }

                is HomeIntent.ToggleScanProgressMinimization -> {
                    _uiState.update { it.copy(isScanProgressMinimized = !it.isScanProgressMinimized) }
                }

                is HomeIntent.DismissScanResult -> {
                    _uiState.update { it.copy(scanFinished = false, scanResultMessage = null) }
                }
            }
        }
    }

    private fun loadPaginatedComics(
        categoryId: Long? = _uiState.value.selectedCategory?.id,
        flags: Set<ComicFlags> = _uiState.value.flags,
        searchQuery: String? = _uiState.value.searchQuery
    ) {
        lastRetryAction = { loadPaginatedComics(categoryId, flags, searchQuery) }
        // A reload replaces the previous queries. Left running, every change to the library made the old filter's
        // collectors emit as well, and whichever wrote last decided what the grid showed.
        comicsLoadJob?.cancel()
        comicsLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val sanitizedCategory =
                    if (categoryId == Category.ALL_ID) {
                        null
                    } else {
                        categoryId
                    }

                launch {
                    collectComics(
                        this,
                        PaginatedComicsParams(categoryId = sanitizedCategory, flags = flags, searchQuery = searchQuery),
                        _comicsFlow,
                        R.string.error_loading_comics_message
                    )
                }
                launch {
                    collectComics(
                        this,
                        PaginatedComicsParams(flags = setOf(ComicFlags.NEW)),
                        _latestComicsFlow,
                        R.string.error_loading_latest_comics_message
                    )
                }
                launch {
                    collectComics(
                        this,
                        PaginatedComicsParams(flags = setOf(ComicFlags.FAVORITE)),
                        _favoriteComicsFlow,
                        R.string.error_loading_favorite_comics_message
                    )
                }
            } catch (ce: CancellationException) {
                TimberLogger.logD(TAG, "[Comiqueta][Home] Comics loading cancelled", ce)
                _uiState.update { it.copy(isLoading = false) }
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Home] Unexpected error during combined comics loading", ex)
                val msg = applicationContext.getString(R.string.error_unexpected_message, ex.message)
                _uiState.update { it.copy(error = msg, isLoading = false) }
                _effect.send(
                    HomeEffect.ShowErrorWithRetry(msg) {
                        reduce(HomeIntent.RetryLoadComics)
                    }
                )
                _comicsFlow.value = PagingData.empty()
                _latestComicsFlow.value = PagingData.empty()
                _favoriteComicsFlow.value = PagingData.empty()
            } finally {
                if (_uiState.value.isLoading) {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    /**
     * Collects one query into [target] until the load that started it is replaced. The paging cache lives in
     * [loadScope], the load's own scope, so cancelling the load also lets go of the query. That cancellation is a
     * reload or the screen going away, never a failure: it is rethrown, not reported.
     */
    private suspend fun collectComics(
        loadScope: CoroutineScope,
        params: PaginatedComicsParams,
        target: MutableStateFlow<PagingData<Comic>>,
        @StringRes errorMessage: Int
    ) {
        runCatching {
            getPaginatedComicsUseCase(params)
                .cachedIn(loadScope)
                .catch { e ->
                    reportComicsLoadFailure(e, errorMessage)
                    emit(PagingData.empty())
                }
                .collectLatest { target.value = it }
        }.onFailure { e ->
            if (e is CancellationException) throw e
            reportComicsLoadFailure(e, errorMessage)
        }
    }

    private suspend fun reportComicsLoadFailure(error: Throwable, @StringRes errorMessage: Int) {
        FirebaseCrashlytics.getInstance().recordException(error)
        val msg = applicationContext.getString(errorMessage, error.message)
        TimberLogger.logE(TAG, "[Comiqueta][Home] $msg", error)
        _effect.send(HomeEffect.ShowToast(msg))
    }

    /** What is typed in the search box is what the library searches for. */
    private fun observeSearchField() {
        viewModelScope.launch {
            snapshotFlow { _uiState.value.searchField.text.toString() }
                .collect { reduce(HomeIntent.SearchComics(it)) }
        }
    }

    /** Empties the search box; the caller sets the query it leaves behind, in the same step. */
    private fun clearSearchField() {
        _uiState.value.searchField.clearText()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            loadCategoriesUseCase()
                .catch { e ->
                    FirebaseCrashlytics.getInstance().recordException(e)
                    val msg = applicationContext.getString(
                        R.string.error_loading_categories_message,
                        e.message
                    )
                    TimberLogger.logE(TAG, "[Comiqueta][Home] $msg", e)
                    _effect.send(HomeEffect.ShowToast(msg))
                    _uiState.update {
                        it.copy(
                            error = applicationContext.getString(
                                R.string.failed_load_categories,
                                e.message
                            )
                        )
                    }
                }
                .collectLatest { fetchedCategories ->
                    _uiState.update { it.copy(categories = ImmutableList(fetchedCategories)) }
                }
        }
    }

    private suspend fun handleFolderSelected(uri: Uri) {
        TimberLogger.logD(
            "HomeViewModel",
            "[Comiqueta][Home] Folder selected, keeping its access: $uri"
        )
        val success = addMonitoredFolderUseCase(uri.toString())
        if (success) {
            _effect.send(
                HomeEffect.ShowToast(
                    applicationContext.getString(
                        R.string.background_scan_started,
                        uri
                    )
                )
            )
            triggerGeneralScan()
        } else {
            _effect.send(
                HomeEffect.ShowToast(
                    applicationContext.getString(R.string.failed_secure_access_folder)
                )
            )
        }
    }

    private fun triggerGeneralScan() {
        viewModelScope.launch {
            try {
                enqueueSafFolderScanWorkerUseCase.invoke(null)
                _uiState.update { it.copy(scanFinished = false, scanResultMessage = null) }
                _effect.send(
                    HomeEffect.ShowToast(
                        applicationContext.getString(R.string.general_scan_enqueued)
                    )
                )
                // observeScanWorker() is already running from init and observing by tag
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Home] Failed to enqueue general folder scan worker", ex)
                _effect.send(
                    HomeEffect.ShowToast(
                        applicationContext.getString(
                            R.string.error_starting_scan,
                            ex.message
                        )
                    )
                )
            }
        }
    }

    private fun releaseAddFolder() {
        addFolderGuard.release()
        _uiState.update { it.copy(isAddFolderInFlight = false) }
        TimberLogger.logI(TAG, "[Comiqueta][Home] Add folder released")
    }
}
