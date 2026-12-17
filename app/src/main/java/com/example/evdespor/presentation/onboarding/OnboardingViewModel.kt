package com.example.evdespor.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.ProfileInput
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.usecase.HealthCalculator
import com.example.evdespor.domain.usecase.SaveProfileUseCase
import com.example.evdespor.domain.usecase.SeedDemoDataUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import com.example.evdespor.presentation.util.compact
import com.example.evdespor.presentation.util.toDecimalOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FormField { NAME, AGE, HEIGHT, WEIGHT, TARGET_WEIGHT }

data class OnboardingUiState(
    val name: String = "",
    val age: String = "",
    val gender: Gender = Gender.FEMALE,
    val height: String = "",
    val weight: String = "",
    val targetWeight: String = "",
    val goal: FitnessGoal = FitnessGoal.LOSE_WEIGHT,
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val errors: Map<FormField, String> = emptyMap(),
    val isEditMode: Boolean = false,
    val isSaving: Boolean = false,
    val completed: Boolean = false
) {
    /** Form geçerliyse canlı önizleme için hesaplanan profil. */
    val preview: UserProfile?
        get() = toInputOrNull()?.let(HealthCalculator::buildProfile)

    fun toInputOrNull(): ProfileInput? {
        val ageValue = age.trim().toIntOrNull() ?: return null
        val heightValue = height.toDecimalOrNull() ?: return null
        val weightValue = weight.toDecimalOrNull() ?: return null
        val targetValue = targetWeight.toDecimalOrNull() ?: return null
        if (name.isBlank() || ageValue !in 10..100 || heightValue !in 100f..250f ||
            weightValue !in 30f..300f || targetValue !in 30f..300f
        ) return null
        return ProfileInput(name.trim(), ageValue, gender, heightValue, weightValue, targetValue, goal, level)
    }
}

class OnboardingViewModel(
    private val isEditMode: Boolean,
    private val profileRepository: ProfileRepository,
    private val saveProfile: SaveProfileUseCase,
    private val seedDemoData: SeedDemoDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState(isEditMode = isEditMode))
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        if (isEditMode) {
            viewModelScope.launch {
                profileRepository.getProfile()?.let { p ->
                    _uiState.update {
                        it.copy(
                            name = p.name,
                            age = p.age.toString(),
                            gender = p.gender,
                            height = p.heightCm.compact(),
                            weight = p.weightKg.compact(),
                            targetWeight = p.targetWeightKg.compact(),
                            goal = p.goal,
                            level = p.level
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) = updateField(FormField.NAME) { it.copy(name = value) }
    fun onAgeChange(value: String) = updateField(FormField.AGE) { it.copy(age = value.filter(Char::isDigit).take(3)) }
    fun onHeightChange(value: String) = updateField(FormField.HEIGHT) { it.copy(height = value.sanitizeDecimal()) }
    fun onWeightChange(value: String) = updateField(FormField.WEIGHT) { it.copy(weight = value.sanitizeDecimal()) }
    fun onTargetWeightChange(value: String) =
        updateField(FormField.TARGET_WEIGHT) { it.copy(targetWeight = value.sanitizeDecimal()) }

    fun onGenderSelected(gender: Gender) = _uiState.update { it.copy(gender = gender) }
    fun onGoalSelected(goal: FitnessGoal) = _uiState.update { it.copy(goal = goal) }
    fun onLevelSelected(level: FitnessLevel) = _uiState.update { it.copy(level = level) }

    fun submit() {
        val state = _uiState.value
        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        val input = state.toInputOrNull() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            saveProfile(input)
            _uiState.update { it.copy(isSaving = false, completed = true) }
        }
    }

    /** Sunum kolaylığı: formu örnek verilerle doldurur, kısa bir an gösterir ve kaydeder. */
    fun fillSampleAndContinue() {
        val sample = SeedDemoDataUseCase.SAMPLE_PROFILE
        _uiState.update {
            it.copy(
                name = sample.name,
                age = sample.age.toString(),
                gender = sample.gender,
                height = sample.heightCm.compact(),
                weight = sample.weightKg.compact(),
                targetWeight = sample.targetWeightKg.compact(),
                goal = sample.goal,
                level = sample.level,
                errors = emptyMap(),
                isSaving = true
            )
        }
        viewModelScope.launch {
            delay(700)
            seedDemoData()
            _uiState.update { it.copy(isSaving = false, completed = true) }
        }
    }

    private fun updateField(field: FormField, transform: (OnboardingUiState) -> OnboardingUiState) {
        _uiState.update { transform(it).copy(errors = it.errors - field) }
    }

    private fun String.sanitizeDecimal(): String =
        filter { it.isDigit() || it == '.' || it == ',' }.take(6)

    private fun validate(state: OnboardingUiState): Map<FormField, String> = buildMap {
        if (state.name.trim().length < 2) put(FormField.NAME, "Lütfen adını ve soyadını gir")
        val age = state.age.toIntOrNull()
        if (age == null || age !in 10..100) put(FormField.AGE, "10-100 arası")
        val height = state.height.toDecimalOrNull()
        if (height == null || height !in 100f..250f) put(FormField.HEIGHT, "100-250 cm arası olmalı")
        val weight = state.weight.toDecimalOrNull()
        if (weight == null || weight !in 30f..300f) put(FormField.WEIGHT, "30-300 kg arası olmalı")
        val target = state.targetWeight.toDecimalOrNull()
        if (target == null || target !in 30f..300f) put(FormField.TARGET_WEIGHT, "30-300 kg arası olmalı")
    }

    companion object {
        fun factory(isEditMode: Boolean) = appViewModelFactory {
            OnboardingViewModel(isEditMode, it.profileRepository, it.saveProfile, it.seedDemoData)
        }
    }
}
