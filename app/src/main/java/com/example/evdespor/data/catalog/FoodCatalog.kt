package com.example.evdespor.data.catalog

import com.example.evdespor.domain.model.FoodItem

/**
 * Fotoğrafla kalori hesaplama için yemek tablosu.
 * [FoodItem.labels], ML Kit temel modelinin ürettiği etiketlerdir (küçük harf). Model
 * "pilav, köfte" gibi yemekleri ayırt edemediği için bunlar genel ("food", "meal") etiketlerle
 * önerilir ve her zaman listeden elle seçilebilir. Değerler ortalama porsiyon tahminidir.
 */
object FoodCatalog {

    private val GENERIC = setOf("food", "cuisine", "meal", "lunch", "supper", "eating", "steaming", "tableware", "picnic")

    val foods: List<FoodItem> = listOf(
        // --- ML Kit'in doğrudan tanıyabildikleri ---
        FoodItem("pizza", "Pizza", "2 dilim", 570, 24, 66, 22, setOf("pizza")),
        FoodItem("hamburger", "Hamburger", "1 adet", 520, 27, 40, 27, setOf("cheeseburger", "fast food")),
        FoodItem("fries", "Patates Kızartması", "1 orta porsiyon", 365, 4, 48, 17, setOf("fast food")),
        FoodItem("doner", "Tavuk Döner Dürüm", "1 adet", 600, 35, 55, 25, setOf("fast food")),
        FoodItem("hotdog", "Sosisli Sandviç", "1 adet", 300, 11, 24, 18, setOf("hot dog", "fast food")),
        FoodItem("sushi", "Sushi", "8 parça", 350, 14, 60, 6, setOf("sushi")),
        FoodItem("bento", "Bento / Tavuklu Pilav Kutusu", "1 kutu", 650, 35, 80, 20, setOf("bento")),
        FoodItem("noodle_soup", "Noodle Çorbası", "1 kase", 420, 22, 55, 12, setOf("pho")),
        FoodItem("couscous", "Kuskus / Bulgur Pilavı", "1 porsiyon", 280, 8, 52, 5, setOf("couscous")),
        FoodItem("bread", "Ekmek", "2 dilim", 160, 6, 30, 2, setOf("bread")),
        FoodItem("toast", "Kaşarlı Tost", "1 adet", 350, 16, 34, 16, setOf("bread", "fast food")),
        FoodItem("simit", "Simit", "1 adet", 320, 10, 55, 7, setOf("bread")),
        FoodItem("cake", "Pasta / Kek Dilimi", "1 dilim", 350, 5, 50, 15, setOf("cake", "icing", "pasteles")),
        FoodItem("pie", "Börek / Turta", "1 dilim", 320, 9, 30, 18, setOf("pie", "pasteles")),
        FoodItem("cookie", "Kurabiye", "2 adet", 160, 2, 22, 8, setOf("cookie")),
        FoodItem("icecream", "Dondurma", "2 top", 270, 5, 32, 14, setOf("gelato")),
        FoodItem("fruit", "Meyve Tabağı", "1 kase", 120, 1, 30, 0, setOf("fruit")),
        FoodItem("salad", "Mevsim Salata", "1 kase", 180, 5, 14, 12, setOf("vegetable")),
        FoodItem("veggie_dish", "Zeytinyağlı Sebze Yemeği", "1 porsiyon", 220, 5, 20, 14, setOf("vegetable")),
        FoodItem("coffee", "Sütlü Kahve (Latte)", "1 bardak", 150, 8, 12, 8, setOf("coffee", "cappuccino", "cup")),
        FoodItem("turkish_coffee", "Türk Kahvesi", "1 fincan", 60, 1, 8, 3, setOf("coffee", "cup")),
        FoodItem("juice", "Meyve Suyu", "1 bardak", 110, 1, 26, 0, setOf("juice")),
        FoodItem("cola", "Kola", "330 ml", 140, 0, 35, 0, setOf("cola")),

        // --- Genel "yemek" etiketleriyle önerilen ev yemekleri ---
        FoodItem("home_plate", "Ev Yemeği Tabağı", "1 tabak", 500, 25, 50, 20, GENERIC, generic = true),
        FoodItem("chicken_rice", "Tavuk & Pilav", "1 tabak", 600, 40, 65, 16, GENERIC, generic = true),
        FoodItem("kofte", "Izgara Köfte", "5 adet", 450, 30, 8, 33, GENERIC + "fast food", generic = true),
        FoodItem("pasta", "Makarna", "1 tabak", 450, 15, 70, 12, GENERIC, generic = true),
        FoodItem("lentil_soup", "Mercimek Çorbası", "1 kase", 180, 9, 26, 5, GENERIC + "steaming", generic = true),
        FoodItem("breakfast", "Kahvaltı Tabağı", "1 tabak", 450, 22, 30, 26, GENERIC, generic = true),
        FoodItem("kuru_fasulye", "Kuru Fasulye & Pilav", "1 tabak", 620, 22, 95, 15, GENERIC, generic = true),
        FoodItem("grilled_fish", "Izgara Balık", "1 porsiyon", 350, 38, 2, 20, GENERIC, generic = true)
    )
}
