package com.example.evdespor.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evdespor.domain.model.ThemeMode
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.SettingsRepository
import com.example.evdespor.presentation.navigation.Routes
import com.example.evdespor.presentation.util.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

/** Başlangıç ekranını (profil var mı?) ve uygulama genelindeki tema tercihini sağlar. */
class MainViewModel(
    profileRepository: ProfileRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val startDestination: StateFlow<String?> = flow {
        val hasProfile = profileRepository.getProfile() != null
        emit(if (hasProfile) Routes.DASHBOARD else Routes.ONBOARDING)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode

    companion object {
        val Factory = appViewModelFactory { MainViewModel(it.profileRepository, it.settingsRepository) }
    }
}
