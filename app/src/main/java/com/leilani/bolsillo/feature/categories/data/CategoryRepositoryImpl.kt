package com.leilani.bolsillo.feature.categories.data

import androidx.room.withTransaction
import com.leilani.bolsillo.core.database.BolsilloDatabase
import com.leilani.bolsillo.core.time.AppClock
import com.leilani.bolsillo.feature.categories.domain.Category
import com.leilani.bolsillo.feature.categories.domain.CategoryGroup
import com.leilani.bolsillo.feature.categories.domain.CategoryRepository
import com.leilani.bolsillo.feature.movements.domain.MovementType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val db: BolsilloDatabase,
    private val clock: AppClock,
) : CategoryRepository {

    private val dao = db.categoryDao()
    private val movementDao = db.movementDao()

    override fun observeGroups(type: MovementType): Flow<List<CategoryGroup>> =
        dao.observeByType(type).map { list -> buildGroups(list.map { it.toDomain() }) }

    override fun observeAll(): Flow<List<Category>> = dao.observeAll().map { l -> l.map { it.toDomain() } }

    override suspend fun get(id: Long): Category? = dao.getById(id)?.toDomain()

    override suspend fun mostUsedSubcategories(type: MovementType, limit: Int): List<Category> {
        val since = clock.today().minusDays(90).toEpochDay()
        val usage = dao.usageSince(type, since)
        if (usage.isEmpty()) return emptyList()
        val byId = mutableMapOf<Long, Category>()
        usage.take(limit * 2).forEach { u -> dao.getById(u.categoryId)?.toDomain()?.let { byId[it.id] = it } }
        return usage.mapNotNull { byId[it.categoryId] }
            .filter { !it.isMain && !it.isSystem }
            .take(limit)
    }

    override suspend fun create(category: Category): Long {
        val order = dao.nextSortOrder(category.type, category.parentId)
        return dao.insert(category.copy(id = 0, sortOrder = order).toEntity(createdAt = clock.millis()))
    }

    override suspend fun update(category: Category) {
        val existing = dao.getById(category.id) ?: return
        // No se puede cambiar el tipo, el padre ni la marca de sistema desde la UI.
        dao.update(
            existing.copy(name = category.name.trim(), color = category.color, icon = category.icon),
        )
    }

    override suspend fun reorder(idsInOrder: List<Long>) = dao.reorder(idsInOrder)

    override suspend fun movementCount(categoryId: Long): Int =
        movementDao.countByCategories(idsToDelete(categoryId))

    override suspend fun delete(categoryId: Long, reassignTo: Long?) {
        db.withTransaction {
            val category = dao.getById(categoryId) ?: return@withTransaction
            require(category.systemKey == null) { "Las categorías automáticas no se pueden borrar" }
            val ids = idsToDelete(categoryId)
            if (movementDao.countByCategories(ids) > 0) {
                requireNotNull(reassignTo) { "Hay movimientos: falta la categoría destino" }
                val target = requireNotNull(dao.getById(reassignTo)) { "Destino inexistente" }
                require(target.parentId != null && target.id !in ids && target.type == category.type) {
                    "El destino debe ser otra subcategoría del mismo tipo"
                }
                movementDao.reassignCategories(ids, reassignTo)
            }
            // Primero hijas, luego la principal (FK RESTRICT).
            ids.filter { it != categoryId }.forEach { dao.deleteById(it) }
            dao.deleteById(categoryId)
        }
    }

    private suspend fun idsToDelete(categoryId: Long): List<Long> {
        val children = dao.getChildren(categoryId)
        require(children.none { it.systemKey != null }) {
            "La categoría contiene una subcategoría automática y no se puede borrar"
        }
        return listOf(categoryId) + children.map { it.id }
    }

    companion object {
        fun buildGroups(all: List<Category>): List<CategoryGroup> {
            val children = all.filter { !it.isMain }.groupBy { it.parentId }
            return all.filter { it.isMain }
                .sortedWith(compareBy({ it.sortOrder }, { it.id }))
                .map { main ->
                    CategoryGroup(main, children[main.id].orEmpty().sortedWith(compareBy({ it.sortOrder }, { it.id })))
                }
        }
    }
}
