package dev.diegoflassa.comiqueta.home.ui.home

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.home.ui.widgets.ComicCategoryDialog

/** What the comics' menus show over Home: the choice of a category, and the word on a change that was not saved. */
@Composable
internal fun ComicOrganizing(viewModel: ComicOrganizingViewModel, categories: ImmutableList<Category>) {
    val context = LocalContext.current
    val comicToCategorize by viewModel.comicToCategorize.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.failures.collect { message -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
    }
    comicToCategorize?.let { comic ->
        ComicCategoryDialog(comic = comic, categories = categories, onIntent = viewModel::reduce)
    }
}
