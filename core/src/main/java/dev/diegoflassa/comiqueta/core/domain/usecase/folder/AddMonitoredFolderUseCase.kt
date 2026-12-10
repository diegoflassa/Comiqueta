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
    /** Keeps the access on [folderUri], a folder URI as text: true if it was kept, false otherwise. */
    operator fun invoke(folderUri: String): Boolean =
        comicsFolderRepository.takePersistablePermission(folderUri)
}
