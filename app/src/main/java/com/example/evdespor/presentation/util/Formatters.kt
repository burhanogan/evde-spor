package com.example.evdespor.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.evdespor.domain.model.BmiCategory
import com.example.evdespor.domain.model.BodyRegion
import com.example.evdespor.domain.model.Exercise
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.presentation.theme.DangerRed
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.theme.WarningAmber
import com.example.evdespor.presentation.theme.WaterBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val TurkishLocale: Locale = Locale.forLanguageTag("tr-TR")

fun Float.oneDecimal(): String = String.format(TurkishLocale, "%.1f", this)

fun Float.compact(): String =
    if (this % 1f == 0f) this.toInt().toString() else oneDecimal()

fun LocalDate.shortLabel(): String = format(DateTimeFormatter.ofPattern("d MMM", TurkishLocale))

fun LocalDate.dayShortLabel(): String =
    format(DateTimeFormatter.ofPattern("EEE", TurkishLocale)).replaceFirstChar { it.titlecase(TurkishLocale) }

fun LocalDate.longLabel(): String = format(DateTimeFormatter.ofPattern("d MMMM EEEE", TurkishLocale))

/** "Virgüllü" girişleri de kabul eden ondalık sayı okuyucu. */
fun String.toDecimalOrNull(): Float? = trim().replace(',', '.').toFloatOrNull()

fun Exercise.volumeLabel(): String = when {
    reps != null -> "$sets set × $reps tekrar"
    durationSec != null -> "$sets set × $durationSec sn"
    else -> "$sets set"
}

fun BodyRegion.icon(): ImageVector = when (this) {
    BodyRegion.FULL_BODY -> Icons.Filled.SportsGymnastics
    BodyRegion.CORE -> Icons.Filled.SelfImprovement
    BodyRegion.UPPER_BODY -> Icons.Filled.FitnessCenter
    BodyRegion.LEGS -> Icons.AutoMirrored.Filled.DirectionsRun
}

fun MealType.icon(): ImageVector = when (this) {
    MealType.BREAKFAST -> Icons.Filled.FreeBreakfast
    MealType.LUNCH -> Icons.Filled.LunchDining
    MealType.DINNER -> Icons.Filled.DinnerDining
    MealType.SNACK -> Icons.Filled.BakeryDining
}

fun BmiCategory.color(): Color = when (this) {
    BmiCategory.UNDERWEIGHT -> WaterBlue
    BmiCategory.NORMAL -> SuccessGreen
    BmiCategory.OVERWEIGHT -> WarningAmber
    BmiCategory.OBESE -> DangerRed
}
