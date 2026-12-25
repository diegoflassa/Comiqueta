package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.AddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.DeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.UpdateCategoryUseCase
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private companion object {
        const val TAG = "CategoriesViewModel"
    }

    private val _uiState = MutableStateFlow(CategoriesUIState())
    val uiState: StateFlow<CategoriesUIState> = _uiState.asStateFlow()

    private val _effect = Channel<CategoriesEffect>(Channel.BUFFERED)
    val effect: Flow<CategoriesEffect> = _effect.receiveAsFlow()

    // UI_RULES §19: Save and the deletes each commit a write, so each is held until its write answers and mirrored
    // into the state flag its control reads `enabled` from. Both deletes are one action and share one guard.
    private val saveGuard = ActionGuard()
    private val deleteGuard = ActionGuard()

    init {
        processIntent(CategoriesIntent.LoadCategories)
    }

    fun processIntent(intent: CategoriesIntent) {
        viewModelScope.launch {
            when (intent) {
                is CategoriesIntent.LoadCategories -> loadCategories()
                is CategoriesIntent.NavigateBack -> {
                    _effect.send(CategoriesEffect.NavigateBack)
                }

                is CategoriesIntent.CategoryAdd -> {
                    _uiState.update {
                        it.copy(
                            showDialog = true,
                            categoryToEdit = null,
                            newCategoryName = ""
                        )
                    }
                }

                is CategoriesIntent.CategoryDeleteAsked -> _uiState.update { it.copy(categoryToDelete = intent.category) }

                is CategoriesIntent.DeleteDismissed -> _uiState.update { it.copy(categoryToDelete = null) }

                is CategoriesIntent.CategoryDelete -> deleteOnce { deleteCategory(intent.category) }

                is CategoriesIntent.CategoryEdit -> {
                    _uiState.update {
                        it.copy(
                            showDialog = true,
                            categoryToEdit = intent.category,
                            newCategoryName = intent.category.name
                        )
                    }
                }

                is CategoriesIntent.DismissDialog -> {
                    // Closes the dialog and stays: the list is the screen, and leaving it is the back arrow's job.
                    _uiState.update {
                        it.copy(
                            showDialog = false,
                            categoryToEdit = null,
                            newCategoryName = ""
                        )
                    }
                }

                is CategoriesIntent.SetNewCategoryName -> {
                    _uiState.update { it.copy(newCategoryName = intent.name) }
                }

                is CategoriesIntent.SaveCategory -> {
                    if (!claim(saveGuard, "Save") { it.copy(isSaving = true) }) return@launch
                    try {
                        saveCategory()
                    } finally {
                        release(saveGuard, "Save") { it.copy(isSaving = false) }
                    }
                }

                is CategoriesIntent.DeleteCategoryById -> deleteOnce { deleteCategoryById(intent.categoryId) }
            }
        }
    }

    /** Runs [delete] unless another delete is running, and closes the question that led to it. */
    private suspend fun deleteOnce(delete: suspend () -> Unit) {
        if (!claim(deleteGuard, "Delete") { it.copy(isDeleting = true, categoryToDelete = null) }) return
        try {
            delete()
        } finally {
            release(deleteGuard, "Delete") { it.copy(isDeleting = false) }
        }
    }

    /** Takes [guard] for [action] and raises its state flag, or logs the activation it drops (UI_RULES §19). */
    private fun claim(guard: ActionGuard, action: String, raise: (CategoriesUIState) -> CategoriesUIState): Boolean {
        if (!guard.claim()) {
            TimberLogger.logI(TAG, "[Comiqueta][Categories] $action blocked")
            return false
        }
        _uiState.update(raise)
        TimberLogger.logI(TAG, "[Comiqueta][Categories] $action claimed")
        return true
    }

    /** Gives [guard] back and lowers its state flag. */
    private fun release(guard: ActionGuard, action: String, lower: (CategoriesUIState) -> CategoriesUIState) {
        if (!guard.release()) return
        _uiState.update(lower)
        TimberLogger.logI(TAG, "[Comiqueta][Categories] $action released")
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getCategoriesUseCase()
                .catch { e ->
                    FirebaseCrashlytics.getInstance().recordException(e)
                    TimberLogger.logE(TAG, "[Comiqueta][Categories] Loading the categories failed", e)
                    val message = context.getString(R.string.error_loading_categories)
                    _uiState.update { it.copy(isLoading = false, error = message) }
                    _effect.send(CategoriesEffect.ShowToast(message))
                }
                .collect { categories ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            error = null
                        )
                    }
                }
        }
    }

    private suspend fun saveCategory() {
        val currentName = uiState.value.newCategoryName.trim()
        val refusal = refusalOf(currentName)
        if (refusal != null) {
            _effect.send(CategoriesEffect.ShowToast(refusal))
            return
        }

        _uiState.update { it.copy(showDialog = false, isLoading = true) }
        try {
            val categoryToEdit = uiState.value.categoryToEdit
            if (categoryToEdit == null) {
                addCategoryUseCase(currentName)
                _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.category_added, currentName)))
            } else {
                updateCategoryUseCase(categoryToEdit.copy(name = currentName))
                _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.category_updated, currentName)))
            }
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Categories] Saving a category failed", ex)
            _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.error_saving_category)))
        } finally {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    categoryToEdit = null,
                    newCategoryName = ""
                )
            }
        }
    }

    /** What to tell the user when [name] cannot be saved, or `null` when it can. */
    private suspend fun refusalOf(name: String): String? = when {
        name.isEmpty() -> context.getString(R.string.category_name_empty)

        Category.isReservedName(name) -> {
            TimberLogger.logI(TAG, "[Comiqueta][Categories] Save refused: reserved name")
            context.getString(R.string.category_name_reserved)
        }

        isNameTaken(name) -> {
            TimberLogger.logI(TAG, "[Comiqueta][Categories] Save refused: another category has the name")
            context.getString(R.string.category_name_taken, name)
        }

        else -> null
    }

    /** True when a category other than the one being edited goes by [name]. Two with one name cannot be told apart. */
    private suspend fun isNameTaken(name: String): Boolean {
        val categories = getCategoriesUseCase()
            .catch { e ->
                FirebaseCrashlytics.getInstance().recordException(e)
                TimberLogger.logE(TAG, "[Comiqueta][Categories] Reading the names in use failed; the list shown is used", e)
                emit(uiState.value.categories)
            }
            .firstOrNull()
            .orEmpty()
        val editedId = uiState.value.categoryToEdit?.id
        return categories.any { it.id != editedId && it.hasName(name) }
    }

    private suspend fun deleteCategory(category: Category) {
        _uiState.update { it.copy(isLoading = true) }
        try {
            deleteCategoryUseCase(category)
            _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.category_deleted_named, category.name)))
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Categories] Deleting a category failed", ex)
            _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.error_deleting_category)))
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun deleteCategoryById(categoryId: Long) {
        _uiState.update { it.copy(isLoading = true) }
        try {
            deleteCategoryUseCase.byId(categoryId)
            _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.category_deleted_generic)))
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Categories] Deleting a category failed", ex)
            _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.error_deleting_category)))
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
