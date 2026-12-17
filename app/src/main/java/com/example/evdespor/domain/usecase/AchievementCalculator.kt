package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.Achievement
import com.example.evdespor.domain.model.AchievementType
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import java.time.LocalDate
import kotlin.math.abs

/** Kayıtlı geçmişten rozet ilerlemelerini hesaplayan saf fonksiyonlar. */
object AchievementCalculator {

    fun calculate(
        profile: UserProfile?,
        weightHistory: List<WeightEntry>,
        completions: Map<LocalDate, Set<String>>,
        meals: Map<LocalDate, Map<MealType, MealLog>>,
        water: Map<LocalDate, Int>
    ): List<Achievement> {
        val totalExercises = completions.values.sumOf { it.size }
        val eatenPerDay = meals.mapValues { (_, logs) -> logs.values.count { it.eaten } }
        val totalMeals = eatenPerDay.values.sum()
        val perfectDays = eatenPerDay.values.count { it >= MealType.entries.size }
        val waterTarget = profile?.waterTargetGlasses ?: Int.MAX_VALUE
        val waterGoalDays = water.values.count { it >= waterTarget }

        val activeDates = buildSet {
            addAll(completions.filterValues { it.isNotEmpty() }.keys)
            addAll(eatenPerDay.filterValues { it > 0 }.keys)
            addAll(water.filterValues { it > 0 }.keys)
        }
        val bestStreak = longestStreak(activeDates)

        val kgTowardGoal = profile?.let { kilogramsTowardGoal(weightHistory, it) } ?: 0f
        val goalReached = profile != null && abs(profile.weightKg - profile.targetWeightKg) <= 0.5f

        return AchievementType.entries.map { type ->
            val current = when (type) {
                AchievementType.FIRST_WORKOUT, AchievementType.WORKOUT_50 -> totalExercises
                AchievementType.STREAK_3, AchievementType.STREAK_7 -> bestStreak
                AchievementType.WATER_3 -> waterGoalDays
                AchievementType.MEALS_20 -> totalMeals
                AchievementType.PERFECT_DAY -> perfectDays
                AchievementType.WEIGHT_2 -> kgTowardGoal.toInt()
                AchievementType.GOAL_REACHED -> if (goalReached) 1 else 0
            }
            Achievement(type, current)
        }
    }

    /** Aktif günler içindeki en uzun kesintisiz seri. */
    fun longestStreak(activeDates: Set<LocalDate>): Int {
        if (activeDates.isEmpty()) return 0
        val sorted = activeDates.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            current = if (sorted[i - 1].plusDays(1) == sorted[i]) current + 1 else 1
            if (current > best) best = current
        }
        return best
    }

    /** İlk kayıttan bu yana hedef yönünde kaç kg ilerlendiği (ters yöndeyse 0). */
    fun kilogramsTowardGoal(history: List<WeightEntry>, profile: UserProfile): Float {
        val start = history.firstOrNull()?.weightKg ?: return 0f
        val direction = profile.targetWeightKg - start
        val moved = profile.weightKg - start
        if (direction == 0f || moved * direction <= 0f) return 0f
        return abs(moved).coerceAtMost(abs(direction))
    }
}
