package com.leilani.bolsillo.feature.movements.domain

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Avisa a la pantalla principal que se borró un movimiento para ofrecer "Deshacer". */
@Singleton
class DeletedMovementBus @Inject constructor() {
    private val _events = MutableSharedFlow<Movement>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val events: SharedFlow<Movement> = _events
    fun publish(movement: Movement) {
        _events.tryEmit(movement)
    }
}
