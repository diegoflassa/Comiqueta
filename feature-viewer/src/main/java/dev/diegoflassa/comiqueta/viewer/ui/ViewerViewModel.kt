package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import android.util.LruCache
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicCoverUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.data.ReplaceComicCoverUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ViewerViewModel @Inject constructor(
    private val getComicInfoUseCase: GetComicInfoUseCase,
    private val decodeComicPageUseCase: DecodeComicPageUseCase,
    private val getComicUseCase: GetComicUseCase,
    private val updateComicProgressUseCase: UpdateComicProgressUseCase,
    private val updateComicCoverUseCase: UpdateComicCoverUseCase,
    private val replaceComicCoverUseCase: ReplaceComicCoverUseCase,
    private val application: Application,
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewerUIState())
    val uiState: StateFlow<ViewerUIState> = _uiState.asStateFlow()

    private val _effect = Channel<ViewerEffect>(Channel.BUFFERED)
    val effect: Flow<ViewerEffect> = _effect.receiveAsFlow()

    private var comicPageIdentifiers: List<String> = emptyList()
    private var currentComicUri: Uri? = null
    private var currentComicFileType: ComicFileType? = null
    private var comicLoadJob: Job? = null

    private val pageBitmapCache: LruCache<Int, ImageBitmap> by lazy {
        val initialPreload = _pagesToPreloadLogic.value
            .coerceAtLeast(MIN_PRELOAD_COUNT_LOGIC)
            .coerceAtMost(MAX_SETTING_FOR_CACHE_INIT)
        val cacheSize = 1 + 2 * initialPreload
        LruCache(cacheSize.coerceAtLeast(1))
    }
    private val thumbnailBitmapCache: LruCache<Int, ImageBitmap> by lazy {
        LruCache(200)
    }
    private val pageLoadJobs = mutableMapOf<Int, Job>()

    // What a webtoon's list has on screen; in the other layouts that follows from the current page (pagesToKeep)
    private var webtoonPagesOnScreen: IntRange? = null
    private val thumbnailLoadJobs = mutableMapOf<Int, Job>()

    private val _pagesToPreloadLogic =
        MutableStateFlow(ViewerUIState.DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD)

    private val progressRecorder = ReadingProgressRecorder(viewModelScope, updateComicProgressUseCase)

    // One cover write at a time (UI_RULES §19): a second tap would race the first one's delete and save of the cover file.
    private val setAsCoverGuard = ActionGuard()

    companion object {
        internal const val TAG = "ViewerViewModel"
        private const val MIN_PRELOAD_COUNT_LOGIC = 0
        private const val MAX_PRELOAD_COUNT_LOGIC = 5
        private const val MAX_SETTING_FOR_CACHE_INIT = 10
    }

    init {
        viewModelScope.launch {
            val viewerPreferences = getViewerPreferencesUseCase()
            val viewerPagesToPreloadAheadFlow: Flow<Int> = viewerPreferences.map { it.pagesToPreloadAhead }

            val initialSettingValue = try {
                viewerPagesToPreloadAheadFlow.first()
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Failed to get initial preload count, using default.", ex)
                ViewerUIState.DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD
            }

            val initialLogicPreload = initialSettingValue
                .coerceAtLeast(MIN_PRELOAD_COUNT_LOGIC)
                .coerceAtMost(MAX_PRELOAD_COUNT_LOGIC)
            _pagesToPreloadLogic.value = initialLogicPreload
            _uiState.update {
                it.copy(
                    pagesToPreloadLogic = initialLogicPreload,
                    isLoadingPage = emptySet(),
                    isLoadingThumbnail = emptySet()
                )
            }
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] Initial logic preload count set to: $initialLogicPreload.")

            launch {
                viewerPreferences.collect { preferences ->
                    val isNewLayout = preferences.isWebtoonMode != uiState.value.isWebtoonMode ||
                        preferences.isDoublePageMode != uiState.value.isDoublePageMode
                    _uiState.update {
                        it.copy(
                            isMangaMode = preferences.isMangaMode,
                            isWebtoonMode = preferences.isWebtoonMode,
                            isDoublePageMode = preferences.isDoublePageMode,
                            isPageFlipSoundEnabled = preferences.isPageFlipSoundEnabled
                        )
                    }
                    // Another layout puts other pages on screen, and the comic may already be open
                    if (isNewLayout) loadPages()
                }
            }

            viewerPagesToPreloadAheadFlow
                .catch { e ->
                    FirebaseCrashlytics.getInstance().recordException(e)
                    TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error observing viewerPagesToPreloadAhead", e)
                    val safeDefault = ViewerUIState.DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD
                        .coerceAtLeast(MIN_PRELOAD_COUNT_LOGIC)
                        .coerceAtMost(MAX_PRELOAD_COUNT_LOGIC)
                    if (_pagesToPreloadLogic.value != safeDefault) {
                        _pagesToPreloadLogic.value = safeDefault
                        _uiState.update { it.copy(pagesToPreloadLogic = safeDefault) }
                        dispatchLoadPages(uiState.value.currentPage)
                    }
                }
                .collect { newSettingValue ->
                    val newLogicPreload = newSettingValue
                        .coerceAtLeast(MIN_PRELOAD_COUNT_LOGIC)
                        .coerceAtMost(MAX_PRELOAD_COUNT_LOGIC)
                    if (_pagesToPreloadLogic.value != newLogicPreload) {
                        TimberLogger.logI(
                            TAG,
                            "[Comiqueta][Viewer] Preload setting changed. Saved: $newSettingValue, Applied for Logic: $newLogicPreload"
                        )
                        _pagesToPreloadLogic.value = newLogicPreload
                        _uiState.update { it.copy(pagesToPreloadLogic = newLogicPreload) }
                        dispatchLoadPages(uiState.value.currentPage)
                    }
                }
        }
    }

    fun reduce(intent: ViewerIntent) {
        TimberLogger.logI(TAG, "[Comiqueta][Viewer] Reducing intent: ${intent.forLog()}")
        when (intent) {
            is ViewerIntent.LoadComic -> handleLoadComic(intent.uriString.toUri())
            is ViewerIntent.GoToPage -> dispatchLoadPages(intent.pageNumber)
            is ViewerIntent.NavigateNextPage -> uiState.value.turnPage(by = 1, ::dispatchLoadPages)
            is ViewerIntent.NavigatePreviousPage -> uiState.value.turnPage(by = -1, ::dispatchLoadPages)

            is ViewerIntent.UpdateZoom -> {
                _uiState.update {
                    it.copy(
                        zoomScale = intent.scale,
                        zoomOffsetX = intent.offsetX,
                        zoomOffsetY = intent.offsetY
                    )
                }
            }

            is ViewerIntent.ToggleUiVisibility -> _uiState.update { it.copy(isUiVisible = !it.isUiVisible) }
            is ViewerIntent.ErrorShown -> _uiState.update { it.copy(error = null) }
            is ViewerIntent.LoadThumbnail -> handleLoadThumbnail(intent.pageNumber)
            is ViewerIntent.SetAsCover -> handleSetAsCover()
            is ViewerIntent.ViewerClosed -> progressRecorder.cancelPending()
            is ViewerIntent.ReleaseComic -> decodeComicPageUseCase.releaseComic()
            is ViewerIntent.PagesOnScreen -> {
                webtoonPagesOnScreen = intent.pages
                loadPages()
            }
        }
    }

    private fun handleLoadThumbnail(pageIndex: Int) {
        if (uiState.value.loadedThumbnails.containsKey(pageIndex)) return
        if (uiState.value.isLoadingThumbnail.contains(pageIndex)) return
        if (thumbnailLoadJobs.containsKey(pageIndex)) return

        thumbnailLoadJobs[pageIndex] = viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoadingThumbnail = it.isLoadingThumbnail + pageIndex) }
                val bitmap = loadPageBitmapInternal(pageIndex, thumbnailWidth = 300)
                if (isActive && bitmap != null) {
                    thumbnailBitmapCache.put(pageIndex, bitmap)
                    _uiState.update { state ->
                        state.copy(
                            loadedThumbnails = state.loadedThumbnails + (pageIndex to bitmap),
                            isLoadingThumbnail = state.isLoadingThumbnail - pageIndex
                        )
                    }
                }
            } catch (cex: CancellationException) {
                // The viewer was left, or the thumbnail is no longer wanted: not a failure to report.
                throw cex
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error loading thumbnail for page $pageIndex", e)
            } finally {
                // Another comic's thumbnail may be loading under this number by now
                if (thumbnailLoadJobs.remove(pageIndex, coroutineContext.job)) {
                    _uiState.update { it.copy(isLoadingThumbnail = it.isLoadingThumbnail - pageIndex) }
                }
            }
        }
    }

    private fun handleSetAsCover() {
        val currentPage = uiState.value.currentPage
        val comicUri = currentComicUri ?: return
        val fileType = currentComicFileType ?: return
        val pageIdentifier = if (currentPage < comicPageIdentifiers.size) {
            comicPageIdentifiers[currentPage]
        } else {
            currentPage.toString()
        }
        if (!setAsCoverGuard.claim()) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] Set as cover blocked: a cover write is in flight")
            return
        }
        _uiState.update { it.copy(isSettingCover = true) }
        TimberLogger.logI(TAG, "[Comiqueta][Viewer] Set as cover claimed for page $currentPage")

        viewModelScope.launch {
            try {
                // We want a thumbnail size for the cover
                val bitmap = decodeComicPageUseCase(
                    pageIndex = currentPage,
                    pageIdentifier = pageIdentifier,
                    comicUri = comicUri,
                    fileType = fileType,
                    thumbnailWidth = ReplaceComicCoverUseCase.THUMBNAIL_WIDTH
                )?.asAndroidBitmap()

                val comic = bitmap?.let { getComicUseCase(comicUri.toString()) }
                val newCoverUri = if (bitmap != null && comic != null) {
                    replaceComicCoverUseCase(
                        oldCoverPath = comic.coverPath,
                        bitmap = bitmap,
                        title = comic.title ?: "custom_cover"
                    ) { newCover -> updateComicCoverUseCase(comicUri.toString(), newCover.toString()) }
                } else {
                    null
                }

                if (newCoverUri != null) {
                    TimberLogger.logI(TAG, "[Comiqueta][Viewer] Successfully set page $currentPage as cover for ${LogRedaction.text(comic?.title)}")
                    _effect.send(ViewerEffect.ShowMessage(application.getString(R.string.cover_updated_success)))
                } else {
                    val reason = coverFailureReason(isDecoded = bitmap != null, isInLibrary = comic != null)
                    TimberLogger.logW(TAG, "[Comiqueta][Viewer] Set as cover failed for page $currentPage: $reason")
                    _effect.send(ViewerEffect.ShowError(application.getString(R.string.cover_updated_error)))
                }
            } catch (cex: CancellationException) {
                // Leaving the viewer while the cover is written is not a failure: no report, no error message.
                throw cex
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error setting page as cover", e)
                _effect.send(ViewerEffect.ShowError(application.getString(R.string.cover_updated_error)))
            } finally {
                releaseSetAsCover()
            }
        }
    }

    /** Every way out of the cover write - saved, nothing to save, failed or cancelled - comes through here. */
    private fun releaseSetAsCover() {
        if (setAsCoverGuard.release()) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] Set as cover released")
        }
        _uiState.update { it.copy(isSettingCover = false) }
    }

    private fun handleLoadComic(uri: Uri) {
        if (currentComicUri == uri) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] LoadComic: comic already loaded, skipping uri=${LogRedaction.uri(uri)}")
            // The viewer reopened on the page it shows: that page's dwell starts again (KI-08).
            uiState.value.takeIf { it.pageCount > 0 }?.let { state ->
                progressRecorder.onPageShown(ReadingProgressRecorder.Position(uri.toString(), state.currentPage, state.pageCount))
            }
            return
        }
        // A large comic takes seconds to open, and the reader may have gone back and picked another meanwhile
        comicLoadJob?.cancelJob("Another comic was opened")
        progressRecorder.cancelPending()
        currentComicUri = uri
        comicPageIdentifiers = emptyList()
        webtoonPagesOnScreen = null
        (pageLoadJobs.values + thumbnailLoadJobs.values).forEach { it.cancelJob("New comic load requested") }
        pageLoadJobs.clear()
        thumbnailLoadJobs.clear()
        pageBitmapCache.evictAll()
        thumbnailBitmapCache.evictAll()
        _uiState.update { it.opening(uri, _pagesToPreloadLogic.value) }
        comicLoadJob = viewModelScope.launch {
            try {
                val comic = getComicUseCase(uri.toString())
                val initialPage = comic?.lastPageRead ?: 0

                val comicInfo = getComicInfoUseCase(uri)
                // The read cannot be interrupted: it may end, or fail, after the comic was replaced
                ensureActive()
                comicPageIdentifiers = comicInfo.pageIdentifiers
                currentComicFileType = comicInfo.fileType

                _uiState.update {
                    it.copy(
                        comicTitle = comicInfo.title,
                        comicPath = uri,
                        pageCount = comicInfo.pageCount,
                        fileType = comicInfo.fileType
                    )
                }

                if (comicInfo.pageCount > 0 && comicInfo.pageIdentifiers.isNotEmpty()) {
                    val target = initialPage.coerceIn(0, comicInfo.pageCount - 1)
                    dispatchLoadPages(target)
                } else {
                    TimberLogger.logW(TAG, "[Comiqueta][Viewer] LoadComic: Comic has no pages.")
                    reportNotOpened(R.string.viewer_error_empty_comic)
                }
            } catch (cex: CancellationException) {
                // The state is the next comic's by now, so it is left alone
                TimberLogger.logI(TAG, "[Comiqueta][Viewer] LoadComic (getComicInfo) cancelled: ${cex.message}")
                throw cex
            } catch (ex: Exception) {
                ensureActive()
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] LoadComic (getComicInfo): error loading comic uri=${LogRedaction.uri(uri)}", ex)
                reportNotOpened(R.string.viewer_error_open_comic)
            }
        }
    }

    /** Tells the reader why no comic is shown, and forgets it: opened again, it is read again. */
    private suspend fun reportNotOpened(@StringRes reason: Int) {
        currentComicUri = null
        val message = application.getString(reason)
        _uiState.update { it.copy(error = message, comicPath = Uri.EMPTY) }
        _effect.send(ViewerEffect.ShowError(message))
    }

    private fun dispatchLoadPages(targetPageIndex: Int) {
        if (currentComicUri == null || currentComicFileType == null || comicPageIdentifiers.isEmpty()) {
            TimberLogger.logW(
                TAG,
                "[Comiqueta][Viewer] dispatchLoadPages: Comic data not ready for page $targetPageIndex."
            )
            if (uiState.value.pageCount == 0) {
                _uiState.update { it.copy(error = application.getString(R.string.viewer_error_open_comic)) }
            }
            return
        }
        val pageCount = uiState.value.pageCount
        if (targetPageIndex !in 0..<pageCount) {
            TimberLogger.logW(
                TAG,
                "[Comiqueta][Viewer] dispatchLoadPages: Invalid targetPageIndex $targetPageIndex for pageCount $pageCount"
            )
            viewModelScope.launch { _effect.send(ViewerEffect.ShowError(application.getString(R.string.viewer_error_page_unavailable))) }
            return
        }

        loadPages(targetPageIndex)

        // Saved once the reader has stayed on this page (KI-08)
        currentComicUri?.let { uri ->
            progressRecorder.onPageShown(ReadingProgressRecorder.Position(uri.toString(), targetPageIndex, pageCount))
        }
    }

    /**
     * Makes [targetPageIndex] the current page, keeps the decoded pages it calls for and decodes the missing ones. Called
     * without a page when only what is on screen changed: nothing is then recorded as shown. Does nothing before a
     * comic is open.
     */
    private fun loadPages(targetPageIndex: Int = uiState.value.currentPage) {
        if (comicPageIdentifiers.isEmpty() || uiState.value.pageCount == 0) return
        val relevantPageIndices =
            pagesToKeep(uiState.value, targetPageIndex, webtoonPagesOnScreen, _pagesToPreloadLogic.value)

        // Cancel jobs for pages no longer relevant
        val jobsToCancel = pageLoadJobs.filterKeys { !relevantPageIndices.contains(it) }
        jobsToCancel.forEach { (idx, job) ->
            job.cancelJob("Page $idx no longer relevant for target $targetPageIndex")
            pageLoadJobs.remove(idx)
        }

        val newLoadedPagesFromCache = mutableMapOf<Int, ImageBitmap>()
        val pagesThatNeedNewLoadJob = mutableSetOf<Int>()
        val activeRelevantLoadJobIndices = mutableSetOf<Int>()

        relevantPageIndices.forEach { idx ->
            // A page already in the state stays even if the cache dropped it: decoded again it would be a placeholder
            // for a moment, and move a webtoon's list
            (pageBitmapCache.get(idx) ?: uiState.value.loadedPages[idx])?.let {
                newLoadedPagesFromCache[idx] = it
            } ?: run {
                if (pageLoadJobs[idx]?.isActive == true) {
                    activeRelevantLoadJobIndices.add(idx)
                } else {
                    pagesThatNeedNewLoadJob.add(idx)
                }
            }
        }

        _uiState.update { currentState ->
            val finalLoadedPages = mutableMapOf<Int, ImageBitmap?>()
            val finalIsLoadingPage = mutableSetOf<Int>()

            relevantPageIndices.forEach { idx ->
                if (newLoadedPagesFromCache.containsKey(idx)) {
                    finalLoadedPages[idx] = newLoadedPagesFromCache[idx]
                } else if (pagesThatNeedNewLoadJob.contains(idx) || activeRelevantLoadJobIndices.contains(
                        idx
                    )
                ) {
                    finalIsLoadingPage.add(idx)
                }
            }
            currentState.copy(
                currentPage = targetPageIndex,
                loadedPages = finalLoadedPages,
                isLoadingPage = finalIsLoadingPage,
                error = null
            )
        }

        pagesThatNeedNewLoadJob.forEach { pageToLoadIdx ->
            pageLoadJobs[pageToLoadIdx] = viewModelScope.launch {
                try {
                    val bitmap = loadPageBitmapInternal(pageToLoadIdx)
                    if (isActive && bitmap != null) {
                        _uiState.update { state ->
                            val stillRelevant = pageToLoadIdx in
                                pagesToKeep(state, state.currentPage, webtoonPagesOnScreen, state.pagesToPreloadLogic)
                            if (stillRelevant) {
                                state.copy(
                                    loadedPages = state.loadedPages + (pageToLoadIdx to bitmap),
                                    isLoadingPage = state.isLoadingPage - pageToLoadIdx
                                )
                            } else {
                                state.copy(isLoadingPage = state.isLoadingPage - pageToLoadIdx)
                            }
                        }
                    } else if (isActive && bitmap == null) {
                        _uiState.update { it.copy(isLoadingPage = it.isLoadingPage - pageToLoadIdx) }
                    }
                } catch (cex: CancellationException) {
                    TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error loading page $pageToLoadIdx", cex)
                } catch (ex: Exception) {
                    FirebaseCrashlytics.getInstance().recordException(ex)
                    TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error loading page $pageToLoadIdx", ex)
                } finally {
                    if (isActive) {
                        _uiState.update { it.copy(isLoadingPage = it.isLoadingPage - pageToLoadIdx) }
                    }
                    pageLoadJobs.remove(pageToLoadIdx, coroutineContext.job)
                }
            }
        }
    }

    private suspend fun loadPageBitmapInternal(pageIndex: Int, thumbnailWidth: Int? = null): ImageBitmap? {
        val localCurrentComicUri = currentComicUri
        val localCurrentComicFileType = currentComicFileType
        if (localCurrentComicUri == null || localCurrentComicFileType == null) {
            throw IllegalStateException("Comic data (URI or FileType) not ready for page $pageIndex")
        }
        if (comicPageIdentifiers.isEmpty() || pageIndex < 0 || pageIndex >= comicPageIdentifiers.size) {
            throw IndexOutOfBoundsException("Page index $pageIndex out of bounds for ${comicPageIdentifiers.size} pages")
        }

        if (thumbnailWidth == null) {
            pageBitmapCache.get(pageIndex)?.let { return it }
        } else {
            thumbnailBitmapCache.get(pageIndex)?.let { return it }
        }

        val pageIdentifier = comicPageIdentifiers[pageIndex]
        return try {
            val bitmap = decodeComicPageUseCase(
                pageIndex,
                pageIdentifier,
                localCurrentComicUri,
                localCurrentComicFileType,
                thumbnailWidth
            )
            bitmap?.also {
                if (thumbnailWidth == null) {
                    pageBitmapCache.put(pageIndex, it)
                } else {
                    thumbnailBitmapCache.put(pageIndex, it)
                }
            }
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error during decodeComicPage for $pageIndex", ex)
            throw ex
        }
    }

    override fun onCleared() {
        TimberLogger.logI(TAG, "[Comiqueta][Viewer] ViewModel cleared. Cancelling all page load jobs.")
        pageLoadJobs.values.forEach { it.cancelJob("ViewModel cleared") }
        pageLoadJobs.clear()
        decodeComicPageUseCase.releaseComic()
    }
}

private fun Job.cancelJob(message: String) {
    try {
        if (this.isActive) this.cancel(CancellationException(message))
    } catch (ex: Exception) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE(
            ViewerViewModel.TAG,
            "[Comiqueta][Viewer] Exception during job cancellation: $message - ${ex.message}",
            ex
        )
    }
}

/** Every other intent carries page numbers, zoom or nothing: only [ViewerIntent.LoadComic] names a comic. */
private fun ViewerIntent.forLog(): Any =
    if (this is ViewerIntent.LoadComic) "LoadComic(${LogRedaction.uri(uriString.toUri())})" else this

/** The state a comic starts from: the reader's settings stay, and nothing of the comic shown before does. */
private fun ViewerUIState.opening(uri: Uri, pagesToPreload: Int) = copy(
    comicTitle = "",
    comicPath = uri,
    loadedPages = emptyMap(),
    currentPage = 0,
    pageCount = 0,
    fileType = null,
    isLoadingPage = emptySet(),
    loadedThumbnails = emptyMap(),
    isLoadingThumbnail = emptySet(),
    error = null,
    pagesToPreloadLogic = pagesToPreload,
    zoomScale = 1f,
    zoomOffsetX = 0f,
    zoomOffsetY = 0f,
)

/** Hands [show] the page to turn to, or nothing at either end of the comic. */
private fun ViewerUIState.turnPage(by: Int, show: (Int) -> Unit) {
    val page = currentPage + by
    if (page in 0 until pageCount) show(page)
}

/** Why "Set as cover" left the cover as it was, for the log. */
private fun coverFailureReason(isDecoded: Boolean, isInLibrary: Boolean) = when {
    !isDecoded -> "the page could not be decoded"
    !isInLibrary -> "the comic is not in the library"
    else -> "the cover file could not be written"
}
