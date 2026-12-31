package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R

/** What a wide window shows beside Settings until Categories is opened there. */
@Composable
fun SettingsDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.settings_detail_placeholder),
            color = ComiquetaTheme.colorScheme.onSurfaceVariant,
            style = ComiquetaTheme.typography.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

// region Previews
@Preview(name = "SettingsDetailPlaceholder · Pane", showBackground = true, locale = "en", device = "spec:width=480dp,height=673dp,dpi=420")
@Preview(name = "SettingsDetailPlaceholder · Pane · Dark", showBackground = true, locale = "en", device = "spec:width=480dp,height=673dp,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsDetailPlaceholderPreview() {
    ComiquetaThemeContent {
        Surface(color = ComiquetaTheme.colorScheme.background) { SettingsDetailPlaceholder() }
    }
}
// endregion
