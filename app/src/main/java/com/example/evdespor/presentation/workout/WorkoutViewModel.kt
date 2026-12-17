package com.example.evdespor.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.BodyRegion
import com.example.evdespor.domain.model.WorkoutItem
import com.example.evdespor.domain.model.WorkoutProgress
import com.example.evdespor.domain.repository.TrackingRepository
import com.example.evdespor.domain.usecase.ObserveWorkoutProgressUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class WorkoutUiState(
    val isLoading: Boolean = true,
    val progress: WorkoutProgress = WorkoutProgress.EMPTY,
    /** null = "Tümü" */
    val selectedRegion: BodyRegion? = null
) {
    val visibleItems: List<WorkoutItem>
        get() = progress.items.filter { selectedRegion == null || it.exercise.region == selectedRegion }
}

class WorkoutViewModel(
    private val trackingRepository: TrackingRepository,
    observeWorkoutProgress: ObserveWorkoutProgressUseCase
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val selectedRegion = MutableStateFlow<BodyRegion?>(null)

    val uiState: StateFlow<WorkoutUiState> = combine(
        observeWorkoutProgress(today),
        selectedRegion
    ) { progress, region ->
        WorkoutUiState(isLoading = false, progress = progress, selectedRegion = region)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutUiState())

    fun selectRegion(region: BodyRegion?) {
        selectedRegion.value = region
    }

    fun setCompleted(exerciseId: String, completed: Boolean) {
        viewModelScope.launch { trackingRepository.setExerciseCompleted(today, exerciseId, completed) }
    }

    companion object {
        val Factory = appViewModelFactory {
            WorkoutViewModel(it.trackingRepository, it.observeWorkoutProgress)
        }
    }
}
