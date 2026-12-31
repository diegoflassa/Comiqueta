package dev.diegoflassa.comiqueta.home.ui.stats

sealed interface StatisticsIntent {
    /** Read the statistics again, after they could not be. */
    data object Retry : StatisticsIntent
}
