package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import dev.diegoflassa.comiqueta.core.R as CoreR

private const val PERCENT = 100f
private const val RESULT_SHOWN_MILLIS = 4_000L

/** A strip wider than this is a long way for the eye from its words to its button. */
private val STRIP_MAX_WIDTH = 640.dp

/** The state the strip last had something to say about, so that it leaves saying the same. */
private class LastShown(var uiState: HomeUIState)

/**
 * The folder scan as a strip at the foot of the page: how far it got while it runs, and how it ended. It takes room of
 * its own. Folded it is one line and its progress; open it names the folder and the file too. A scan that went well
 * leaves by itself; one that failed stays until the user has read it. In a window folded like a book it keeps left of
 * the hinge.
 */
@Composable
internal fun ScanBanner(
    uiState: HomeUIState,
    onIntent: ((HomeIntent) -> Unit)?,
    modifier: Modifier = Modifier,
    windowLayout: WindowLayout = LocalWindowLayout.current
) {
    CloseResultEffect(uiState, onIntent)
    val isVisible = uiState.isScanningFolders || uiState.scanFinished
    val lastShown = remember { LastShown(uiState) }
    if (isVisible) lastShown.uiState = uiState
    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        ScanStrip(uiState = lastShown.uiState, windowLayout = windowLayout, onIntent = onIntent)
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
private fun ScanStrip(uiState: HomeUIState, windowLayout: WindowLayout, onIntent: ((HomeIntent) -> Unit)?) {
    var stripLeft by remember { mutableIntStateOf(0) }
    val fold = pageFold(windowLayout, stripLeft)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onPlaced { stripLeft = it.positionInWindow().x.roundToInt() }
            .endingBefore(fold, margin = 0.dp)
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = STRIP_MAX_WIDTH)
            .testTag(HomeScreenTestTags.SCAN_BANNER),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ScanSummary(uiState = uiState, modifier = Modifier.weight(1f))
                ScanEndControl(uiState = uiState, onIntent = onIntent)
            }
            if (!uiState.scanFinished) {
                LinearProgressIndicator(
                    progress = { uiState.scanProgress / PERCENT },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, end = 12.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .testTag(HomeScreenTestTags.SCAN_PROGRESS),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ScanSummary(uiState: HomeUIState, modifier: Modifier = Modifier) {
    val isFolded = uiState.isScanProgressMinimized && !uiState.scanFinished
    Column(modifier = modifier) {
        Text(
            text = scanStatusText(uiState),
            style = MaterialTheme.typography.titleSmall,
            maxLines = if (isFolded) 1 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (!uiState.isScanProgressMinimized && !uiState.scanFinished) {
            uiState.currentFolderName?.let { ScanLine(stringResource(R.string.scanning_current_folder, it)) }
            uiState.currentComicName?.let { ScanLine(stringResource(R.string.scanning_current_comic, it)) }
        }
    }
}

/** One line cut in its middle: a long name keeps its start and its end, where the number of an issue is. */
@Composable
private fun ScanLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.MiddleEllipsis
    )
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

/** At the strip's end: OK once the scan is over, and until then the button that folds it or opens it. */
@Composable
private fun ScanEndControl(uiState: HomeUIState, onIntent: ((HomeIntent) -> Unit)?) {
    if (uiState.scanFinished) {
        // §19 exempt: dismissing the result is idempotent, and the button leaves with it.
        TextButton(
            onClick = { onIntent?.invoke(HomeIntent.DismissScanResult) },
            modifier = Modifier.testTag(HomeScreenTestTags.SCAN_DISMISS)
        ) {
            Text(text = stringResource(R.string.scan_finished_ok))
        }
    } else {
        val foldGuard = rememberBounceGuard("[Comiqueta][Home] Scan strip fold")
        IconButton(
            onClick = { foldGuard.run { onIntent?.invoke(HomeIntent.ToggleScanProgressMinimization) } },
            enabled = !foldGuard.isLocked
        ) {
            // The strip is at the foot of the page, so it opens upwards
            Icon(
                imageVector = if (uiState.isScanProgressMinimized) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (uiState.isScanProgressMinimized) {
                    stringResource(R.string.expand_progress)
                } else {
                    stringResource(R.string.minimize_progress)
                }
            )
        }
    }
}

// region Previews
private val previewStateScanning = HomeUIState(
    isScanningFolders = true,
    scanProgress = 40,
    scanTotalFiles = 120,
    scanProcessedFiles = 48,
    processedComicsCount = 45,
    currentFolderName = "Saga",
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
@Preview(name = "ScanBanner · Folded · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Composable
private fun ScanBannerFoldedPreview() {
    ComiquetaThemeContent { ScanBanner(uiState = previewStateScanning.copy(isScanProgressMinimized = true), onIntent = null) }
}
// endregion
