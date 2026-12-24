package dev.diegoflassa.comiqueta.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * What the domain says about the built-in "All" category: which name is reserved and which row is the built-in one.
 * The repository and the category screen read these two definitions, so a name and an id are never judged twice.
 */
class CategoryTest {

    @Test
    fun `the reserved name is recognised in any case, with blanks around it`() {
        listOf("All", "all", "ALL", "aLL", " All ").forEach { name ->
            assertThat(Category.isReservedName(name)).isTrue()
        }
    }

    @Test
    fun `a name that only looks like it is not reserved`() {
        listOf("Allied", "All-Star", "Al l", "Small", "All comics", "").forEach { name ->
            assertThat(Category.isReservedName(name)).isFalse()
        }
    }

    @Test
    fun `the built-in row is told by its id and not by its name`() {
        assertThat(Category(Category.ALL_ID, "Anything", 0).isBuiltIn).isTrue()
        assertThat(Category(Category.ALL_ID + 1, Category.ALL_NAME, 0).isBuiltIn).isFalse()
    }

    @Test
    fun `the built-in id and name are the ones a database is seeded with`() {
        // Changing either breaks every database that was created before.
        assertThat(Category.ALL_ID).isEqualTo(1L)
        assertThat(Category.ALL_NAME).isEqualTo("All")
    }
}
