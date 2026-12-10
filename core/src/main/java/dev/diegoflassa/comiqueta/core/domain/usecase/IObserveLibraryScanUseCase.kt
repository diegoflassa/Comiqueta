package dev.diegoflassa.comiqueta.core.domain.usecase

import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import kotlinx.coroutines.flow.Flow

/**
 * The library scan Home reports, as [IEnqueueSafFolderScanWorkerUseCase] starts it. Declared here and implemented in
 * `core/data` on WorkManager, so no WorkManager type reaches the domain or a ViewModel.
 */
interface IObserveLibraryScanUseCase {
    /**
     * The scan waiting or running, if there is one, or else the first finished one WorkManager still lists; `null`
     * when it lists none.
     */
    operator fun invoke(): Flow<LibraryScan?>
}
