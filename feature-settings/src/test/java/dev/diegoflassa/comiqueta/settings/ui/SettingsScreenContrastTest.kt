package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * What Settings writes and draws has to be visible on whatever it lands on, in either theme. A colour picked for one
 * surface can vanish on another: the rows' second lines and the preload buttons were once dark grey on near-black, a
 * permission's rationale white on white.
 *
 * Each node is measured from its own pixels - the commonest one is what it stands on - against WCAG AA: 4.5:1 for text,
 * 3:1 for an icon. UMP is made to require the privacy options, so the privacy card is on the screen too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h2000dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsScreenContrastTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val faint = mutableListOf<String>()

    @Test
    fun `Settings reads in the dark theme`() = assertReads(darkTheme = true)

    @Test
    fun `Settings reads in the light theme`() = assertReads(darkTheme = false)

    @Test
    fun `a switch that is on stands out from its row in the dark theme`() = assertOnSwitchStandsOut(darkTheme = true)

    @Test
    fun `a switch that is on stands out from its row in the light theme`() = assertOnSwitchStandsOut(darkTheme = false)

    /** The thumb alone is not enough: the track is what says on or off, so it is measured against the row it lies on. */
    private fun assertOnSwitchStandsOut(darkTheme: Boolean) {
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) {
                SettingsScreenContent(uiState = STATE.copy(isPageFlipSoundEnabled = true), onBack = {}, onIntent = {})
            }
        }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(context.getString(R.string.settings_page_flip_sound_title)))

        val onSwitch = hasTestTag(SettingsScreenTestTags.SWITCH) and hasAnyAncestor(isOn())
        val map = composeRule.onAllNodes(onSwitch, useUnmergedTree = true).onFirst().captureToImage().toPixelMap()
        val row = map[0, 0]
        val track = map[map.width / TRACK_FRACTION, map.height / 2]
        assertWithMessage("track $track on row $row").that(ratio(track, row)).isAtLeast(AA_ICON)
    }

    private fun assertReads(darkTheme: Boolean) {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAdConsentState provides AdConsentState(canRequestAds = false, privacyOptionsRequired = true),
                LocalShowPrivacyOptions provides { _, _ -> },
            ) {
                ComiquetaThemeContent(darkTheme = darkTheme) {
                    SettingsScreenContent(uiState = STATE, onBack = {}, onIntent = {})
                }
            }
        }
        composeRule.waitForIdle()

        TEXTS.forEach { id -> check(AA_TEXT, context.getString(id), hasText(context.getString(id))) }
        val preload = context.getString(R.string.settings_viewer_preload_description, MAX_PRELOAD_PAGES)
        check(AA_TEXT, preload, hasText(preload))
        val removeFolder = context.getString(R.string.settings_remove_folder_action_desc, "Comics")
        check(AA_ICON, removeFolder, hasContentDescription(removeFolder))
        listOf("Comics", "Internal storage / Comics").forEach { check(AA_TEXT, it, hasText(it)) }
        check(AA_TEXT, "preload count", hasText(PRELOAD_PAGES.toString()))
        ICONS.forEach { id -> check(AA_ICON, context.getString(id), hasContentDescription(context.getString(id))) }

        assertWithMessage("too faint to read").that(faint).isEmpty()
    }

    /** The list is lazy and longer than the window, so each node is scrolled to before it is measured. */
    private fun check(minimum: Double, name: String, matcher: SemanticsMatcher) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(matcher)
        val nodes = composeRule.onAllNodes(matcher, useUnmergedTree = true)
        val count = nodes.fetchSemanticsNodes().size
        assertThat(count).isAtLeast(1)
        repeat(count) { index ->
            val ratio = nodes[index].performScrollTo().contrast()
            if (ratio < minimum) faint += "$name = ${String.format(Locale.ROOT, "%.2f", ratio)}:1"
        }
    }

    private fun SemanticsNodeInteraction.contrast(): Double {
        val map = captureToImage().toPixelMap()
        val pixels = (0 until map.height).flatMap { y -> (0 until map.width).map { x -> map[x, y] } }
        val background = pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
        return pixels.maxOf { ratio(it, background) }
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }

    private companion object {
        const val AA_TEXT = 4.5
        const val AA_ICON = 3.0
        const val PRELOAD_PAGES = 1

        /** An on switch has its thumb at the end, so this far in from the start there is only track. */
        const val TRACK_FRACTION = 4

        /** One permission in each state, and a folder, so every line the screen can show is on it. */
        val STATE = SettingsUIState(
            isLoading = false,
            viewerPagesToPreloadAhead = PRELOAD_PAGES,
            comicsFolders = listOf("content://com.android.externalstorage.documents/tree/primary%3AComics".toUri()),
            permissionDisplayStatuses = mapOf(
                Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(isGranted = false, shouldShowRationale = true),
                Manifest.permission.READ_MEDIA_IMAGES to
                    PermissionDisplayStatus(isGranted = false, shouldShowRationale = false, isRefusedForGood = true),
                Manifest.permission.READ_MEDIA_VIDEO to PermissionDisplayStatus(isGranted = true, shouldShowRationale = false)
            )
        )

        val TEXTS = listOf(
            R.string.settings_permissions_attention,
            R.string.permission_notifications_desc,
            R.string.permission_notifications_rationale,
            R.string.permission_required_desc,
            R.string.settings_permission_status_granted,
            R.string.settings_permission_status_not_allowed,
            R.string.settings_permission_denied_permanently_message,
            R.string.settings_reading_mode_single_desc,
            R.string.settings_reading_mode_double_desc,
            R.string.settings_reading_mode_automatic_desc,
            R.string.settings_reading_mode_webtoon_desc,
            R.string.settings_page_flip_sound_desc,
            R.string.settings_manage_categories_description,
            R.string.settings_data_clear_db_desc,
            R.string.settings_data_rescan_folders_desc,
            R.string.settings_privacy_description,
            R.string.settings_theme_title,
            R.string.settings_theme_system,
            R.string.settings_theme_light,
            R.string.settings_theme_dark,
        )

        val ICONS = listOf(
            R.string.settings_viewer_preload_decrease_desc,
            R.string.settings_viewer_preload_increase_desc,
            R.string.settings_manage_categories_icon_desc,
            R.string.settings_privacy_icon_desc,
        )
    }
}
