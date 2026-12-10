package dev.diegoflassa.comiqueta.core.data.worker

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * How the scan saves what it found. WorkManager stops a scan by cancelling it, so a save that is cancelled must
 * stop the scan, not be reported as a failed save the scan then carries on past (ARCHITECTURE.md, "Cancellation
 * must never be swallowed"). Crashlytics has no Firebase app in a JVM test, so a cancellation caught as a failure
 * surfaces here as Firebase's own error instead of the cancellation.
 */
class ScannedComicsSavingTest {

    private val dao: ComicsDao = mock()
    private val comics = listOf<ComicEntity>(mock(), mock())

    @Test
    fun `a save that goes through is reported as saved`() = runTest {
        assertThat(dao.saveScannedComicsOrReport(comics, "batch insert")).isTrue()

        verify(dao).saveScannedComics(comics)
    }

    @Test
    fun `a cancelled save stops the scan instead of being reported`() = runTest {
        whenever(dao.saveScannedComics(any())).doSuspendableAnswer { throw CancellationException("scan stopped") }

        val thrown = runCatching { dao.saveScannedComicsOrReport(comics, "batch insert") }.exceptionOrNull()

        assertThat(thrown).isInstanceOf(CancellationException::class.java)
        assertThat(thrown).hasMessageThat().isEqualTo("scan stopped")
    }
}
