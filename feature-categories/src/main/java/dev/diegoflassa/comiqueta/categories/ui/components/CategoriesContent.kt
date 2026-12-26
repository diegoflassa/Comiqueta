package dev.diegoflassa.comiqueta.categories.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.CategoriesIntent
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.categories.ui.CategoriesUIState
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled

@Composable
internal fun CategoriesContent(
    uiState: CategoriesUIState,
    modifier: Modifier = Modifier,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLoading && uiState.categories.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(CategoriesScreenTestTags.LOADING)
            )
        } else if (uiState.error != null) {
            Text(
                uiState.error,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(ComiquetaTheme.dimen.paddingMedium.scaled())
                    .testTag(CategoriesScreenTestTags.ERROR_TEXT),
                color = ComiquetaTheme.colorScheme.error
            )
        } else if (uiState.categories.isEmpty()) {
            Text(
                stringResource(R.string.no_categories_found),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(ComiquetaTheme.dimen.paddingMedium.scaled())
                    .testTag(CategoriesScreenTestTags.EMPTY_TEXT)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.categories, key = { it.id }) { category ->
                    CategoryItem(
                        category = category,
                        deleteEnabled = !uiState.isDeleting,
                        onIntent = { intent -> onIntent?.invoke(intent) },
                    )
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(
    category: Category,
    deleteEnabled: Boolean = true,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .testTag(CategoriesScreenTestTags.CATEGORY_ITEM)
            .fillMaxWidth()
            .padding(
                horizontal = ComiquetaTheme.dimen.paddingMedium.scaled(),
                vertical = ComiquetaTheme.dimen.paddingSmall.scaled()
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(category.name, modifier = Modifier.weight(1f))
        // §19 exempt: opening the edit dialog is idempotent - a second tap opens the same dialog for the same category.
        IconButton(
            onClick = { onIntent?.invoke(CategoriesIntent.CategoryEdit(category)) },
            modifier = Modifier.testTag(CategoriesScreenTestTags.EDIT_BUTTON)
        ) {
            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_category_desc, category.name))
        }
        // §19 exempt: it opens the question, and a second tap asks the same one.
        IconButton(
            onClick = { onIntent?.invoke(CategoriesIntent.CategoryDeleteAsked(category)) },
            enabled = deleteEnabled,
            modifier = Modifier.testTag(CategoriesScreenTestTags.DELETE_BUTTON)
        ) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_category_desc, category.name))
        }
    }
}

internal val sampleCategoriesList = listOf(
    Category(id = 1, name = "Action", createdAt = 0),
    Category(id = 2, name = "Comedy", createdAt = 0),
    Category(id = 3, name = "Sci-Fi Adventure X", createdAt = 0),
    Category(id = 4, name = "Drama", createdAt = 0),
    Category(id = 5, name = "Horror Thriller Z", createdAt = 0)
)

// region Previews
@Preview(name = "CategoriesContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentLoadingPreview() {
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(isLoading = true), onIntent = {})
    }
}

@Preview(name = "CategoriesContent · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(isLoading = true), onIntent = {})
    }
}

@Preview(name = "CategoriesContent · Error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentErrorPreview() {
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(error = "Failed to load categories. Please try again."), onIntent = {})
    }
}

@Preview(name = "CategoriesContent · Error · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesContentErrorDarkPreview() {
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(error = "Failed to load categories. Please try again."), onIntent = {})
    }
}

@Preview(name = "CategoriesContent · Deleting · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Deleting · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentDeletingPreview() {
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(categories = sampleCategoriesList.take(n = 3), isLoading = true, isDeleting = true), onIntent = {})
    }
}
// endregion
