package dev.diegoflassa.comiqueta.settings.ui

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetAppThemeUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetReturnToLastScreenUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

/** The ViewModel behind the choices about the app itself, for the suites that draw the whole screen. */
internal fun appChoicesViewModel(
    returns: Flow<Boolean> = flowOf(true),
    set: SetReturnToLastScreenUseCase = mock(),
    theme: Flow<AppThemeMode> = flowOf(AppThemeMode.SYSTEM),
    setTheme: SetAppThemeUseCase = mock(),
): AppChoicesViewModel {
    val observe: ObserveReturnToLastScreenUseCase = mock { on { invoke() } doReturn returns }
    val observeTheme: ObserveAppThemeUseCase = mock { on { invoke() } doReturn theme }
    return AppChoicesViewModel(observe, set, observeTheme, setTheme)
}
