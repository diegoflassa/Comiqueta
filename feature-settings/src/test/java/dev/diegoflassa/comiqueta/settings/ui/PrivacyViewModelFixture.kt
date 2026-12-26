package dev.diegoflassa.comiqueta.settings.ui

import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import kotlinx.coroutines.flow.flowOf
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

/** The ViewModel behind the privacy switches, never answered, for the suites that draw the whole screen for another. */
internal fun privacyViewModel(): PrivacyViewModel {
    val observeUsageData: ObserveUsageDataAllowedUseCase = mock { on { invoke() } doReturn flowOf(false) }
    val observeRecording: ObserveSessionRecordingAllowedUseCase = mock { on { invoke() } doReturn flowOf(false) }
    val observeCrashReports: ObserveCrashReportsAllowedUseCase = mock { on { invoke() } doReturn flowOf(true) }
    return PrivacyViewModel(observeUsageData, mock(), observeRecording, mock(), observeCrashReports, mock())
}
