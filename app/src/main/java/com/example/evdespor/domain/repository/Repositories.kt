package com.example.evdespor.domain.repository

import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.Exercise
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FoodItem
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.model.Meal
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.ThemeMode
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile?>
    suspend fun getProfile(): UserProfile?
    suspend fun saveProfile(profile: UserProfile)
    fun observeWeightHistory(): Flow<List<WeightEntry>>
    suspend fun addWeightEntry(weightKg: Float, date: LocalDate)

    /** Profil dahil tüm kullanıcı verilerini siler. */
    suspend fun resetAll()
}

interface TrackingRepository {
    fun observeWaterGlasses(date: LocalDate): Flow<Int>
    suspend fun setWaterGlasses(date: LocalDate, glasses: Int)

    fun observeCompletedExerciseIds(date: LocalDate): Flow<Set<String>>
    suspend fun setExerciseCompleted(date: LocalDate, exerciseId: String, completed: Boolean)

    fun observeMealLogs(date: LocalDate): Flow<Map<MealType, MealLog>>
    suspend fun setMealEaten(date: LocalDate, type: MealType, eaten: Boolean)
    suspend fun setMealVariant(date: LocalDate, type: MealType, variantIndex: Int)

    /** Su, antrenman veya öğün kaydı bulunan günler (seri hesabı için). */
    fun observeActiveDates(): Flow<Set<LocalDate>>

    // --- Geçmiş (istatistik ve rozetler için) ---
    fun observeWaterHistory(): Flow<Map<LocalDate, Int>>
    fun observeCompletionHistory(): Flow<Map<LocalDate, Set<String>>>
    fun observeMealHistory(): Flow<Map<LocalDate, Map<MealType, MealLog>>>

    // --- Fotoğrafla / elle eklenen öğünler ---
    fun observeCustomMeals(date: LocalDate): Flow<List<CustomMeal>>
    fun observeCustomMealHistory(): Flow<Map<LocalDate, List<CustomMeal>>>
    suspend fun addCustomMeal(date: LocalDate, name: String, calories: Int, proteinG: Int, carbsG: Int, fatG: Int)
    suspend fun deleteCustomMeal(id: Long)
}

interface CatalogRepository {
    fun getExercises(): List<Exercise>
    fun getMealOptions(goal: FitnessGoal, type: MealType): List<Meal>
    fun getQuotes(): List<String>
    fun getFoods(): List<FoodItem>
}

/** Fotoğraftaki nesneleri etiketleyen servis (uygulamada cihaz üzerinde ML Kit). */
interface ImageLabeler {
    suspend fun label(imageUri: String): List<ImageLabel>
}

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    fun setThemeMode(mode: ThemeMode)
}
