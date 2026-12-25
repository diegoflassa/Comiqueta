package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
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
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.settings.R

/** Whether the user lets Microsoft Clarity record the app's screens. Always listed: it is the only place to say so. */
internal fun LazyListScope.sessionRecordingSection(recording: SessionRecordingSwitch) {
    item {
        Text(
            text = stringResource(R.string.settings_section_privacy_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            SwitchRow(
                title = R.string.settings_session_recording_title,
                description = R.string.settings_session_recording_desc,
                checked = recording.isOn,
                guardName = "[Comiqueta][Settings] Session recording",
                onChange = recording.onChange,
            )
        }
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
    }
}

// region Previews
@Preview(name = "SessionRecordingSection · Off · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SessionRecordingSection · Off · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SessionRecordingSectionOffPreview() {
    ComiquetaThemeContent {
        LazyColumn { sessionRecordingSection(SessionRecordingSwitch()) }
    }
}

@Preview(name = "SessionRecordingSection · On · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SessionRecordingSectionOnDarkPreview() {
    ComiquetaThemeContent {
        LazyColumn { sessionRecordingSection(SessionRecordingSwitch(isOn = true)) }
    }
}

// endregion
