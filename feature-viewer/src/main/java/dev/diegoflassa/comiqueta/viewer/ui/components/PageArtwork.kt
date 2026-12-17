package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.viewer.R

/** A page's artwork, or a spread's two pages side by side. [pageNumber] is the first one's. */
@Composable
internal fun PageArtwork(primary: ImageBitmap, secondary: ImageBitmap?, pageNumber: Int, modifier: Modifier = Modifier) {
    // White paper under the artwork alone, for a page drawn on a transparent background
    val paper = Modifier.background(ComiquetaTheme.colorScheme.surfaceVariant)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            bitmap = primary,
            contentDescription = stringResource(R.string.comic_page_description, pageNumber),
            contentScale = ContentScale.Fit,
            modifier = if (secondary != null) paper.weight(1f) else paper
        )
        if (secondary != null) {
            Image(
                bitmap = secondary,
                contentDescription = stringResource(R.string.comic_page_description, pageNumber + 1),
                contentScale = ContentScale.Fit,
                modifier = paper.weight(1f)
            )
        }
    }
}

/** A page whose artwork is not there: the spinner while it loads, otherwise its number. */
@Composable
internal fun PagePlaceholder(isLoading: Boolean, pageNumber: Int) {
    Box(
        Modifier
            .fillMaxSize()
            .background(ComiquetaTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White)
        } else {
            Text(
                stringResource(R.string.comic_page_description, pageNumber),
                color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
