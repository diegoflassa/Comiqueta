@file:Suppress("unused", "UnusedReceiverParameter")

package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// The greys of both schemes are Material's neutral tones, named by their lightness from 0 (black) to 100 (white).
private object NeutralTones {
    const val TONE_4 = 0xFF0E0E0E
    const val TONE_6 = 0xFF141313
    const val TONE_10 = 0xFF1C1B1B
    const val TONE_17 = 0xFF2A2A2A
    const val TONE_20 = 0xFF313030
    const val TONE_24 = 0xFF3A3939
    const val TONE_30 = 0xFF474646
    const val TONE_40 = 0xFF5F5E5E
    const val TONE_80 = 0xFFC8C6C5
    const val TONE_87 = 0xFFDDD9D9
    const val TONE_90 = 0xFFE5E2E1
    const val TONE_92 = 0xFFEBE7E6
    const val TONE_95 = 0xFFF4F0EF
    const val TONE_96 = 0xFFF6F3F2
    const val VARIANT_50 = 0xFF747878
    const val VARIANT_60 = 0xFF8E9192
}

// `outline` draws the ring and thumb of a switch that is off and a text field's border, and `surfaceContainerHigh` is a
// dialog's ground - ComiquetaColorSchemeContrastTest.
object ComiquetaLightColors {
    val primaryLight = Color(0xFFBCBCBC) // OK
    // Dark on the grey primary: white read at 1.9:1, this reads at 8.6:1 - ComiquetaColorSchemeContrastTest.
    val onPrimaryLight = Color(0xFF231F20)
    val primaryContainerLight = Color(0xFFFFFFFF) // OK
    val onPrimaryContainerLight = Color(0xFF231F20) // OK
    val secondaryLight = Color(NeutralTones.TONE_40)
    val onSecondaryLight = Color(0xFFFFFFFF)
    // The scan banner: text and icon in onSecondaryContainer, its OK button and progress in primary (light grey here),
    // so the container is dark. Both pairs clear 4.5:1 - ComiquetaColorSchemeContrastTest.
    val secondaryContainerLight = Color(0xFF333333)
    val onSecondaryContainerLight = Color(0xFFFFFFFF)
    val tertiaryLight = Color(0xFF1E1E1E) // OK
    val onTertiaryLight = Color(0xFFFFFFFF) // OK
    val tertiaryContainerLight = Color(NeutralTones.TONE_90)
    val onTertiaryContainerLight = Color(NeutralTones.TONE_10)
    val errorLight = Color(0xFFBA1A1A) // OK
    val onErrorLight = Color(0xFFFFFFFF) // OK
    val errorContainerLight = Color(0xFFFFDAD6) // OK
    val onErrorContainerLight = Color(0xFF93000A) // OK
    val backgroundLight = Color(0xFF231F20) // OK
    val onBackgroundLight = Color(0xFFFFFFFF) // OK
    val surfaceLight = Color(0xFFFCF8F8) // OK
    val onSurfaceLight = Color(0xFF1C1B1B) // OK
    val surfaceVariantLight = Color(0xFFFFFFFF) // OK
    val onSurfaceVariantLight = Color(0xFF444748) // OK
    val outlineLight = Color(NeutralTones.VARIANT_50)
    val outlineVariantLight = Color(0xFFC4C7C7) // OK
    val scrimLight = Color(0xFF000000)
    val inverseSurfaceLight = Color(NeutralTones.TONE_20)
    val inverseOnSurfaceLight = Color(NeutralTones.TONE_95)
    val inversePrimaryLight = Color(NeutralTones.TONE_80)
    val surfaceDimLight = Color(NeutralTones.TONE_87)
    val surfaceBrightLight = Color(0xFFFCF8F8)
    val surfaceContainerLowestLight = Color(0xFFFFFFFF)
    val surfaceContainerLowLight = Color(NeutralTones.TONE_96)
    val surfaceContainerLight = Color(0xFFF1EDEC) // OK
    val surfaceContainerHighLight = Color(NeutralTones.TONE_92)
    val surfaceContainerHighestLight = Color(0xFFE5E2E1) // OK

    // Custom colors
    val settingIconTintLight = Color(0xFF231F20)

    // Tab colors
    val tabSelectedTextLight = Color(0xFFBCBCBC)
    val tabUnselectedTextLight = Color(0xFFFFFFFF)

    // BottomAppBar colors
    val bottomAppBarSelectedIconLight = Color(0xFF333333)
    val bottomAppBarUnselectedIconLight = Color(0xFFBCBCBC)
    val bottomAppBarSelectedTextLight = Color(0xFF333333)
    val bottomAppBarUnselectedTextLight = Color(0xFFBCBCBC)

    // Header colors
    val headerSelectedIconLight = Color(0xFFBCBCBC)
    val headerUnselectedIconLight = Color(0xFFFFFFFF)

    // ComicsRow colors
    val trackBarTrackColorLight = Color(0xFFF2F2F2)
    val trackBarThumbColorLight = Color(0xFF333333)

    // ComicListItem colors
    val comicListItemTitleTextColorLight = Color(0xFF000000)
    val comicListItemSubtitleTextColorLight = Color(0xFFB1B1B1)
    val comicListItemIconColorLight = Color(0xFF333333)
}

object ComiquetaDarkColors {
    val primaryDark = Color(0xFF231F20) // Ok
    val onPrimaryDark = Color(0xFFFFFFFF) // OK
    val primaryContainerDark = Color(0xFF231F20) // OK
    val onPrimaryContainerDark = Color(0xFFFFFFFF) // OK
    val secondaryDark = Color(NeutralTones.TONE_80)
    val onSecondaryDark = Color(NeutralTones.TONE_20)
    // The scan banner again: primary is near-black here, so the container is light. Both pairs clear 4.5:1.
    val secondaryContainerDark = Color(0xFFF2F2F2)
    val onSecondaryContainerDark = Color(0xFF231F20)
    val tertiaryDark = Color(0xFFFFFFFF) // Ok
    val onTertiaryDark = Color(0xFF303030) // Ok
    val tertiaryContainerDark = Color(NeutralTones.TONE_30)
    val onTertiaryContainerDark = Color(NeutralTones.TONE_90)
    val errorDark = Color(0xFFFFB4AB) // Ok
    val onErrorDark = Color(0xFF690005) // Ok
    val errorContainerDark = Color(0xFF93000A) // Ok
    val onErrorContainerDark = Color(0xFFFFDAD6) // Ok
    val backgroundDark = Color(0xFFFFFFFF) // Ok
    val onBackgroundDark = Color(0xFF333333) // OK
    val surfaceDark = Color(0xFF231F20) // Ok
    val onSurfaceDark = Color(0xFFF8F8F8) // Ok
    val surfaceVariantDark = Color(0xFFFFFFFF) // Ok
    val onSurfaceVariantDark = Color(0xFF333333) // Ok
    val outlineDark = Color(NeutralTones.VARIANT_60)
    val outlineVariantDark = Color(0xFF444748) // OK
    val scrimDark = Color(0xFF000000)
    val inverseSurfaceDark = Color(NeutralTones.TONE_90)
    val inverseOnSurfaceDark = Color(NeutralTones.TONE_20)
    val inversePrimaryDark = Color(NeutralTones.TONE_40)
    val surfaceDimDark = Color(NeutralTones.TONE_6)
    val surfaceBrightDark = Color(NeutralTones.TONE_24)
    val surfaceContainerLowestDark = Color(NeutralTones.TONE_4)
    val surfaceContainerLowDark = Color(NeutralTones.TONE_10)
    val surfaceContainerDark = Color(0xFF201F1F) // OK
    val surfaceContainerHighDark = Color(NeutralTones.TONE_17)
    val surfaceContainerHighestDark = Color(0xFFFFFFFF) // OK

    // Custom colors
    val settingIconTintDark = Color(0xFFFFFFFF)

    // Tab colors
    val tabSelectedTextDark = Color(0xFF333333)
    val tabUnselectedTextDark = Color(0xFFBCBCBC)

    // BottomAppBar colors
    val bottomAppBarSelectedIconDark = Color(0xFFFFFFFF)
    val bottomAppBarUnselectedIconDark = Color(0xFFBCBCBC)
    val bottomAppBarSelectedTextDark = Color(0xFFFFFFFF)
    val bottomAppBarUnselectedTextDark = Color(0xFFBCBCBC)

    // Header colors
    val headerSelectedIconDark = Color(0xFFBCBCBC)
    val headerUnselectedIconDark = Color(0xFF333333)

    // ComicsRow colors
    val trackBarTrackColorDark = Color(0xFFF2F2F2)
    val trackBarThumbColorDark = Color(0xFF333333)

    // ComicListItem colors
    val comicListItemTitleTextColorDark = Color(0xFF000000)
    val comicListItemSubtitleTextColorDark = Color(0xFFB1B1B1)
    val comicListItemIconColorDark = Color(0xFF333333)
}

@Composable
fun getOutlinedTextFieldDefaultsColors(): TextFieldColors {
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFFF8F8F8),
        unfocusedBorderColor = Color(0xFFF8F8F8),
        focusedContainerColor = Color(0xFFF8F8F8),
        unfocusedContainerColor = Color(0xFFF8F8F8),
        cursorColor = Color(0xFF333333),
        focusedTextColor = Color(0xFF333333),
        unfocusedTextColor = Color(0xFF333333)
    )
}

/**
 * A text field inside a dialog. Its label and focused border default to `onSurfaceVariant` and `primary`, which one
 * scheme or the other draws too close to a dialog's ground, so all of it takes the dialog's own content colour.
 */
@Composable
fun dialogTextFieldColors(): TextFieldColors {
    val content = ComiquetaTheme.colorScheme.onSurface
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = content,
        focusedLabelColor = content,
        unfocusedLabelColor = content,
        cursorColor = content
    )
}

internal val comiquetaLightColorScheme = lightColorScheme(
    primary = ComiquetaLightColors.primaryLight,
    onPrimary = ComiquetaLightColors.onPrimaryLight,
    primaryContainer = ComiquetaLightColors.primaryContainerLight,
    onPrimaryContainer = ComiquetaLightColors.onPrimaryContainerLight,
    secondary = ComiquetaLightColors.secondaryLight,
    onSecondary = ComiquetaLightColors.onSecondaryLight,
    secondaryContainer = ComiquetaLightColors.secondaryContainerLight,
    onSecondaryContainer = ComiquetaLightColors.onSecondaryContainerLight,
    tertiary = ComiquetaLightColors.tertiaryLight,
    onTertiary = ComiquetaLightColors.onTertiaryLight,
    tertiaryContainer = ComiquetaLightColors.tertiaryContainerLight,
    onTertiaryContainer = ComiquetaLightColors.onTertiaryContainerLight,
    error = ComiquetaLightColors.errorLight,
    onError = ComiquetaLightColors.onErrorLight,
    errorContainer = ComiquetaLightColors.errorContainerLight,
    onErrorContainer = ComiquetaLightColors.onErrorContainerLight,
    background = ComiquetaLightColors.backgroundLight,
    onBackground = ComiquetaLightColors.onBackgroundLight,
    surface = ComiquetaLightColors.surfaceLight,
    onSurface = ComiquetaLightColors.onSurfaceLight,
    surfaceVariant = ComiquetaLightColors.surfaceVariantLight,
    onSurfaceVariant = ComiquetaLightColors.onSurfaceVariantLight,
    outline = ComiquetaLightColors.outlineLight,
    outlineVariant = ComiquetaLightColors.outlineVariantLight,
    scrim = ComiquetaLightColors.scrimLight,
    inverseSurface = ComiquetaLightColors.inverseSurfaceLight,
    inverseOnSurface = ComiquetaLightColors.inverseOnSurfaceLight,
    inversePrimary = ComiquetaLightColors.inversePrimaryLight,
    surfaceDim = ComiquetaLightColors.surfaceDimLight,
    surfaceBright = ComiquetaLightColors.surfaceBrightLight,
    surfaceContainerLowest = ComiquetaLightColors.surfaceContainerLowestLight,
    surfaceContainerLow = ComiquetaLightColors.surfaceContainerLowLight,
    surfaceContainer = ComiquetaLightColors.surfaceContainerLight,
    surfaceContainerHigh = ComiquetaLightColors.surfaceContainerHighLight,
    surfaceContainerHighest = ComiquetaLightColors.surfaceContainerHighestLight,
)

internal val comiquetaDarkColorScheme = darkColorScheme(
    primary = ComiquetaDarkColors.primaryDark,
    onPrimary = ComiquetaDarkColors.onPrimaryDark,
    primaryContainer = ComiquetaDarkColors.primaryContainerDark,
    onPrimaryContainer = ComiquetaDarkColors.onPrimaryContainerDark,
    secondary = ComiquetaDarkColors.secondaryDark,
    onSecondary = ComiquetaDarkColors.onSecondaryDark,
    secondaryContainer = ComiquetaDarkColors.secondaryContainerDark,
    onSecondaryContainer = ComiquetaDarkColors.onSecondaryContainerDark,
    tertiary = ComiquetaDarkColors.tertiaryDark,
    onTertiary = ComiquetaDarkColors.onTertiaryDark,
    tertiaryContainer = ComiquetaDarkColors.tertiaryContainerDark,
    onTertiaryContainer = ComiquetaDarkColors.onTertiaryContainerDark,
    error = ComiquetaDarkColors.errorDark,
    onError = ComiquetaDarkColors.onErrorDark,
    errorContainer = ComiquetaDarkColors.errorContainerDark,
    onErrorContainer = ComiquetaDarkColors.onErrorContainerDark,
    background = ComiquetaDarkColors.backgroundDark,
    onBackground = ComiquetaDarkColors.onBackgroundDark,
    surface = ComiquetaDarkColors.surfaceDark,
    onSurface = ComiquetaDarkColors.onSurfaceDark,
    surfaceVariant = ComiquetaDarkColors.surfaceVariantDark,
    onSurfaceVariant = ComiquetaDarkColors.onSurfaceVariantDark,
    outline = ComiquetaDarkColors.outlineDark,
    outlineVariant = ComiquetaDarkColors.outlineVariantDark,
    scrim = ComiquetaDarkColors.scrimDark,
    inverseSurface = ComiquetaDarkColors.inverseSurfaceDark,
    inverseOnSurface = ComiquetaDarkColors.inverseOnSurfaceDark,
    inversePrimary = ComiquetaDarkColors.inversePrimaryDark,
    surfaceDim = ComiquetaDarkColors.surfaceDimDark,
    surfaceBright = ComiquetaDarkColors.surfaceBrightDark,
    surfaceContainerLowest = ComiquetaDarkColors.surfaceContainerLowestDark,
    surfaceContainerLow = ComiquetaDarkColors.surfaceContainerLowDark,
    surfaceContainer = ComiquetaDarkColors.surfaceContainerDark,
    surfaceContainerHigh = ComiquetaDarkColors.surfaceContainerHighDark,
    surfaceContainerHighest = ComiquetaDarkColors.surfaceContainerHighestDark,
)

val ColorScheme.transparent: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return Color(0x00000000)
    }

val ColorScheme.settingIconTint: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.settingIconTintLight
        } else {
            ComiquetaDarkColors.settingIconTintDark
        }
    }

// Error text and icons drawn on the page. Each scheme's page is the reverse of its name - near-black in the light one,
// white in the dark one - so each takes the other's error red.
val ColorScheme.errorOnBackground: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaDarkColors.errorDark
        } else {
            ComiquetaLightColors.errorLight
        }
    }

// Tab colors

val ColorScheme.tabSelectedText: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.tabSelectedTextLight
        } else {
            ComiquetaDarkColors.tabSelectedTextDark
        }
    }

val ColorScheme.tabUnselectedText: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.tabUnselectedTextLight
        } else {
            ComiquetaDarkColors.tabUnselectedTextDark
        }
    }

// BottomAppBar colors

val ColorScheme.bottomAppBarSelectedIcon: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.bottomAppBarSelectedIconLight
        } else {
            ComiquetaDarkColors.bottomAppBarSelectedIconDark
        }
    }

val ColorScheme.bottomAppBarUnselectedIcon: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.bottomAppBarUnselectedIconLight
        } else {
            ComiquetaDarkColors.bottomAppBarUnselectedIconDark
        }
    }

val ColorScheme.bottomAppBarSelectedText: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.bottomAppBarSelectedTextLight
        } else {
            ComiquetaDarkColors.bottomAppBarSelectedTextDark
        }
    }

val ColorScheme.bottomAppBarUnselectedText: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.bottomAppBarUnselectedTextLight
        } else {
            ComiquetaDarkColors.bottomAppBarUnselectedTextDark
        }
    }

// Header colors

val ColorScheme.headerSelectedIcon: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.headerSelectedIconLight
        } else {
            ComiquetaDarkColors.headerSelectedIconDark
        }
    }

val ColorScheme.headerUnselectedIcon: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.headerUnselectedIconLight
        } else {
            ComiquetaDarkColors.headerUnselectedIconDark
        }
    }

// TrackBar colors

val ColorScheme.trackBarTrackColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.trackBarTrackColorLight
        } else {
            ComiquetaDarkColors.trackBarTrackColorDark
        }
    }

val ColorScheme.trackBarThumbColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.trackBarThumbColorLight
        } else {
            ComiquetaDarkColors.trackBarThumbColorDark
        }
    }

// ComicListItem colors

val ColorScheme.comicListItemTitleTextColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.comicListItemTitleTextColorLight
        } else {
            ComiquetaDarkColors.comicListItemTitleTextColorDark
        }
    }

val ColorScheme.comicListItemSubtitleTextColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.comicListItemSubtitleTextColorLight
        } else {
            ComiquetaDarkColors.comicListItemSubtitleTextColorDark
        }
    }

val ColorScheme.comicListItemIconColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        return if (this.primary == comiquetaLightColorScheme.primary) {
            ComiquetaLightColors.comicListItemIconColorLight
        } else {
            ComiquetaDarkColors.comicListItemIconColorDark
        }
    }
