package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.AchievementType
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.ProfileInput
import com.example.evdespor.domain.model.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AchievementCalculatorTest {

    private val today = LocalDate.of(2026, 12, 16)
    private val profile = HealthCalculator.buildProfile(
        ProfileInput("Elif Yılmaz", 22, Gender.FEMALE, 165f, 68f, 60f, FitnessGoal.LOSE_WEIGHT, FitnessLevel.INTERMEDIATE)
    )

    private fun allMealsEaten() = MealType.entries.associateWith { MealLog(it, 0, eaten = true) }

    @Test
    fun `hiç veri yokken tüm rozetler kilitlidir`() {
        val result = AchievementCalculator.calculate(null, emptyList(), emptyMap(), emptyMap(), emptyMap())
        assertEquals(AchievementType.entries.size, result.size)
        assertTrue(result.none { it.unlocked })
    }

    @Test
    fun `ilk hareket İlk Adım rozetini açar ama 50 hareket rozetini açmaz`() {
        val result = AchievementCalculator.calculate(
            profile, emptyList(), mapOf(today to setOf("squat")), emptyMap(), emptyMap()
        ).associateBy { it.type }
        assertTrue(result.getValue(AchievementType.FIRST_WORKOUT).unlocked)
        assertFalse(result.getValue(AchievementType.WORKOUT_50).unlocked)
        assertEquals("1/50", result.getValue(AchievementType.WORKOUT_50).progressLabel)
    }

    @Test
    fun `4 öğünün hepsi yenen gün Mükemmel Gün sayılır`() {
        val meals = mapOf(
            today to allMealsEaten(),
            today.minusDays(1) to mapOf(MealType.BREAKFAST to MealLog(MealType.BREAKFAST, 0, true))
        )
        val result = AchievementCalculator.calculate(profile, emptyList(), emptyMap(), meals, emptyMap())
            .associateBy { it.type }
        assertEquals(1, result.getValue(AchievementType.PERFECT_DAY).current)
        assertEquals(5, result.getValue(AchievementType.MEALS_20).current)
    }

    @Test
    fun `su rozeti yalnızca hedefe ulaşılan günleri sayar`() {
        // Profilin su hedefi 10 bardak
        val water = mapOf(today to 10, today.minusDays(1) to 9, today.minusDays(2) to 12)
        val result = AchievementCalculator.calculate(profile, emptyList(), emptyMap(), emptyMap(), water)
            .first { it.type == AchievementType.WATER_3 }
        assertEquals(2, result.current)
        assertFalse(result.unlocked)
    }

    @Test
    fun `en uzun seri aradaki boşluklara göre hesaplanır`() {
        val dates = setOf(1L, 2L, 3L, 5L, 6L).map { today.minusDays(it) }.toSet()
        assertEquals(3, AchievementCalculator.longestStreak(dates))
        assertEquals(0, AchievementCalculator.longestStreak(emptySet()))
    }

    @Test
    fun `kilo ilerlemesi sadece hedef yönünde sayılır`() {
        val history = listOf(WeightEntry(1, 72.4f, today.minusDays(30)), WeightEntry(2, 68f, today))
        assertEquals(4.4f, AchievementCalculator.kilogramsTowardGoal(history, profile), 0.01f)

        val wrongWay = listOf(WeightEntry(1, 66f, today.minusDays(30)))
        assertEquals(0f, AchievementCalculator.kilogramsTowardGoal(wrongWay, profile), 0f)
    }

    @Test
    fun `hedefe yarım kilo yaklaşınca Hedefe Ulaştın açılır`() {
        val atGoal = profile.copy(weightKg = 60.4f)
        val result = AchievementCalculator.calculate(atGoal, emptyList(), emptyMap(), emptyMap(), emptyMap())
            .first { it.type == AchievementType.GOAL_REACHED }
        assertTrue(result.unlocked)
    }
}
