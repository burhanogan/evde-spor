package com.example.evdespor.data.catalog

import com.example.evdespor.domain.model.BodyRegion
import com.example.evdespor.domain.model.Exercise

/** Ekipmansız ev egzersizleri. Set sayıları "Orta" seviye içindir; seviyeye göre ölçeklenir. */
object ExerciseCatalog {

    val exercises: List<Exercise> = listOf(
        Exercise(
            id = "jumping_jacks", name = "Jumping Jacks", region = BodyRegion.FULL_BODY,
            description = "Ayaklar bitişik başla. Zıplayarak bacakları aç, kolları baş üstünde birleştir; tekrar zıplayarak başlangıca dön.",
            sets = 3, reps = null, durationSec = 40, calories = 45
        ),
        Exercise(
            id = "burpee", name = "Burpee", region = BodyRegion.FULL_BODY,
            description = "Çömel, elleri yere koy ve ayakları geriye at. Bir şınav yap, ayakları ellere çek ve zıplayarak kalk.",
            sets = 3, reps = 10, durationSec = null, calories = 60
        ),
        Exercise(
            id = "mountain_climbers", name = "Mountain Climbers", region = BodyRegion.FULL_BODY,
            description = "Şınav pozisyonunda dizleri sırayla hızlıca göğse çek. Kalçayı sabit ve düz tut.",
            sets = 3, reps = null, durationSec = 30, calories = 45
        ),
        Exercise(
            id = "high_knees", name = "High Knees", region = BodyRegion.FULL_BODY,
            description = "Yerinde koşarken dizlerini kalça hizasına kadar kaldır. Kollarını tempoya uygun salla.",
            sets = 3, reps = null, durationSec = 30, calories = 45
        ),
        Exercise(
            id = "plank", name = "Plank", region = BodyRegion.CORE,
            description = "Ön kollar ve ayak uçları üzerinde vücudunu düz bir çizgide tut. Karnını sık, kalçayı düşürme.",
            sets = 3, reps = null, durationSec = 30, calories = 20
        ),
        Exercise(
            id = "crunch", name = "Mekik (Crunch)", region = BodyRegion.CORE,
            description = "Sırt üstü uzan, dizleri bük. Karın kaslarını sıkarak omuzlarını yerden kaldır, yavaşça indir.",
            sets = 3, reps = 20, durationSec = null, calories = 25
        ),
        Exercise(
            id = "leg_raises", name = "Bacak Kaldırma", region = BodyRegion.CORE,
            description = "Sırt üstü uzan, elleri kalçanın altına koy. Bacakları düz şekilde 90°'ye kaldır, yere değdirmeden indir.",
            sets = 3, reps = 15, durationSec = null, calories = 25
        ),
        Exercise(
            id = "russian_twist", name = "Russian Twist", region = BodyRegion.CORE,
            description = "Otur, gövdeni hafif geriye yatır ve ayakları kaldır. Gövdeni sağa-sola döndürerek elleri yere yaklaştır.",
            sets = 3, reps = 20, durationSec = null, calories = 30
        ),
        Exercise(
            id = "pushup", name = "Şınav", region = BodyRegion.UPPER_BODY,
            description = "Eller omuz genişliğinde, vücut düz. Göğsünü yere yaklaştır ve kollarını iterek yukarı çık. Zorlanırsan dizlerini yere koy.",
            sets = 3, reps = 12, durationSec = null, calories = 35
        ),
        Exercise(
            id = "tricep_dips", name = "Sandalye Dips", region = BodyRegion.UPPER_BODY,
            description = "Sağlam bir sandalyenin kenarına ellerini koy. Dirsekleri geriye bükerek alçal, triceps ile it.",
            sets = 3, reps = 12, durationSec = null, calories = 30
        ),
        Exercise(
            id = "pike_pushup", name = "Pike Şınav", region = BodyRegion.UPPER_BODY,
            description = "Kalçayı yukarı kaldırıp ters V pozisyonu al. Başını yere yaklaştırarak omuzlarla it.",
            sets = 3, reps = 10, durationSec = null, calories = 30
        ),
        Exercise(
            id = "superman", name = "Superman", region = BodyRegion.UPPER_BODY,
            description = "Yüzüstü uzan. Kolları ve bacakları aynı anda yerden kaldır, 2 sn tut ve indir. Sırt kaslarını çalıştırır.",
            sets = 3, reps = 15, durationSec = null, calories = 20
        ),
        Exercise(
            id = "squat", name = "Squat", region = BodyRegion.LEGS,
            description = "Ayaklar omuz genişliğinde. Kalçayı geriye iterek sandalyeye oturur gibi çömel, topuklardan iterek kalk.",
            sets = 3, reps = 15, durationSec = null, calories = 40
        ),
        Exercise(
            id = "lunge", name = "Lunge", region = BodyRegion.LEGS,
            description = "Bir adım öne at ve iki dizini 90° bük. Ön topuktan iterek geri dön; her bacak için tekrarla.",
            sets = 3, reps = 12, durationSec = null, calories = 40
        ),
        Exercise(
            id = "glute_bridge", name = "Glute Bridge", region = BodyRegion.LEGS,
            description = "Sırt üstü uzan, dizleri bük. Kalçanı sıkarak yukarı kaldır, omuz-diz düz çizgi olsun, yavaşça indir.",
            sets = 3, reps = 15, durationSec = null, calories = 25
        ),
        Exercise(
            id = "wall_sit", name = "Duvarda Oturma", region = BodyRegion.LEGS,
            description = "Sırtını duvara yasla ve dizler 90° olacak şekilde kay. Görünmez bir sandalyede oturur gibi bekle.",
            sets = 3, reps = null, durationSec = 40, calories = 30
        )
    )
}
