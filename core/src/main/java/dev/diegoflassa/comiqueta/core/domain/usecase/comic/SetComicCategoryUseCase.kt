package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/**
 * Puts the comic at `filePath` in one category, or in none for null. False when there is no such comic. The built-in
 * "All" holds every comic already, so choosing it is choosing none.
 */
class SetComicCategoryUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    suspend operator fun invoke(filePath: String, categoryId: Long?): Boolean =
        comicsRepository.setCategory(filePath, categoryId.takeUnless { it == Category.ALL_ID })
}
