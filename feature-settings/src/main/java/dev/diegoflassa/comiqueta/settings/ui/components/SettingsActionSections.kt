package dev.diegoflassa.comiqueta.settings.ui.components

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.ads.ShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = comiquetaCardColors(),
            border = comiquetaCardBorder()
        ) {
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
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

internal fun LazyListScope.dataManagementSection(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item {
        Text(
            text = stringResource(R.string.settings_section_data_management_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = comiquetaCardColors(),
            border = comiquetaCardBorder()
        ) {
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
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

/**
 * The way back to the user's consent answer: [showPrivacyOptions] opens UMP's privacy options form. The screen lists
 * this section only where UMP requires one.
 */
internal fun LazyListScope.privacySection(showPrivacyOptions: ShowPrivacyOptions) {
    item {
        val context = LocalContext.current
        val activity = context as? Activity
        val errorLoadingPrivacyTemplate = stringResource(R.string.settings_error_loading_privacy_settings)
        val errorCouldNotOpenPrivacy = stringResource(R.string.settings_error_could_not_open_privacy_settings)
        val privacyGuard = rememberBounceGuard("[Comiqueta][Settings] Privacy")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = comiquetaCardColors(),
            border = comiquetaCardBorder()
        ) {
            ListItem(
                onClick = {
                    privacyGuard.run {
                        activity?.let { currentActivity ->
                            TimberLogger.logD(TAG, "[Comiqueta][Settings] Showing privacy options form.")
                            // AdConsent logs the form's failure, so only the user still has to be told
                            showPrivacyOptions(currentActivity) { error ->
                                if (error != null) {
                                    Toast.makeText(
                                        currentActivity,
                                        errorLoadingPrivacyTemplate.format(error.code, error.message),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        } ?: run {
                            TimberLogger.logW(
                                TAG,
                                "[Comiqueta][Settings] Activity context not available for showing privacy options form."
                            )
                            Toast.makeText(
                                context,
                                errorCouldNotOpenPrivacy,
                                Toast.LENGTH_SHORT
                            )
                                .show()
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
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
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
            privacySection(showPrivacyOptions = { _, _ -> })
        }
    }
}

// endregion
