package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import javax.inject.Inject

/**
 * Starts monitoring a folder the user picked, by keeping the access the folder picker granted on it. The only place
 * that access is taken: the screens hand the picked URI over and never take it themselves.
 */
open class AddMonitoredFolderUseCase @Inject constructor(
    private val comicsFolderRepository: IComicsFolderRepository
) : IAddMonitoredFolderUseCase {
    override operator fun invoke(folderUri: String): Boolean =
        comicsFolderRepository.takePersistablePermission(folderUri)
}
