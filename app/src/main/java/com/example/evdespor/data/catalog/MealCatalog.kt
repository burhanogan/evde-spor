package com.example.evdespor.data.catalog

import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.Meal
import com.example.evdespor.domain.model.MealType

/**
 * Hedefe göre hazır günlük menüler. Her öğün için 3 seçenek vardır;
 * "Alternatif Öner" bir sonraki seçeneğe geçer (benzer kalori aralığında).
 */
object MealCatalog {

    fun options(goal: FitnessGoal, type: MealType): List<Meal> =
        catalog[goal]?.get(type).orEmpty()

    private val catalog: Map<FitnessGoal, Map<MealType, List<Meal>>> = mapOf(
        FitnessGoal.LOSE_WEIGHT to mapOf(
            MealType.BREAKFAST to listOf(
                Meal("lw_b1", "Sebzeli Omlet & Tam Buğday Ekmeği", "2 yumurta, ıspanak, domates, 1 dilim tam buğday ekmeği, 5 zeytin", 340, 22, 24, 17),
                Meal("lw_b2", "Yulaf Lapası & Yaban Mersini", "40 g yulaf, 200 ml yarım yağlı süt, yaban mersini, tarçın", 330, 15, 50, 8),
                Meal("lw_b3", "Lor Peynirli Kahvaltı Tabağı", "100 g lor, 1 haşlanmış yumurta, salatalık, domates, yeşillik, 1 dilim çavdar ekmeği", 320, 26, 26, 12)
            ),
            MealType.LUNCH to listOf(
                Meal("lw_l1", "Izgara Tavuk Salatası", "120 g tavuk göğsü, mevsim yeşillikleri, 1 yk zeytinyağı, limon, 2 yk bulgur", 430, 40, 30, 16),
                Meal("lw_l2", "Mercimek Çorbası & Yoğurt", "1 kase mercimek çorbası, 150 g yoğurt, 1 dilim tam buğday ekmeği, salata", 440, 22, 58, 13),
                Meal("lw_l3", "Ton Balıklı Nohut Salatası", "80 g süzülmüş ton balığı, 4 yk haşlanmış nohut, roka, mısır, limon", 420, 34, 38, 14)
            ),
            MealType.DINNER to listOf(
                Meal("lw_d1", "Fırında Somon & Buharda Brokoli", "130 g somon, brokoli, havuç, limon", 450, 34, 14, 28),
                Meal("lw_d2", "Zeytinyağlı Taze Fasulye & Yoğurt", "1 porsiyon taze fasulye, 150 g yoğurt, 3 yk bulgur pilavı", 430, 16, 52, 17),
                Meal("lw_d3", "Hindi Köfte & Közlenmiş Sebze", "4 adet ızgara hindi köftesi, közlenmiş patlıcan ve biber, cacık", 440, 38, 22, 21)
            ),
            MealType.SNACK to listOf(
                Meal("lw_s1", "Yeşil Elma & Badem", "1 orta boy yeşil elma, 10 adet çiğ badem", 170, 4, 22, 8),
                Meal("lw_s2", "Yoğurt & Tarçın", "200 g yağsız yoğurt, tarçın, 1 tatlı kaşığı bal", 160, 11, 22, 3),
                Meal("lw_s3", "Havuç & Humus", "1 havuç, 1 salatalık, 3 yk humus", 180, 6, 20, 9)
            )
        ),
        FitnessGoal.GAIN_MUSCLE to mapOf(
            MealType.BREAKFAST to listOf(
                Meal("gm_b1", "Protein Pancake", "60 g yulaf, 2 yumurta + 2 yumurta akı, 1 muz, 1 tatlı kaşığı fıstık ezmesi", 640, 38, 72, 21),
                Meal("gm_b2", "Menemen & Beyaz Peynir", "3 yumurtalı menemen, 60 g beyaz peynir, 2 dilim tam buğday ekmeği, 10 zeytin", 660, 36, 48, 36),
                Meal("gm_b3", "Yulaf Smoothie Bowl", "60 g yulaf, 300 ml süt, 1 muz, 1 yk fıstık ezmesi, 150 g süzme yoğurt", 650, 40, 80, 17)
            ),
            MealType.LUNCH to listOf(
                Meal("gm_l1", "Tavuklu Pilav & Ayran", "180 g tavuk göğsü, 1,5 porsiyon pirinç pilavı, salata, 1 bardak ayran", 800, 58, 92, 20),
                Meal("gm_l2", "Kıymalı Tam Buğday Makarna", "120 g tam buğday makarna, 120 g yağsız kıyma, domates sos, parmesan", 820, 52, 96, 24),
                Meal("gm_l3", "Etli Kuru Fasulye & Bulgur", "1 porsiyon etli kuru fasulye, 1 porsiyon bulgur pilavı, yoğurt", 790, 46, 98, 22)
            ),
            MealType.DINNER to listOf(
                Meal("gm_d1", "Izgara Biftek & Fırın Patates", "180 g dana biftek, 250 g fırın patates, ızgara sebze", 790, 55, 62, 34),
                Meal("gm_d2", "Somon & Kinoa", "180 g somon, 1 porsiyon kinoa, avokadolu yeşil salata", 810, 48, 58, 42),
                Meal("gm_d3", "Tavuk Sote & Bulgur", "200 g tavuk sote (biber, mantar), 1,5 porsiyon bulgur, yoğurt", 780, 60, 78, 24)
            ),
            MealType.SNACK to listOf(
                Meal("gm_s1", "Muzlu Fıstık Ezmeli Tost", "2 dilim tam buğday ekmeği, 2 yk fıstık ezmesi, 1 muz", 460, 16, 58, 19),
                Meal("gm_s2", "Süzme Yoğurt & Granola", "200 g süzme yoğurt, 40 g granola, 1 yk bal, 2 ceviz", 450, 24, 46, 19),
                Meal("gm_s3", "Kuruyemiş & Süt", "30 g fındık, 30 g badem, 4 kuru kayısı, 1 bardak süt", 440, 17, 34, 27)
            )
        ),
        FitnessGoal.MAINTAIN to mapOf(
            MealType.BREAKFAST to listOf(
                Meal("mt_b1", "Hafif Türk Kahvaltısı", "2 haşlanmış yumurta, 40 g beyaz peynir, domates, salatalık, 8 zeytin, 2 dilim tam buğday ekmeği", 490, 28, 38, 25),
                Meal("mt_b2", "Avokadolu Tost & Poşe Yumurta", "2 dilim tam tahıllı ekmek, 1/2 avokado, 1 poşe yumurta, cherry domates", 470, 18, 42, 25),
                Meal("mt_b3", "Muzlu Yulaf & Ceviz", "50 g yulaf, 250 ml süt, 1 muz, 3 ceviz içi", 480, 18, 66, 16)
            ),
            MealType.LUNCH to listOf(
                Meal("mt_l1", "Tavuk Dürüm & Ayran", "Tam buğday lavaş, 130 g ızgara tavuk, yeşillik, yoğurtlu sos, ayran", 610, 45, 62, 19),
                Meal("mt_l2", "Izgara Köfte & Piyaz", "5 adet ızgara köfte, piyaz, 1 dilim ekmek", 630, 40, 48, 30),
                Meal("mt_l3", "Sebzeli Bulgur & Mercimek Köftesi", "1 porsiyon sebzeli bulgur, 5 mercimek köftesi, yoğurt", 600, 22, 90, 16)
            ),
            MealType.DINNER to listOf(
                Meal("mt_d1", "Fırın Tavuk Baget & Sebze", "2 derisiz tavuk baget, fırın sebze, 4 yk pirinç pilavı", 610, 44, 52, 25),
                Meal("mt_d2", "Levrek Izgara & Roka Salatası", "200 g levrek, roka-nar salatası, 1 orta boy haşlanmış patates", 600, 44, 38, 30),
                Meal("mt_d3", "Karnıyarık & Yoğurt", "1 porsiyon karnıyarık, 150 g yoğurt, 4 yk bulgur pilavı", 630, 26, 56, 33)
            ),
            MealType.SNACK to listOf(
                Meal("mt_s1", "Kefir & Armut", "1 bardak kefir, 1 orta boy armut", 260, 10, 40, 6),
                Meal("mt_s2", "Peynirli Galeta", "4 tam buğday galeta, 40 g light peynir, salatalık", 270, 14, 30, 10),
                Meal("mt_s3", "Hurma & Fındık", "3 hurma, 12 fındık", 280, 4, 40, 12)
            )
        )
    )
}
