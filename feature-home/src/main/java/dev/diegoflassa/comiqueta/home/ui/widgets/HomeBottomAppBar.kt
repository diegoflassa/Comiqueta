package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

private const val DESTINATIONS_A_SIDE = 2

/** What a name leaves free of its destination's share, so that two names never touch. */
private val LabelMargin = 4.dp

/**
 * The bar at the foot of a window that is not wider than tall, whatever its width. A wider one has [HomeNavigationRail]
 * instead.
 */
@Composable
fun HomeBottomAppBar(
    modifier: Modifier = Modifier,
    uiState: HomeUIState? = null,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeBottomBarBody(uiState = uiState, onIntent = onIntent)
        // The bar's colour runs under the system navigation bar while its items stay above it.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ComiquetaTheme.colorScheme.surfaceContainerHighest)
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
        )
    }
}

/**
 * The 360 x 56 design at its upright size: the cut-out body across the width it is given, its four destinations and
 * the action.
 */
@Composable
private fun HomeBottomBarBody(uiState: HomeUIState?, onIntent: ((HomeIntent) -> Unit)?) {
    val windowSize = LocalWindowInfo.current.containerSize
    val windowShortSide = with(LocalDensity.current) { minOf(windowSize.width, windowSize.height).toDp() }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (!maxWidth.value.isFinite() || maxWidth <= 0.dp) {
            return@BoxWithConstraints
        }
        val geometry = remember(maxWidth, windowShortSide) {
            HomeBottomBarGeometry.fromWidth(maxWidth, windowShortSide)
        }
        val designTextStyle = ComiquetaTheme.typography.bottomAppBarText.let { style ->
            style.copy(
                fontSize = style.fontSize * geometry.scale,
                lineHeight = style.lineHeight * geometry.scale,
            )
        }
        // Each destination has its share of the bar beside the cut-out, and its name stays on one line in it
        val navTextStyle = fittedToOneLine(
            style = designTextStyle,
            room = (maxWidth - geometry.cutoutWidth) / HomeDestination.entries.size - LabelMargin
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(geometry.occupiedHeight)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(geometry.bodyHeight)
                    .testTag(HomeBottomAppBarTestTags.BODY)
                    .background(
                        color = ComiquetaTheme.colorScheme.surfaceContainerHighest,
                        shape = ComiquetaTheme.shapes.bottomBarShape
                    )
            )
            HomeDestinationsRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(geometry.bodyHeight),
                uiState = uiState,
                geometry = geometry,
                textStyle = navTextStyle,
                onIntent = onIntent,
            )
            AddFolderButton(
                uiState = uiState,
                diameter = geometry.circleDiameter,
                iconSize = geometry.actionIconSize,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(1f),
                onIntent = onIntent,
            )
        }
    }
}

/** Two destinations on each side of the cut-out. */
@Composable
private fun HomeDestinationsRow(
    modifier: Modifier,
    uiState: HomeUIState?,
    geometry: HomeBottomBarGeometry,
    textStyle: TextStyle,
    onIntent: ((HomeIntent) -> Unit)?,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        HomeDestination.entries.chunked(DESTINATIONS_A_SIDE).forEachIndexed { side, destinations ->
            if (side > 0) Spacer(modifier = Modifier.width(geometry.cutoutWidth))
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { destination ->
                    BottomNavItem(
                        look = destination.look(geometry.navIconSize, textStyle),
                        isSelected = destination.isOpen(uiState),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag(destination.testTag),
                    ) { onIntent?.invoke(destination.intent) }
                }
            }
        }
    }
}

// --- HomeBottomAppBar Previews ---
@Preview(name = "HomeBottomAppBar · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeBottomAppBar · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeBottomAppBarDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            HomeBottomAppBar(
                onIntent = {}
            )
        }
    }
}

@Preview(name = "HomeBottomAppBar · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeBottomAppBarDefaultDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            HomeBottomAppBar(
                onIntent = {}
            )
        }
    }
}

// --- EmptyStateContent Previews ---
@Preview(name = "EmptyStateContent · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "EmptyStateContent · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun EmptyStateContentDefaultPreview() {
    ComiquetaThemeContent {
        Surface {
            EmptyStateContent(
                onIntent = {}
            )
        }
    }
}

@Preview(name = "EmptyStateContent · Default · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyStateContentDefaultDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            EmptyStateContent(
                onIntent = {}
            )
        }
    }
}
