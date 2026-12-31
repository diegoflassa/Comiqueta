package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.settings.R

/**
 * Whether the user lets Firebase report the app's failures and collect data about its use, and Microsoft Clarity record
 * its screens. Always listed: it is the only place to say so.
 */
internal fun LazyListScope.privacySwitchesSection(switches: PrivacySwitches) {
    item {
        Text(
            text = stringResource(R.string.settings_section_privacy_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = comiquetaCardColors(),
            border = comiquetaCardBorder()
        ) {
            Column {
                SwitchRow(
                    title = R.string.settings_crash_reports_title,
                    description = R.string.settings_crash_reports_desc,
                    checked = switches.crashReports.isOn,
                    guardName = "[Comiqueta][Settings] Crash reports",
                    onChange = switches.crashReports.onChange,
                )
                RowDivider()
                SwitchRow(
                    title = R.string.settings_usage_data_title,
                    description = R.string.settings_usage_data_desc,
                    checked = switches.usageData.isOn,
                    guardName = "[Comiqueta][Settings] Usage data",
                    onChange = switches.usageData.onChange,
                )
                RowDivider()
                SwitchRow(
                    title = R.string.settings_session_recording_title,
                    description = R.string.settings_session_recording_desc,
                    checked = switches.recording.isOn,
                    guardName = "[Comiqueta][Settings] Session recording",
                    onChange = switches.recording.onChange,
                )
            }
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

// region Previews
@Preview(name = "PrivacySwitchesSection · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PrivacySwitchesSection · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PrivacySwitchesSectionDefaultPreview() {
    ComiquetaThemeContent {
        LazyColumn { privacySwitchesSection(PrivacySwitches()) }
    }
}

@Preview(name = "PrivacySwitchesSection · On · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PrivacySwitchesSectionOnDarkPreview() {
    ComiquetaThemeContent {
        LazyColumn {
            privacySwitchesSection(PrivacySwitches(SwitchAnswer(isOn = true), SwitchAnswer(isOn = true)))
        }
    }
}

// endregion
