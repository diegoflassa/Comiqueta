package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import kotlin.math.roundToInt

/** The inset Material's top bar already gives its title and its last action. */
private val BarInset = 16.dp

/** The room an icon button leaves around its icon. */
private val ActionInset = 12.dp

/** Between the title, the search box and the actions of the one row. */
private val RowGap = 16.dp

/** The narrowest search box that still shows the longest of its hints, "Buscar quadrinhos…", whole. */
private val MinSearchWidth = 208.dp

/**
 * Home's title and its two actions. In a window wider than tall the search box stands between them, so that one row is
 * all the height they take from the comics; in any other it is the first thing on the page ([ComicsContent]).
 */
@Composable
internal fun HomeTopBar(
    searchField: TextFieldState,
    windowLayout: WindowLayout = LocalWindowLayout.current,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    if (windowLayout.isLandscape) {
        SearchTopBar(searchField, windowLayout, onIntent)
    } else {
        TitleTopBar(windowLayout.sideMargin, onIntent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TitleTopBar(sideMargin: Dp, onIntent: ((HomeIntent) -> Unit)?) {
    // What the page's side margin asks for over the bar's own, in a wide window
    val pastInset = sideMargin - BarInset
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(start = pastInset),
                style = ComiquetaTheme.typography.typography.titleLarge
            )
        },
        actions = { HomeTopBarActions(modifier = Modifier.padding(end = pastInset), onIntent = onIntent) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ComiquetaTheme.colorScheme.background,
            titleContentColor = ComiquetaTheme.colorScheme.onBackground,
            actionIconContentColor = ComiquetaTheme.colorScheme.onBackground
        )
    )
}

/**
 * Not Material's top bar, whose fixed height would cut the search box at a large font. In a window folded like a book
 * the title and the search box end before the hinge and the actions stay at the far end; the title is left out where it
 * would leave the search box too narrow for its hint, as it does on a foldable of the usual size.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar(searchField: TextFieldState, windowLayout: WindowLayout, onIntent: ((HomeIntent) -> Unit)?) {
    val sideMargin = windowLayout.sideMargin
    var rowLeft by remember { mutableIntStateOf(0) }
    val fold = pageFold(windowLayout, rowLeft)
    val title = stringResource(R.string.app_name)
    val titleStyle = ComiquetaTheme.typography.typography.titleLarge
    val textMeasurer = rememberTextMeasurer()
    val titleWidth = with(LocalDensity.current) { textMeasurer.measure(title, titleStyle, maxLines = 1).size.width.toDp() }
    val showsTitle = fold == null || titleWidth + RowGap + MinSearchWidth <= fold.before - sideMargin
    Surface(color = ComiquetaTheme.colorScheme.background, contentColor = ComiquetaTheme.colorScheme.onBackground) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                .padding(start = sideMargin, top = 4.dp, end = sideMargin - ActionInset, bottom = 4.dp)
                .onPlaced { rowLeft = it.positionInWindow().x.roundToInt() },
            horizontalArrangement = Arrangement.spacedBy(RowGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = fold?.let { Modifier.width(it.before - sideMargin) } ?: Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(RowGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showsTitle) Text(text = title, maxLines = 1, style = titleStyle)
                ComicSearchField(
                    state = searchField,
                    modifier = Modifier.weight(1f),
                    onClear = { onIntent?.invoke(HomeIntent.ClearSearch) }
                )
            }
            if (fold != null) Spacer(Modifier.weight(1f))
            HomeTopBarActions(modifier = Modifier, onIntent = onIntent)
        }
    }
}

@Composable
private fun HomeTopBarActions(modifier: Modifier, onIntent: ((HomeIntent) -> Unit)?) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        val statisticsGuard = rememberBounceGuard("[Comiqueta][Home] Statistics")
        val settingsGuard = rememberBounceGuard("[Comiqueta][Home] Settings")
        IconButton(
            onClick = { statisticsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Statistics)) } },
            enabled = !statisticsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.STATISTICS_BUTTON)
        ) {
            Icon(
                imageVector = Icons.Outlined.Analytics,
                contentDescription = stringResource(R.string.statistics_title)
            )
        }
        IconButton(
            onClick = { settingsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Settings)) } },
            enabled = !settingsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.SETTINGS_BUTTON)
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.top_bar_settings_icon_desc)
            )
        }
    }
}

// region Previews
@Preview(name = "HomeTopBar · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeTopBar · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeTopBarDefaultPreview() {
    ComiquetaThemeContent { HomeTopBar(searchField = rememberTextFieldState()) }
}

@Preview(name = "HomeTopBar · Landscape · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420,orientation=landscape")
@Preview(name = "HomeTopBar · Landscape · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240,orientation=landscape")
@Composable
private fun HomeTopBarLandscapePreview() {
    ComiquetaThemeContent {
        HomeTopBar(
            searchField = rememberTextFieldState("Spider-Man"),
            windowLayout = WindowLayout(WidthClass.EXPANDED, HeightClass.COMPACT, isLandscape = true)
        )
    }
}
// endregion
