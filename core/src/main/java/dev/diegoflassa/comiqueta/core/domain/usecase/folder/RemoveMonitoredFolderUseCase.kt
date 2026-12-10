package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import javax.inject.Inject

/**
 * Stops monitoring a folder by releasing the access [AddMonitoredFolderUseCase] kept on it. The comics already in the
 * library stay there.
 */
open class RemoveMonitoredFolderUseCase @Inject constructor(
    private val comicsFolderRepository: IComicsFolderRepository
) : IRemoveMonitoredFolderUseCase {
    override operator fun invoke(folderUri: String): Boolean =
        comicsFolderRepository.releasePersistablePermission(folderUri)
}
