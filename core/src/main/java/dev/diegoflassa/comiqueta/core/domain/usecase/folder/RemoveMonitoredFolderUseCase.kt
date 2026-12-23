package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/**
 * Stops monitoring a folder by releasing the access [AddMonitoredFolderUseCase] kept on it, then hides the comics
 * the scan found through it. The comics are hidden, not deleted: their reading progress stays, and they come back if
 * the folder is added again and scanned. A release that failed changes nothing.
 */
class RemoveMonitoredFolderUseCase @Inject constructor(
    private val comicsFolderRepository: IComicsFolderRepository,
    private val comicsRepository: IComicsRepository
) {
    /** @return true if the access was released (and the comics hidden), false otherwise. */
    suspend operator fun invoke(folderUri: String): Boolean {
        val released = comicsFolderRepository.releasePersistablePermission(folderUri)
        if (released) comicsRepository.hideComicsOfFolder(folderUri)
        return released
    }
}
