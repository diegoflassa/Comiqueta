package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags

/** The inset Material's top bar already gives its title and its last action. */
private val BarInset = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeTopBar(onIntent: ((HomeIntent) -> Unit)?) {
    // What the page's side margin asks for over the bar's own, in a wide window
    val pastInset = LocalWindowLayout.current.sideMargin - BarInset
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(start = pastInset),
                style = ComiquetaTheme.typography.typography.titleLarge
            )
        },
        actions = { HomeTopBarActions(modifier = Modifier.padding(end = pastInset), onIntent = onIntent) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ComiquetaTheme.colorScheme.background,
            titleContentColor = ComiquetaTheme.colorScheme.onBackground,
            actionIconContentColor = ComiquetaTheme.colorScheme.onBackground
        )
    )
}

@Composable
private fun HomeTopBarActions(modifier: Modifier, onIntent: ((HomeIntent) -> Unit)?) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        val statisticsGuard = rememberBounceGuard("[Comiqueta][Home] Statistics")
        val settingsGuard = rememberBounceGuard("[Comiqueta][Home] Settings")
        IconButton(
            onClick = { statisticsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Statistics)) } },
            enabled = !statisticsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.STATISTICS_BUTTON)
        ) {
            Icon(
                imageVector = Icons.Outlined.Analytics,
                contentDescription = stringResource(R.string.statistics_title)
            )
        }
        IconButton(
            onClick = { settingsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Settings)) } },
            enabled = !settingsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.SETTINGS_BUTTON)
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.top_bar_settings_icon_desc)
            )
        }
    }
}

// region Previews
@Preview(name = "HomeTopBar · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeTopBar · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeTopBarDefaultPreview() {
    ComiquetaThemeContent { HomeTopBar(onIntent = null) }
}
// endregion
