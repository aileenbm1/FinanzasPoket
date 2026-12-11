package com.leilani.bolsillo.feature.reports.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leilani.bolsillo.core.datastore.UserPreferences
import com.leilani.bolsillo.core.time.AppClock
import com.leilani.bolsillo.core.time.Period
import com.leilani.bolsillo.core.time.PeriodType
import com.leilani.bolsillo.feature.home.ui.PeriodState
import com.leilani.bolsillo.feature.movements.domain.MovementDetail
import com.leilani.bolsillo.feature.movements.domain.MovementRepository
import com.leilani.bolsillo.feature.movements.domain.ProfileFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ReportsUiState(
    val period: Period,
    val today: LocalDate,
    val profileFilter: ProfileFilter = ProfileFilter.ALL,
    val movements: List<MovementDetail> = emptyList(),
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(
    repository: MovementRepository,
    private val prefs: UserPreferences,
    clock: AppClock,
) : ViewModel() {

    val periodState = PeriodState(clock, PeriodType.WEEK)

    private val filter = prefs.prefs.map { it.profileFilter }.distinctUntilChanged()

    val uiState: StateFlow<ReportsUiState> =
        combine(periodState.period, filter) { p, f -> p to f }
            .flatMapLatest { (period, f) ->
                repository.observeInPeriod(period, f).map { list ->
                    ReportsUiState(period, periodState.today, f, list, loading = false)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsUiState(periodState.period.value, periodState.today))

    fun setProfileFilter(f: ProfileFilter) {
        viewModelScope.launch { prefs.setProfileFilter(f) }
    }
}
