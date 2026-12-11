package com.leilani.bolsillo.feature.movements.domain

import com.leilani.bolsillo.core.time.Period
import kotlinx.coroutines.flow.Flow

interface MovementRepository {
    fun observeInPeriod(period: Period, filter: ProfileFilter): Flow<List<MovementDetail>>
    suspend fun get(id: Long): Movement?
    /** Inserta o actualiza; devuelve el id. */
    suspend fun save(movement: Movement): Long
    suspend fun delete(id: Long): Movement?
    /** Vuelve a insertar un movimiento borrado conservando su id. */
    suspend fun restore(movement: Movement)
}
