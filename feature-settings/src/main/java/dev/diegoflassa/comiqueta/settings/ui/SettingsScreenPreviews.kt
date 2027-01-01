package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

// What the Settings screen looks like in each of its states

@Preview(name = "SettingsScreenContent · With Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · With Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun SettingsScreenContentWithDataPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(
                        isGranted = true,
                        shouldShowRationale = false
                    )
                ),
                comicsFolders = listOf("content://com.android.externalstorage.documents/tree/primary%3ADCIM".toUri()),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · With Data · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun SettingsScreenContentWithDataDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(
                        isGranted = true,
                        shouldShowRationale = false
                    )
                ),
                comicsFolders = listOf("content://com.android.externalstorage.documents/tree/primary%3ADCIM".toUri()),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 0
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Empty · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenContentEmptyDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 0
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = true,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = true,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · No folders, permission missing · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · No folders, permission missing · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "SettingsScreenContent · Largest text · Phone", showBackground = true, locale = "en", fontScale = 2f, device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Largest text · Tablet", showBackground = true, locale = "en", fontScale = 2f, device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun SettingsScreenContentNoFoldersPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(
                        isGranted = false,
                        shouldShowRationale = false
                    )
                )
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Long folder name · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Long folder name · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentLongFolderPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                comicsFolders = listOf(
                    (
                        "content://com.android.externalstorage.documents/tree/primary%3ADownload%2F" +
                            "Comics%20and%20graphic%20novels%20waiting%20to%20be%20read%20next%20summer"
                        ).toUri()
                )
            )
        )
    }
}
