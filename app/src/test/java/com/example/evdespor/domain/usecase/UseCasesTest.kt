package com.example.evdespor.domain.usecase

import com.example.evdespor.data.repository.CatalogRepositoryImpl
import com.example.evdespor.domain.model.AchievementType
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.ProfileInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class UseCasesTest {

    private val today = LocalDate.of(2026, 12, 16)
    private val input = ProfileInput(
        "Elif Yılmaz", 22, Gender.FEMALE, 165f, 68f, 60f, FitnessGoal.LOSE_WEIGHT, FitnessLevel.INTERMEDIATE
    )

    private val profiles = FakeProfileRepository()
    private val tracking = FakeTrackingRepository()
    private val catalog = CatalogRepositoryImpl()

    @Test
    fun `profil kaydedilince hesaplanır ve ilk kilo geçmişe eklenir`() = runTest {
        val saved = SaveProfileUseCase(profiles)(input)
        assertEquals(1730, saved.dailyCalorieTarget)
        assertEquals(listOf(68f), profiles.weights.value.map { it.weightKg })

        // Kilo değişmeden tekrar kaydetmek geçmişe yeni kayıt eklemez
        SaveProfileUseCase(profiles)(input.copy(age = 23))
        assertEquals(1, profiles.weights.value.size)
    }

    @Test
    fun `kilo güncellenince VKİ ve kalori hedefi yeniden hesaplanır`() = runTest {
        SaveProfileUseCase(profiles)(input)
        UpdateWeightUseCase(profiles)(64f)
        val updated = profiles.profile.value!!
        assertEquals(64f, updated.weightKg)
        assertEquals(HealthCalculator.bmi(64f, 165f), updated.bmi, 0.001f)
        assertTrue(updated.dailyCalorieTarget < 1730)
        assertEquals(2, profiles.weights.value.size)
    }

    @Test
    fun `yenen öğünlerin kalorisi ve makroları toplanır`() = runTest {
        SaveProfileUseCase(profiles)(input)
        tracking.setMealEaten(today, MealType.BREAKFAST, true)
        tracking.setMealEaten(today, MealType.LUNCH, true)

        val plan = ObserveDailyMealsUseCase(profiles, tracking, catalog)(today).first()
        val breakfast = plan.meals.first { it.type == MealType.BREAKFAST }.meal
        val lunch = plan.meals.first { it.type == MealType.LUNCH }.meal

        assertEquals(4, plan.meals.size)
        assertEquals(2, plan.eatenCount)
        assertEquals(breakfast.calories + lunch.calories, plan.consumedCalories)
        assertEquals(breakfast.proteinG + lunch.proteinG, plan.consumedProtein)
    }

    @Test
    fun `alternatif öneri menüyü değiştirir ve seçenek sayısında başa döner`() = runTest {
        SaveProfileUseCase(profiles)(input)
        val useCase = ObserveDailyMealsUseCase(profiles, tracking, catalog)
        val first = useCase(today).first().meals.first { it.type == MealType.DINNER }

        tracking.setMealVariant(today, MealType.DINNER, 1)
        val second = useCase(today).first().meals.first { it.type == MealType.DINNER }
        assertFalse(first.meal.id == second.meal.id)

        tracking.setMealVariant(today, MealType.DINNER, first.optionCount) // taşma → ilk seçenek
        assertEquals(first.meal.id, useCase(today).first().meals.first { it.type == MealType.DINNER }.meal.id)
    }

    @Test
    fun `seviye set sayısını ve kaloriyi ölçekler`() {
        val squat = catalog.getExercises().first { it.id == "squat" } // 3 set, 40 kcal
        val beginner = PlanResolver.scaleExercise(squat, FitnessLevel.BEGINNER)
        val advanced = PlanResolver.scaleExercise(squat, FitnessLevel.ADVANCED)
        assertEquals(2, beginner.sets)
        assertEquals(26, beginner.calories)
        assertEquals(4, advanced.sets)
        assertEquals(53, advanced.calories)
    }

    @Test
    fun `antrenman ilerlemesi tamamlanan hareketlerden hesaplanır`() = runTest {
        SaveProfileUseCase(profiles)(input)
        tracking.setExerciseCompleted(today, "squat", true)
        tracking.setExerciseCompleted(today, "plank", true)

        val progress = ObserveWorkoutProgressUseCase(profiles, tracking, catalog)(today).first()
        assertEquals(2, progress.completedCount)
        assertEquals(60, progress.burnedCalories) // orta seviye: squat 40 + plank 20
        assertEquals(2f / catalog.getExercises().size, progress.completionRatio, 0.0001f)
    }

    @Test
    fun `haftalık istatistik son 7 günü bugün en sonda olacak şekilde verir`() = runTest {
        SaveProfileUseCase(profiles)(input)
        tracking.setWaterGlasses(today, 10)
        tracking.setWaterGlasses(today.minusDays(3), 6)
        tracking.setWaterGlasses(today.minusDays(10), 9) // 7 günün dışında
        tracking.setExerciseCompleted(today.minusDays(1), "burpee", true)
        tracking.setMealEaten(today.minusDays(1), MealType.SNACK, true)

        val stats = ObserveWeeklyStatsUseCase(profiles, tracking, catalog)(today).first()

        assertEquals(7, stats.days.size)
        assertEquals(today.minusDays(6), stats.days.first().date)
        assertEquals(today, stats.days.last().date)
        assertEquals(listOf(0, 0, 0, 6, 0, 0, 10), stats.days.map { it.waterGlasses })
        assertEquals(3, stats.activeDays)
        assertEquals(1, stats.waterGoalDays)
        assertEquals(60, stats.totalBurned)
        assertEquals(170, stats.days[5].caloriesConsumed) // kilo verme ara öğünü
    }

    @Test
    fun `seri bugün aktif olunca bir artar`() = runTest {
        tracking.setWaterGlasses(today.minusDays(1), 4)
        tracking.setWaterGlasses(today.minusDays(2), 4)
        val streak = ObserveStreakUseCase(tracking)
        assertEquals(2, streak(today).first())

        tracking.setWaterGlasses(today, 1)
        assertEquals(3, streak(today).first())
    }

    @Test
    fun `örnek veri profili, kilo geçmişini ve rozet ilerlemesini oluşturur`() = runTest {
        val seed = SeedDemoDataUseCase(SaveProfileUseCase(profiles), profiles, tracking)
        seed()

        assertEquals("Elif Yılmaz", profiles.profile.value?.name)
        assertEquals(6, profiles.weights.value.size)

        val achievements = ObserveAchievementsUseCase(profiles, tracking)().first().associateBy { it.type }
        assertTrue(achievements.getValue(AchievementType.FIRST_WORKOUT).unlocked)
        assertTrue(achievements.getValue(AchievementType.PERFECT_DAY).unlocked)
        assertFalse(achievements.getValue(AchievementType.GOAL_REACHED).unlocked)
    }
}
