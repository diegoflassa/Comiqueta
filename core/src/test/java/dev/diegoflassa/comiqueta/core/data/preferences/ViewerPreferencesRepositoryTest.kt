package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * Covers how the viewer's reading preferences are kept: what each reads as before it was ever saved, that a save
 * changes that preference alone, and that the keys are the ones the viewer and Settings wrote before the repository
 * existed, so preferences saved by an earlier version still read back.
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
                isMangaMode = false,
                isWebtoonMode = false,
                isDoublePageMode = false,
                isPageFlipSoundEnabled = false
            )
        )
    }

    @Test
    fun `each save changes that preference and leaves the others as they were`() = runTest {
        repository.update(ViewerPreferenceUpdate.WebtoonMode(true))
        assertThat(repository.observe().first()).isEqualTo(ViewerPreferences(isWebtoonMode = true))

        repository.update(ViewerPreferenceUpdate.DoublePageMode(true))
        assertThat(repository.observe().first())
            .isEqualTo(ViewerPreferences(isWebtoonMode = true, isDoublePageMode = true))

        repository.update(ViewerPreferenceUpdate.PageFlipSound(true))
        assertThat(repository.observe().first())
            .isEqualTo(ViewerPreferences(isWebtoonMode = true, isDoublePageMode = true, isPageFlipSoundEnabled = true))

        repository.update(ViewerPreferenceUpdate.PagesToPreloadAhead(3))
        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 3,
                isWebtoonMode = true,
                isDoublePageMode = true,
                isPageFlipSoundEnabled = true
            )
        )

        repository.update(ViewerPreferenceUpdate.WebtoonMode(false))
        assertThat(repository.observe().first().isWebtoonMode).isFalse()
    }

    @Test
    fun `a negative preload count is saved as zero`() = runTest {
        repository.update(ViewerPreferenceUpdate.PagesToPreloadAhead(-2))

        assertThat(repository.observe().first().pagesToPreloadAhead).isEqualTo(0)
    }

    @Test
    fun `preferences an earlier version saved still read back`() = runTest {
        // Written the way the viewer and Settings wrote them before the repository existed.
        dataStore.edit {
            it[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD] = 4
            it[PreferencesKeys.MANGA_MODE] = true
            it[PreferencesKeys.WEBTOON_MODE] = true
            it[PreferencesKeys.DOUBLE_PAGE_MODE] = true
            it[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] = true
        }

        assertThat(repository.observe().first()).isEqualTo(
            ViewerPreferences(
                pagesToPreloadAhead = 4,
                isMangaMode = true,
                isWebtoonMode = true,
                isDoublePageMode = true,
                isPageFlipSoundEnabled = true
            )
        )
    }

    /** One store in memory, updated the way DataStore updates its file: the transform's result replaces it. */
    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val stored = MutableStateFlow(emptyPreferences())

        override val data: Flow<Preferences> = stored

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(stored.value).also { stored.value = it }
    }
}
