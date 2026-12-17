package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.FoodItem
import com.example.evdespor.domain.model.FoodMatch
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.model.PhotoAnalysis
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ImageLabeler
import com.example.evdespor.domain.repository.TrackingRepository
import java.time.LocalDate
import kotlin.math.roundToInt

/** Görüntü etiketlerini kalori tablosundaki yemeklerle eşleştiren saf kurallar. */
object FoodMatcher {

    /** Bu güvenin altındaki etiketler yok sayılır. */
    const val MIN_CONFIDENCE = 0.5f

    /** Genel ("Food", "Meal" …) etiketlerden gelen önerilerin puanı bu oranla düşürülür. */
    const val GENERIC_WEIGHT = 0.5f

    const val MAX_RESULTS = 6

    fun match(labels: List<ImageLabel>, foods: List<FoodItem>): List<FoodMatch> {
        val best = mutableMapOf<String, FoodMatch>()
        labels.filter { it.confidence >= MIN_CONFIDENCE }.forEach { label ->
            val key = label.text.trim().lowercase()
            foods.filter { key in it.labels }.forEach { food ->
                val score = if (food.generic) label.confidence * GENERIC_WEIGHT else label.confidence
                val current = best[food.id]
                if (current == null || score > current.confidence) best[food.id] = FoodMatch(food, score)
            }
        }
        return best.values.sortedByDescending { it.confidence }.take(MAX_RESULTS)
    }

    /** Seçilen porsiyon çarpanına göre değerleri ölçekler. */
    fun scale(food: FoodItem, portion: Float): FoodItem = food.copy(
        calories = (food.calories * portion).roundToInt(),
        proteinG = (food.proteinG * portion).roundToInt(),
        carbsG = (food.carbsG * portion).roundToInt(),
        fatG = (food.fatG * portion).roundToInt()
    )
}

/** Fotoğrafı cihaz üzerindeki modelle etiketler ve yemek adaylarını döndürür. */
class AnalyzeMealPhotoUseCase(
    private val imageLabeler: ImageLabeler,
    private val catalogRepository: CatalogRepository
) {
    suspend operator fun invoke(imageUri: String): PhotoAnalysis {
        val labels = imageLabeler.label(imageUri)
        return PhotoAnalysis(labels, FoodMatcher.match(labels, catalogRepository.getFoods()))
    }
}

/** Seçilen yemeği porsiyonuyla birlikte günün öğünlerine ekler. */
class AddCustomMealUseCase(private val trackingRepository: TrackingRepository) {
    suspend operator fun invoke(food: FoodItem, portion: Float, date: LocalDate = LocalDate.now()) {
        val scaled = FoodMatcher.scale(food, portion)
        val name = if (portion == 1f) food.name else "${food.name} (${portionLabel(portion)} porsiyon)"
        trackingRepository.addCustomMeal(date, name, scaled.calories, scaled.proteinG, scaled.carbsG, scaled.fatG)
    }

    companion object {
        fun portionLabel(portion: Float): String =
            if (portion % 1f == 0f) portion.toInt().toString() else portion.toString().replace('.', ',')
    }
}
