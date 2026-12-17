package com.example.evdespor.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.Achievement
import com.example.evdespor.domain.model.WeeklyStats
import com.example.evdespor.domain.usecase.ObserveAchievementsUseCase
import com.example.evdespor.domain.usecase.ObserveWeeklyStatsUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class StatsUiState(
    val isLoading: Boolean = true,
    val weekly: WeeklyStats = WeeklyStats.EMPTY,
    val achievements: List<Achievement> = emptyList()
) {
    val unlockedCount: Int get() = achievements.count { it.unlocked }
}

class StatsViewModel(
    observeWeeklyStats: ObserveWeeklyStatsUseCase,
    observeAchievements: ObserveAchievementsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        observeWeeklyStats(LocalDate.now()),
        observeAchievements()
    ) { weekly, achievements ->
        StatsUiState(isLoading = false, weekly = weekly, achievements = achievements)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    companion object {
        val Factory = appViewModelFactory { StatsViewModel(it.observeWeeklyStats, it.observeAchievements) }
    }
}
