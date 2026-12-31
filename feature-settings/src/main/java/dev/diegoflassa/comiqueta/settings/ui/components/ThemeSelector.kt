package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags

/** Past this text size the three words no longer share a row, and the options are stacked. */
private const val LARGEST_ONE_ROW_FONT_SCALE = 2f

/** The three themes, one of them chosen: side by side, or one under the other with very large text. */
@Composable
internal fun ThemeSelector(choice: ThemeChoice) {
    // §19 exempt, every option: picking the theme in use writes nothing, and picking another is one choice
    val choose = { mode: AppThemeMode -> if (mode != choice.mode) choice.onChange(mode) }
    if (LocalDensity.current.fontScale > LARGEST_ONE_ROW_FONT_SCALE) {
        StackedThemes(choice.mode, choose)
    } else {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AppThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = mode == choice.mode,
                    onClick = { choose(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, AppThemeMode.entries.size),
                    modifier = Modifier.testTag(SettingsScreenTestTags.themeOption(mode))
                ) {
                    Text(stringResource(mode.label))
                }
            }
        }
    }
}

@Composable
private fun StackedThemes(chosen: AppThemeMode, onChoose: (AppThemeMode) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        AppThemeMode.entries.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(selected = mode == chosen, role = Role.RadioButton) { onChoose(mode) }
                    .testTag(SettingsScreenTestTags.themeOption(mode)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = mode == chosen, onClick = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text(stringResource(mode.label))
            }
        }
    }
}

@get:StringRes
private val AppThemeMode.label: Int
    get() = when (this) {
        AppThemeMode.SYSTEM -> R.string.settings_theme_system
        AppThemeMode.LIGHT -> R.string.settings_theme_light
        AppThemeMode.DARK -> R.string.settings_theme_dark
    }
