package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R

/** What the list says when a search, or the category inside the open tab, leaves nothing in it. */
@Composable
internal fun NoResultsContent(
    isSearch: Boolean,
    onShowAllCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(if (isSearch) R.string.no_comics_found_for_search else R.string.home_widgets_empty_category),
            textAlign = TextAlign.Center
        )
        if (!isSearch) {
            // §19 exempt: like the category tabs, it picks a category, and picking the same one again changes nothing.
            TextButton(onClick = onShowAllCategories) {
                Text(stringResource(R.string.home_widgets_all_categories))
            }
        }
    }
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
