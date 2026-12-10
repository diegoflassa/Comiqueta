package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * The monitored folders' URIs, now and on every change.
 */
open class GetMonitoredFoldersUseCase @Inject constructor(
    private val comicsFolderRepository: IComicsFolderRepository
) : IGetMonitoredFoldersUseCase {
    override operator fun invoke(): Flow<List<String>> = comicsFolderRepository.getPersistedPermissionsFlow()
}
