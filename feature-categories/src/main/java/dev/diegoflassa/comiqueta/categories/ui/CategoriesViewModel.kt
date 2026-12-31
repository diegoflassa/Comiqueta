package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.category.AddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.DeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.UpdateCategoryUseCase
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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

    private val nameCheck = CategoryNameCheck(getCategoriesUseCase)
    private var loadJob: Job? = null

    init {
        processIntent(CategoriesIntent.LoadCategories)
    }

    fun processIntent(intent: CategoriesIntent) {
        viewModelScope.launch {
            when (intent) {
                is CategoriesIntent.LoadCategories -> loadCategories()
                is CategoriesIntent.NavigateBack -> _effect.send(CategoriesEffect.NavigateBack)
                is CategoriesIntent.SaveCategory -> saveCategory()
                is CategoriesIntent.Dialog -> onDialogIntent(intent)
                is CategoriesIntent.Delete -> onDeleteIntent(intent)
            }
        }
    }

    private fun onDialogIntent(intent: CategoriesIntent.Dialog) {
        _uiState.update {
            when (intent) {
                is CategoriesIntent.CategoryAdd -> it.withDialog(editing = null)
                is CategoriesIntent.CategoryEdit -> it.withDialog(editing = intent.category)
                // Typing answers the refusal that was on the field.
                is CategoriesIntent.SetNewCategoryName -> it.copy(newCategoryName = intent.name, nameError = null)
                // Closes the dialog and stays: the list is the screen, and leaving it is the back arrow's job. A write
                // under way keeps its dialog until it answers, so Cancel, Back and a tap outside wait for it.
                is CategoriesIntent.DismissDialog -> if (it.isSaving) it else it.withoutDialog()
            }
        }
    }

    private suspend fun onDeleteIntent(intent: CategoriesIntent.Delete) {
        when (intent) {
            is CategoriesIntent.CategoryDeleteAsked -> _uiState.update { it.copy(categoryToDelete = intent.category) }
            is CategoriesIntent.DeleteDismissed -> _uiState.update { it.copy(categoryToDelete = null) }
            is CategoriesIntent.CategoryDelete -> deleteOnce(
                done = { context.getString(R.string.category_deleted_named, intent.category.name) }
            ) { deleteCategoryUseCase(intent.category) }

            is CategoriesIntent.DeleteCategoryById -> deleteOnce(
                done = { context.getString(R.string.category_deleted_generic) }
            ) { deleteCategoryUseCase.byId(intent.categoryId) }
        }
    }

    /** Runs [delete] unless another delete is running, closes the question that led to it, and says how it went. */
    private suspend fun deleteOnce(done: () -> String, delete: suspend () -> Unit) {
        if (!claim(deleteGuard, "Delete") { it.copy(isDeleting = true, categoryToDelete = null) }) return
        try {
            _uiState.update { it.copy(isLoading = true) }
            delete()
            _effect.send(CategoriesEffect.ShowMessage(done()))
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Categories] Deleting a category failed", ex)
            _effect.send(CategoriesEffect.ShowMessage(context.getString(R.string.error_deleting_category)))
        } finally {
            _uiState.update { it.copy(isLoading = false) }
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

    /** Reads the stored categories and follows them. A second call ends the reading it replaces. */
    private fun loadCategories() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getCategoriesUseCase()
                .catch { e ->
                    FirebaseCrashlytics.getInstance().recordException(e)
                    TimberLogger.logE(TAG, "[Comiqueta][Categories] Loading the categories failed", e)
                    val message = context.getString(R.string.error_loading_categories)
                    _uiState.update { it.copy(isLoading = false, error = message) }
                    _effect.send(CategoriesEffect.ShowMessage(message))
                }
                .collect { categories ->
                    _uiState.update { it.copy(isLoading = false, categories = categories, error = null) }
                }
        }
    }

    /**
     * Saves the typed name. The dialog and the name stay until the write has succeeded; a refusal, and a write that
     * failed, show under the field.
     */
    private suspend fun saveCategory() {
        if (!claim(saveGuard, "Save") { it.copy(isSaving = true, nameError = null) }) return
        try {
            val name = uiState.value.newCategoryName.trim()
            val editing = uiState.value.categoryToEdit
            val refusal = nameCheck.refusalOf(name, editing?.id, uiState.value.categories)
            if (refusal != null) {
                // A name typed on while this one was checked has not been refused.
                _uiState.update { if (it.newCategoryName.trim() == name) it.copy(nameError = refusal) else it }
                return
            }
            val done = if (editing == null) {
                addCategoryUseCase(name)
                context.getString(R.string.category_added, name)
            } else {
                updateCategoryUseCase(editing.copy(name = name))
                context.getString(R.string.category_updated, name)
            }
            _uiState.update { it.withoutDialog() }
            _effect.send(CategoriesEffect.ShowMessage(done))
        } catch (cex: CancellationException) {
            throw cex
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][Categories] Saving a category failed", ex)
            _uiState.update { it.copy(nameError = CategoryNameError.NOT_SAVED) }
        } finally {
            release(saveGuard, "Save") { it.copy(isSaving = false) }
        }
    }
}
