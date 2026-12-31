package dev.diegoflassa.comiqueta.home.util

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** The app's preferences in memory, for the suites that build Home's ViewModel. */
class FakeAppPreferencesRepository : IAppPreferencesRepository {

    val comicsShownAsGrid = MutableStateFlow(false)
    private val returnToLastScreen = MutableStateFlow(true)
    private val appTheme = MutableStateFlow(AppThemeMode.SYSTEM)

    /** What the next save throws, as a full disk would. */
    var saveFailure: Exception? = null

    override fun observeComicsShownAsGrid(): Flow<Boolean> = comicsShownAsGrid

    override suspend fun setComicsShownAsGrid(asGrid: Boolean) {
        saveFailure?.let { throw it }
        comicsShownAsGrid.value = asGrid
    }

    override fun observeReturnToLastScreen(): Flow<Boolean> = returnToLastScreen

    override suspend fun setReturnToLastScreen(returns: Boolean) {
        returnToLastScreen.value = returns
    }

    override fun observeAppTheme(): Flow<AppThemeMode> = appTheme

    override suspend fun setAppTheme(mode: AppThemeMode) {
        appTheme.value = mode
    }
}
