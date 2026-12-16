package dev.diegoflassa.comiqueta.viewer.ui.components

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerIntent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState

/** What fills the screen under the bars: the pages, or why there are none. */
@Composable
internal fun ViewerBody(
    uiState: ViewerUIState,
    isNavigationLocked: Boolean,
    onIntent: ((ViewerIntent) -> Unit)?,
    onGestureOwnershipChange: (Boolean) -> Unit
) {
    when {
        uiState.pageCount == 0 && (uiState.isLoadingPage.isNotEmpty() || uiState.comicPath != Uri.EMPTY) -> {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.testTag(ViewerScreenTestTags.LOADING))
        }
        uiState.error != null -> ViewerErrorText(uiState.error, onIntent)
        uiState.pageCount > 0 && uiState.isWebtoonMode -> {
            WebtoonContent(
                uiState = uiState,
                onPageSelected = { onIntent?.invoke(ViewerIntent.GoToPage(it)) },
                onPagesOnScreen = { onIntent?.invoke(ViewerIntent.PagesOnScreen(it)) },
                onToggleUi = { onIntent?.invoke(ViewerIntent.ToggleUiVisibility) }
            )
        }
        uiState.pageCount > 0 -> CurlPages(uiState, isNavigationLocked, onIntent, onGestureOwnershipChange)
        else -> NoComicMessage()
    }
}

@Composable
private fun ViewerErrorText(error: String, onIntent: ((ViewerIntent) -> Unit)?) {
    Text(
        text = error,
        color = ComiquetaTheme.colorScheme.error,
        modifier = Modifier
            .padding(ComiquetaTheme.dimen.paddingLarge.scaled())
            .testTag(ViewerScreenTestTags.ERROR_TEXT)
            // §19 exempt: clearing the error is idempotent, and the text leaves the screen with it.
            .clickable { onIntent?.invoke(ViewerIntent.ErrorShown) },
        textAlign = TextAlign.Center
    )
}

@Composable
private fun NoComicMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(ComiquetaTheme.dimen.paddingLarge.scaled())
            .testTag(ViewerScreenTestTags.NO_COMIC),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.no_comic_loaded_title),
            style = ComiquetaTheme.typography.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.no_comic_loaded_subtitle),
            style = ComiquetaTheme.typography.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
    }
}

// region Previews
@Preview(name = "ViewerBody · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ViewerBody · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ViewerBodyEmptyPreview() {
    ComiquetaThemeContent {
        ViewerBody(uiState = ViewerUIState(), isNavigationLocked = false, onIntent = null, onGestureOwnershipChange = {})
    }
}
// endregion
