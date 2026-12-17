package com.example.evdespor.domain.model

enum class Gender(val label: String) {
    FEMALE("Kadın"),
    MALE("Erkek")
}

enum class FitnessGoal(
    val label: String,
    val description: String,
    /** Günlük enerji ihtiyacına (TDEE) eklenecek / çıkarılacak kalori. */
    val calorieAdjustment: Int
) {
    LOSE_WEIGHT("Kilo Verme", "Kalori açığı ile yağ yakımı", -500),
    GAIN_MUSCLE("Kas Kazanma", "Kalori fazlası ve yüksek protein", 300),
    MAINTAIN("Form Koruma", "Dengeli beslenme, fit kalma", 0)
}

enum class FitnessLevel(
    val label: String,
    /** Mifflin-St Jeor BMR değerinin çarpılacağı aktivite katsayısı. */
    val activityFactor: Double,
    /** Egzersizlerin temel set sayısına eklenecek fark. */
    val setDelta: Int
) {
    BEGINNER("Başlangıç", 1.375, -1),
    INTERMEDIATE("Orta", 1.55, 0),
    ADVANCED("İleri", 1.725, 1)
}

enum class BmiCategory(val label: String) {
    UNDERWEIGHT("Zayıf"),
    NORMAL("Normal"),
    OVERWEIGHT("Fazla Kilolu"),
    OBESE("Obez")
}

enum class BodyRegion(val label: String) {
    FULL_BODY("Tüm Vücut"),
    CORE("Karın"),
    UPPER_BODY("Üst Vücut"),
    LEGS("Bacak")
}

enum class MealType(val label: String, val timeHint: String) {
    BREAKFAST("Sabah Kahvaltısı", "07:00 - 09:00"),
    LUNCH("Öğle Yemeği", "12:00 - 14:00"),
    DINNER("Akşam Yemeği", "18:30 - 20:00"),
    SNACK("Ara Öğün", "15:30 - 16:30")
}
