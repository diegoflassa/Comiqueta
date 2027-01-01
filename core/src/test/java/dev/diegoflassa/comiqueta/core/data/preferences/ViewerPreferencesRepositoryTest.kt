package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.preferences.core.edit
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * Covers how the viewer's reading preferences are kept: what each reads as before it was ever saved, that a save
 * changes that preference alone, that every reading mode reads back, and what an unknown one becomes.
 *
 * The store is held in memory. DataStore's file storage replaces its file with `File.renameTo`, which cannot replace an
 * existing file on Windows, so a second save fails on a Windows machine; on a device it replaces it. What is under test
 * is which key each preference reads and writes, and `edit` reaches the store through `updateData` either way.
 */
class ViewerPreferencesRepositoryTest {

    private val dataStore = InMemoryPreferencesDataStore()
    private val repository = ViewerPreferencesRepository(dataStore)

    @Test
    fun `a preference never saved reads as its default, as on a fresh install`() = runTest {
        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 1,
                readingDirection = ReadingDirection.LEFT_TO_RIGHT,
                readingMode = ReadingMode.SINGLE,
                isPageFlipSoundEnabled = false,
                isEdgeMatchingEnabled = false
            )
        )
    }

    @Test
    fun `each save changes that preference and leaves the others as they were`() = runTest {
        repository.update(ViewerPreferenceUpdate.Reading(ReadingMode.WEBTOON))
        assertThat(repository.observe().first()).isEqualTo(ViewerPreferences(readingMode = ReadingMode.WEBTOON))

        repository.update(ViewerPreferenceUpdate.PageFlipSound(true))
        assertThat(repository.observe().first())
            .isEqualTo(ViewerPreferences(readingMode = ReadingMode.WEBTOON, isPageFlipSoundEnabled = true))

        repository.update(ViewerPreferenceUpdate.PagesToPreloadAhead(3))
        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 3,
                readingMode = ReadingMode.WEBTOON,
                isPageFlipSoundEnabled = true
            )
        )

        repository.update(ViewerPreferenceUpdate.EdgeMatching(true))
        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 3,
                readingMode = ReadingMode.WEBTOON,
                isPageFlipSoundEnabled = true,
                isEdgeMatchingEnabled = true
            )
        )
    }

    @Test
    fun `the page sound volume starts at half, is saved, and is kept within its range`() = runTest {
        assertThat(repository.observe().first().pageFlipSoundVolume).isEqualTo(50)

        mapOf(80 to 80, 0 to 10, 250 to 100).forEach { (chosen, kept) ->
            repository.update(ViewerPreferenceUpdate.PageFlipSoundVolume(chosen))

            assertThat(repository.observe().first()).isEqualTo(ViewerPreferences(pageFlipSoundVolume = kept))
        }
    }

    @Test
    fun `a stored volume outside the range reads as its nearest end`() = runTest {
        dataStore.edit { it[PreferencesKeys.PAGE_FLIP_SOUND_VOLUME] = 999 }

        assertThat(repository.observe().first().pageFlipSoundVolume).isEqualTo(100)
    }

    @Test
    fun `every reading mode reads back as it was saved`() = runTest {
        ReadingMode.entries.forEach { mode ->
            repository.update(ViewerPreferenceUpdate.Reading(mode))

            assertThat(repository.observe().first().readingMode).isEqualTo(mode)
        }
    }

    @Test
    fun `a stored reading mode this version does not know shows one page`() = runTest {
        dataStore.edit { it[PreferencesKeys.READING_MODE] = "THREE_PAGES" }

        assertThat(repository.observe().first().readingMode).isEqualTo(ReadingMode.SINGLE)
    }

    @Test
    fun `the reading direction reads back as it was saved`() = runTest {
        ReadingDirection.entries.reversed().forEach { direction ->
            repository.update(ViewerPreferenceUpdate.Direction(direction))

            assertThat(repository.observe().first()).isEqualTo(ViewerPreferences(readingDirection = direction))
        }
    }

    @Test
    fun `a stored reading direction this version does not know reads left to right`() = runTest {
        dataStore.edit { it[PreferencesKeys.READING_DIRECTION] = "TOP_TO_BOTTOM" }

        assertThat(repository.observe().first().readingDirection).isEqualTo(ReadingDirection.LEFT_TO_RIGHT)
    }

    @Test
    fun `a negative preload count is saved as zero`() = runTest {
        repository.update(ViewerPreferenceUpdate.PagesToPreloadAhead(-2))

        assertThat(repository.observe().first().pagesToPreloadAhead).isEqualTo(0)
    }

    @Test
    fun `each preference is read from its own key`() = runTest {
        dataStore.edit {
            it[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD] = 4
            it[PreferencesKeys.READING_DIRECTION] = "RIGHT_TO_LEFT"
            it[PreferencesKeys.READING_MODE] = "DOUBLE"
            it[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] = true
            it[PreferencesKeys.EDGE_MATCHING_ENABLED] = true
        }

        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 4,
                readingDirection = ReadingDirection.RIGHT_TO_LEFT,
                readingMode = ReadingMode.DOUBLE,
                isPageFlipSoundEnabled = true,
                isEdgeMatchingEnabled = true
            )
        )
    }
}
