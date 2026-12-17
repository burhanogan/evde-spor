package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.Achievement
import com.example.evdespor.domain.model.DailyMealPlan
import com.example.evdespor.domain.model.DayStats
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.ProfileInput
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeeklyStats
import com.example.evdespor.domain.model.WorkoutItem
import com.example.evdespor.domain.model.WorkoutProgress
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.TrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Profili kaydeder; VKİ, kalori ve su hedefini hesaplar, kilo değiştiyse geçmişe ekler. */
class SaveProfileUseCase(private val profileRepository: ProfileRepository) {
    suspend operator fun invoke(input: ProfileInput): UserProfile {
        val existing = profileRepository.getProfile()
        val profile = HealthCalculator.buildProfile(input)
        profileRepository.saveProfile(profile)
        if (existing == null || existing.weightKg != profile.weightKg) {
            profileRepository.addWeightEntry(profile.weightKg, LocalDate.now())
        }
        return profile
    }
}

/** Yeni kilo girildiğinde profili yeniden hesaplar ve kilo geçmişine ekler. */
class UpdateWeightUseCase(private val profileRepository: ProfileRepository) {
    suspend operator fun invoke(newWeightKg: Float) {
        val current = profileRepository.getProfile() ?: return
        val updated = HealthCalculator.buildProfile(current.toInput().copy(weightKg = newWeightKg))
        profileRepository.saveProfile(updated)
        profileRepository.addWeightEntry(newWeightKg, LocalDate.now())
    }
}

class ObserveStreakUseCase(private val trackingRepository: TrackingRepository) {
    operator fun invoke(today: LocalDate = LocalDate.now()): Flow<Int> =
        trackingRepository.observeActiveDates().map { HealthCalculator.streak(it, today) }
}

/** Kullanıcının hedefine göre günün menüsünü ve alınan makroları üretir. */
class ObserveDailyMealsUseCase(
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository,
    private val catalogRepository: CatalogRepository
) {
    operator fun invoke(date: LocalDate): Flow<DailyMealPlan> =
        combine(
            profileRepository.observeProfile(),
            trackingRepository.observeMealLogs(date),
            trackingRepository.observeCustomMeals(date)
        ) { profile, logs, custom ->
            if (profile == null) return@combine DailyMealPlan.EMPTY
            val meals = PlanResolver.resolveMeals(profile.goal, logs, catalogRepository)
            val eaten = meals.filter { it.eaten }.map { it.meal }
            DailyMealPlan(
                goal = profile.goal,
                meals = meals,
                customMeals = custom,
                consumedCalories = eaten.sumOf { it.calories } + custom.sumOf { it.calories },
                consumedProtein = eaten.sumOf { it.proteinG } + custom.sumOf { it.proteinG },
                consumedCarbs = eaten.sumOf { it.carbsG } + custom.sumOf { it.carbsG },
                consumedFat = eaten.sumOf { it.fatG } + custom.sumOf { it.fatG }
            )
        }
}

/** Egzersiz listesini kullanıcının seviyesine göre ölçekler ve tamamlanma durumunu ekler. */
class ObserveWorkoutProgressUseCase(
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository,
    private val catalogRepository: CatalogRepository
) {
    operator fun invoke(date: LocalDate): Flow<WorkoutProgress> =
        combine(
            profileRepository.observeProfile(),
            trackingRepository.observeCompletedExerciseIds(date)
        ) { profile, completedIds ->
            val level = profile?.level ?: FitnessLevel.INTERMEDIATE
            val items = catalogRepository.getExercises().map { base ->
                val scaled = PlanResolver.scaleExercise(base, level)
                WorkoutItem(scaled, scaled.id in completedIds)
            }
            WorkoutProgress(
                items = items,
                burnedCalories = items.filter { it.completed }.sumOf { it.exercise.calories }
            )
        }
}

/** "Sunum İçin Hızlı Giriş": örnek profil + birkaç günlük geçmiş veri oluşturur. */
class SeedDemoDataUseCase(
    private val saveProfile: SaveProfileUseCase,
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository
) {
    suspend operator fun invoke() {
        val today = LocalDate.now()
        profileRepository.resetAll()

        // Son 5 haftanın kilo geçmişi (grafikte düşüş eğilimi görünsün)
        listOf(35L to 72.4f, 28L to 71.3f, 21L to 70.5f, 14L to 69.6f, 7L to 68.9f).forEach { (daysAgo, kg) ->
            profileRepository.addWeightEntry(kg, today.minusDays(daysAgo))
        }
        saveProfile(SAMPLE_PROFILE)

        // Son 5 gün aktif (6. gün boş) → bugünle birlikte 6 günlük seri, dolu bir haftalık grafik
        DEMO_DAYS.forEachIndexed { index, demo ->
            val day = today.minusDays(index + 1L)
            trackingRepository.setWaterGlasses(day, demo.water)
            demo.exercises.forEach { trackingRepository.setExerciseCompleted(day, it, true) }
            demo.meals.forEach { trackingRepository.setMealEaten(day, it, true) }
        }
        trackingRepository.setMealVariant(today.minusDays(2), MealType.LUNCH, 1)
        // Bugün için küçük bir başlangıç
        trackingRepository.setWaterGlasses(today, 3)
        trackingRepository.setMealEaten(today, MealType.BREAKFAST, true)
    }

    private data class DemoDay(val water: Int, val exercises: List<String>, val meals: List<MealType>)

    companion object {
        private val ALL_MEALS = MealType.entries.toList()
        private val DEMO_DAYS = listOf(
            DemoDay(10, listOf("squat", "plank", "pushup", "crunch", "jumping_jacks", "lunge"), ALL_MEALS),
            DemoDay(8, listOf("squat", "burpee", "plank", "mountain_climbers"), listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.SNACK)),
            DemoDay(11, listOf("jumping_jacks", "pushup", "glute_bridge"), listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER)),
            DemoDay(6, listOf("squat", "plank", "lunge", "crunch", "high_knees", "superman", "wall_sit"), listOf(MealType.BREAKFAST, MealType.DINNER)),
            DemoDay(9, listOf("burpee", "plank", "russian_twist", "pike_pushup"), listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.SNACK))
        )

        val SAMPLE_PROFILE = ProfileInput(
            name = "Elif Yılmaz",
            age = 22,
            gender = Gender.FEMALE,
            heightCm = 165f,
            weightKg = 68f,
            targetWeightKg = 60f,
            goal = FitnessGoal.LOSE_WEIGHT,
            level = FitnessLevel.INTERMEDIATE
        )
    }
}

/** Son 7 günün kalori, su ve antrenman özetini üretir (bugün dahil). */
class ObserveWeeklyStatsUseCase(
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository,
    private val catalogRepository: CatalogRepository
) {
    operator fun invoke(today: LocalDate): Flow<WeeklyStats> =
        combine(
            profileRepository.observeProfile(),
            trackingRepository.observeWaterHistory(),
            trackingRepository.observeCompletionHistory(),
            trackingRepository.observeMealHistory(),
            trackingRepository.observeCustomMealHistory()
        ) { profile, water, completions, meals, custom ->
            val level = profile?.level ?: FitnessLevel.INTERMEDIATE
            val exercisesById = catalogRepository.getExercises()
                .associate { it.id to PlanResolver.scaleExercise(it, level) }
            val days = (6L downTo 0L).map { offset ->
                val date = today.minusDays(offset)
                val eatenCalories = profile?.let { p ->
                    PlanResolver.resolveMeals(p.goal, meals[date].orEmpty(), catalogRepository)
                        .filter { it.eaten }
                        .sumOf { it.meal.calories }
                } ?: 0
                val extraCalories = custom[date].orEmpty().sumOf { it.calories }
                val done = completions[date].orEmpty()
                DayStats(
                    date = date,
                    caloriesConsumed = eatenCalories + extraCalories,
                    caloriesBurned = done.sumOf { exercisesById[it]?.calories ?: 0 },
                    waterGlasses = water[date] ?: 0,
                    completedExercises = done.size
                )
            }
            WeeklyStats(
                days = days,
                calorieTarget = profile?.dailyCalorieTarget ?: 0,
                waterTarget = profile?.waterTargetGlasses ?: 10
            )
        }
}

/** Tüm geçmişten rozet ilerlemelerini canlı olarak hesaplar. */
class ObserveAchievementsUseCase(
    private val profileRepository: ProfileRepository,
    private val trackingRepository: TrackingRepository
) {
    operator fun invoke(): Flow<List<Achievement>> =
        combine(
            profileRepository.observeProfile(),
            profileRepository.observeWeightHistory(),
            trackingRepository.observeCompletionHistory(),
            trackingRepository.observeMealHistory(),
            trackingRepository.observeWaterHistory()
        ) { profile, weights, completions, meals, water ->
            AchievementCalculator.calculate(profile, weights, completions, meals, water)
        }
}
