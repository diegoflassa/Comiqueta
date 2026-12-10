package dev.diegoflassa.comiqueta.home.domain.usecase

import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags

data class PaginatedComicsParams(
    val categoryId: Long? = null,
    val flags: Set<ComicFlags> = emptySet(),
    val searchQuery: String? = null
)
