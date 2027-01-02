package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.MAX_PRELOAD_PAGES
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

internal fun LazyListScope.viewerSettingsSection(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item {
        SectionTitle(R.string.settings_section_viewer_title)
        SettingsCard {
            Column {
                PreloadRow(pages = uiState.viewerPagesToPreloadAhead, onIntent = onIntent)
                RowDivider()
                ReadingModeSelector(chosen = uiState.readingMode) { onIntent?.invoke(SettingsIntent.UpdateReadingMode(it)) }
                RowDivider()
                SwitchRow(
                    title = R.string.settings_read_right_to_left_title,
                    description = R.string.settings_read_right_to_left_desc,
                    checked = uiState.readingDirection == ReadingDirection.RIGHT_TO_LEFT,
                    guardName = "[Comiqueta][Settings] Read right to left",
                ) { isRightToLeft ->
                    val wanted = if (isRightToLeft) ReadingDirection.RIGHT_TO_LEFT else ReadingDirection.LEFT_TO_RIGHT
                    onIntent?.invoke(SettingsIntent.UpdateReadingDirection(wanted))
                }
                RowDivider()
                SwitchRow(
                    title = R.string.settings_match_edges_title,
                    description = R.string.settings_match_edges_desc,
                    checked = uiState.isEdgeMatchingEnabled,
                    guardName = "[Comiqueta][Settings] Match the edges",
                ) { onIntent?.invoke(SettingsIntent.UpdateEdgeMatching(it)) }
                RowDivider()
                SwitchRow(
                    title = R.string.settings_page_flip_sound_title,
                    description = R.string.settings_page_flip_sound_desc,
                    checked = uiState.isPageFlipSoundEnabled,
                    guardName = "[Comiqueta][Settings] Page flip sound",
                ) { onIntent?.invoke(SettingsIntent.UpdatePageFlipSoundEnabled(it)) }
                PageSoundVolumeRow(
                    percent = uiState.pageFlipSoundVolume,
                    enabled = uiState.isPageFlipSoundEnabled,
                    onChosen = { onIntent?.invoke(SettingsIntent.UpdatePageFlipSoundVolume(it)) }
                )
            }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium))
    }
}

@Composable
private fun PreloadRow(pages: Int, onIntent: ((SettingsIntent) -> Unit)?) {
    // The number is read with what it counts
    val spoken = stringResource(R.string.settings_viewer_preload_value_desc, stringResource(R.string.settings_viewer_preload_title), pages)
    ListItem(
        colors = settingsRowColors(),
        supportingContent = { Text(stringResource(R.string.settings_viewer_preload_description, MAX_PRELOAD_PAGES)) },
        trailingContent = {
            // §19 exempt, both buttons: the stepper accumulates - each tap is one page more or fewer, counted by the
            // view model from the latest value - and each end turns its own button off.
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onIntent?.invoke(SettingsIntent.StepViewerPagesToPreload(-1)) },
                    enabled = pages > 0
                ) {
                    Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.settings_viewer_preload_decrease_desc))
                }
                Text(
                    text = pages.toString(),
                    style = ComiquetaTheme.typography.typography.bodyLarge,
                    modifier = Modifier
                        .padding(horizontal = ComiquetaTheme.dimen.paddingSmall)
                        .semantics { contentDescription = spoken }
                )
                IconButton(
                    onClick = { onIntent?.invoke(SettingsIntent.StepViewerPagesToPreload(1)) },
                    enabled = pages < MAX_PRELOAD_PAGES
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.settings_viewer_preload_increase_desc))
                }
            }
        }
    ) { Text(stringResource(R.string.settings_viewer_preload_title)) }
}

/**
 * An on/off setting. The whole row is the switch, and the one drawn in it only shows it: a screen reader stops once and
 * says the name, the description and whether it is on.
 */
@Composable
internal fun SwitchRow(
    @StringRes title: Int,
    @StringRes description: Int,
    checked: Boolean,
    guardName: String,
    onChange: (Boolean) -> Unit,
) {
    val guard = rememberBounceGuard(guardName)
    ListItem(
        modifier = Modifier.toggleable(
            value = checked,
            enabled = !guard.isLocked,
            role = Role.Switch,
            onValueChange = { value -> guard.run { onChange(value) } }
        ),
        colors = settingsRowColors(),
        supportingContent = { Text(stringResource(description)) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.testTag(SettingsScreenTestTags.SWITCH),
                enabled = !guard.isLocked
            )
        }
    ) { Text(stringResource(title)) }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingMedium),
        thickness = 0.5.dp,
        color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    )
}

// region Previews
@Preview(name = "ViewerSettingsSection · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerSettingsSection · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerSettingsSectionDefaultPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = 1, readingMode = ReadingMode.DOUBLE, readingDirection = ReadingDirection.RIGHT_TO_LEFT), onIntent = null)
        }
    }
}

@Preview(name = "ViewerSettingsSection · NoPreload · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerSettingsSection · NoPreload · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerSettingsSectionNoPreloadPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = 0), onIntent = null)
        }
    }
}

@Preview(name = "ViewerSettingsSection · MaxPreload · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerSettingsSection · MaxPreload · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerSettingsSectionMaxPreloadPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = MAX_PRELOAD_PAGES, readingMode = ReadingMode.WEBTOON, isPageFlipSoundEnabled = true), onIntent = null)
        }
    }
}

// endregion
