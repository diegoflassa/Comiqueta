package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

/** The most pages the viewer may decode ahead of the one on screen. */
internal const val MAX_PRELOAD_PAGES = 5

internal fun LazyListScope.viewerSettingsSection(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item {
        Text(
            text = stringResource(R.string.settings_section_viewer_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = comiquetaCardColors(),
            border = comiquetaCardBorder()
        ) {
            Column {
                PreloadRow(pages = uiState.viewerPagesToPreloadAhead, onIntent = onIntent)
                RowDivider()
                ReadingModeSelector(chosen = uiState.readingMode) { onIntent?.invoke(SettingsIntent.UpdateReadingMode(it)) }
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
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

@Composable
private fun PreloadRow(pages: Int, onIntent: ((SettingsIntent) -> Unit)?) {
    ListItem(
        colors = settingsRowColors(),
        supportingContent = { Text(stringResource(R.string.settings_viewer_preload_description, MAX_PRELOAD_PAGES)) },
        trailingContent = {
            // §19 exempt, both buttons: the stepper accumulates - each tap is one page more or fewer -
            // and each end turns its own button off.
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (pages > 0) onIntent?.invoke(SettingsIntent.UpdateViewerPagesToPreloadAhead(pages - 1))
                    },
                    enabled = pages > 0
                ) {
                    Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.settings_viewer_preload_decrease_desc))
                }
                Text(
                    text = pages.toString(),
                    style = ComiquetaTheme.typography.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingSmall.scaled())
                )
                IconButton(
                    onClick = {
                        if (pages < MAX_PRELOAD_PAGES) {
                            onIntent?.invoke(SettingsIntent.UpdateViewerPagesToPreloadAhead(pages + 1))
                        }
                    },
                    enabled = pages < MAX_PRELOAD_PAGES
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.settings_viewer_preload_increase_desc))
                }
            }
        }
    ) { Text(stringResource(R.string.settings_viewer_preload_title)) }
}

/** An on/off setting. The row and its switch fire the same change, so they share one guard (UI_RULES §19.6). */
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
        onClick = { guard.run { onChange(!checked) } },
        enabled = !guard.isLocked,
        colors = settingsRowColors(),
        supportingContent = { Text(stringResource(description)) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = { value -> guard.run { onChange(value) } },
                enabled = !guard.isLocked
            )
        }
    ) { Text(stringResource(title)) }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingMedium.scaled()),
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
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = 1, readingMode = ReadingMode.DOUBLE), onIntent = null)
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
