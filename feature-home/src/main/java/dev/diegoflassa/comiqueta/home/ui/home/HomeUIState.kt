package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.foundation.text.input.TextFieldState
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.home.domain.usecase.PaginatedComicsParams
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode

data class HomeUIState(
    val error: String? = null,
    /**
     * What the search box holds. The field edits it directly and the ViewModel reads and clears it: a text field's
     * state must not make the round trip through this class, or a late echo overwrites what was typed since.
     */
    val searchField: TextFieldState = TextFieldState(),
    /** The search the library is filtered by. It follows [searchField]. */
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    /** How the comics under the shelves are laid out. [HomeLayoutViewModel] keeps it and HomeScreen puts it here. */
    val viewMode: ViewMode = ViewMode.LIST,
    val flags: Set<ComicFlags> = emptySet(),
    val categories: ImmutableList<Category> = ImmutableList(emptyList()),
    val currentBottomNavItem: BottomNavItems = BottomNavItems.HOME,
    val isScanningFolders: Boolean = false,
    val scanProgress: Int = 0,
    val currentComicName: String? = null,
    val isScanProgressMinimized: Boolean = false,
    val processedComicsCount: Int = 0,
    /** The folder that holds the file the scan is reading, when it has reported one. */
    val currentFolderName: String? = null,
    val scanTotalFiles: Int = 0,
    val scanProcessedFiles: Int = 0,
    val scanFinished: Boolean = false,
    /** Whether the finished scan failed: its message waits for the user's OK, any other closes by itself. */
    val scanFailed: Boolean = false,
    val scanResultMessage: String? = null,
    val isAddFolderInFlight: Boolean = false,
) {
    /** The category that narrows the list. The built-in "All" is a choice too, and narrows nothing. */
    val chosenCategory: Category? get() = selectedCategory?.takeUnless { it.isBuiltIn }

    /** Whether the list is only part of its tab: the results of a search, or one category. */
    val isFiltered: Boolean get() = searchQuery.isNotBlank() || chosenCategory != null

    /** What the list asks the library for. */
    val comicsQuery: PaginatedComicsParams
        get() = PaginatedComicsParams(categoryId = chosenCategory?.id, flags = flags, searchQuery = searchQuery)

    /** The library's categories, with the chosen one kept in step: renamed, it is the new one; deleted, it is let go. */
    fun withCategories(categories: List<Category>): HomeUIState = copy(
        categories = ImmutableList(categories),
        selectedCategory = selectedCategory?.let { chosen -> categories.find { it.id == chosen.id } }
    )

    fun withoutScanResult(): HomeUIState = copy(scanFinished = false, scanFailed = false, scanResultMessage = null)
}

@androidx.compose.runtime.Immutable
data class ImmutableList<T>(val items: List<T> = emptyList()) : List<T> by items
