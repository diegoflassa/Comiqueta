package dev.diegoflassa.comiqueta.home.ui.home

import android.app.Application
import androidx.annotation.StringRes
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanStatus
import dev.diegoflassa.comiqueta.home.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@StringRes
private fun LibraryScanError?.messageRes(): Int = when (this) {
    LibraryScanError.FOLDER_UNAVAILABLE -> R.string.scan_failed_folder_unavailable
    LibraryScanError.FOLDER_NOT_READ -> R.string.scan_failed_folder_not_read
    null -> R.string.scan_failed
}

/**
 * Mirrors the library scan into Home's state: its progress while it runs, and once it finishes, the result message
 * and, after a success, a reload of the lists. A scan that starts clears the result of the one before it, so each scan
 * reports its own end.
 */
internal fun CoroutineScope.observeHomeScan(
    libraryScan: Flow<LibraryScan?>,
    applicationContext: Application,
    uiState: MutableStateFlow<HomeUIState>,
    loadPaginatedComics: () -> Unit,
) {
    launch {
        libraryScan.collectLatest { scan ->
            val running = scan?.takeIf { it.status == LibraryScanStatus.RUNNING }

            // A scan that starts while the result of an earlier one is still up (one begun from Settings never goes
            // through Home's own reset) must clear it: a finished scan is handled only while no result is showing.
            if (scan?.status?.isInProgress == true && uiState.value.scanFinished) {
                uiState.update { it.withoutScanResult() }
            }

            uiState.update {
                it.copy(
                    isScanningFolders = scan?.status?.isInProgress == true,
                    scanProgress = running?.progress ?: if (it.scanFinished) 100 else 0,
                    currentComicName = if (running != null) {
                        running.currentComicName
                            ?: it.currentComicName
                    } else if (it.scanFinished) {
                        it.currentComicName
                    } else {
                        null
                    },
                    currentFolderName = if (running != null) {
                        running.currentFolderName ?: it.currentFolderName
                    } else {
                        it.currentFolderName.takeIf { _ -> it.scanFinished }
                    },
                    processedComicsCount = running?.processedComicsCount
                        ?: if (it.scanFinished) it.processedComicsCount else 0,
                    scanTotalFiles = running?.totalFiles ?: if (it.scanFinished) it.scanTotalFiles else 0,
                    scanProcessedFiles = running?.processedFiles ?: if (it.scanFinished) it.scanProcessedFiles else 0
                )
            }

            if (scan != null && scan.status.isFinished && !uiState.value.scanFinished) {
                uiState.update { it.copy(scanFinished = true) }
                when (scan.status) {
                    LibraryScanStatus.SUCCEEDED -> {
                        TimberLogger.logD("HomeViewModel", "[Comiqueta][Home] Scan SUCCEEDED. Refreshing.")
                        val message = applicationContext.getString(R.string.scan_completed)
                        uiState.update { it.copy(scanResultMessage = message) }
                        loadPaginatedComics()
                    }

                    LibraryScanStatus.FAILED -> {
                        uiState.update {
                            it.copy(
                                scanFailed = true,
                                scanResultMessage = applicationContext.getString(scan.error.messageRes())
                            )
                        }
                    }

                    else -> {}
                }
            }
        }
    }
}
