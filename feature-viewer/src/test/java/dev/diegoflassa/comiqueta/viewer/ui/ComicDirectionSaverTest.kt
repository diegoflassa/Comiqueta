package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicReadingDirectionUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** What is chosen in the reader's menu is saved first and shown afterwards, and only on the comic it was chosen for. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicDirectionSaverTest {

    private val asked = mutableListOf<ReadingDirection>()
    private val answers = ArrayDeque<CompletableDeferred<Boolean>>()
    private val save: SetComicReadingDirectionUseCase = mock {
        on { invoke(any(), any()) } doSuspendableAnswer {
            asked += it.getArgument<ReadingDirection>(1)
            val answer = CompletableDeferred<Boolean>()
            answers += answer
            answer.await()
        }
    }
    private var openComic: Uri? = AKIRA
    private val shown = mutableListOf<ReadingDirection>()
    private var told = 0
    private val crashes: FirebaseCrashlytics = mock()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    @Before
    fun setUp() {
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashes)
    }

    @After
    fun tearDown() = crashlytics.close()

    @Test
    fun `the direction is saved before the pages follow it`() = runTest {
        saver().choose(ReadingDirection.RIGHT_TO_LEFT)
        runCurrent()
        assertThat(asked).containsExactly(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(shown).isEmpty()

        answer(true)

        assertThat(shown).containsExactly(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(told).isEqualTo(0)
    }

    @Test
    fun `of two quick choices the last is the one that stays`() = runTest {
        val saver = saver()
        saver.choose(ReadingDirection.RIGHT_TO_LEFT)
        saver.choose(ReadingDirection.LEFT_TO_RIGHT)
        runCurrent()
        // The second waits for the first, so that it cannot be overtaken
        assertThat(asked).containsExactly(ReadingDirection.RIGHT_TO_LEFT)

        answer(true)
        answer(true)

        assertThat(asked).containsExactly(ReadingDirection.RIGHT_TO_LEFT, ReadingDirection.LEFT_TO_RIGHT).inOrder()
        assertThat(shown).containsExactly(ReadingDirection.RIGHT_TO_LEFT, ReadingDirection.LEFT_TO_RIGHT).inOrder()
    }

    @Test
    fun `a comic replaced while its direction was being saved is left alone`() = runTest {
        saver().choose(ReadingDirection.RIGHT_TO_LEFT)
        runCurrent()
        openComic = Uri.parse("content://comics/monster.cbz")

        answer(true)

        assertThat(shown).isEmpty()
        assertThat(told).isEqualTo(0)
    }

    @Test
    fun `a save that fails changes nothing, and is recorded and told`() = runTest {
        val failure = IOException("disk full")
        saver().choose(ReadingDirection.RIGHT_TO_LEFT)
        runCurrent()

        answers.removeFirst().completeExceptionally(failure)
        runCurrent()

        assertThat(shown).isEmpty()
        assertThat(told).isEqualTo(1)
        verify(crashes).recordException(any())
    }

    @Test
    fun `a comic no longer in the library changes nothing, and is told`() = runTest {
        saver().choose(ReadingDirection.RIGHT_TO_LEFT)
        runCurrent()

        answer(false)

        assertThat(shown).isEmpty()
        assertThat(told).isEqualTo(1)
    }

    @Test
    fun `with no comic open there is nothing to save`() = runTest {
        openComic = null

        saver().choose(ReadingDirection.RIGHT_TO_LEFT)
        runCurrent()

        assertThat(asked).isEmpty()
    }

    private fun TestScope.saver() = ComicDirectionSaver(
        scope = this,
        setComicReadingDirection = save,
        openComic = { openComic },
        onSaved = { shown += it },
        onNotSaved = { told++ }
    )

    /** Ends the oldest save still running with [isSaved], and lets what follows run. */
    private fun TestScope.answer(isSaved: Boolean) {
        answers.removeFirst().complete(isSaved)
        runCurrent()
    }

    private companion object {
        val AKIRA: Uri = Uri.parse("content://comics/akira.cbz")
    }
}
