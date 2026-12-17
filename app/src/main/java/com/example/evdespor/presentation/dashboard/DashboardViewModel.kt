package com.example.evdespor.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.DailyMealPlan
import com.example.evdespor.domain.model.ThemeMode
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WorkoutProgress
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.SettingsRepository
import com.example.evdespor.domain.repository.TrackingRepository
import com.example.evdespor.domain.usecase.ObserveDailyMealsUseCase
import com.example.evdespor.domain.usecase.ObserveStreakUseCase
import com.example.evdespor.domain.usecase.ObserveWorkoutProgressUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val streak: Int = 0,
    val meals: DailyMealPlan = DailyMealPlan.EMPTY,
    val workout: WorkoutProgress = WorkoutProgress.EMPTY,
    val waterGlasses: Int = 0
) {
    val calorieTarget: Int get() = profile?.dailyCalorieTarget ?: 0
    val consumedCalories: Int get() = meals.consumedCalories
    val remainingCalories: Int get() = (calorieTarget - consumedCalories + workout.burnedCalories).coerceAtLeast(0)
    val calorieProgress: Float
        get() = if (calorieTarget == 0) 0f else (consumedCalories.toFloat() / calorieTarget).coerceIn(0f, 1f)
    val waterTarget: Int get() = profile?.waterTargetGlasses ?: 10
}

class DashboardViewModel(
    profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository,
    private val settingsRepository: SettingsRepository,
    catalogRepository: CatalogRepository,
    observeStreak: ObserveStreakUseCase,
    observeDailyMeals: ObserveDailyMealsUseCase,
    observeWorkoutProgress: ObserveWorkoutProgressUseCase
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    val uiState: StateFlow<DashboardUiState> = combine(
        profileRepository.observeProfile(),
        observeStreak(today),
        observeDailyMeals(today),
        observeWorkoutProgress(today),
        trackingRepository.observeWaterGlasses(today)
    ) { profile, streak, meals, workout, water ->
        DashboardUiState(
            isLoading = false,
            profile = profile,
            streak = streak,
            meals = meals,
            workout = workout,
            waterGlasses = water
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    private val quotes = catalogRepository.getQuotes()
    private val quoteIndex = MutableStateFlow(today.dayOfYear % quotes.size.coerceAtLeast(1))

    /** Günün motivasyon sözü; her gün farklıdır, yenile butonu ile sıradakine geçilir. */
    val quote: StateFlow<String> = quoteIndex
        .map { quotes.getOrElse(it) { "" } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, quotes.getOrElse(quoteIndex.value) { "" })

    fun nextQuote() {
        quoteIndex.update { (it + 1) % quotes.size.coerceAtLeast(1) }
    }

    /** Ana sayfadaki hızlı tema düğmesi: şu an karanlıksa aydınlığa, değilse karanlığa geçer. */
    fun toggleTheme(currentlyDark: Boolean) {
        settingsRepository.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun addWater() = changeWater(+1)

    fun removeWater() = changeWater(-1)

    private fun changeWater(delta: Int) {
        val state = uiState.value
        val max = state.waterTarget * 2
        val newValue = (state.waterGlasses + delta).coerceIn(0, max)
        if (newValue == state.waterGlasses) return
        viewModelScope.launch { trackingRepository.setWaterGlasses(today, newValue) }
    }

    companion object {
        val Factory = appViewModelFactory {
            DashboardViewModel(
                it.profileRepository,
                it.trackingRepository,
                it.settingsRepository,
                it.catalogRepository,
                it.observeStreak,
                it.observeDailyMeals,
                it.observeWorkoutProgress
            )
        }
    }
}
