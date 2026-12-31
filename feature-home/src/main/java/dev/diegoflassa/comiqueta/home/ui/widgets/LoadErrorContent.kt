package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The list when the library could not be read. It must not look like a library with nothing in it. */
@Composable
internal fun LoadErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val retryGuard = rememberBounceGuard("[Comiqueta][Home] Retry")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp)
            .testTag(HomeScreenTestTags.LOAD_ERROR),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = stringResource(R.string.error_loading_comics_message), textAlign = TextAlign.Center)
        Button(onClick = { retryGuard.run(onRetry) }, enabled = !retryGuard.isLocked) {
            Text(stringResource(CoreR.string.common_retry))
        }
    }
}

// region Previews
@Preview(name = "LoadErrorContent · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "LoadErrorContent · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "LoadErrorContent · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoadErrorContentPreview() {
    ComiquetaThemeContent {
        Surface { LoadErrorContent(onRetry = {}) }
    }
}
// endregion
