package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.foundation.text.input.TextFieldState
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode

data class HomeUIState(
    val isLoading: Boolean = false,
    val error: String? = null,
    /**
     * What the search box holds. The field edits it directly and the ViewModel reads and clears it: a text field's
     * state must not make the round trip through this class, or a late echo overwrites what was typed since.
     */
    val searchField: TextFieldState = TextFieldState(),
    /** The search the library is filtered by. It follows [searchField]. */
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val viewMode: ViewMode = ViewMode.GRID,
    val flags: Set<ComicFlags> = emptySet(),
    val categories: ImmutableList<Category> = ImmutableList(emptyList()),
    val generalStoragePermissionGranted: Boolean = false, // Renamed from isLegacyPermissionGranted
    val currentBottomNavItem: BottomNavItems = BottomNavItems.HOME,
    val isScanningFolders: Boolean = false,
    val scanProgress: Int = 0,
    val currentComicName: String? = null,
    val isScanProgressMinimized: Boolean = false,
    val processedComicsCount: Int = 0,
    val scanTotalFiles: Int = 0,
    val scanProcessedFiles: Int = 0,
    val scanFinished: Boolean = false,
    val scanResultMessage: String? = null,
    val isAddFolderInFlight: Boolean = false,
)

@androidx.compose.runtime.Immutable
data class ImmutableList<T>(val items: List<T> = emptyList()) : List<T> by items
