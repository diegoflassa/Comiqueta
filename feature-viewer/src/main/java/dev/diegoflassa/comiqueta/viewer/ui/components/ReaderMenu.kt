package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.label
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.core.R as CoreR

/** Material's own fade for what cannot be tapped. */
private const val DISABLED_ITEM_ALPHA = 0.38f

/** The reader's menu: how the pages are laid out, and what can be done with the one on screen. */
@Composable
internal fun ReaderMenu(uiState: ViewerUIState, onIntent: ((ViewerIntent) -> Unit)?) {
    var showMenu by remember { mutableStateOf(false) }
    val menuGuard = rememberBounceGuard("[Comiqueta][Viewer] Overflow menu")
    IconButton(
        onClick = { menuGuard.run { showMenu = true } },
        enabled = !menuGuard.isLocked,
        modifier = Modifier.testTag(ViewerScreenTestTags.MENU_BUTTON)
    ) {
        Icon(
            Icons.Default.MoreVert,
            contentDescription = stringResource(CoreR.string.common_more_options)
        )
    }
    DropdownMenu(
        expanded = showMenu,
        onDismissRequest = { showMenu = false },
        // A menu casts a shadow, which would show through a translucent one
        containerColor = ReaderColors.viewerBarSurface.copy(alpha = 1f)
    ) {
        ReaderMenuEntries(uiState) { intent ->
            showMenu = false
            if (intent != null) onIntent?.invoke(intent)
        }
    }
}

/** [onChoose] closes the menu, and gets nothing to do when what was chosen is already so. */
@Composable
private fun ReaderMenuEntries(uiState: ViewerUIState, onChoose: (ViewerIntent?) -> Unit) {
    Text(
        text = stringResource(CoreR.string.common_reading_mode),
        style = ComiquetaTheme.typography.typography.titleSmall,
        color = ReaderColors.viewerBarTextSecondary,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { heading() }
    )
    Column(modifier = Modifier.selectableGroup()) {
        ReadingMode.entries.forEach { mode ->
            val isChosen = mode == uiState.readingMode
            DropdownMenuItem(
                modifier = Modifier
                    .semantics {
                        role = Role.RadioButton
                        selected = isChosen
                    }
                    .testTag(ViewerScreenTestTags.readingModeItem(mode)),
                text = { Text(stringResource(mode.label)) },
                leadingIcon = {
                    RadioButton(
                        selected = isChosen,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = ReaderColors.viewerBarText,
                            unselectedColor = ReaderColors.viewerBarTextSecondary
                        )
                    )
                },
                colors = MenuDefaults.itemColors(textColor = ReaderColors.viewerBarText),
                // §19 exempt: the mode is set, not switched, so a second tap sets the same one
                onClick = { onChoose(ViewerIntent.ChooseReadingMode(mode).takeUnless { isChosen }) }
            )
        }
    }
    HorizontalDivider(color = ReaderColors.viewerSliderRest, modifier = Modifier.padding(vertical = 8.dp))
    DropdownMenuItem(
        modifier = Modifier.testTag(ViewerScreenTestTags.SET_AS_COVER_ITEM),
        text = { Text(stringResource(R.string.set_as_cover)) },
        // The write is guarded in the view model; its phase disables the item meanwhile.
        enabled = !uiState.isSettingCover,
        colors = MenuDefaults.itemColors(
            textColor = ReaderColors.viewerBarText,
            disabledTextColor = ReaderColors.viewerBarText.copy(alpha = DISABLED_ITEM_ALPHA)
        ),
        onClick = { onChoose(ViewerIntent.SetAsCover) }
    )
}

// region Previews
@Preview(name = "ReaderMenu · Entries · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", backgroundColor = 0xFF000000)
@Preview(name = "ReaderMenu · Entries · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240", backgroundColor = 0xFF000000)
@Composable
private fun ReaderMenuEntriesPreview() {
    ComiquetaThemeContent {
        Surface(color = ReaderColors.viewerBarSurface) {
            Column {
                ReaderMenuEntries(uiState = ViewerUIState(pageCount = 10, readingMode = ReadingMode.AUTOMATIC), onChoose = {})
            }
        }
    }
}
// endregion
