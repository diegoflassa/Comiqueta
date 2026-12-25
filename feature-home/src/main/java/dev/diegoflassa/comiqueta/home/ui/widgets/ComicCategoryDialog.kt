package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

internal const val COMIC_CATEGORY_DIALOG_TAG = "comic_category_dialog"

/** One category for [comic], or none. A tap chooses and closes. The built-in "All" is not offered: it holds them all. */
@Composable
internal fun ComicCategoryDialog(comic: Comic, categories: List<Category>, onIntent: (HomeIntent.Organize) -> Unit) {
    val choices = categories.filterNot { it.isBuiltIn }
    val dismiss = { onIntent(HomeIntent.CategoryChoiceDismissed) }
    AlertDialog(
        // `onSurface` alone reads on a dialog's ground in both schemes: the default is dark in the dark one
        textContentColor = ComiquetaTheme.colorScheme.onSurface,
        modifier = Modifier.testTag(COMIC_CATEGORY_DIALOG_TAG),
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.home_widgets_choose_category)) },
        text = {
            if (choices.isEmpty()) {
                Text(stringResource(R.string.home_widgets_no_categories))
            } else {
                Column(
                    modifier = Modifier
                        .selectableGroup()
                        .verticalScroll(rememberScrollState())
                ) {
                    CategoryChoice(
                        name = stringResource(R.string.home_widgets_no_category),
                        isChosen = choices.none { it.id == comic.categoryId }
                    ) { onIntent(HomeIntent.CategoryChosen(null)) }
                    choices.forEach { category ->
                        CategoryChoice(category.name, isChosen = category.id == comic.categoryId) {
                            onIntent(HomeIntent.CategoryChosen(category.id))
                        }
                    }
                }
            }
        },
        confirmButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            Button(onClick = dismiss) { Text(stringResource(R.string.home_widgets_close)) }
        }
    )
}

@Composable
private fun CategoryChoice(name: String, isChosen: Boolean, onChoose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            // §19: the dialog closes with the choice, and a second one finds no comic waiting in the ViewModel
            .selectable(selected = isChosen, role = Role.RadioButton, onClick = onChoose),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isChosen,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = ComiquetaTheme.colorScheme.onSurface,
                unselectedColor = ComiquetaTheme.colorScheme.onSurface
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(name)
    }
}

// region Previews
private val previewCategories = listOf(
    Category(Category.ALL_ID, Category.ALL_NAME, 0),
    Category(id = 2, name = "Manga", createdAt = 0),
    Category(id = 3, name = "Classics", createdAt = 0)
)

@Preview(name = "ComicCategoryDialog · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCategoryDialog · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicCategoryDialog · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCategoryDialogPreview() {
    ComiquetaThemeContent { ComicCategoryDialog(Comic(categoryId = 2), previewCategories, onIntent = {}) }
}

@Preview(name = "ComicCategoryDialog · No categories · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Composable
private fun ComicCategoryDialogEmptyPreview() {
    ComiquetaThemeContent { ComicCategoryDialog(Comic(), previewCategories.take(1), onIntent = {}) }
}
// endregion
