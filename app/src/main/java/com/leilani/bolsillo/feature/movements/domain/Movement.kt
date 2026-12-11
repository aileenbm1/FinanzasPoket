package com.leilani.bolsillo.feature.movements.domain

import java.time.LocalDate
import java.time.LocalTime

enum class MovementType { INCOME, EXPENSE }

enum class PaymentMethod { CASH, DEBIT, CREDIT, TRANSFER }

enum class Profile { PERSONAL, BUSINESS }

/** Filtro de perfil en las pantallas: null = Todos. */
enum class ProfileFilter(val profile: Profile?) {
    ALL(null), PERSONAL(Profile.PERSONAL), BUSINESS(Profile.BUSINESS)
}

enum class MovementSource { MANUAL, LOAN_INTEREST, LOAN_WRITE_OFF }

data class Movement(
    val id: Long = 0,
    val type: MovementType,
    val amountCents: Long,
    val categoryId: Long,
    val paymentMethod: PaymentMethod,
    val profile: Profile,
    val date: LocalDate,
    val time: LocalTime,
    val note: String? = null,
    val source: MovementSource = MovementSource.MANUAL,
    val sourceRefId: Long? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    init {
        require(amountCents > 0) { "El monto debe ser mayor a cero" }
    }
}

/** Movimiento con los datos de su subcategoría y categoría principal, listo para mostrar. */
data class MovementDetail(
    val movement: Movement,
    val subcategoryName: String,
    val parentId: Long,
    val parentName: String,
    val parentColor: Long,
    val color: Long,
    val icon: String,
)
