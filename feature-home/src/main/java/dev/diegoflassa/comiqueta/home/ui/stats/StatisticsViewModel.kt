package dev.diegoflassa.comiqueta.home.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetCollectionStatsUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getCollectionStatsUseCase: GetCollectionStatsUseCase
) : ViewModel() {

    // Not zeros: until the first answer they would say the library is empty
    private val _uiState = MutableStateFlow<StatisticsUIState>(StatisticsUIState.Loading)
    val uiState = _uiState.asStateFlow()

    private var loading: Job? = null

    init {
        loadStats()
    }

    fun onIntent(intent: StatisticsIntent) {
        when (intent) {
            StatisticsIntent.Retry -> loadStats()
        }
    }

    /** One collection at a time: a new load ends the one before it, so a failure never ends the ability to load. */
    @OptIn(FlowPreview::class)
    private fun loadStats() {
        TimberLogger.logD("StatisticsViewModel", "[Comiqueta][Statistics] loading stats")
        loading?.cancel()
        _uiState.update { StatisticsUIState.Loading }
        loading = viewModelScope.launch {
            getCollectionStatsUseCase()
                .debounce(SETTLE_MS)
                .catch { e ->
                    FirebaseCrashlytics.getInstance().recordException(e)
                    TimberLogger.logE("StatisticsViewModel", "[Comiqueta][Statistics] error loading stats", e)
                    _uiState.update { StatisticsUIState.Error }
                }
                .collect { stats ->
                    // Kept in release: it tells an empty library apart from a load that never answered
                    TimberLogger.logI("StatisticsViewModel", "[Comiqueta][Statistics] stats loaded: ${stats.countsForLog()}")
                    _uiState.update { StatisticsUIState.Success(stats) }
                }
        }
    }

    private companion object {
        /** A scan writes many times a second: the figures are taken once they settle. */
        const val SETTLE_MS = 500L
    }

    /** Counts only: the stats also carry author names, which have no place in a log. */
    private fun CollectionStats.countsForLog(): String =
        "total=$totalComics read=$readComics inProgress=$inProgressComics unread=$unreadComics " +
            "favorites=$favoriteComics categories=$totalCategories cbz=$cbzCount cbr=$cbrCount cb7=$cb7Count " +
            "cbt=$cbtCount pdf=$pdfCount lastScanFiles=$lastScanTotalFiles lastScanComics=$lastScanProcessedComics " +
            "authors=${topAuthors.size}"
}
