package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.BmiCategory
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.ProfileInput
import com.example.evdespor.domain.model.UserProfile
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Saf iş kuralları: VKİ, kalori ve su hedefi, seri hesabı. */
object HealthCalculator {

    const val GLASS_ML = 250

    fun bmi(weightKg: Float, heightCm: Float): Float {
        val heightM = heightCm / 100f
        if (heightM <= 0f) return 0f
        return weightKg / (heightM * heightM)
    }

    fun bmiCategory(bmi: Float): BmiCategory = when {
        bmi < 18.5f -> BmiCategory.UNDERWEIGHT
        bmi < 25f -> BmiCategory.NORMAL
        bmi < 30f -> BmiCategory.OVERWEIGHT
        else -> BmiCategory.OBESE
    }

    /** Mifflin-St Jeor bazal metabolizma hızı. */
    fun bmr(input: ProfileInput): Double {
        val base = 10 * input.weightKg + 6.25 * input.heightCm - 5 * input.age
        return if (input.gender == Gender.MALE) base + 5 else base - 161
    }

    fun dailyCalorieTarget(input: ProfileInput): Int {
        val tdee = bmr(input) * input.level.activityFactor
        val target = tdee + input.goal.calorieAdjustment
        val minimum = if (input.gender == Gender.MALE) 1500 else 1200
        val rounded = (target / 10.0).roundToInt() * 10
        return rounded.coerceAtLeast(minimum)
    }

    /** Kilo başına 35 ml su, 250 ml'lik bardaklara yuvarlanır (8-14 arası). */
    fun waterTargetGlasses(weightKg: Float): Int =
        ceil(weightKg * 35f / GLASS_ML).toInt().coerceIn(8, 14)

    fun buildProfile(input: ProfileInput): UserProfile {
        val bmi = bmi(input.weightKg, input.heightCm)
        return UserProfile(
            name = input.name.trim(),
            age = input.age,
            gender = input.gender,
            heightCm = input.heightCm,
            weightKg = input.weightKg,
            targetWeightKg = input.targetWeightKg,
            goal = input.goal,
            level = input.level,
            bmi = bmi,
            dailyCalorieTarget = dailyCalorieTarget(input),
            waterTargetGlasses = waterTargetGlasses(input.weightKg)
        )
    }

    /**
     * Bugünden geriye kesintisiz aktif gün sayısı. Bugün henüz bir kayıt yoksa
     * seri bozulmuş sayılmaz; dünden geriye sayılır.
     */
    fun streak(activeDates: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in activeDates) today else today.minusDays(1)
        var count = 0
        while (day in activeDates) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
