package dev.diegoflassa.comiqueta.core.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntRect
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout

private const val SMALL_PHONE = "spec:width=360dp,height=640dp,dpi=240"
private const val PHONE = "spec:width=411dp,height=891dp,dpi=240"
private const val PHONE_SIDEWAYS = "spec:width=891dp,height=411dp,dpi=240"
private const val FOLDABLE = "spec:width=673dp,height=841dp,dpi=240"
private const val FOLDABLE_SIDEWAYS = "spec:width=841dp,height=673dp,dpi=240"
private const val TABLET = "spec:width=800dp,height=1280dp,dpi=160"
private const val TABLET_SIDEWAYS = "spec:width=1280dp,height=800dp,dpi=160"
private const val DESKTOP = "spec:width=1920dp,height=1080dp,dpi=160"
private const val DARK = Configuration.UI_MODE_NIGHT_YES
private const val LARGE_TEXT = 2f

/** One state of a screen on eight window sizes, in light and in dark (PREVIEW_STANDARD.md §1.2). */
@Preview(name = "Small phone · Light", locale = "en", showBackground = true, device = SMALL_PHONE)
@Preview(name = "Small phone · Dark", locale = "en", showBackground = true, device = SMALL_PHONE, uiMode = DARK)
@Preview(name = "Phone · Light", locale = "en", showBackground = true, device = PHONE)
@Preview(name = "Phone · Dark", locale = "en", showBackground = true, device = PHONE, uiMode = DARK)
@Preview(name = "Phone sideways · Light", locale = "en", showBackground = true, device = PHONE_SIDEWAYS)
@Preview(name = "Phone sideways · Dark", locale = "en", showBackground = true, device = PHONE_SIDEWAYS, uiMode = DARK)
@Preview(name = "Foldable · Light", locale = "en", showBackground = true, device = FOLDABLE)
@Preview(name = "Foldable · Dark", locale = "en", showBackground = true, device = FOLDABLE, uiMode = DARK)
@Preview(name = "Foldable sideways · Light", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS)
@Preview(name = "Foldable sideways · Dark", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS, uiMode = DARK)
@Preview(name = "Tablet · Light", locale = "en", showBackground = true, device = TABLET)
@Preview(name = "Tablet · Dark", locale = "en", showBackground = true, device = TABLET, uiMode = DARK)
@Preview(name = "Tablet sideways · Light", locale = "en", showBackground = true, device = TABLET_SIDEWAYS)
@Preview(name = "Tablet sideways · Dark", locale = "en", showBackground = true, device = TABLET_SIDEWAYS, uiMode = DARK)
@Preview(name = "Desktop · Light", locale = "en", showBackground = true, device = DESKTOP)
@Preview(name = "Desktop · Dark", locale = "en", showBackground = true, device = DESKTOP, uiMode = DARK)
annotation class ComiquetaScreenPreviews

/** The windows of 840 dp and more, where two screens can show side by side. */
@Preview(name = "Phone sideways · Light", locale = "en", showBackground = true, device = PHONE_SIDEWAYS)
@Preview(name = "Phone sideways · Dark", locale = "en", showBackground = true, device = PHONE_SIDEWAYS, uiMode = DARK)
@Preview(name = "Foldable sideways · Light", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS)
@Preview(name = "Foldable sideways · Dark", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS, uiMode = DARK)
@Preview(name = "Tablet sideways · Light", locale = "en", showBackground = true, device = TABLET_SIDEWAYS)
@Preview(name = "Tablet sideways · Dark", locale = "en", showBackground = true, device = TABLET_SIDEWAYS, uiMode = DARK)
@Preview(name = "Desktop · Light", locale = "en", showBackground = true, device = DESKTOP)
@Preview(name = "Desktop · Dark", locale = "en", showBackground = true, device = DESKTOP, uiMode = DARK)
annotation class ComiquetaWidePreviews

/** A state of a screen that the eight sizes would not tell apart: a phone and a tablet, in light and in dark. */
@Preview(name = "Phone · Light", locale = "en", showBackground = true, device = PHONE)
@Preview(name = "Phone · Dark", locale = "en", showBackground = true, device = PHONE, uiMode = DARK)
@Preview(name = "Tablet · Light", locale = "en", showBackground = true, device = TABLET)
@Preview(name = "Tablet · Dark", locale = "en", showBackground = true, device = TABLET, uiMode = DARK)
annotation class ComiquetaStatePreviews

/** A screen's content on a phone with the text at 200 %. */
@Preview(name = "Large text · Light", locale = "en", showBackground = true, device = PHONE, fontScale = LARGE_TEXT)
@Preview(name = "Large text · Dark", locale = "en", showBackground = true, device = PHONE, fontScale = LARGE_TEXT, uiMode = DARK)
annotation class ComiquetaLargeTextPreviews

/** An open foldable held so that its hinge runs top to bottom; pass [PreviewFold.BOOK] to [ScreenPreview]. */
@Preview(name = "Book fold · Light", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS)
@Preview(name = "Book fold · Dark", locale = "en", showBackground = true, device = FOLDABLE_SIDEWAYS, uiMode = DARK)
annotation class ComiquetaBookPreviews

/** A half open foldable whose hinge runs side to side; pass [PreviewFold.TABLETOP] to [ScreenPreview]. */
@Preview(name = "Tabletop fold · Light", locale = "en", showBackground = true, device = FOLDABLE)
@Preview(name = "Tabletop fold · Dark", locale = "en", showBackground = true, device = FOLDABLE, uiMode = DARK)
annotation class ComiquetaTabletopPreviews

/** Where the hinge of a previewed foldable runs: through the middle of the window. */
enum class PreviewFold { NONE, BOOK, TABLETOP }

/**
 * What the app's root puts around a screen: the theme, the background that shows wherever a screen draws none, and the
 * window layout, here of the preview's own size. A preview has no hinge, so [fold] stands for one.
 */
@Composable
fun ScreenPreview(fold: PreviewFold = PreviewFold.NONE, content: @Composable () -> Unit) {
    val size = LocalWindowInfo.current.containerSize
    val hinge = when (fold) {
        PreviewFold.NONE -> Fold.None
        PreviewFold.BOOK -> Fold.Book(IntRect(size.width / 2, 0, size.width / 2, size.height))
        PreviewFold.TABLETOP -> Fold.Tabletop(IntRect(0, size.height / 2, size.width, size.height / 2))
    }
    val windowLayout = rememberWindowLayout().copy(fold = hinge)
    ComiquetaThemeContent {
        Surface(modifier = Modifier.fillMaxSize(), color = ComiquetaTheme.colorScheme.background) {
            CompositionLocalProvider(LocalWindowLayout provides windowLayout, content = content)
        }
    }
}
