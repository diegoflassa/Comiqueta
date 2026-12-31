package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import android.view.Gravity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

internal const val COMIC_CATEGORY_DIALOG_TAG = "comic_category_dialog"
internal const val COMIC_CATEGORY_SHEET_TAG = "comic_category_sheet"
internal const val COMIC_CATEGORY_TICK_TAG = "comic_category_tick"

private const val TITLE_LINES = 2
private val SheetInset = 24.dp
private val FoldMargin = 16.dp

/**
 * One category for [comic], or none; a tap chooses, saves and closes. The built-in "All" is not offered: it holds them
 * all. A narrow window shows a bottom sheet and a wide one a dialog. A window with a fold shows the dialog too, as a
 * sheet lies across the middle and only the dialog can be kept to one side.
 */
@Composable
internal fun ComicCategoryDialog(
    comic: Comic,
    categories: List<Category>,
    onIntent: (HomeIntent.Organize) -> Unit,
    windowLayout: WindowLayout = LocalWindowLayout.current
) {
    if (windowLayout.widthClass < WidthClass.EXPANDED && windowLayout.fold == Fold.None) {
        CategorySheet(comic, categories, onIntent)
    } else {
        CategoryDialog(comic, categories, windowLayout.fold, onIntent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySheet(comic: Comic, categories: List<Category>, onIntent: (HomeIntent.Organize) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(HomeIntent.CategoryChoiceDismissed) },
        modifier = Modifier.testTag(COMIC_CATEGORY_SHEET_TAG),
        // No half-open stop: the choices are read from the top, and scroll when they do not fit
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        )
    ) {
        ComicHeading(comic, Modifier.padding(start = SheetInset, end = SheetInset, bottom = 8.dp))
        CategoryChoices(comic, categories, inset = SheetInset, onIntent = onIntent)
    }
}

@Composable
private fun CategoryDialog(
    comic: Comic,
    categories: List<Category>,
    fold: Fold,
    onIntent: (HomeIntent.Organize) -> Unit
) {
    val dismiss = { onIntent(HomeIntent.CategoryChoiceDismissed) }
    val density = LocalDensity.current
    val statusBar = WindowInsets.statusBars.getTop(density)
    // Before an upright hinge, or above a level one; anywhere else the dialog keeps its own limits
    val widest = with(density) { (fold as? Fold.Book)?.run { hinge.left.toDp() - FoldMargin * 2 } } ?: Dp.Unspecified
    val tallest = with(density) {
        (fold as? Fold.Tabletop)?.run { (hinge.top - statusBar).toDp() - FoldMargin * 2 }
    } ?: Dp.Unspecified
    AlertDialog(
        modifier = Modifier
            .testTag(COMIC_CATEGORY_DIALOG_TAG)
            .sizeIn(maxWidth = widest, maxHeight = tallest),
        onDismissRequest = dismiss,
        title = {
            KeepBesideFold(fold)
            ComicHeading(comic)
        },
        text = { CategoryChoices(comic, categories, inset = 0.dp, onIntent = onIntent) },
        confirmButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            Button(onClick = dismiss) { Text(stringResource(R.string.home_widgets_close)) }
        }
    )
}

/** A dialog's window opens in the middle, across a fold. This moves it to the start side, or above a level fold. */
@Composable
private fun KeepBesideFold(fold: Fold) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    val margin = with(LocalDensity.current) { FoldMargin.roundToPx() }
    SideEffect {
        window.attributes = window.attributes.apply {
            gravity = when (fold) {
                Fold.None -> Gravity.CENTER
                is Fold.Book -> Gravity.START or Gravity.CENTER_VERTICAL
                is Fold.Tabletop -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            }
            x = if (fold is Fold.Book) margin else 0
            y = if (fold is Fold.Tabletop) margin else 0
        }
    }
}

@Composable
private fun ComicHeading(comic: Comic, modifier: Modifier = Modifier) {
    Text(
        text = comic.title ?: stringResource(R.string.unknown_title),
        style = ComiquetaTheme.typography.typography.titleLarge,
        maxLines = TITLE_LINES,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

/** "No category" and then the reader's own, the current one ticked. They scroll when there are many. */
@Composable
private fun CategoryChoices(
    comic: Comic,
    categories: List<Category>,
    inset: Dp,
    onIntent: (HomeIntent.Organize) -> Unit
) {
    val choices = categories.filterNot { it.isBuiltIn }
    if (choices.isEmpty()) {
        Text(
            text = stringResource(R.string.home_widgets_no_categories),
            modifier = Modifier.padding(horizontal = inset, vertical = 8.dp)
        )
        return
    }
    Column(
        modifier = Modifier
            .selectableGroup()
            .verticalScroll(rememberScrollState())
    ) {
        CategoryChoice(
            name = stringResource(R.string.home_widgets_no_category),
            isChosen = choices.none { it.id == comic.categoryId },
            inset = inset
        ) { onIntent(HomeIntent.CategoryChosen(null)) }
        choices.forEach { category ->
            CategoryChoice(category.name, isChosen = category.id == comic.categoryId, inset = inset) {
                onIntent(HomeIntent.CategoryChosen(category.id))
            }
        }
    }
}

@Composable
private fun CategoryChoice(name: String, isChosen: Boolean, inset: Dp, onChoose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            // §19: the choice closes with the tap, and a second one finds no comic waiting in the ViewModel
            .selectable(selected = isChosen, role = Role.RadioButton, onClick = onChoose)
            .padding(horizontal = inset),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // A dialog fades its body text, and these are what is chosen from
        Text(name, modifier = Modifier.weight(1f), color = ComiquetaTheme.colorScheme.onSurface)
        // The row already says that it is the chosen one
        if (isChosen) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = ComiquetaTheme.colorScheme.primary,
                modifier = Modifier.testTag(COMIC_CATEGORY_TICK_TAG)
            )
        }
    }
}

// region Previews
private val previewCategories = listOf(
    Category(Category.ALL_ID, Category.ALL_NAME, 0),
    Category(id = 2, name = "Manga", createdAt = 0),
    Category(id = 3, name = "Classics", createdAt = 0)
)
private val previewComic = Comic(title = "The Amazing Adventures of Preview Man", categoryId = 2)

@Preview(name = "ComicCategoryDialog · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicCategoryDialog · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicCategoryDialogPreview() {
    ComiquetaThemeContent { ComicCategoryDialog(previewComic, previewCategories, onIntent = {}) }
}

@Preview(name = "ComicCategoryDialog · No categories · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Composable
private fun ComicCategoryDialogEmptyPreview() {
    ComiquetaThemeContent { ComicCategoryDialog(Comic(), previewCategories.take(1), onIntent = {}) }
}

@Preview(name = "ComicCategoryDialog · Wide · Tablet", showBackground = true, locale = "en", device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun ComicCategoryDialogWidePreview() {
    ComiquetaThemeContent {
        ComicCategoryDialog(
            previewComic,
            previewCategories,
            onIntent = {},
            windowLayout = WindowLayout(WidthClass.LARGE, HeightClass.MEDIUM, isLandscape = true)
        )
    }
}
// endregion
