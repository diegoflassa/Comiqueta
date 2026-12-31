package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.ConfirmQuestion
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.components.questionFor
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * How Settings is laid out: the order of its sections, the line that points to a permission that is not allowed, what an
 * empty folder list says, which question is dangerous, and that it all stays usable at large text.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenOrderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun `the sections come in the order the reader looks for them`() {
        show(state(isAllowed = true))

        val tops = TITLES.map { composeRule.onNodeWithText(text(it)).getUnclippedBoundsInRoot().top.value }

        assertThat(tops).isInStrictOrder()
    }

    @Test
    fun `a permission that is not allowed is announced at the top, and the line leads to it`() {
        show(state(isAllowed = false))
        val line = composeRule.onNodeWithText(text(R.string.settings_permissions_attention))
        line.assertIsDisplayed()

        line.performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(text(R.string.settings_section_permissions_title)).assertIsDisplayed()
    }

    @Test
    fun `nothing is announced when every permission is allowed`() {
        show(state(isAllowed = true))

        composeRule.onAllNodesWithText(text(R.string.settings_permissions_attention)).assertCountEquals(0)
    }

    @Test
    fun `with no folder, every language points to the button above`() {
        val texts = listOf("en", "pt-BR", "es", "de").map { tag ->
            val configuration = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
            val localized = context.createConfigurationContext(configuration)
            val empty = localized.getString(R.string.settings_monitored_folders_empty)
            assertWithMessage(tag).that(empty).contains(localized.getString(R.string.settings_add_folder_button))
            empty
        }

        assertThat(texts.toSet()).hasSize(texts.size)
    }

    @Test
    fun `only clearing the library is asked as a danger, and each button says what it does`() {
        val questions = mutableMapOf<PendingConfirmation, ConfirmQuestion>()
        val folder = PendingConfirmation.RemoveFolder(FOLDER.toUri())
        composeRule.setContent {
            listOf(folder, PendingConfirmation.ClearLibrary, PendingConfirmation.RescanFolders)
                .forEach { questions[it] = questionFor(it) }
        }
        composeRule.waitForIdle()

        assertThat(questions.filterValues { it.isDangerous }.keys).containsExactly(PendingConfirmation.ClearLibrary)
        assertThat(questions.values.map { it.confirmLabel }).containsExactly(
            text(R.string.confirm_remove_folder_action),
            text(R.string.confirm_clear_database_action),
            text(R.string.confirm_rescan_folders_action)
        )
    }

    @Test
    @Config(qualifiers = "w360dp-h720dp")
    // Real text measuring: the default mode makes every character a pixel wide
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `at 200 percent text the headings, the stepper and a permission stay usable`() {
        show(state(isAllowed = false), fontScale = 2f)
        TITLES.filterNot { it == R.string.settings_privacy_title }.forEach { id ->
            scrollTo(hasText(text(id)))
            composeRule.onNodeWithText(text(id)).assertIsDisplayed()
        }

        val more = text(R.string.settings_viewer_preload_increase_desc)
        scrollTo(hasContentDescription(more))
        composeRule.onNodeWithContentDescription(more).assertIsDisplayed()

        val name = text(R.string.permission_notifications_title)
        scrollTo(hasText(name))
        val bounds = composeRule.onNodeWithText(name).getUnclippedBoundsInRoot()
        assertWithMessage("room for the permission's name").that((bounds.right - bounds.left).value)
            .isAtLeast(READABLE_NAME.value)
    }

    private fun state(isAllowed: Boolean) = SettingsUIState(
        isLoading = false,
        permissionDisplayStatuses = mapOf(
            Manifest.permission.POST_NOTIFICATIONS to
                PermissionDisplayStatus(isGranted = isAllowed, shouldShowRationale = false)
        )
    )

    private fun show(state: SettingsUIState, fontScale: Float = 1f) {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale),
                LocalAdConsentState provides AdConsentState(canRequestAds = false, privacyOptionsRequired = true),
                LocalShowPrivacyOptions provides { _, _ -> },
            ) {
                ComiquetaThemeContent { SettingsScreenContent(uiState = state, onBack = {}, onIntent = {}) }
            }
        }
        composeRule.waitForIdle()
    }

    /** The settings list is lazy, so an entry below the fold is not composed until it is scrolled to. */
    private fun scrollTo(matcher: SemanticsMatcher) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(matcher)
    }

    private fun text(id: Int) = context.getString(id)

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
        val READABLE_NAME = 120.dp

        /** One title of each section, from the top of the screen down. */
        val TITLES = listOf(
            R.string.settings_section_monitored_folders_title,
            R.string.settings_section_viewer_title,
            R.string.settings_section_appearance_title,
            R.string.settings_section_app_start_title,
            R.string.settings_manage_categories_title,
            R.string.settings_section_data_management_title,
            R.string.settings_section_permissions_title,
            R.string.settings_section_privacy_title,
            R.string.settings_privacy_title
        )
    }
}
