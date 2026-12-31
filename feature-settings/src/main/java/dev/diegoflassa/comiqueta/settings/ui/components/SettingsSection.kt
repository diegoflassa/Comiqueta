package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.settings.R

/** A section's heading, which a screen reader can jump to. */
@Composable
internal fun SectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = ComiquetaTheme.typography.typography.titleLarge,
        modifier = Modifier
            .padding(top = ComiquetaTheme.dimen.paddingLarge, bottom = ComiquetaTheme.dimen.paddingSmall)
            .semantics { heading() }
    )
}

/** The card a section's rows stand on. */
@Composable
internal fun SettingsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = comiquetaCardColors(),
        border = comiquetaCardBorder(),
        content = content
    )
}

// region Previews
@Preview(name = "SettingsSection · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsSection · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsSectionPreview() {
    ComiquetaThemeContent {
        SettingsCard {
            SectionTitle(R.string.settings_section_viewer_title)
            ListItem(colors = settingsRowColors()) { Text(stringResource(R.string.settings_viewer_preload_title)) }
        }
    }
}
// endregion
