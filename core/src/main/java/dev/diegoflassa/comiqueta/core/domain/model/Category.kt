package dev.diegoflassa.comiqueta.core.domain.model

data class Category(
    val id: Long,
    val name: String,
    val createdAt: Long
) {
    /** True for the built-in "All" row, whatever name it is passed under. */
    val isBuiltIn: Boolean get() = id == ALL_ID

    /** True when this category goes by [name], in any case and with blanks around it ignored. */
    fun hasName(name: String): Boolean = this.name.trim().equals(name.trim(), ignoreCase = true)

    companion object {
        /**
         * The built-in "All" category: seeded with this identity when the database is created. Its name is reserved,
         * so no category of the user's can be added, renamed or deleted as it.
         */
        const val ALL_ID = 1L
        const val ALL_NAME = "All"

        /** True when [name] is the built-in category's, in any case and with blanks around it ignored. */
        fun isReservedName(name: String): Boolean = name.trim().equals(ALL_NAME, ignoreCase = true)
    }
}
