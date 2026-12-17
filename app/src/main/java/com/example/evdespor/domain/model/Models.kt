package com.example.evdespor.domain.model

import java.time.LocalDate

/** Kullanıcının formdan girdiği ham bilgiler. */
data class ProfileInput(
    val name: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Float,
    val weightKg: Float,
    val targetWeightKg: Float,
    val goal: FitnessGoal,
    val level: FitnessLevel
)

/** Hesaplanmış değerleriyle birlikte kayıtlı kullanıcı profili. */
data class UserProfile(
    val name: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Float,
    val weightKg: Float,
    val targetWeightKg: Float,
    val goal: FitnessGoal,
    val level: FitnessLevel,
    val bmi: Float,
    val dailyCalorieTarget: Int,
    val waterTargetGlasses: Int
) {
    val firstName: String get() = name.trim().substringBefore(" ")

    val bmiCategory: BmiCategory get() = com.example.evdespor.domain.usecase.HealthCalculator.bmiCategory(bmi)

    fun toInput() = ProfileInput(name, age, gender, heightCm, weightKg, targetWeightKg, goal, level)
}

data class WeightEntry(
    val id: Long,
    val weightKg: Float,
    val date: LocalDate
)

data class Exercise(
    val id: String,
    val name: String,
    val region: BodyRegion,
    val description: String,
    val sets: Int,
    /** Tekrar sayısı; süreli hareketlerde null. */
    val reps: Int?,
    /** Saniye cinsinden süre; tekrarlı hareketlerde null. */
    val durationSec: Int?,
    /** Tüm setler tamamlandığında yakılan tahmini kalori. */
    val calories: Int
)

data class Meal(
    val id: String,
    val name: String,
    val items: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)

data class MealLog(
    val type: MealType,
    val variantIndex: Int,
    val eaten: Boolean
)

data class PlannedMeal(
    val type: MealType,
    val meal: Meal,
    val variantIndex: Int,
    val optionCount: Int,
    val eaten: Boolean
)

data class DailyMealPlan(
    val goal: FitnessGoal?,
    val meals: List<PlannedMeal>,
    /** Menü dışında fotoğrafla / elle eklenen öğünler (alınan değerlere dahildir). */
    val customMeals: List<CustomMeal> = emptyList(),
    val consumedCalories: Int,
    val consumedProtein: Int,
    val consumedCarbs: Int,
    val consumedFat: Int
) {
    val eatenCount: Int get() = meals.count { it.eaten }

    companion object {
        val EMPTY = DailyMealPlan(
            goal = null, meals = emptyList(),
            consumedCalories = 0, consumedProtein = 0, consumedCarbs = 0, consumedFat = 0
        )
    }
}

data class WorkoutItem(
    val exercise: Exercise,
    val completed: Boolean
)

data class WorkoutProgress(
    val items: List<WorkoutItem>,
    val burnedCalories: Int
) {
    val completedCount: Int get() = items.count { it.completed }
    val totalCount: Int get() = items.size
    val completionRatio: Float get() = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size

    companion object {
        val EMPTY = WorkoutProgress(emptyList(), 0)
    }
}
