package com.example.evdespor.di

import android.content.Context
import com.example.evdespor.data.local.AppDatabase
import com.example.evdespor.data.ml.MlKitImageLabeler
import com.example.evdespor.data.repository.CatalogRepositoryImpl
import com.example.evdespor.data.repository.ProfileRepositoryImpl
import com.example.evdespor.data.repository.TrackingRepositoryImpl
import com.example.evdespor.data.settings.SettingsRepositoryImpl
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ImageLabeler
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.SettingsRepository
import com.example.evdespor.domain.repository.TrackingRepository
import com.example.evdespor.domain.usecase.AddCustomMealUseCase
import com.example.evdespor.domain.usecase.AnalyzeMealPhotoUseCase
import com.example.evdespor.domain.usecase.ObserveAchievementsUseCase
import com.example.evdespor.domain.usecase.ObserveDailyMealsUseCase
import com.example.evdespor.domain.usecase.ObserveStreakUseCase
import com.example.evdespor.domain.usecase.ObserveWeeklyStatsUseCase
import com.example.evdespor.domain.usecase.ObserveWorkoutProgressUseCase
import com.example.evdespor.domain.usecase.SaveProfileUseCase
import com.example.evdespor.domain.usecase.SeedDemoDataUseCase
import com.example.evdespor.domain.usecase.UpdateWeightUseCase

/**
 * Basit manuel bağımlılık enjeksiyonu (Hilt'e gerek kalmadan).
 * Uygulama boyunca tek bir örnek EvdeSporApp içinde tutulur.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)

    val profileRepository: ProfileRepository = ProfileRepositoryImpl(database)
    val trackingRepository: TrackingRepository = TrackingRepositoryImpl(database.trackingDao())
    val catalogRepository: CatalogRepository = CatalogRepositoryImpl()
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(context)
    val imageLabeler: ImageLabeler = MlKitImageLabeler(context)

    val saveProfile = SaveProfileUseCase(profileRepository)
    val updateWeight = UpdateWeightUseCase(profileRepository)
    val observeStreak = ObserveStreakUseCase(trackingRepository)
    val observeDailyMeals = ObserveDailyMealsUseCase(profileRepository, trackingRepository, catalogRepository)
    val observeWorkoutProgress = ObserveWorkoutProgressUseCase(profileRepository, trackingRepository, catalogRepository)
    val observeWeeklyStats = ObserveWeeklyStatsUseCase(profileRepository, trackingRepository, catalogRepository)
    val observeAchievements = ObserveAchievementsUseCase(profileRepository, trackingRepository)
    val analyzeMealPhoto = AnalyzeMealPhotoUseCase(imageLabeler, catalogRepository)
    val addCustomMeal = AddCustomMealUseCase(trackingRepository)
    val seedDemoData = SeedDemoDataUseCase(saveProfile, profileRepository, trackingRepository)
}
