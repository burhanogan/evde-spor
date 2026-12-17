package com.example.evdespor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tek satırlık profil tablosu (id her zaman 1). Enum'lar isimleriyle saklanır. */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = SINGLE_ID,
    val name: String,
    val age: Int,
    val gender: String,
    val heightCm: Float,
    val weightKg: Float,
    val targetWeightKg: Float,
    val goal: String,
    val level: String,
    val bmi: Float,
    val dailyCalorieTarget: Int,
    val waterTargetGlasses: Int,
    val updatedAt: Long
) {
    companion object {
        const val SINGLE_ID = 1
    }
}

/** Tarihler ISO formatında (yyyy-MM-dd) metin olarak tutulur, böylece sıralanabilir. */
@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Float,
    val date: String
)

@Entity(tableName = "water_intake")
data class WaterIntakeEntity(
    @PrimaryKey val date: String,
    val glasses: Int
)

@Entity(tableName = "exercise_completions", primaryKeys = ["date", "exerciseId"])
data class ExerciseCompletionEntity(
    val date: String,
    val exerciseId: String
)

@Entity(tableName = "meal_logs", primaryKeys = ["date", "mealType"])
data class MealLogEntity(
    val date: String,
    val mealType: String,
    val variantIndex: Int,
    val eaten: Boolean
)

/** Fotoğrafla veya elle eklenen menü dışı öğün (veritabanı sürüm 2 ile eklendi). */
@Entity(tableName = "custom_meals")
data class CustomMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val name: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val createdAt: Long
)
