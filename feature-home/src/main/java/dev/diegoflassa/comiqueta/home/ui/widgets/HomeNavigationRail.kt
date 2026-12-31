package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.NavigationRail
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

private val ActionDiameter = 56.dp
private val IconSize = 24.dp
private val NarrowestDestination = 80.dp
private val LowestDestination = 56.dp

/**
 * What the bottom bar holds, down the side of a window wider than tall, where the bar would take the height the comics
 * need. The button that adds a folder stays at the head; the destinations scroll under it when the window is short, and
 * the rail widens for a large font. Material's rail keeps clear of the system bars and of a camera on its side.
 */
@Composable
internal fun HomeNavigationRail(
    uiState: HomeUIState?,
    modifier: Modifier = Modifier,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    NavigationRail(
        modifier = modifier.testTag(HomeScreenTestTags.NAVIGATION_RAIL),
        containerColor = ComiquetaTheme.colorScheme.surfaceContainerHighest,
        header = {
            AddFolderButton(uiState = uiState, diameter = ActionDiameter, iconSize = IconSize, onIntent = onIntent)
        }
    ) {
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .widthIn(min = NarrowestDestination)
                .verticalScroll(rememberScrollState())
        ) {
            HomeDestination.entries.forEach { destination ->
                BottomNavItem(
                    look = destination.look(IconSize, ComiquetaTheme.typography.typography.labelMedium),
                    isSelected = destination.isOpen(uiState),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .heightIn(min = LowestDestination)
                        .testTag(destination.testTag),
                ) { onIntent?.invoke(destination.intent) }
            }
        }
    }
}

// region Previews
@Preview(name = "HomeNavigationRail · Read · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420,orientation=landscape")
@Preview(name = "HomeNavigationRail · Read · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240,orientation=landscape")
@Composable
private fun HomeNavigationRailReadPreview() {
    ComiquetaThemeContent { HomeNavigationRail(uiState = HomeUIState(currentBottomNavItem = BottomNavItems.READ)) }
}

@Preview(name = "HomeNavigationRail · Read · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420,orientation=landscape", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeNavigationRailReadDarkPreview() {
    ComiquetaThemeContent { HomeNavigationRail(uiState = HomeUIState(currentBottomNavItem = BottomNavItems.READ)) }
}
// endregion
