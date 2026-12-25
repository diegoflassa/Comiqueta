package dev.diegoflassa.comiqueta.settings.ui

import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetReturnToLastScreenUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

/** The ViewModel behind the App Start switch, for the suites that draw the whole screen. */
internal fun appStartViewModel(
    returns: Flow<Boolean> = flowOf(true),
    set: SetReturnToLastScreenUseCase = mock(),
): AppStartViewModel {
    val observe: ObserveReturnToLastScreenUseCase = mock { on { invoke() } doReturn returns }
    return AppStartViewModel(observe, set)
}
