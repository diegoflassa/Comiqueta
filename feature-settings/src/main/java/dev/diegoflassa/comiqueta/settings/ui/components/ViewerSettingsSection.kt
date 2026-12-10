package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.foundation.clickable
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
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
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
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_viewer_preload_title)) },
                    supportingContent = { Text(stringResource(R.string.settings_viewer_preload_description, MAX_PRELOAD_PAGES)) },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val currentCount = uiState.viewerPagesToPreloadAhead
                                    if (currentCount > 0) {
                                        onIntent?.invoke(SettingsIntent.UpdateViewerPagesToPreloadAhead(currentCount - 1))
                                    }
                                },
                                enabled = uiState.viewerPagesToPreloadAhead > 0
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.settings_viewer_preload_decrease_desc))
                            }
                            Text(
                                text = uiState.viewerPagesToPreloadAhead.toString(),
                                style = ComiquetaTheme.typography.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingSmall.scaled())
                            )
                            IconButton(
                                onClick = {
                                    val currentCount = uiState.viewerPagesToPreloadAhead
                                    if (currentCount < MAX_PRELOAD_PAGES) {
                                        onIntent?.invoke(SettingsIntent.UpdateViewerPagesToPreloadAhead(currentCount + 1))
                                    }
                                },
                                enabled = uiState.viewerPagesToPreloadAhead < MAX_PRELOAD_PAGES
                            ) {
                                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.settings_viewer_preload_increase_desc))
                            }
                        }
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingMedium.scaled()),
                    thickness = 0.5.dp,
                    color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )

                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_webtoon_mode_title)) },
                    supportingContent = { Text(stringResource(R.string.settings_webtoon_mode_desc)) },
                    trailingContent = {
                        Switch(
                            checked = uiState.isWebtoonMode,
                            onCheckedChange = { onIntent?.invoke(SettingsIntent.UpdateWebtoonMode(it)) }
                        )
                    },
                    modifier = Modifier.clickable { onIntent?.invoke(SettingsIntent.UpdateWebtoonMode(!uiState.isWebtoonMode)) }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingMedium.scaled()),
                    thickness = 0.5.dp,
                    color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )

                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_double_page_mode_title)) },
                    supportingContent = { Text(stringResource(R.string.settings_double_page_mode_desc)) },
                    trailingContent = {
                        Switch(
                            checked = uiState.isDoublePageView,
                            onCheckedChange = { onIntent?.invoke(SettingsIntent.UpdateDoublePageView(it)) }
                        )
                    },
                    modifier = Modifier.clickable { onIntent?.invoke(SettingsIntent.UpdateDoublePageView(!uiState.isDoublePageView)) }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = ComiquetaTheme.dimen.paddingMedium.scaled()),
                    thickness = 0.5.dp,
                    color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )

                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_page_flip_sound_title)) },
                    supportingContent = { Text(stringResource(R.string.settings_page_flip_sound_desc)) },
                    trailingContent = {
                        Switch(
                            checked = uiState.isPageFlipSoundEnabled,
                            onCheckedChange = { onIntent?.invoke(SettingsIntent.UpdatePageFlipSoundEnabled(it)) }
                        )
                    },
                    modifier = Modifier.clickable { onIntent?.invoke(SettingsIntent.UpdatePageFlipSoundEnabled(!uiState.isPageFlipSoundEnabled)) }
                )
            }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

// region Previews
@Preview(name = "ViewerSettingsSection · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerSettingsSection · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerSettingsSectionDefaultPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = 1, isDoublePageView = true), onIntent = null)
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
            viewerSettingsSection(uiState = SettingsUIState(isLoading = false, viewerPagesToPreloadAhead = MAX_PRELOAD_PAGES, isWebtoonMode = true, isPageFlipSoundEnabled = true), onIntent = null)
        }
    }
}

// endregion
