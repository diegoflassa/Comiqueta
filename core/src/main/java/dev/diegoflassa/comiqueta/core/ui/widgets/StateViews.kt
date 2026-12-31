package dev.diegoflassa.comiqueta.core.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard

/** Work in progress: a spinner in the middle of the area being loaded. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Nothing to show: an icon, a title, one sentence, and one button when there is something to do. */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    action: StateAction? = null
) {
    StateColumn(modifier) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = ComiquetaTheme.colorScheme.onSurfaceVariant)
        }
        Text(text = title, style = ComiquetaTheme.typography.typography.titleMedium, textAlign = TextAlign.Center)
        Text(text = message, style = ComiquetaTheme.typography.typography.bodyMedium, textAlign = TextAlign.Center)
        action?.let { GuardedButton(it) }
    }
}

/** Something could not be read: what, in plain words, and Retry. */
@Composable
fun ErrorState(message: String, guardName: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    StateColumn(modifier) {
        Text(text = message, style = ComiquetaTheme.typography.typography.bodyLarge, textAlign = TextAlign.Center)
        GuardedButton(StateAction(stringResource(R.string.common_retry), guardName, onRetry))
    }
}

@Composable
private fun StateColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        content = content
    )
}

@Composable
private fun GuardedButton(action: StateAction) {
    val guard = rememberBounceGuard(action.guardName)
    Button(onClick = { guard.run(action.onClick) }, enabled = !guard.isLocked) {
        Text(action.label)
    }
}

// region Previews
@Preview(name = "LoadingState · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "LoadingState · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun LoadingStatePreview() {
    ComiquetaThemeContent { Surface { LoadingState() } }
}

@Preview(name = "EmptyState · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "EmptyState · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun EmptyStatePreview() {
    ComiquetaThemeContent {
        Surface {
            EmptyState(
                title = "No comics yet",
                message = "Add the folder your comics are in.",
                action = StateAction("Add folder", "[Comiqueta][Preview]") {}
            )
        }
    }
}

@Preview(name = "ErrorState · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ErrorState · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ErrorState · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ErrorStatePreview() {
    ComiquetaThemeContent {
        Surface { ErrorState(message = "The statistics could not be loaded.", guardName = "[Comiqueta][Preview]", onRetry = {}) }
    }
}
// endregion
