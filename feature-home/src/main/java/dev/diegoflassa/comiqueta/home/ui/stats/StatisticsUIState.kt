package dev.diegoflassa.comiqueta.home.ui.stats

import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats

sealed interface StatisticsUIState {
    data object Loading : StatisticsUIState
    data class Success(val stats: CollectionStats) : StatisticsUIState
    data class Error(val message: String) : StatisticsUIState
}
