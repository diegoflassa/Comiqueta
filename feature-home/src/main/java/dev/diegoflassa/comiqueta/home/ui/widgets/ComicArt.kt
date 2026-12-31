package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R

/**
 * A comic's cover art, whole, on a ground that shows where a page of another shape ends. It is loaded at the size it
 * is shown at, never at the size of the file. The comic's title always stands by it, so it says nothing of its own.
 */
@Composable
internal fun ComicArt(comic: Comic?, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.ic_placeholder_comic)
    AsyncImage(
        model = comic?.coverPath?.takeIf { it.isNotBlank() } ?: comic?.filePath?.takeIf { it.isNotBlank() },
        contentDescription = null,
        contentScale = ContentScale.Fit,
        placeholder = placeholder,
        error = placeholder,
        modifier = modifier.background(ComiquetaTheme.colorScheme.surfaceContainerHighest),
    )
}

// region Previews
@Preview(name = "ComicArt · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicArt · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ComicArt · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComicArtPreview() {
    ComiquetaThemeContent {
        Surface { ComicArt(comic = null, modifier = Modifier.size(width = 112.dp, height = 168.dp)) }
    }
}
// endregion
