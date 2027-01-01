package dev.diegoflassa.comiqueta.viewer.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.core.R as CoreR

private val MESSAGE_MAX_WIDTH = 640.dp

// The bar with the way back stands over the message
private val TOP_BAR_HEIGHT = 64.dp

/** The reader's one way back, behind the guard its two buttons and the system back share (UI_RULES §19.6). */
internal class BackAction(val isEnabled: Boolean, val onClick: () -> Unit)

/** What fills the screen under the bars: the pages, or why there are none. */
@Composable
internal fun ViewerBody(
    uiState: ViewerUIState,
    isNavigationLocked: Boolean,
    onIntent: ((ViewerIntent) -> Unit)?,
    back: BackAction,
    onGestureOwnershipChange: (Boolean) -> Unit
) {
    when {
        uiState.pageCount == 0 && (uiState.isLoadingPage.isNotEmpty() || uiState.comicPath != Uri.EMPTY) -> {
            CircularProgressIndicator(color = ReaderColors.viewerBarText, modifier = Modifier.testTag(ViewerScreenTestTags.LOADING))
        }
        uiState.openError != null -> OpenErrorMessage(
            reason = uiState.openError,
            onRetry = { onIntent?.invoke(ViewerIntent.RetryOpen) },
            back = back
        )
        uiState.pageCount > 0 && uiState.isWebtoonMode -> {
            WebtoonContent(
                uiState = uiState,
                onPageSelected = { page, byReader -> onIntent?.invoke(ViewerIntent.GoToPage(page, byReader)) },
                onPagesOnScreen = { onIntent?.invoke(ViewerIntent.PagesOnScreen(it)) },
                onToggleUi = { onIntent?.invoke(ViewerIntent.ToggleUiVisibility) },
                onRetryPage = { onIntent?.invoke(ViewerIntent.RetryPage(it)) }
            )
        }
        // Another comic, another layout or the other direction is another curl: this one's places are pages or spreads, and
        // the turn, the zoom and the taps begun in it end with it
        uiState.pageCount > 0 -> key(uiState.comicPath, uiState.pageLayout, uiState.readingDirection) {
            CurlPages(uiState, isNavigationLocked, onIntent, onGestureOwnershipChange)
        }
        else -> NoComicMessage()
    }
}

/** Why the comic did not open, with the two ways on from there. */
@Composable
private fun OpenErrorMessage(reason: String, onRetry: () -> Unit, back: BackAction) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = MESSAGE_MAX_WIDTH)
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = TOP_BAR_HEIGHT),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = reason,
            color = ReaderColors.viewerErrorOnBlack,
            style = ComiquetaTheme.typography.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag(ViewerScreenTestTags.ERROR_TEXT)
        )
        // Guarded in the view model: opening again takes the button off the screen, and a second tap finds nothing to retry
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = ReaderColors.viewerBarText,
                contentColor = ReaderColors.viewerBackdrop
            ),
            modifier = Modifier.testTag(ViewerScreenTestTags.RETRY_BUTTON)
        ) {
            Text(stringResource(CoreR.string.common_retry))
        }
        TextButton(
            onClick = back.onClick,
            enabled = back.isEnabled,
            colors = ButtonDefaults.textButtonColors(contentColor = ReaderColors.viewerBarText),
            modifier = Modifier.testTag(ViewerScreenTestTags.LEAVE_BUTTON)
        ) {
            Text(stringResource(R.string.back_icon_description))
        }
    }
}

@Composable
private fun NoComicMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag(ViewerScreenTestTags.NO_COMIC),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.no_comic_loaded_title),
            style = ComiquetaTheme.typography.typography.headlineSmall,
            color = ReaderColors.viewerBarText,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.no_comic_loaded_subtitle),
            style = ComiquetaTheme.typography.typography.bodyLarge,
            color = ReaderColors.viewerBarTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

// region Previews
@Preview(name = "ViewerBody · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerBody · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerBodyEmptyPreview() {
    ComiquetaThemeContent {
        ViewerBodyPreview(ViewerUIState())
    }
}

@Preview(name = "ViewerBody · Open error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", backgroundColor = 0xFF000000)
@Preview(name = "ViewerBody · Open error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240", backgroundColor = 0xFF000000)
@Composable
private fun ViewerBodyOpenErrorPreview() {
    ComiquetaThemeContent {
        ViewerBodyPreview(ViewerUIState(openError = "This comic could not be opened. Check that its file is still on the device or card."))
    }
}

@Composable
private fun ViewerBodyPreview(uiState: ViewerUIState) {
    ViewerBody(
        uiState = uiState,
        isNavigationLocked = false,
        onIntent = null,
        back = BackAction(isEnabled = true, onClick = {}),
        onGestureOwnershipChange = {}
    )
}
// endregion
