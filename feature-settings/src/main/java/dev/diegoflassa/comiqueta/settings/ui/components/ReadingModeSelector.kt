package dev.diegoflassa.comiqueta.settings.ui.components

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.label
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The four ways the reader lays pages out, one of them chosen, each with what it does. */
@Composable
internal fun ReadingModeSelector(chosen: ReadingMode, onChoose: (ReadingMode) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = stringResource(CoreR.string.common_reading_mode),
            style = ComiquetaTheme.typography.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Column(modifier = Modifier.selectableGroup()) {
            ReadingMode.entries.forEach { mode ->
                ReadingModeOption(
                    mode = mode,
                    isChosen = mode == chosen,
                    // §19 exempt: picking the mode in use writes nothing, and picking another is one choice
                    onClick = { if (mode != chosen) onChoose(mode) }
                )
            }
        }
    }
}

@Composable
private fun ReadingModeOption(mode: ReadingMode, isChosen: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick)
            .testTag(SettingsScreenTestTags.readingModeOption(mode))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(selected = isChosen, onClick = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(mode.label), style = ComiquetaTheme.typography.typography.bodyLarge)
            Text(
                text = stringResource(mode.description),
                style = ComiquetaTheme.typography.typography.bodyMedium,
                color = ComiquetaTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@get:StringRes
private val ReadingMode.description: Int
    get() = when (this) {
        ReadingMode.SINGLE -> R.string.settings_reading_mode_single_desc
        ReadingMode.DOUBLE -> R.string.settings_reading_mode_double_desc
        ReadingMode.AUTOMATIC -> R.string.settings_reading_mode_automatic_desc
        ReadingMode.WEBTOON -> R.string.settings_reading_mode_webtoon_desc
    }

// region Previews
@Preview(name = "ReadingModeSelector · Automatic · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ReadingModeSelector · Automatic · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ReadingModeSelector · Automatic · Phone · Dark", showBackground = true, locale = "de", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReadingModeSelectorPreview() {
    ComiquetaThemeContent {
        Surface {
            ReadingModeSelector(chosen = ReadingMode.AUTOMATIC, onChoose = {})
        }
    }
}
// endregion
