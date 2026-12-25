package dev.diegoflassa.comiqueta.home.util

import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** The app's preferences in memory, for the suites that build Home's ViewModel. */
class FakeAppPreferencesRepository : IAppPreferencesRepository {

    val comicsShownAsGrid = MutableStateFlow(false)

    /** What the next save throws, as a full disk would. */
    var saveFailure: Exception? = null

    override fun observeComicsShownAsGrid(): Flow<Boolean> = comicsShownAsGrid

    override suspend fun setComicsShownAsGrid(asGrid: Boolean) {
        saveFailure?.let { throw it }
        comicsShownAsGrid.value = asGrid
    }
}
