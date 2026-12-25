package dev.diegoflassa.comiqueta.home.ui.stats

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.widgets.StatisticsContent

@Composable
fun StatisticsScreen(
    navigationViewModel: NavigationViewModel = hiltActivityViewModel(),
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsScreenContent(uiState = uiState, onBack = { navigationViewModel.goBack() })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatisticsScreenContent(
    uiState: StatisticsUIState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // One guard for the arrow and the system back: they are one action (UI_RULES §19)
    val backGuard = rememberBounceGuard("[Comiqueta][Statistics] Back")
    BackHandler { backGuard.run { onBack() } }

    Scaffold(
        modifier = modifier.testTag(StatisticsScreenTestTags.ROOT),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.statistics_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { backGuard.run { onBack() } },
                        enabled = !backGuard.isLocked,
                        modifier = Modifier.testTag(StatisticsScreenTestTags.BACK_BUTTON)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(dev.diegoflassa.comiqueta.core.R.string.back_button_desc)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is StatisticsUIState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag(StatisticsScreenTestTags.LOADING)
                    )
                }
                is StatisticsUIState.Success -> {
                    StatisticsContent(stats = uiState.stats)
                }
                is StatisticsUIState.Error -> {
                    Text(
                        text = stringResource(R.string.statistics_error_loading),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag(StatisticsScreenTestTags.ERROR_TEXT)
                    )
                }
            }
        }
    }
}

// region Previews

private val previewStateData = StatisticsUIState.Success(
    CollectionStats(
        totalComics = 412,
        readComics = 180,
        inProgressComics = 7,
        unreadComics = 225,
        favoriteComics = 31,
        totalCategories = 9,
        cbzCount = 260,
        cbrCount = 120,
        cb7Count = 12,
        cbtCount = 3,
        pdfCount = 17,
        lastScanTotalFiles = 431,
        lastScanProcessedComics = 412,
        topAuthors = listOf(
            AuthorStat(name = "Alan Moore", count = 14),
            AuthorStat(name = "Brian K. Vaughan", count = 11),
            AuthorStat(name = "Alejandro Jodorowsky and Jean Giraud, known to readers as Moebius", count = 6)
        )
    )
)

@Preview(name = "StatisticsScreenContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsScreenContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsScreenContentLoadingPreview() {
    ComiquetaThemeContent { StatisticsScreenContent(uiState = StatisticsUIState.Loading, onBack = {}) }
}

@Preview(name = "StatisticsScreenContent · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsScreenContent · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        StatisticsScreenContent(uiState = StatisticsUIState.Success(CollectionStats()), onBack = {})
    }
}

@Preview(name = "StatisticsScreenContent · Error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsScreenContent · Error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsScreenContentErrorPreview() {
    ComiquetaThemeContent {
        StatisticsScreenContent(uiState = StatisticsUIState.Error, onBack = {})
    }
}

@Preview(name = "StatisticsScreenContent · Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsScreenContent · Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsScreenContentDataPreview() {
    ComiquetaThemeContent { StatisticsScreenContent(uiState = previewStateData, onBack = {}) }
}

// endregion
