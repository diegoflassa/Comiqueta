package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.EmptyState
import dev.diegoflassa.comiqueta.core.ui.widgets.StateAction
import dev.diegoflassa.comiqueta.home.R

/**
 * What the list says when a search, or the category inside the open tab, leaves nothing in it, with the way back: clear
 * the search, or show every category.
 */
@Composable
internal fun NoResultsContent(
    isSearch: Boolean,
    onShowAllCategories: () -> Unit,
    modifier: Modifier = Modifier,
    onClearSearch: () -> Unit = {},
) {
    EmptyState(
        title = stringResource(R.string.home_widgets_no_results_title),
        message = stringResource(if (isSearch) R.string.no_comics_found_for_search else R.string.home_widgets_empty_category),
        modifier = modifier,
        icon = if (isSearch) Icons.Outlined.SearchOff else Icons.Outlined.FilterListOff,
        action = if (isSearch) {
            StateAction(stringResource(R.string.home_widgets_clear_search), "[Comiqueta][Home] Clear search", onClearSearch)
        } else {
            StateAction(stringResource(R.string.home_widgets_all_categories), "[Comiqueta][Home] All categories", onShowAllCategories)
        }
    )
}

// region Previews
@Preview(name = "NoResultsContent · Category · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "NoResultsContent · Category · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "NoResultsContent · Category · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NoResultsContentCategoryPreview() {
    ComiquetaThemeContent {
        Surface { NoResultsContent(isSearch = false, onShowAllCategories = {}) }
    }
}

@Preview(name = "NoResultsContent · Search · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "NoResultsContent · Search · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun NoResultsContentSearchPreview() {
    ComiquetaThemeContent {
        Surface { NoResultsContent(isSearch = true, onShowAllCategories = {}) }
    }
}
// endregion
