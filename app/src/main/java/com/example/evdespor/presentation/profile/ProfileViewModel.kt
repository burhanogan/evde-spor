package com.example.evdespor.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.ThemeMode
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.SettingsRepository
import com.example.evdespor.domain.usecase.UpdateWeightUseCase
import com.example.evdespor.presentation.util.appViewModelFactory
import com.example.evdespor.presentation.util.toDecimalOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class WeightFormState(
    val input: String = "",
    val error: String? = null,
    val savedMessage: String? = null
)

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val history: List<WeightEntry> = emptyList(),
    val form: WeightFormState = WeightFormState()
) {
    val startWeight: Float? get() = history.firstOrNull()?.weightKg ?: profile?.weightKg

    /** Başlangıç kilosundan hedefe ne kadar yol alındığı (0..1). Kilo alma/verme her iki yönde çalışır. */
    val goalProgress: Float
        get() {
            val p = profile ?: return 0f
            val start = startWeight ?: return 0f
            val totalDistance = start - p.targetWeightKg
            if (abs(totalDistance) < 0.01f) return 1f
            return ((start - p.weightKg) / totalDistance).coerceIn(0f, 1f)
        }
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val updateWeight: UpdateWeightUseCase
) : ViewModel() {

    private val form = MutableStateFlow(WeightFormState())

    val uiState: StateFlow<ProfileUiState> = combine(
        profileRepository.observeProfile(),
        profileRepository.observeWeightHistory(),
        form
    ) { profile, history, formState ->
        ProfileUiState(isLoading = false, profile = profile, history = history, form = formState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode

    fun setThemeMode(mode: ThemeMode) = settingsRepository.setThemeMode(mode)

    fun onWeightInputChange(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' || it == ',' }.take(6)
        form.update { it.copy(input = cleaned, error = null, savedMessage = null) }
    }

    fun saveWeight() {
        val weight = form.value.input.toDecimalOrNull()
        if (weight == null || weight !in 30f..300f) {
            form.update { it.copy(error = "30-300 kg arasında geçerli bir değer gir") }
            return
        }
        viewModelScope.launch {
            updateWeight(weight)
            form.value = WeightFormState(savedMessage = "Kilon kaydedildi, VKİ ve kalori hedefin güncellendi ✓")
        }
    }

    fun resetAll(onDone: () -> Unit) {
        viewModelScope.launch {
            profileRepository.resetAll()
            onDone()
        }
    }

    companion object {
        val Factory = appViewModelFactory {
            ProfileViewModel(it.profileRepository, it.settingsRepository, it.updateWeight)
        }
    }
}
