package com.leilani.bolsillo.feature.categories.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leilani.bolsillo.feature.categories.domain.Category
import com.leilani.bolsillo.feature.categories.domain.CategoryGroup
import com.leilani.bolsillo.feature.categories.domain.CategoryRepository
import com.leilani.bolsillo.feature.movements.domain.MovementType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Diálogo de crear/editar. [parent] no nulo = subcategoría. */
data class EditRequest(val existing: Category?, val parent: Category?, val type: MovementType)

data class DeleteRequest(
    val category: Category,
    val movementCount: Int,
    /** Subcategorías a las que se pueden pasar los movimientos. */
    val candidates: List<Pair<CategoryGroup, Category>>,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repository: CategoryRepository,
) : ViewModel() {

    private val _type = MutableStateFlow(MovementType.EXPENSE)
    val type: StateFlow<MovementType> = _type.asStateFlow()

    val groups: StateFlow<List<CategoryGroup>> = _type
        .flatMapLatest { repository.observeGroups(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _edit = MutableStateFlow<EditRequest?>(null)
    val edit: StateFlow<EditRequest?> = _edit.asStateFlow()

    private val _delete = MutableStateFlow<DeleteRequest?>(null)
    val delete: StateFlow<DeleteRequest?> = _delete.asStateFlow()

    fun setType(t: MovementType) = _type.update { t }

    fun startCreateMain() { _edit.value = EditRequest(null, null, _type.value) }
    fun startCreateSub(parent: Category) { _edit.value = EditRequest(null, parent, parent.type) }
    fun startEdit(c: Category, parent: Category?) { _edit.value = EditRequest(c, parent, c.type) }
    fun dismissEdit() { _edit.value = null }

    fun saveEdit(name: String, color: Long?, icon: String) {
        val req = _edit.value ?: return
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            if (req.existing != null) {
                repository.update(req.existing.copy(name = clean, color = color, icon = icon))
            } else {
                repository.create(
                    Category(parentId = req.parent?.id, type = req.type, name = clean, color = color, icon = icon, sortOrder = 0),
                )
            }
            _edit.value = null
        }
    }

    fun reorderMains(idsInOrder: List<Long>) {
        viewModelScope.launch { repository.reorder(idsInOrder) }
    }

    fun reorderSubs(idsInOrder: List<Long>) {
        viewModelScope.launch { repository.reorder(idsInOrder) }
    }

    fun requestDelete(c: Category) {
        if (c.isSystem) return
        viewModelScope.launch {
            val count = repository.movementCount(c.id)
            val excluded = if (c.isMain) setOf(c.id) + groups.value.firstOrNull { it.main.id == c.id }?.subcategories.orEmpty().map { it.id } else setOf(c.id)
            val candidates = groups.value
                .filter { it.main.id !in excluded }
                .flatMap { g -> g.subcategories.filter { it.id !in excluded && !it.isSystem }.map { g to it } }
            _delete.value = DeleteRequest(c, count, candidates)
        }
    }

    fun dismissDelete() { _delete.value = null }

    fun confirmDelete(reassignTo: Long?) {
        val req = _delete.value ?: return
        viewModelScope.launch {
            repository.delete(req.category.id, if (req.movementCount > 0) reassignTo else null)
            _delete.value = null
        }
    }
}
