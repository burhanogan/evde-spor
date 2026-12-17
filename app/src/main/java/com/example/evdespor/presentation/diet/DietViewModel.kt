package com.example.evdespor.presentation.diet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.DailyMealPlan
import com.example.evdespor.domain.model.FoodItem
import com.example.evdespor.domain.model.FoodMatch
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.model.PlannedMeal
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.TrackingRepository
import com.example.evdespor.domain.usecase.AddCustomMealUseCase
import com.example.evdespor.domain.usecase.AnalyzeMealPhotoUseCase
import com.example.evdespor.domain.usecase.FoodMatcher
import com.example.evdespor.domain.usecase.ObserveDailyMealsUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DietUiState(
    val isLoading: Boolean = true,
    val plan: DailyMealPlan = DailyMealPlan.EMPTY,
    val calorieTarget: Int = 0
) {
    val calorieProgress: Float
        get() = if (calorieTarget == 0) 0f else (plan.consumedCalories.toFloat() / calorieTarget).coerceIn(0f, 1f)
    val plannedCalories: Int get() = plan.meals.sumOf { it.meal.calories }
}

/** Fotoğrafla kalori hesaplama penceresinin durumu. */
data class PhotoMealState(
    val imageUri: String,
    val isAnalyzing: Boolean = true,
    /** Modelin fotoğrafta gördükleri (sunumda tanımanın çalıştığını göstermek için). */
    val labels: List<ImageLabel> = emptyList(),
    val matches: List<FoodMatch> = emptyList(),
    val selectedFood: FoodItem? = null,
    val portion: Float = 1f,
    val showAllFoods: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false
) {
    /** Seçilen yemeğin porsiyona göre ölçeklenmiş değerleri. */
    val result: FoodItem? get() = selectedFood?.let { FoodMatcher.scale(it, portion) }
}

class DietViewModel(
    profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository,
    catalogRepository: CatalogRepository,
    observeDailyMeals: ObserveDailyMealsUseCase,
    private val analyzeMealPhoto: AnalyzeMealPhotoUseCase,
    private val addCustomMeal: AddCustomMealUseCase
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    /** Elle seçim için tüm yemek tablosu. */
    val allFoods: List<FoodItem> = catalogRepository.getFoods()

    val uiState: StateFlow<DietUiState> = combine(
        observeDailyMeals(today),
        profileRepository.observeProfile()
    ) { plan, profile ->
        DietUiState(isLoading = false, plan = plan, calorieTarget = profile?.dailyCalorieTarget ?: 0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DietUiState())

    private val _photoState = MutableStateFlow<PhotoMealState?>(null)
    val photoState: StateFlow<PhotoMealState?> = _photoState.asStateFlow()

    fun toggleEaten(meal: PlannedMeal) {
        viewModelScope.launch { trackingRepository.setMealEaten(today, meal.type, !meal.eaten) }
    }

    /** Aynı öğün tipi için benzer kalorideki bir sonraki seçeneğe geçer. */
    fun suggestAlternative(meal: PlannedMeal) {
        if (meal.optionCount <= 1) return
        val next = (meal.variantIndex + 1) % meal.optionCount
        viewModelScope.launch { trackingRepository.setMealVariant(today, meal.type, next) }
    }

    // --- Fotoğrafla kalori hesaplama ---

    fun onPhotoSelected(uri: String) {
        _photoState.value = PhotoMealState(imageUri = uri)
        viewModelScope.launch {
            try {
                val analysis = analyzeMealPhoto(uri)
                _photoState.update { state ->
                    state?.copy(
                        isAnalyzing = false,
                        labels = analysis.labels.sortedByDescending { it.confidence }.take(5),
                        matches = analysis.matches,
                        selectedFood = analysis.matches.firstOrNull()?.food,
                        showAllFoods = analysis.matches.isEmpty()
                    )
                }
            } catch (e: Exception) {
                _photoState.update {
                    it?.copy(
                        isAnalyzing = false,
                        showAllFoods = true,
                        error = "Fotoğraf analiz edilemedi. Yemeği listeden seçebilirsin."
                    )
                }
            }
        }
    }

    fun selectFood(food: FoodItem) = _photoState.update { it?.copy(selectedFood = food) }

    fun selectPortion(portion: Float) = _photoState.update { it?.copy(portion = portion) }

    fun toggleAllFoods() = _photoState.update { it?.copy(showAllFoods = !it.showAllFoods) }

    fun dismissPhoto() {
        _photoState.value = null
    }

    fun confirmPhotoMeal() {
        val state = _photoState.value ?: return
        val food = state.selectedFood ?: return
        _photoState.update { it?.copy(isSaving = true) }
        viewModelScope.launch {
            addCustomMeal(food, state.portion, today)
            _photoState.value = null
        }
    }

    fun deleteCustomMeal(meal: CustomMeal) {
        viewModelScope.launch { trackingRepository.deleteCustomMeal(meal.id) }
    }

    companion object {
        val Factory = appViewModelFactory {
            DietViewModel(
                it.profileRepository,
                it.trackingRepository,
                it.catalogRepository,
                it.observeDailyMeals,
                it.analyzeMealPhoto,
                it.addCustomMeal
            )
        }
    }
}
