package dev.diegoflassa.comiqueta.core.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

/** [content] in a column [maxWidth] wide at most, in the middle of the room it is given. */
@Composable
fun ReadableWidth(maxWidth: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        // Before fillMaxWidth, which would otherwise hold the minimum at the room's width
        Box(modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth()) { content() }
    }
}

// region Previews
@Preview(name = "ReadableWidth · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ReadableWidth · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ReadableWidthPreview() {
    ComiquetaThemeContent {
        Surface {
            ReadableWidth(ReadableWidths.text) {
                Text("A line of text that stays short enough to read, however wide the window it is shown in may be.")
            }
        }
    }
}
// endregion
