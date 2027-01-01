package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.ads.ShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

// The single-card sections that start an action elsewhere: the categories screen, the database, the privacy form.

private const val TAG = "SettingsScreen"

internal fun LazyListScope.manageCategoriesSection(
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item {
        val categoriesGuard = rememberBounceGuard("[Comiqueta][Settings] Categories")
        SettingsCard {
            ListItem(
                onClick = { categoriesGuard.run { onIntent?.invoke(SettingsIntent.NavigateToCategoriesClicked) } },
                enabled = !categoriesGuard.isLocked,
                colors = settingsRowColors(),
                supportingContent = { Text(stringResource(R.string.settings_manage_categories_description)) },
                leadingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.ListAlt,
                        contentDescription = stringResource(R.string.settings_manage_categories_icon_desc)
                    )
                }
            ) { Text(stringResource(R.string.settings_manage_categories_title)) }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium))
    }
}

internal fun LazyListScope.dataManagementSection(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item {
        SectionTitle(R.string.settings_section_data_management_title)
        SettingsCard {
            ListItem(
                // §19 exempt: asking again shows the same confirmation, and its Confirm carries the guard; the entry
                // is off while a clear runs.
                onClick = { onIntent?.invoke(SettingsIntent.ClearLocalDatabaseClicked) },
                enabled = !uiState.isClearingLibrary,
                modifier = Modifier.testTag(SettingsScreenTestTags.CLEAR_LIBRARY_ENTRY),
                colors = settingsRowColors(),
                supportingContent = { Text(stringResource(R.string.settings_data_clear_db_desc)) }
            ) { Text(stringResource(R.string.settings_data_clear_db_title)) }
            HorizontalDivider()
            ListItem(
                // §19 exempt: asking again shows the same confirmation, and its Confirm carries the guard.
                onClick = { onIntent?.invoke(SettingsIntent.RescanComicFoldersClicked) },
                colors = settingsRowColors(),
                supportingContent = { Text(stringResource(R.string.settings_data_rescan_folders_desc)) }
            ) { Text(stringResource(R.string.settings_data_rescan_folders_title)) }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium))
    }
}

/** The consent form's way in, and how the user is told that it did not open. */
internal data class PrivacyOptions(val show: ShowPrivacyOptions, val tell: (String) -> Unit)

/**
 * The way back to the user's consent answer: [PrivacyOptions.show] opens UMP's privacy options form. The screen lists
 * this section only where UMP requires one.
 */
internal fun LazyListScope.privacySection(options: PrivacyOptions) {
    item {
        val activity = LocalActivity.current
        val couldNotOpen = stringResource(R.string.settings_error_could_not_open_privacy_settings)
        val privacyGuard = rememberBounceGuard("[Comiqueta][Settings] Privacy")
        SettingsCard {
            ListItem(
                onClick = {
                    privacyGuard.run {
                        if (activity == null) {
                            TimberLogger.logW(
                                TAG,
                                "[Comiqueta][Settings] Activity context not available for showing privacy options form."
                            )
                            options.tell(couldNotOpen)
                        } else {
                            TimberLogger.logD(TAG, "[Comiqueta][Settings] Showing privacy options form.")
                            // AdConsent logs the form's failure, with its number and text: the user is only told
                            options.show(activity) { error -> if (error != null) options.tell(couldNotOpen) }
                        }
                    }
                },
                enabled = !privacyGuard.isLocked,
                colors = settingsRowColors(),
                supportingContent = { Text(stringResource(R.string.settings_privacy_description)) },
                leadingContent = {
                    Icon(
                        Icons.Default.Policy,
                        contentDescription = stringResource(R.string.settings_privacy_icon_desc)
                    )
                }
            ) { Text(stringResource(R.string.settings_privacy_title)) }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium))
    }
}

// region Previews
@Preview(name = "SettingsActionSections · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsActionSections · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsActionSectionsDefaultPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            manageCategoriesSection(onIntent = null)
            dataManagementSection(uiState = SettingsUIState(isLoading = false), onIntent = null)
            privacySection(PrivacyOptions(show = { _, _ -> }, tell = {}))
        }
    }
}

// endregion
