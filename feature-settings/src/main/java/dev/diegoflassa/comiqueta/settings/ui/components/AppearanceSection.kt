package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.settings.R

/** Given by `SettingsScreen`. The phone's theme where nothing gives an answer, as for a user who has not chosen. */
internal val LocalThemeChoice = compositionLocalOf { ThemeChoice() }

/** How the app looks: the phone's theme, light or dark. A choice takes effect at once. */
internal fun LazyListScope.appearanceSection(choice: ThemeChoice) {
    item {
        // Before fillMaxWidth, which would otherwise hold the minimum at the window's width
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Text(
                text = stringResource(R.string.settings_section_appearance_title),
                style = ComiquetaTheme.typography.typography.titleLarge,
                modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = comiquetaCardColors(),
                border = comiquetaCardBorder()
            ) {
                Column(modifier = Modifier.padding(ComiquetaTheme.dimen.paddingLarge.scaled())) {
                    Text(
                        text = stringResource(R.string.settings_theme_title),
                        style = ComiquetaTheme.typography.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
                    )
                    ThemeSelector(choice)
                }
            }
            Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
        }
    }
}

// region Previews
@Preview(name = "AppearanceSection · System · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "AppearanceSection · System · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun AppearanceSectionPreview() {
    ComiquetaThemeContent {
        Surface {
            LazyColumn { appearanceSection(ThemeChoice()) }
        }
    }
}

@Preview(name = "AppearanceSection · Dark · Phone · Dark", showBackground = true, locale = "de", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppearanceSectionDarkPreview() {
    ComiquetaThemeContent {
        Surface {
            LazyColumn { appearanceSection(ThemeChoice(AppThemeMode.DARK)) }
        }
    }
}

@Preview(name = "AppearanceSection · Largest text · Phone", showBackground = true, locale = "en", fontScale = 2.5f, device = "spec:width=1080px,height=2520px,dpi=420")
@Composable
private fun AppearanceSectionLargeTextPreview() {
    ComiquetaThemeContent {
        Surface {
            LazyColumn { appearanceSection(ThemeChoice(AppThemeMode.LIGHT)) }
        }
    }
}
// endregion
