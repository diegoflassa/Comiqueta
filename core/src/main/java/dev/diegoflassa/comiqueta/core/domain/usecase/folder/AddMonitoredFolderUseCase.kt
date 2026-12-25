package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import javax.inject.Inject

/**
 * Starts monitoring a folder the user picked, by keeping the access the folder picker granted on it. The only place
 * that access is taken: the screens hand the picked URI over and never take it themselves.
 */
class AddMonitoredFolderUseCase @Inject constructor(
    private val comicsFolderRepository: IComicsFolderRepository
) {
    /**
     * Keeps the access on [folderUri], a folder URI as text. A folder inside a monitored one is left out: its comics
     * would be listed twice.
     */
    operator fun invoke(folderUri: String): AddFolderResult = when {
        comicsFolderRepository.isInsideMonitoredFolder(folderUri) -> AddFolderResult.ALREADY_INCLUDED
        comicsFolderRepository.takePersistablePermission(folderUri) -> AddFolderResult.ADDED
        else -> AddFolderResult.REFUSED
    }
}
