package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import com.example.evdespor.domain.repository.ImageLabeler
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.TrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/** Room yerine bellekte çalışan sahte depolar: use case'ler veritabanı olmadan test edilir. */
class FakeProfileRepository : ProfileRepository {
    val profile = MutableStateFlow<UserProfile?>(null)
    val weights = MutableStateFlow<List<WeightEntry>>(emptyList())

    override fun observeProfile(): Flow<UserProfile?> = profile
    override suspend fun getProfile(): UserProfile? = profile.value
    override suspend fun saveProfile(profile: UserProfile) {
        this.profile.value = profile
    }

    override fun observeWeightHistory(): Flow<List<WeightEntry>> = weights
    override suspend fun addWeightEntry(weightKg: Float, date: LocalDate) {
        weights.update { it + WeightEntry(it.size + 1L, weightKg, date) }
    }

    override suspend fun resetAll() {
        profile.value = null
        weights.value = emptyList()
    }
}

class FakeTrackingRepository : TrackingRepository {
    val water = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())
    val completions = MutableStateFlow<Map<LocalDate, Set<String>>>(emptyMap())
    val meals = MutableStateFlow<Map<LocalDate, Map<MealType, MealLog>>>(emptyMap())

    override fun observeWaterGlasses(date: LocalDate): Flow<Int> = water.map { it[date] ?: 0 }
    override suspend fun setWaterGlasses(date: LocalDate, glasses: Int) {
        water.update { it + (date to glasses) }
    }

    override fun observeCompletedExerciseIds(date: LocalDate): Flow<Set<String>> =
        completions.map { it[date].orEmpty() }

    override suspend fun setExerciseCompleted(date: LocalDate, exerciseId: String, completed: Boolean) {
        completions.update { all ->
            val day = all[date].orEmpty()
            all + (date to if (completed) day + exerciseId else day - exerciseId)
        }
    }

    override fun observeMealLogs(date: LocalDate): Flow<Map<MealType, MealLog>> = meals.map { it[date].orEmpty() }

    override suspend fun setMealEaten(date: LocalDate, type: MealType, eaten: Boolean) = updateMeal(date, type) {
        it.copy(eaten = eaten)
    }

    override suspend fun setMealVariant(date: LocalDate, type: MealType, variantIndex: Int) = updateMeal(date, type) {
        it.copy(variantIndex = variantIndex)
    }

    private fun updateMeal(date: LocalDate, type: MealType, change: (MealLog) -> MealLog) {
        meals.update { all ->
            val day = all[date].orEmpty()
            val current = day[type] ?: MealLog(type, 0, false)
            all + (date to day + (type to change(current)))
        }
    }

    override fun observeActiveDates(): Flow<Set<LocalDate>> = water.map { it.filterValues { g -> g > 0 }.keys }
    override fun observeWaterHistory(): Flow<Map<LocalDate, Int>> = water
    override fun observeCompletionHistory(): Flow<Map<LocalDate, Set<String>>> = completions
    override fun observeMealHistory(): Flow<Map<LocalDate, Map<MealType, MealLog>>> = meals

    val customMeals = MutableStateFlow<List<CustomMeal>>(emptyList())
    private var nextId = 1L

    override fun observeCustomMeals(date: LocalDate): Flow<List<CustomMeal>> =
        customMeals.map { list -> list.filter { it.date == date } }
    override fun observeCustomMealHistory(): Flow<Map<LocalDate, List<CustomMeal>>> =
        customMeals.map { list -> list.groupBy { it.date } }
    override suspend fun addCustomMeal(date: LocalDate, name: String, calories: Int, proteinG: Int, carbsG: Int, fatG: Int) {
        customMeals.update { it + CustomMeal(nextId++, date, name, calories, proteinG, carbsG, fatG) }
    }
    override suspend fun deleteCustomMeal(id: Long) {
        customMeals.update { list -> list.filterNot { it.id == id } }
    }
}

/** Gerçek ML Kit yerine önceden belirlenmiş etiketleri döndüren sahte tanıyıcı. */
class FakeImageLabeler(var labels: List<ImageLabel> = emptyList()) : ImageLabeler {
    override suspend fun label(imageUri: String): List<ImageLabel> = labels
}
