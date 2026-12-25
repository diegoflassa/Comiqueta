package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.headerSelectedIcon
import dev.diegoflassa.comiqueta.core.theme.headerUnselectedIcon
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import kotlin.math.sqrt

@Composable
fun SectionHeader(
    modifier: Modifier = Modifier,
    title: String,
    isExpanded: Boolean,
    showGridListOption: Boolean = false,
    onHeaderClick: () -> Unit,
    currentViewMode: ViewMode,
    onViewTypeChange: ((ViewMode) -> Unit)? = null
) {
    val toggleGuard = rememberBounceGuard("[Comiqueta][Home] Section header")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !toggleGuard.isLocked) { toggleGuard.run(onHeaderClick) }
            .padding(
                start = ComiquetaTheme.dimen.paddingLarge.scaled(),
                end = ComiquetaTheme.dimen.paddingSmall.scaled(),
                top = ComiquetaTheme.dimen.paddingLarge.scaled(),
                bottom = ComiquetaTheme.dimen.paddingSmall.scaled()
            )
            .wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            textAlign = TextAlign.Start,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )

        IconButton(
            onClick = { toggleGuard.run(onHeaderClick) },
            enabled = !toggleGuard.isLocked
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(if (isExpanded) R.string.home_section_collapse else R.string.home_section_expand)
            )
        }

        if (showGridListOption) {
            // The icons grow with the screen, and the round button grows with them once their corners would reach its
            // edge: a square fits in a circle up to its diagonal. Below that it keeps Material's size.
            val viewModeIconSize = 21.dp.scaled()
            val viewModeButtonSize = viewModeIconSize * sqrt(2f)
            val viewModeButton = Modifier.sizeIn(minWidth = viewModeButtonSize, minHeight = viewModeButtonSize)

            // §19 exempt, both buttons: each picks a view mode and does nothing when it is already the current one.
            Spacer(modifier = Modifier.width(ComiquetaTheme.dimen.spacerSmall.scaled()))

            IconButton(
                modifier = viewModeButton.semantics { selected = currentViewMode == ViewMode.LIST },
                onClick = {
                    if (currentViewMode != ViewMode.LIST) {
                        onViewTypeChange?.invoke(ViewMode.LIST)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(id = dev.diegoflassa.comiqueta.core.R.drawable.ic_list),
                    contentDescription = stringResource(R.string.view_as_list_description),
                    modifier = Modifier.size(viewModeIconSize),
                    tint = if (currentViewMode == ViewMode.LIST) ComiquetaTheme.colorScheme.headerSelectedIcon else ComiquetaTheme.colorScheme.headerUnselectedIcon
                )
            }

            Spacer(modifier = Modifier.width(ComiquetaTheme.dimen.spacerSmall.scaled()))

            IconButton(
                modifier = viewModeButton.semantics { selected = currentViewMode == ViewMode.GRID },
                onClick = {
                    if (currentViewMode != ViewMode.GRID) {
                        onViewTypeChange?.invoke(ViewMode.GRID)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(id = dev.diegoflassa.comiqueta.core.R.drawable.ic_grid),
                    contentDescription = stringResource(R.string.view_as_grid_description),
                    modifier = Modifier.size(viewModeIconSize),
                    tint = if (currentViewMode == ViewMode.GRID) ComiquetaTheme.colorScheme.headerSelectedIcon else ComiquetaTheme.colorScheme.headerUnselectedIcon
                )
            }
        }
    }
}

// --- SectionHeader Previews ---
@Preview(name = "SectionHeader · Expanded, Grid, View Options · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SectionHeader · Expanded, Grid, View Options · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SectionHeaderExpandedGridViewOptionsPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Latest Comics",
                isExpanded = true,
                onHeaderClick = {},
                showGridListOption = true,
                currentViewMode = ViewMode.GRID,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Expanded, Grid, View Options · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderExpandedGridViewOptionsDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Latest Comics",
                isExpanded = true,
                onHeaderClick = {},
                showGridListOption = true,
                currentViewMode = ViewMode.GRID,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Collapsed, List, View Options · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SectionHeader · Collapsed, List, View Options · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SectionHeaderCollapsedListViewOptionsPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Favorite Comics",
                isExpanded = false,
                onHeaderClick = {},
                showGridListOption = true,
                currentViewMode = ViewMode.LIST,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Collapsed, List, View Options · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderCollapsedListViewOptionsDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Favorite Comics",
                isExpanded = false,
                onHeaderClick = {},
                showGridListOption = true,
                currentViewMode = ViewMode.LIST,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Expanded, No View Options · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SectionHeader · Expanded, No View Options · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SectionHeaderExpandedNoViewOptionsPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "All Comics",
                isExpanded = true,
                onHeaderClick = {},
                showGridListOption = false,
                currentViewMode = ViewMode.LIST,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Expanded, No View Options · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderExpandedNoViewOptionsDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "All Comics",
                isExpanded = true,
                onHeaderClick = {},
                showGridListOption = false,
                currentViewMode = ViewMode.LIST,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Collapsed, No View Options · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SectionHeader · Collapsed, No View Options · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SectionHeaderCollapsedNoViewOptionsPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Search Results",
                isExpanded = false,
                onHeaderClick = {},
                showGridListOption = false,
                currentViewMode = ViewMode.GRID,
                onViewTypeChange = {}
            )
        }
    }
}

@Preview(name = "SectionHeader · Collapsed, No View Options · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderCollapsedNoViewOptionsDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            SectionHeader(
                title = "Search Results",
                isExpanded = false,
                onHeaderClick = {},
                showGridListOption = false,
                currentViewMode = ViewMode.GRID,
                onViewTypeChange = {}
            )
        }
    }
}
