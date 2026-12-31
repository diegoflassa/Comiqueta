package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicCategoryDialog
import kotlinx.coroutines.launch

/** What the comics' menus show over Home: the choice of a category, and the word on a change that was not saved. */
@Composable
internal fun ComicOrganizing(
    viewModel: ComicOrganizingViewModel,
    categories: ImmutableList<Category>,
    snackbarHostState: SnackbarHostState
) {
    val resources = LocalResources.current
    val comicToCategorize by viewModel.comicToCategorize.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.failures.collect { message ->
            launch { snackbarHostState.showSnackbar(resources.getString(message)) }
        }
    }
    comicToCategorize?.let { comic ->
        ComicCategoryDialog(comic = comic, categories = categories, onIntent = viewModel::reduce)
    }
}
