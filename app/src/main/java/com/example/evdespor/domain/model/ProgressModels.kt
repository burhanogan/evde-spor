package com.example.evdespor.domain.model

import java.time.LocalDate

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Aydınlık"),
    DARK("Karanlık")
}

enum class AchievementType(val title: String, val description: String, val target: Int) {
    FIRST_WORKOUT("İlk Adım", "İlk hareketini tamamla", 1),
    WORKOUT_50("Antrenman Makinesi", "Toplam 50 hareket tamamla", 50),
    STREAK_3("Isınıyoruz", "3 günlük seriye ulaş", 3),
    STREAK_7("Haftanın Yıldızı", "7 günlük seriye ulaş", 7),
    WATER_3("Su Ustası", "3 gün su hedefini tamamla", 3),
    MEALS_20("Disiplinli Beslenme", "Planındaki 20 öğünü ye", 20),
    PERFECT_DAY("Mükemmel Gün", "Bir günde 4 öğünün hepsini ye", 1),
    WEIGHT_2("İlk 2 Kilo", "Hedefin yönünde 2 kg ilerle", 2),
    GOAL_REACHED("Hedefe Ulaştın", "Hedef kilona ulaş", 1)
}

data class Achievement(
    val type: AchievementType,
    val current: Int
) {
    val unlocked: Boolean get() = current >= type.target
    val progress: Float get() = (current.toFloat() / type.target).coerceIn(0f, 1f)
    val progressLabel: String get() = "${current.coerceAtMost(type.target)}/${type.target}"
}

data class DayStats(
    val date: LocalDate,
    val caloriesConsumed: Int,
    val caloriesBurned: Int,
    val waterGlasses: Int,
    val completedExercises: Int
) {
    val isActive: Boolean get() = caloriesConsumed > 0 || waterGlasses > 0 || completedExercises > 0
}

data class WeeklyStats(
    val days: List<DayStats>,
    val calorieTarget: Int,
    val waterTarget: Int
) {
    val activeDays: Int get() = days.count { it.isActive }
    val totalBurned: Int get() = days.sumOf { it.caloriesBurned }
    val totalExercises: Int get() = days.sumOf { it.completedExercises }

    /** Yalnızca öğün kaydı olan günlerin ortalaması (boş günler ortalamayı düşürmesin). */
    val averageCalories: Int
        get() = days.filter { it.caloriesConsumed > 0 }
            .takeIf { it.isNotEmpty() }
            ?.let { list -> list.sumOf { it.caloriesConsumed } / list.size } ?: 0

    val waterGoalDays: Int get() = days.count { it.waterGlasses >= waterTarget }

    companion object {
        val EMPTY = WeeklyStats(emptyList(), 0, 0)
    }
}
