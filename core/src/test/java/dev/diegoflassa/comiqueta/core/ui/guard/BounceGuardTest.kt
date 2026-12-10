package dev.diegoflassa.comiqueta.core.ui.guard

import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import timber.log.Timber

/**
 * UI_RULES §19's bounce guard: the first activation runs and locks it, any other while it is locked is dropped, and a
 * release lets the next one through. Every edge is logged, because a dropped tap that leaves no trace cannot be told
 * apart from a tap that never arrived. The window that releases it on screen is pinned by the viewer's screen suite.
 */
class BounceGuardTest {

    private val logged = mutableListOf<String>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
    }

    @Test
    fun `the first activation runs and locks the guard`() {
        val guard = BounceGuard(NAME)
        var runs = 0

        guard.run { runs++ }

        assertThat(runs).isEqualTo(1)
        assertThat(guard.isLocked).isTrue()
        assertThat(logged).containsExactly("$NAME bounce claimed")
    }

    @Test
    fun `an activation while the guard is locked is dropped and logged`() {
        val guard = BounceGuard(NAME)
        var runs = 0

        guard.run { runs++ }
        guard.run { runs++ }

        assertThat(runs).isEqualTo(1)
        assertThat(logged).containsExactly("$NAME bounce claimed", "$NAME bounce blocked").inOrder()
    }

    @Test
    fun `a released guard runs the next activation`() {
        val guard = BounceGuard(NAME)
        var runs = 0

        guard.run { runs++ }
        guard.release()
        guard.run { runs++ }

        assertThat(runs).isEqualTo(2)
        assertThat(logged)
            .containsExactly("$NAME bounce claimed", "$NAME bounce released", "$NAME bounce claimed")
            .inOrder()
    }

    @Test
    fun `releasing a guard that is not locked logs no release`() {
        val guard = BounceGuard(NAME)

        guard.release()

        assertThat(guard.isLocked).isFalse()
        assertThat(logged).isEmpty()
    }

    private companion object {
        const val NAME = "[Comiqueta][Test] Back"
    }
}
