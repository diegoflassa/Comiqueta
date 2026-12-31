package dev.diegoflassa.comiqueta.categories.ui

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull

/** Why a typed name was not saved; the dialog words it under the field. */
enum class CategoryNameError { EMPTY, RESERVED, TAKEN, NOT_SAVED }

/** The rules a category's name has to pass before it is written. */
internal class CategoryNameCheck(private val getCategoriesUseCase: GetCategoriesUseCase) {

    /**
     * Why [name] cannot be saved on the category [editedId] (null for a new one), or null when it can. [shown] is the
     * list on the screen, compared instead when the stored one cannot be read.
     */
    suspend fun refusalOf(name: String, editedId: Long?, shown: List<Category>): CategoryNameError? = when {
        name.isEmpty() -> CategoryNameError.EMPTY

        Category.isReservedName(name) -> {
            TimberLogger.logI("CategoryNameCheck", "[Comiqueta][Categories] Save refused: reserved name")
            CategoryNameError.RESERVED
        }

        isTaken(name, editedId, shown) -> {
            TimberLogger.logI("CategoryNameCheck", "[Comiqueta][Categories] Save refused: another category has the name")
            CategoryNameError.TAKEN
        }

        else -> null
    }

    /** True when a category other than the edited one goes by [name]. Two with one name cannot be told apart. */
    private suspend fun isTaken(name: String, editedId: Long?, shown: List<Category>): Boolean =
        getCategoriesUseCase()
            .catch { e ->
                FirebaseCrashlytics.getInstance().recordException(e)
                TimberLogger.logE(
                    "CategoryNameCheck",
                    "[Comiqueta][Categories] Reading the names in use failed; the list shown is used",
                    e
                )
                emit(shown)
            }
            .firstOrNull()
            .orEmpty()
            .any { it.id != editedId && it.hasName(name) }
}
