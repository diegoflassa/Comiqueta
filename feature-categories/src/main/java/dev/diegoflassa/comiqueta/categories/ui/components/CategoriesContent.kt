package dev.diegoflassa.comiqueta.categories.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.CategoriesIntent
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.categories.ui.CategoriesUIState
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.widgets.EmptyState
import dev.diegoflassa.comiqueta.core.ui.widgets.ErrorState
import dev.diegoflassa.comiqueta.core.ui.widgets.LoadingState
import dev.diegoflassa.comiqueta.core.ui.widgets.StateAction

@Composable
internal fun CategoriesContent(
    uiState: CategoriesUIState,
    modifier: Modifier = Modifier,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    when {
        uiState.isLoading && uiState.categories.isEmpty() ->
            LoadingState(modifier.testTag(CategoriesScreenTestTags.LOADING))

        uiState.error != null -> ErrorState(
            message = uiState.error,
            guardName = "[Comiqueta][Categories] Retry",
            onRetry = { onIntent?.invoke(CategoriesIntent.LoadCategories) },
            modifier = modifier
        )

        uiState.categories.isEmpty() -> EmptyState(
            title = stringResource(R.string.no_categories_title),
            message = stringResource(R.string.no_categories_found),
            modifier = modifier.testTag(CategoriesScreenTestTags.EMPTY_TEXT),
            icon = Icons.Filled.Category,
            action = StateAction(stringResource(R.string.create_category), "[Comiqueta][Categories] Create category") {
                onIntent?.invoke(CategoriesIntent.CategoryAdd)
            }
        )

        else -> CategoryList(uiState, modifier, onIntent)
    }
}

/** The categories, with room under the last one for the round button that adds another. */
@Composable
private fun CategoryList(uiState: CategoriesUIState, modifier: Modifier, onIntent: ((CategoriesIntent) -> Unit)?) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(CategoriesScreenTestTags.LIST),
        contentPadding = PaddingValues(bottom = ROOM_FOR_ADD_BUTTON)
    ) {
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
            .heightIn(min = 56.dp)
            .padding(horizontal = LocalWindowLayout.current.sideMargin, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            category.name,
            style = ComiquetaTheme.typography.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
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

// The round button is 56 dp high and stands 16 dp off the bottom; the rest keeps the last row clear of it
private val ROOM_FOR_ADD_BUTTON = 88.dp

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
@Preview(name = "CategoriesContent · Long name · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Long name · Phone · 200%", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", fontScale = 2f)
@Composable
private fun CategoriesContentLongNamePreview() {
    val long = Category(id = 9, name = "Independent superhero comics of the nineteen nineties and after", createdAt = 0)
    ComiquetaThemeContent {
        CategoriesContent(uiState = CategoriesUIState(categories = listOf(long) + sampleCategoriesList), onIntent = {})
    }
}
// endregion
