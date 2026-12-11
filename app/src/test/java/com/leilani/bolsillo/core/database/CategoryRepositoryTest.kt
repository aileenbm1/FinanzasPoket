package com.leilani.bolsillo.core.database

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leilani.bolsillo.feature.categories.data.CategoryRepositoryImpl
import com.leilani.bolsillo.feature.categories.domain.Category
import com.leilani.bolsillo.feature.movements.domain.MovementType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CategoryRepositoryTest : DatabaseTestBase() {

    private lateinit var repo: CategoryRepositoryImpl
    private val today = LocalDate.of(2026, 12, 11)

    @Before
    fun setUpRepo() {
        repo = CategoryRepositoryImpl(db, clock)
    }

    @Test
    fun `crear subcategoria la pone al final`() = runTest {
        val food = mainId("Alimentación")
        val id = repo.create(Category(parentId = food, type = MovementType.EXPENSE, name = "Mercado", color = null, icon = "shopping_bag", sortOrder = 0))
        val group = repo.observeGroups(MovementType.EXPENSE).first().first { it.main.id == food }
        assertEquals(id, group.subcategories.last().id)
    }

    @Test
    fun `borrar principal con movimientos los reasigna y borra sus subcategorias`() = runTest {
        val cafe = subcategoryId("Cafés/snacks")
        val gas = subcategoryId("Gasolina")
        db.movementDao().insert(movement(cafe, 100, today))
        val food = mainId("Alimentación")
        assertEquals(1, repo.movementCount(food))
        repo.delete(food, reassignTo = gas)
        assertNull(repo.get(food))
        assertNull(repo.get(cafe))
        assertEquals(1, db.movementDao().countByCategories(listOf(gas)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `no se puede borrar una categoria automatica`() = runTest {
        repo.delete(subcategoryId("Intereses de préstamos"), null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `no se puede borrar la principal que contiene una automatica`() = runTest {
        repo.delete(mainId("Deudas e impuestos"), null)
    }

    @Test
    fun `mas usadas excluye automaticas y respeta el limite`() = runTest {
        val cafe = subcategoryId("Cafés/snacks")
        val interes = subcategoryId("Intereses de préstamos")
        repeat(2) { db.movementDao().insert(movement(cafe, 100, today)) }
        repeat(5) { db.movementDao().insert(movement(interes, 100, today)) }
        val top = repo.mostUsedSubcategories(MovementType.EXPENSE, 8)
        assertEquals(listOf(cafe), top.map { it.id })
        assertTrue(top.none { it.isSystem })
    }
}
