package com.example.evdespor.domain.model

import java.time.LocalDate

/** Kalori tablosundaki bir yemek; değerler [portion] ile belirtilen 1 porsiyon içindir. */
data class FoodItem(
    val id: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    /** Bu yemeği işaret eden ML Kit etiketleri (İngilizce, küçük harf). */
    val labels: Set<String> = emptySet(),
    /** Yalnızca "Food / Meal" gibi genel etiketlerle önerilen ev yemekleri. */
    val generic: Boolean = false
)

/** Görüntü tanıma servisinden gelen ham etiket. */
data class ImageLabel(val text: String, val confidence: Float)

/** Fotoğraftan tahmin edilen yemek adayı ve güven puanı (0..1). */
data class FoodMatch(val food: FoodItem, val confidence: Float)

data class PhotoAnalysis(
    val labels: List<ImageLabel>,
    val matches: List<FoodMatch>
) {
    /** Görselde yiyecekle ilgili hiçbir şey bulunamadı mı? */
    val isFoodDetected: Boolean get() = matches.isNotEmpty()
}

/** Kullanıcının fotoğrafla ya da elle eklediği, menü dışı öğün. */
data class CustomMeal(
    val id: Long,
    val date: LocalDate,
    val name: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)
