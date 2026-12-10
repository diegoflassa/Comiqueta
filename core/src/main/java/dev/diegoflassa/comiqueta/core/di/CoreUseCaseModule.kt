package dev.diegoflassa.comiqueta.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dev.diegoflassa.comiqueta.core.data.permission.GetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.data.worker.EnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.data.worker.ObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase

/**
 * The use cases implemented in `core/data` behind a domain interface, because their callers may not see the data
 * layer (ARCHITECTURE.md). A use case with one implementation, in a layer its callers already see, has no binding:
 * Hilt injects its class (CORE_RULES §5.4).
 */
@Module
@InstallIn(ViewModelComponent::class)
abstract class CoreUseCaseModule {

    @Binds
    @ViewModelScoped
    abstract fun bindGetRelevantOsPermissionsUseCase(
        getRelevantOsPermissionsUseCase: GetRelevantOsPermissionsUseCase
    ): IGetRelevantOsPermissionsUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindEnqueueSafFolderScanWorkerUseCase(
        enqueueSafFolderScanWorkerUseCase: EnqueueSafFolderScanWorkerUseCase
    ): IEnqueueSafFolderScanWorkerUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindObserveLibraryScanUseCase(
        observeLibraryScanUseCase: ObserveLibraryScanUseCase
    ): IObserveLibraryScanUseCase
}
