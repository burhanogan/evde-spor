package com.example.evdespor.domain.usecase

import com.example.evdespor.data.catalog.FoodCatalog
import com.example.evdespor.data.repository.CatalogRepositoryImpl
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.ProfileInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PhotoMealTest {

    private val foods = FoodCatalog.foods
    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun `pizza etiketi pizza yemeğini en üste koyar`() {
        val matches = FoodMatcher.match(listOf(ImageLabel("Pizza", 0.92f), ImageLabel("Food", 0.95f)), foods)
        assertEquals("pizza", matches.first().food.id)
        assertEquals(0.92f, matches.first().confidence, 0.001f)
    }

    @Test
    fun `genel yemek etiketleri belirli yemeklerin altında kalır`() {
        val matches = FoodMatcher.match(listOf(ImageLabel("Bread", 0.7f), ImageLabel("Food", 0.9f)), foods)
        val bestGeneric = matches.filter { it.food.generic }.maxOf { it.confidence }
        val bread = matches.first { it.food.id == "bread" }
        assertTrue(bread.confidence > bestGeneric)
    }

    @Test
    fun `düşük güvenli ve yemekle ilgisiz etiketler eşleşmez`() {
        val labels = listOf(ImageLabel("Pizza", 0.3f), ImageLabel("Cat", 0.99f), ImageLabel("Sky", 0.9f))
        assertTrue(FoodMatcher.match(labels, foods).isEmpty())
    }

    @Test
    fun `sonuç sayısı sınırlıdır ve aynı yemek bir kez listelenir`() {
        val labels = listOf("Food", "Meal", "Cuisine", "Lunch", "Fast food").map { ImageLabel(it, 0.9f) }
        val matches = FoodMatcher.match(labels, foods)
        assertTrue(matches.size <= FoodMatcher.MAX_RESULTS)
        assertEquals(matches.size, matches.map { it.food.id }.distinct().size)
    }

    @Test
    fun `porsiyon çarpanı kalori ve makroları ölçekler`() {
        val pizza = foods.first { it.id == "pizza" }
        val half = FoodMatcher.scale(pizza, 0.5f)
        assertEquals(285, half.calories)
        assertEquals(12, half.proteinG)
        assertEquals(1140, FoodMatcher.scale(pizza, 2f).calories)
    }

    @Test
    fun `fotoğraf analizi etiketleri yemek adaylarına çevirir`() = runTest {
        val labeler = FakeImageLabeler(listOf(ImageLabel("Sushi", 0.88f)))
        val analysis = AnalyzeMealPhotoUseCase(labeler, CatalogRepositoryImpl())("content://test")
        assertTrue(analysis.isFoodDetected)
        assertEquals("sushi", analysis.matches.first().food.id)

        labeler.labels = listOf(ImageLabel("Car", 0.95f))
        assertFalse(AnalyzeMealPhotoUseCase(labeler, CatalogRepositoryImpl())("content://test").isFoodDetected)
    }

    @Test
    fun `eklenen öğün günlük ve haftalık kaloriye yansır, silinince düşer`() = runTest {
        val profiles = FakeProfileRepository()
        val tracking = FakeTrackingRepository()
        val catalog = CatalogRepositoryImpl()
        SaveProfileUseCase(profiles)(
            ProfileInput("Test", 22, Gender.FEMALE, 165f, 68f, 60f, FitnessGoal.LOSE_WEIGHT, FitnessLevel.INTERMEDIATE)
        )
        tracking.setMealEaten(today, MealType.BREAKFAST, true)
        val daily = ObserveDailyMealsUseCase(profiles, tracking, catalog)
        val before = daily(today).first().consumedCalories

        val pizza = foods.first { it.id == "pizza" }
        AddCustomMealUseCase(tracking)(pizza, 1.5f, today)

        val plan = daily(today).first()
        assertEquals(before + 855, plan.consumedCalories)
        assertEquals("Pizza (1,5 porsiyon)", plan.customMeals.single().name)
        assertEquals(before + 855, ObserveWeeklyStatsUseCase(profiles, tracking, catalog)(today).first().days.last().caloriesConsumed)

        tracking.deleteCustomMeal(plan.customMeals.single().id)
        assertEquals(before, daily(today).first().consumedCalories)
    }
}
