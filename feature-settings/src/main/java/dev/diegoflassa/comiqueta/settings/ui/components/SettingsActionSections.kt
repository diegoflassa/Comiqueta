package dev.diegoflassa.comiqueta.settings.ui.components

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.clickable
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
import com.google.android.ump.UserMessagingPlatform
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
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
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !categoriesGuard.isLocked) {
                    categoriesGuard.run { onIntent?.invoke(SettingsIntent.NavigateToCategoriesClicked) }
                },
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_manage_categories_title)) },
                supportingContent = { Text(stringResource(R.string.settings_manage_categories_description)) },
                leadingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.ListAlt,
                        contentDescription = stringResource(R.string.settings_manage_categories_icon_desc)
                    )
                }
            )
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
        Card(modifier = Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_data_clear_db_title)) },
                supportingContent = { Text(stringResource(R.string.settings_data_clear_db_desc)) },
                // §19 exempt: asking again shows the same confirmation, and its Confirm carries the guard; the entry
                // is off while a clear runs.
                modifier = Modifier
                    .testTag(SettingsScreenTestTags.CLEAR_LIBRARY_ENTRY)
                    .clickable(enabled = !uiState.isClearingLibrary) {
                        onIntent?.invoke(SettingsIntent.ClearLocalDatabaseClicked)
                    }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_data_rescan_folders_title)) },
                supportingContent = { Text(stringResource(R.string.settings_data_rescan_folders_desc)) },
                // §19 exempt: asking again shows the same confirmation, and its Confirm carries the guard.
                modifier = Modifier.clickable { onIntent?.invoke(SettingsIntent.RescanComicFoldersClicked) }
            )
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

internal fun LazyListScope.privacySection() {
    item {
        val context = LocalContext.current
        val activity = context as? Activity
        val errorLoadingPrivacyTemplate = stringResource(R.string.settings_error_loading_privacy_settings)
        val errorCouldNotOpenPrivacy = stringResource(R.string.settings_error_could_not_open_privacy_settings)
        val privacyGuard = rememberBounceGuard("[Comiqueta][Settings] Privacy")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !privacyGuard.isLocked) {
                    privacyGuard.run {
                        activity?.let { currentActivity ->
                            TimberLogger.logD(TAG, "[Comiqueta][Settings] Showing privacy options form.")
                            UserMessagingPlatform.showPrivacyOptionsForm(currentActivity) { formError ->
                                if (formError != null) {
                                    TimberLogger.logE(
                                        TAG,
                                        "[Comiqueta][Settings] Error showing privacy options form: ${formError.message}",
                                        Exception("${formError.errorCode}-${formError.message}")
                                    )
                                    Toast.makeText(
                                        currentActivity,
                                        errorLoadingPrivacyTemplate.format(formError.errorCode, formError.message),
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
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_privacy_title)) },
                supportingContent = { Text(stringResource(R.string.settings_privacy_description)) },
                leadingContent = {
                    Icon(
                        Icons.Default.Policy,
                        contentDescription = stringResource(R.string.settings_privacy_icon_desc)
                    )
                }
            )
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
            privacySection()
        }
    }
}

// endregion
