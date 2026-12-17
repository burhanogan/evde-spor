package com.example.evdespor.data.mapper

import com.example.evdespor.data.local.entity.CustomMealEntity
import com.example.evdespor.data.local.entity.MealLogEntity
import com.example.evdespor.data.local.entity.UserProfileEntity
import com.example.evdespor.data.local.entity.WeightEntryEntity
import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import java.time.LocalDate

private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default

fun UserProfileEntity.toDomain() = UserProfile(
    name = name,
    age = age,
    gender = enumOrDefault(gender, Gender.FEMALE),
    heightCm = heightCm,
    weightKg = weightKg,
    targetWeightKg = targetWeightKg,
    goal = enumOrDefault(goal, FitnessGoal.MAINTAIN),
    level = enumOrDefault(level, FitnessLevel.BEGINNER),
    bmi = bmi,
    dailyCalorieTarget = dailyCalorieTarget,
    waterTargetGlasses = waterTargetGlasses
)

fun UserProfile.toEntity() = UserProfileEntity(
    name = name,
    age = age,
    gender = gender.name,
    heightCm = heightCm,
    weightKg = weightKg,
    targetWeightKg = targetWeightKg,
    goal = goal.name,
    level = level.name,
    bmi = bmi,
    dailyCalorieTarget = dailyCalorieTarget,
    waterTargetGlasses = waterTargetGlasses,
    updatedAt = System.currentTimeMillis()
)

fun WeightEntryEntity.toDomain() = WeightEntry(
    id = id,
    weightKg = weightKg,
    date = LocalDate.parse(date)
)

fun MealLogEntity.toDomainOrNull(): MealLog? {
    val type = MealType.entries.firstOrNull { it.name == mealType } ?: return null
    return MealLog(type = type, variantIndex = variantIndex, eaten = eaten)
}

fun CustomMealEntity.toDomain() = CustomMeal(
    id = id,
    date = LocalDate.parse(date),
    name = name,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG
)
