package com.leilani.bolsillo.feature.categories.domain

import com.leilani.bolsillo.feature.movements.domain.MovementType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeGroups(type: MovementType): Flow<List<CategoryGroup>>
    fun observeAll(): Flow<List<Category>>
    suspend fun get(id: Long): Category?
    /** Subcategorías elegibles a mano ordenadas por uso reciente (más usadas primero). */
    suspend fun mostUsedSubcategories(type: MovementType, limit: Int): List<Category>
    suspend fun create(category: Category): Long
    suspend fun update(category: Category)
    suspend fun reorder(idsInOrder: List<Long>)
    /** Cuántos movimientos quedarían huérfanos al borrar esta categoría (incluye sus subcategorías). */
    suspend fun movementCount(categoryId: Long): Int
    /**
     * Borra la categoría (y sus subcategorías si es principal). Si hay movimientos,
     * se reasignan a [reassignTo], que debe ser una subcategoría distinta del mismo tipo.
     */
    suspend fun delete(categoryId: Long, reassignTo: Long?)
}
