package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.delay
import dev.diegoflassa.comiqueta.core.R as CoreR

private const val PERCENT = 100f
private const val RESULT_SHOWN_MILLIS = 4_000L

/** The state the banner last had something to say about, so that it fades out saying the same. */
private class LastShown(var uiState: HomeUIState)

/**
 * The folder scan over the list: how far it got while it runs, and how it ended. It covers the search box, so a scan
 * that went well leaves by itself; one that failed stays until the user has read it.
 */
@Composable
internal fun ScanBanner(
    uiState: HomeUIState,
    onIntent: ((HomeIntent) -> Unit)?,
    modifier: Modifier = Modifier
) {
    CloseResultEffect(uiState, onIntent)
    val isVisible = uiState.isScanningFolders || uiState.scanFinished
    val lastShown = remember { LastShown(uiState) }
    if (isVisible) lastShown.uiState = uiState
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        ScanCard(uiState = lastShown.uiState, onIntent = onIntent)
    }
}

/** Closes the result of a scan that did not fail, after the time the user's accessibility settings ask for. */
@Composable
private fun CloseResultEffect(uiState: HomeUIState, onIntent: ((HomeIntent) -> Unit)?) {
    val closesByItself = uiState.scanFinished && !uiState.scanFailed
    val currentOnIntent by rememberUpdatedState(onIntent)
    val accessibilityManager = LocalAccessibilityManager.current
    LaunchedEffect(closesByItself) {
        if (closesByItself) {
            delay(
                accessibilityManager?.calculateRecommendedTimeoutMillis(
                    originalTimeoutMillis = RESULT_SHOWN_MILLIS,
                    containsText = true,
                    containsControls = true
                ) ?: RESULT_SHOWN_MILLIS
            )
            currentOnIntent?.invoke(HomeIntent.DismissScanResult)
        }
    }
}

@Composable
private fun ScanCard(uiState: HomeUIState, onIntent: ((HomeIntent) -> Unit)?) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(ComiquetaTheme.dimen.paddingMedium.scaled())
            .testTag(HomeScreenTestTags.SCAN_BANNER),
        shape = RoundedCornerShape(8.dp.scaled()),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = comiquetaCardBorder(),
        tonalElevation = 4.dp.scaled(),
        shadowElevation = 8.dp.scaled()
    ) {
        val scanBannerGuard = rememberBounceGuard("[Comiqueta][Home] Scan banner")
        Column(
            modifier = Modifier
                .clickable(enabled = !scanBannerGuard.isLocked) {
                    scanBannerGuard.run { onIntent?.invoke(HomeIntent.ToggleScanProgressMinimization) }
                }
                .padding(ComiquetaTheme.dimen.paddingSmall.scaled()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ScanSummary(uiState = uiState, modifier = Modifier.weight(1f))
                ScanEndControl(uiState = uiState, onIntent = onIntent)
            }
            if (!uiState.isScanProgressMinimized && !uiState.scanFinished) {
                ScanProgressBar(progress = uiState.scanProgress)
            }
        }
    }
}

@Composable
private fun ScanSummary(uiState: HomeUIState, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = scanStatusText(uiState),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        if (!uiState.isScanProgressMinimized && !uiState.scanFinished && uiState.currentComicName != null) {
            Text(
                text = stringResource(
                    R.string.scanning_current_comic,
                    uiState.currentComicName
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun scanStatusText(uiState: HomeUIState): String = when {
    uiState.scanFinished -> uiState.scanResultMessage ?: stringResource(R.string.scan_completed)
    uiState.scanTotalFiles > 0 -> stringResource(
        R.string.scanning_folders_progress_detail,
        uiState.scanProgress,
        pluralStringResource(
            CoreR.plurals.common_scan_files_progress,
            uiState.scanTotalFiles,
            uiState.scanProcessedFiles,
            uiState.scanTotalFiles
        ),
        pluralStringResource(
            CoreR.plurals.common_scan_comics_count,
            uiState.processedComicsCount,
            uiState.processedComicsCount
        )
    )
    uiState.scanProgress > 0 -> stringResource(R.string.scanning_folders_progress, uiState.scanProgress)
    else -> stringResource(R.string.scanning_folders)
}

/** At the banner's end: OK once the scan is over, and until then the chevron that says it folds. */
@Composable
private fun ScanEndControl(uiState: HomeUIState, onIntent: ((HomeIntent) -> Unit)?) {
    if (uiState.scanFinished) {
        // §19 exempt: dismissing the result is idempotent, and the button leaves with it.
        TextButton(
            onClick = { onIntent?.invoke(HomeIntent.DismissScanResult) },
            modifier = Modifier.testTag(HomeScreenTestTags.SCAN_DISMISS)
        ) {
            Text(
                text = stringResource(R.string.scan_finished_ok),
                color = MaterialTheme.colorScheme.primary
            )
        }
    } else {
        Icon(
            imageVector = if (uiState.isScanProgressMinimized) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
            contentDescription = if (uiState.isScanProgressMinimized) {
                stringResource(R.string.expand_progress)
            } else {
                stringResource(R.string.minimize_progress)
            },
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun ScanProgressBar(progress: Int) {
    Spacer(modifier = Modifier.height(8.dp.scaled()))
    LinearProgressIndicator(
        progress = { progress / PERCENT },
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp.scaled())
            .clip(CircleShape)
            .testTag(HomeScreenTestTags.SCAN_PROGRESS),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}

// region Previews
private val previewStateScanning = HomeUIState(
    isScanningFolders = true,
    scanProgress = 40,
    scanTotalFiles = 120,
    scanProcessedFiles = 48,
    processedComicsCount = 45,
    currentComicName = "Saga, Vol. 1"
)

@Preview(name = "ScanBanner · Running · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ScanBanner · Running · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ScanBannerRunningPreview() {
    ComiquetaThemeContent { ScanBanner(uiState = previewStateScanning, onIntent = null) }
}

@Preview(name = "ScanBanner · Finished · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ScanBanner · Finished · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ScanBannerFinishedPreview() {
    ComiquetaThemeContent {
        ScanBanner(uiState = HomeUIState(scanFinished = true, scanResultMessage = "45 comics added"), onIntent = null)
    }
}
// endregion
