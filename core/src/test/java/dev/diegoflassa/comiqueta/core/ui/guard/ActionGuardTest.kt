package dev.diegoflassa.comiqueta.core.ui.guard

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * UI_RULES §19's guard for an action with an outcome: one claim wins until the outcome releases it, and each edge
 * answers whether this call changed it, which is what tells the caller to log the edge.
 */
class ActionGuardTest {

    @Test
    fun `the first claim takes the guard and a second is refused`() {
        val guard = ActionGuard()

        assertThat(guard.claim()).isTrue()
        assertThat(guard.claim()).isFalse()
        assertThat(guard.isHeld).isTrue()
    }

    @Test
    fun `a release gives the guard back and the next claim takes it again`() {
        val guard = ActionGuard()
        guard.claim()

        assertThat(guard.release()).isTrue()
        assertThat(guard.isHeld).isFalse()
        assertThat(guard.claim()).isTrue()
    }

    @Test
    fun `releasing a guard nobody holds reports no release`() {
        val guard = ActionGuard()

        assertThat(guard.release()).isFalse()
        assertThat(guard.isHeld).isFalse()
    }
}
