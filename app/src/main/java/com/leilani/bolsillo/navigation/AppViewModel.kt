package com.leilani.bolsillo.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leilani.bolsillo.feature.movements.domain.DeletedMovementBus
import com.leilani.bolsillo.feature.movements.domain.Movement
import com.leilani.bolsillo.feature.movements.domain.MovementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado global de la app: por ahora, el "Deshacer" al borrar movimientos. */
@HiltViewModel
class AppViewModel @Inject constructor(
    bus: DeletedMovementBus,
    private val repository: MovementRepository,
) : ViewModel() {
    val deletedEvents = bus.events

    fun undoDelete(movement: Movement) {
        viewModelScope.launch { repository.restore(movement) }
    }
}
