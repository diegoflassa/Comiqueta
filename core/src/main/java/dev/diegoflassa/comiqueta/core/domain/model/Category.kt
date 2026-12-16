package dev.diegoflassa.comiqueta.core.domain.model

data class Category(
    val id: Long,
    val name: String,
    val createdAt: Long
) {
    companion object {
        /**
         * The built-in "All" category: seeded with this identity when the database is created. Its name is reserved,
         * so no category of the user's can be added, renamed or deleted as it.
         */
        const val ALL_ID = 1L
        const val ALL_NAME = "All"
    }
}
