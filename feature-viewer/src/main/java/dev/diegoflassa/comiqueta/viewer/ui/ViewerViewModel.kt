package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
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

    // Set when a comic opens, and spent by the first page turn or by a tap that moves the bars
    private var hideBarsOnTurn = false

    // The comic that did not open, for RetryOpen
    private var comicNotOpened: Uri? = null

    // The opening of the viewer the comic is shown in, or null while none is: then no image is kept or decoded
    private var shownOn: String? = null
    private val comicOnScreen: Uri? get() = currentComicUri.takeIf { shownOn != null }
    private var isInBackground = false

    private val pageLoadJobs = mutableMapOf<Int, Job>()

    // What a webtoon's list has on screen; in the other layouts that follows from the current page (pagesToKeep)
    private var webtoonPagesOnScreen: IntRange? = null
    private val thumbnails = ThumbnailLoader(viewModelScope, _uiState) { page -> loadPageBitmapInternal(page, THUMBNAIL_WIDTH) }

    private val _pagesToPreloadLogic =
        MutableStateFlow(ViewerUIState.DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD)

    /** Out of sight nothing is read ahead. */
    private val pagesToPreload: Int get() = if (isInBackground) 0 else _pagesToPreloadLogic.value

    private val progressRecorder = ReadingProgressRecorder(viewModelScope, updateComicProgressUseCase)

    // One cover write at a time (UI_RULES §19): a second tap would race the first one's delete and save of the cover file.
    private val setAsCoverGuard = ActionGuard()

    companion object {
        internal const val TAG = "ViewerViewModel"
        private const val MIN_PRELOAD_COUNT_LOGIC = 0
        private const val MAX_PRELOAD_COUNT_LOGIC = 5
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
                    if (isNewLayout) {
                        loadPages()
                        progressRecorder.onPageShown(comicOnScreen, uiState.value)
                    }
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
            is ViewerIntent.LoadComic -> handleLoadComic(intent.uriString.toUri(), intent.screenId)
            is ViewerIntent.GoToPage -> dispatchLoadPages(intent.pageNumber, isPageTurn = intent.byTurningThePage)
            is ViewerIntent.NavigateNextPage -> uiState.value.turnPage(by = 1) { dispatchLoadPages(it, isPageTurn = true) }
            is ViewerIntent.NavigatePreviousPage -> uiState.value.turnPage(by = -1) { dispatchLoadPages(it, isPageTurn = true) }

            is ViewerIntent.UpdateZoom -> {
                _uiState.update {
                    it.copy(
                        zoomScale = intent.scale,
                        zoomOffsetX = intent.offsetX,
                        zoomOffsetY = intent.offsetY
                    )
                }
            }

            is ViewerIntent.ToggleUiVisibility -> {
                hideBarsOnTurn = false
                _uiState.update { it.copy(isUiVisible = !it.isUiVisible) }
            }
            is ViewerIntent.RetryOpen -> openAgain(comicNotOpened, shownOn, ::handleLoadComic)
            is ViewerIntent.LoadThumbnail -> thumbnails.load(intent.pageNumber)
            is ViewerIntent.SetAsCover -> handleSetAsCover()
            is ViewerIntent.ViewerClosed -> progressRecorder.cancelPending()
            is ViewerIntent.ReleaseComic -> handleReleaseComic(intent.screenId)
            is ViewerIntent.InBackground -> {
                isInBackground = intent.isInBackground
                loadPages()
            }
            is ViewerIntent.PagesOnScreen -> {
                webtoonPagesOnScreen = intent.pages
                loadPages()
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

    /**
     * The viewer was left. This view model outlives it, so what the comic holds - its decoded pages and thumbnails, most
     * of the app's memory, and its local copy - goes here. The place stays, for the comic opened again.
     */
    private fun handleReleaseComic(screenId: String) {
        if (shownOn != screenId) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] ReleaseComic: the comic is open in another viewer, kept")
            return
        }
        shownOn = null
        if (uiState.value.pageCount == 0) {
            comicLoadJob?.cancelJob("The viewer was left before the comic opened")
            currentComicUri = null
        }
        pageLoadJobs.cancelAll("The viewer was left")
        thumbnails.cancelAll("The viewer was left")
        _uiState.update { it.withoutImages() }
        decodeComicPageUseCase.releaseComic()
    }

    private fun handleLoadComic(uri: Uri, screenId: String) {
        // With a viewer still on this comic it is the same opening, drawn again, as after a rotation
        if (shownOn == null || currentComicUri != uri) {
            hideBarsOnTurn = true
            _uiState.update { it.copy(isUiVisible = true) }
        }
        shownOn = screenId
        if (currentComicUri == uri) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] LoadComic: comic already loaded, skipping uri=${LogRedaction.uri(uri)}")
            // The viewer reopened on the page it shows: that page's dwell starts again (KI-08).
            progressRecorder.onPageShown(comicOnScreen, uiState.value)
            // Its images went when it was left
            loadPages()
            return
        }
        // A large comic takes seconds to open, and the reader may have gone back and picked another meanwhile
        comicLoadJob?.cancelJob("Another comic was opened")
        progressRecorder.cancelPending()
        currentComicUri = uri
        comicNotOpened = null
        comicPageIdentifiers = emptyList()
        webtoonPagesOnScreen = null
        pageLoadJobs.cancelAll("New comic load requested")
        thumbnails.cancelAll("New comic load requested")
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

    /**
     * Tells the reader why no comic is shown, with the bars for the way back, and forgets it: opened again, it is read
     * again.
     */
    private fun reportNotOpened(@StringRes reason: Int) {
        comicNotOpened = currentComicUri
        currentComicUri = null
        _uiState.update { it.copy(openError = application.getString(reason), comicPath = Uri.EMPTY, isUiVisible = true) }
    }

    private fun dispatchLoadPages(targetPageIndex: Int, isPageTurn: Boolean = false) {
        if (currentComicUri == null || currentComicFileType == null || comicPageIdentifiers.isEmpty()) {
            TimberLogger.logW(
                TAG,
                "[Comiqueta][Viewer] dispatchLoadPages: Comic data not ready for page $targetPageIndex."
            )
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

        // The first turn of a page after a comic opens puts the bars away; from then on only a tap moves them
        if (isPageTurn && hideBarsOnTurn && targetPageIndex != uiState.value.currentPage) {
            hideBarsOnTurn = false
            _uiState.update { it.copy(isUiVisible = false) }
        }

        loadPages(targetPageIndex)
        progressRecorder.onPageShown(comicOnScreen, uiState.value)
    }

    /**
     * Makes [targetPageIndex] the current page, keeps the decoded pages it calls for and decodes the missing ones. Called
     * without a page when only what is on screen changed: nothing is then recorded as shown. Does nothing before a
     * comic is open, or once its viewer was left.
     */
    private fun loadPages(targetPageIndex: Int = uiState.value.currentPage) {
        if (shownOn == null || comicPageIdentifiers.isEmpty() || uiState.value.pageCount == 0) return
        val relevantPageIndices = pagesToKeep(uiState.value, targetPageIndex, webtoonPagesOnScreen, pagesToPreload)

        // Cancel jobs for pages no longer relevant
        val jobsToCancel = pageLoadJobs.filterKeys { !relevantPageIndices.contains(it) }
        jobsToCancel.forEach { (idx, job) ->
            job.cancelJob("Page $idx no longer relevant for target $targetPageIndex")
            pageLoadJobs.remove(idx)
        }

        // A page already decoded stays: decoded again it would be a placeholder for a moment, and move a webtoon's list
        val decodedPages = uiState.value.loadedPages.filter { (page, bitmap) -> page in relevantPageIndices && bitmap != null }
        val missingPages = relevantPageIndices - decodedPages.keys
        _uiState.update {
            it.copy(
                currentPage = targetPageIndex,
                loadedPages = decodedPages,
                isLoadingPage = missingPages
            )
        }

        missingPages.filterNot { pageLoadJobs[it]?.isActive == true }.forEach { pageToLoadIdx ->
            pageLoadJobs[pageToLoadIdx] = viewModelScope.launch {
                try {
                    val bitmap = loadPageBitmapInternal(pageToLoadIdx)
                    if (isActive && bitmap != null) {
                        _uiState.update { state ->
                            val stillRelevant = pageToLoadIdx in
                                pagesToKeep(state, state.currentPage, webtoonPagesOnScreen, pagesToPreload)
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
                    // The page is no longer wanted: not a failure to report
                    throw cex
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

        val pageIdentifier = comicPageIdentifiers[pageIndex]
        return try {
            decodeComicPageUseCase(
                pageIndex,
                pageIdentifier,
                localCurrentComicUri,
                localCurrentComicFileType,
                thumbnailWidth
            )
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
        pageLoadJobs.cancelAll("ViewModel cleared")
        decodeComicPageUseCase.releaseComic()
    }
}

/** Cancels every job, by page, and forgets them. */
internal fun MutableMap<Int, Job>.cancelAll(message: String) {
    values.forEach { it.cancelJob(message) }
    clear()
}

internal fun Job.cancelJob(message: String) {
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
    openError = null,
    pagesToPreloadLogic = pagesToPreload,
    zoomScale = 1f,
    zoomOffsetX = 0f,
    zoomOffsetY = 0f,
)

private fun ViewerUIState.withoutImages() = copy(
    loadedPages = emptyMap(),
    isLoadingPage = emptySet(),
    loadedThumbnails = emptyMap(),
    isLoadingThumbnail = emptySet(),
)

/** The page [state] shows is saved once the reader has stayed on it (KI-08). Without a comic on screen there is none. */
private fun ReadingProgressRecorder.onPageShown(comic: Uri?, state: ViewerUIState) {
    if (comic == null || state.pageCount == 0) return
    onPageShown(ReadingProgressRecorder.Position(comic.toString(), state.reachedPage(), state.pageCount))
}

/** Hands [open] the comic to try again. Opening forgets the failure, so a second tap finds none here (UI_RULES §19). */
private fun openAgain(comicNotOpened: Uri?, screenId: String?, open: (Uri, String) -> Unit) {
    if (comicNotOpened == null || screenId == null) {
        TimberLogger.logI(ViewerViewModel.TAG, "[Comiqueta][Viewer] RetryOpen ignored: no comic is waiting for it")
        return
    }
    open(comicNotOpened, screenId)
}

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
