package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.home.ImmutableList

/** A name longer than this is cut on screen; a screen reader still reads it whole. */
private val ChipLabelMaxWidth = 200.dp
private val ChipGap = 8.dp

/**
 * The categories as filter chips, "All" first as the library lists them. One is always chosen: it is ticked, scrolled
 * into view, and spoken as one choice among many.
 */
@Composable
fun CategoriesSection(
    categories: ImmutableList<Category>,
    selectedCategory: Category?,
    onCategoryClicked: (Category) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    if (categories.isEmpty()) {
        return
    }

    val selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        // A chip that shows whole stays where it is: moving it from under the finger would only confuse
        val layout = listState.layoutInfo
        val shown = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        val showsWhole = shown != null && shown.offset >= 0 &&
            shown.offset + shown.size <= layout.viewportEndOffset - layout.afterContentPadding
        if (!showsWhole) listState.animateScrollToItem(selectedIndex)
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(ChipGap)
    ) {
        itemsIndexed(categories, key = { _, category -> category.id }) { index, category ->
            CategoryChip(category, isSelected = index == selectedIndex, onClick = { onCategoryClicked(category) })
        }
    }
}

@Composable
private fun CategoryChip(category: Category, isSelected: Boolean, onClick: () -> Unit) {
    val name = if (category.name.equals(Category.ALL_NAME, ignoreCase = true)) {
        stringResource(id = R.string.all)
    } else {
        category.name
    }
    // §19 exempt: picking a category sets the same selection again and re-reads the same list.
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.semantics { role = Role.RadioButton },
        label = {
            Text(
                text = name,
                modifier = Modifier.widthIn(max = ChipLabelMaxWidth),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = if (isSelected) {
            { Icon(Icons.Outlined.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
        } else {
            null
        }
    )
}

// region Previews
val sampleCategoriesForPreview = listOf(
    Category(id = 0, name = "All", createdAt = 0L),
    Category(id = 1, name = "Action", createdAt = 0L),
    Category(id = 2, name = "Comedy", createdAt = 0L),
    Category(id = 3, name = "A category with a very long name to be cut", createdAt = 0L),
    Category(id = 4, name = "Fantasy", createdAt = 0L)
)

@Preview(name = "CategoriesSection · All Selected · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesSection · All Selected · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "CategoriesSection · All Selected · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesSectionAllSelectedPreview() {
    ComiquetaThemeContent {
        Surface {
            CategoriesSection(
                categories = ImmutableList(sampleCategoriesForPreview),
                selectedCategory = null,
                onCategoryClicked = {}
            )
        }
    }
}

@Preview(name = "CategoriesSection · Long Name Selected · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesSection · Long Name Selected · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesSectionLongNameSelectedPreview() {
    ComiquetaThemeContent {
        Surface {
            CategoriesSection(
                categories = ImmutableList(sampleCategoriesForPreview),
                selectedCategory = sampleCategoriesForPreview[3],
                onCategoryClicked = {}
            )
        }
    }
}
// endregion
