package dev.diegoflassa.comiqueta.settings.ui.components

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.errorOnBackground
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.BounceGuard
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

private const val TAG = "SettingsScreen"

internal fun LazyListScope.monitoredFoldersSection(
    uiState: SettingsUIState,
    openFolderGuard: BounceGuard,
    removeFolderGuard: BounceGuard,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item { // Monitored Folders Section Title
        Text(
            text = stringResource(R.string.settings_section_monitored_folders_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
    }
    // Button to add new folder
    item {
        Button(
            onClick = { onIntent?.invoke(SettingsIntent.AddFolderClicked) },
            enabled = !uiState.isAddFolderInFlight,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(SettingsScreenTestTags.ADD_FOLDER_BUTTON)
        ) {
            Text(stringResource(R.string.settings_add_folder_button))
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerSmall.scaled()))
    }

    if (uiState.comicsFolders.isEmpty()) {
        item {
            Text(
                stringResource(R.string.settings_monitored_folders_empty),
                modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall.scaled()),
                textAlign = TextAlign.Center
            )
        }
    } else {
        items(
            uiState.comicsFolders, // Directly use the list
            key = { folderUri -> folderUri.toString() }
        ) { folderUri ->
            ComicsFolderUriItem(
                folderUri = folderUri,
                openFolderGuard = openFolderGuard,
                removeFolderGuard = removeFolderGuard,
                onIntent = onIntent
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun ComicsFolderUriItem(
    folderUri: Uri,
    openFolderGuard: BounceGuard,
    removeFolderGuard: BounceGuard,
    onIntent: ((SettingsIntent) -> Unit)? = null
) {
    val path = remember(folderUri) { folderUri.path ?: "Unknown path" }
    // Attempt to decode the path, but gracefully handle if it's already decoded or malformed
    val decodedPath = remember(path) {
        try {
            Uri.decode(path)
        } catch (e: IllegalArgumentException) {
            TimberLogger.logW(TAG, "[Comiqueta][Settings] failed to decode path=${LogRedaction.path(path)}", e)
            path // Fallback to the original path if decoding fails
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(SettingsScreenTestTags.FOLDER_ITEM)
            .clickable(enabled = !openFolderGuard.isLocked) {
                openFolderGuard.run { onIntent?.invoke(SettingsIntent.OpenFolder(folderUri)) }
            }
            .padding(vertical = ComiquetaTheme.dimen.paddingMedium.scaled()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = decodedPath,
            modifier = Modifier
                .weight(1f)
                .padding(end = ComiquetaTheme.dimen.paddingSmall.scaled()),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2, // Allow up to 2 lines for longer paths
            style = ComiquetaTheme.typography.typography.bodyMedium
        )
        IconButton(
            onClick = { removeFolderGuard.run { onIntent?.invoke(SettingsIntent.RemoveFolderClicked(folderUri)) } },
            enabled = !removeFolderGuard.isLocked
        ) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = stringResource(R.string.settings_remove_folder_action_desc),
                tint = ComiquetaTheme.colorScheme.errorOnBackground
            )
        }
    }
}

// region Previews
private val previewStateFolders = SettingsUIState(
    isLoading = false,
    comicsFolders = listOf(
        "content://com.android.externalstorage.documents/tree/primary%3AComics".toUri(),
        "content://com.android.externalstorage.documents/tree/primary%3ADownload%2FComics%2FMarvel%2FThe%20Amazing%20Spider-Man%20(2018)%2FAnnuals%20and%20Specials".toUri()
    )
)

@Preview(name = "MonitoredFoldersSection · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "MonitoredFoldersSection · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun MonitoredFoldersSectionEmptyPreview() {
    ComiquetaThemeContent {
        val openFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview open folder")
        val removeFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview remove folder")
        LazyColumn {
            monitoredFoldersSection(
                uiState = SettingsUIState(isLoading = false),
                openFolderGuard = openFolderGuard,
                removeFolderGuard = removeFolderGuard,
                onIntent = null
            )
        }
    }
}

@Preview(name = "MonitoredFoldersSection · Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "MonitoredFoldersSection · Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun MonitoredFoldersSectionDataPreview() {
    ComiquetaThemeContent {
        val openFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview open folder")
        val removeFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview remove folder")
        LazyColumn {
            monitoredFoldersSection(
                uiState = previewStateFolders,
                openFolderGuard = openFolderGuard,
                removeFolderGuard = removeFolderGuard,
                onIntent = null
            )
        }
    }
}

@Preview(name = "MonitoredFoldersSection · Busy · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "MonitoredFoldersSection · Busy · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun MonitoredFoldersSectionBusyPreview() {
    ComiquetaThemeContent {
        val openFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview open folder")
        val removeFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Preview remove folder")
        LazyColumn {
            monitoredFoldersSection(
                uiState = previewStateFolders.copy(isAddFolderInFlight = true),
                openFolderGuard = openFolderGuard,
                removeFolderGuard = removeFolderGuard,
                onIntent = null
            )
        }
    }
}

// endregion
