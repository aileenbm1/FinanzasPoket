package com.leilani.bolsillo.core.database

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leilani.bolsillo.feature.movements.domain.MovementType
import com.leilani.bolsillo.feature.movements.domain.Profile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MovementDaoTest : DatabaseTestBase() {

    private val dao get() = db.movementDao()
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test
    fun `rango incluye bordes y trae datos de la categoria principal`() = runTest {
        val gas = subcategoryId("Gasolina")
        dao.insert(movement(gas, 100, d(2026, 11, 30)))
        dao.insert(movement(gas, 200, d(2026, 12, 1)))
        dao.insert(movement(gas, 300, d(2026, 12, 31)))
        dao.insert(movement(gas, 400, d(2027, 1, 1)))
        val rows = dao.observeInRange(d(2026, 12, 1).toEpochDay(), d(2026, 12, 31).toEpochDay(), null).first()
        assertEquals(listOf(300L, 200L), rows.map { it.movement.amountCents })
        assertEquals("Gasolina", rows.first().subName)
        assertEquals("Transporte y auto", rows.first().parentName)
        assertEquals(mainId("Transporte y auto"), rows.first().parentId)
        assertEquals(0xFF1D4ED8, rows.first().parentColor)
    }

    @Test
    fun `filtra por perfil`() = runTest {
        val ropa = subcategoryId("Mercancía (ropa)")
        val today = d(2026, 12, 11)
        dao.insert(movement(ropa, 1_000, today, profile = Profile.BUSINESS))
        dao.insert(movement(ropa, 2_000, today, profile = Profile.PERSONAL))
        val day = today.toEpochDay()
        assertEquals(2, dao.observeInRange(day, day, null).first().size)
        assertEquals(listOf(1_000L), dao.observeInRange(day, day, Profile.BUSINESS).first().map { it.movement.amountCents })
        assertEquals(listOf(2_000L), dao.observeInRange(day, day, Profile.PERSONAL).first().map { it.movement.amountCents })
    }

    @Test
    fun `ordena por fecha y hora descendente`() = runTest {
        val cafe = subcategoryId("Cafés/snacks")
        val today = d(2026, 12, 11)
        dao.insert(movement(cafe, 1, today, minute = 480))
        dao.insert(movement(cafe, 2, today, minute = 900))
        dao.insert(movement(cafe, 3, today.minusDays(1), minute = 1200))
        val rows = dao.observeInRange(today.minusDays(1).toEpochDay(), today.toEpochDay(), null).first()
        assertEquals(listOf(2L, 1L, 3L), rows.map { it.movement.amountCents })
    }

    @Test
    fun `actualizar, borrar y reinsertar con el mismo id`() = runTest {
        val sueldo = subcategoryId("Sueldo base", MovementType.INCOME)
        val id = dao.insert(movement(sueldo, 1_500_000, d(2026, 12, 15), type = MovementType.INCOME))
        val saved = dao.getById(id)!!
        dao.update(saved.copy(amountCents = 1_600_000, note = "quincena"))
        assertEquals(1_600_000L, dao.getById(id)!!.amountCents)
        assertEquals("quincena", dao.getById(id)!!.note)
        val before = dao.getById(id)!!
        dao.deleteById(id)
        assertNull(dao.getById(id))
        dao.insert(before) // Deshacer
        assertEquals(before, dao.getById(id))
    }

    @Test
    fun `reasignar movimientos y restriccion de llave foranea`() = runTest {
        val cafe = subcategoryId("Cafés/snacks")
        val super_ = subcategoryId("Supermercado/despensa")
        dao.insert(movement(cafe, 10, d(2026, 12, 1)))
        dao.insert(movement(cafe, 20, d(2026, 12, 2)))
        assertEquals(2, dao.countByCategories(listOf(cafe)))
        assertThrows(SQLiteConstraintException::class.java) {
            kotlinx.coroutines.runBlocking { db.categoryDao().deleteById(cafe) }
        }
        assertEquals(2, dao.reassignCategories(listOf(cafe), super_))
        assertEquals(0, dao.countByCategories(listOf(cafe)))
        db.categoryDao().deleteById(cafe)
        assertNull(db.categoryDao().getById(cafe))
    }
}
