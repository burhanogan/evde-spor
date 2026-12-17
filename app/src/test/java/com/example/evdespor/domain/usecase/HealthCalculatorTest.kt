package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.BmiCategory
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.ProfileInput
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HealthCalculatorTest {

    private val sample = ProfileInput(
        name = "Elif Yılmaz",
        age = 22,
        gender = Gender.FEMALE,
        heightCm = 165f,
        weightKg = 68f,
        targetWeightKg = 60f,
        goal = FitnessGoal.LOSE_WEIGHT,
        level = FitnessLevel.INTERMEDIATE
    )

    @Test
    fun `VKİ kilo bölü boyun karesidir`() {
        assertEquals(24.98f, HealthCalculator.bmi(68f, 165f), 0.01f)
    }

    @Test
    fun `boy sıfırsa VKİ sıfır döner`() {
        assertEquals(0f, HealthCalculator.bmi(70f, 0f), 0f)
    }

    @Test
    fun `VKİ kategorileri sınır değerlerde doğru`() {
        assertEquals(BmiCategory.UNDERWEIGHT, HealthCalculator.bmiCategory(18.4f))
        assertEquals(BmiCategory.NORMAL, HealthCalculator.bmiCategory(18.5f))
        assertEquals(BmiCategory.NORMAL, HealthCalculator.bmiCategory(24.9f))
        assertEquals(BmiCategory.OVERWEIGHT, HealthCalculator.bmiCategory(25f))
        assertEquals(BmiCategory.OBESE, HealthCalculator.bmiCategory(30f))
    }

    @Test
    fun `Mifflin-St Jeor kadın BMR hesaplanır`() {
        // 10*68 + 6.25*165 - 5*22 - 161 = 1440.25
        assertEquals(1440.25, HealthCalculator.bmr(sample), 0.001)
    }

    @Test
    fun `erkek BMR kadından 166 kcal fazladır`() {
        val male = sample.copy(gender = Gender.MALE)
        assertEquals(166.0, HealthCalculator.bmr(male) - HealthCalculator.bmr(sample), 0.001)
    }

    @Test
    fun `kilo vermede günlük hedef TDEE eksi 500 ve 10'a yuvarlanır`() {
        // 1440.25 * 1.55 - 500 = 1732.39 → 1730
        assertEquals(1730, HealthCalculator.dailyCalorieTarget(sample))
    }

    @Test
    fun `kas kazanmada hedef 300 kcal fazladır`() {
        val gain = sample.copy(goal = FitnessGoal.GAIN_MUSCLE)
        // 1440.25 * 1.55 + 300 = 2532.39 → 2530
        assertEquals(2530, HealthCalculator.dailyCalorieTarget(gain))
    }

    @Test
    fun `kalori hedefi güvenli alt sınırın altına inmez`() {
        val tiny = sample.copy(weightKg = 35f, heightCm = 140f, age = 80, level = FitnessLevel.BEGINNER)
        assertEquals(1200, HealthCalculator.dailyCalorieTarget(tiny))
        assertEquals(1500, HealthCalculator.dailyCalorieTarget(tiny.copy(gender = Gender.MALE)))
    }

    @Test
    fun `su hedefi kilo başına 35 ml ve 8-14 bardak arasıdır`() {
        assertEquals(10, HealthCalculator.waterTargetGlasses(68f)) // 2380 ml → 9.52 → 10
        assertEquals(8, HealthCalculator.waterTargetGlasses(40f))
        assertEquals(14, HealthCalculator.waterTargetGlasses(150f))
    }

    @Test
    fun `buildProfile tüm hesaplanan alanları doldurur`() {
        val profile = HealthCalculator.buildProfile(sample.copy(name = "  Elif Yılmaz  "))
        assertEquals("Elif Yılmaz", profile.name)
        assertEquals("Elif", profile.firstName)
        assertEquals(1730, profile.dailyCalorieTarget)
        assertEquals(10, profile.waterTargetGlasses)
        assertEquals(BmiCategory.NORMAL, profile.bmiCategory)
    }

    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun `seri bugünden geriye kesintisiz günleri sayar`() {
        val active = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertEquals(3, HealthCalculator.streak(active, today))
    }

    @Test
    fun `bugün henüz kayıt yoksa seri dünden itibaren korunur`() {
        val active = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, HealthCalculator.streak(active, today))
    }

    @Test
    fun `dün de kayıt yoksa seri sıfırdır`() {
        assertEquals(0, HealthCalculator.streak(setOf(today.minusDays(2)), today))
        assertEquals(0, HealthCalculator.streak(emptySet(), today))
    }
}
