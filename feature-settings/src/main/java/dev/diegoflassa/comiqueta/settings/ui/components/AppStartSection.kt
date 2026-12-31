package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R

/** Given by `SettingsScreen`. On where nothing gives an answer, as for a user who has not chosen. */
internal val LocalReturnToLastScreen = compositionLocalOf { SwitchAnswer(isOn = true) }

/** Where the app opens after Android closed it in the background: where the user left it, or Home. */
internal fun LazyListScope.appStartSection(returnToLastScreen: SwitchAnswer) {
    item {
        SectionTitle(R.string.settings_section_app_start_title)
        SettingsCard {
            SwitchRow(
                title = R.string.settings_return_to_last_screen_title,
                description = R.string.settings_return_to_last_screen_desc,
                checked = returnToLastScreen.isOn,
                guardName = "[Comiqueta][Settings] Return to last screen",
                onChange = returnToLastScreen.onChange,
            )
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium))
    }
}

// region Previews
@Preview(name = "AppStartSection · On · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "AppStartSection · On · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun AppStartSectionOnPreview() {
    ComiquetaThemeContent {
        LazyColumn { appStartSection(SwitchAnswer(isOn = true)) }
    }
}

@Preview(name = "AppStartSection · Off · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppStartSectionOffDarkPreview() {
    ComiquetaThemeContent {
        LazyColumn { appStartSection(SwitchAnswer(isOn = false)) }
    }
}

// endregion
