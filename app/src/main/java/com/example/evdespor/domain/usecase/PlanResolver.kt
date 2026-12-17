package com.example.evdespor.domain.usecase

import com.example.evdespor.domain.model.Exercise
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.PlannedMeal
import com.example.evdespor.domain.repository.CatalogRepository

/** Günlük menü ve antrenman planını kayıtlardan üreten ortak kurallar. */
object PlanResolver {

    /** Hedefe göre 4 öğünü, seçili alternatif ve "yendi" durumuyla birlikte çözer. */
    fun resolveMeals(
        goal: FitnessGoal,
        logs: Map<MealType, MealLog>,
        catalog: CatalogRepository
    ): List<PlannedMeal> = MealType.entries.mapNotNull { type ->
        val options = catalog.getMealOptions(goal, type)
        if (options.isEmpty()) return@mapNotNull null
        val log = logs[type]
        val index = (log?.variantIndex ?: 0).mod(options.size)
        PlannedMeal(
            type = type,
            meal = options[index],
            variantIndex = index,
            optionCount = options.size,
            eaten = log?.eaten == true
        )
    }

    /** Set sayısını ve kaloriyi kullanıcının seviyesine göre ölçekler. */
    fun scaleExercise(base: Exercise, level: FitnessLevel): Exercise {
        val sets = (base.sets + level.setDelta).coerceAtLeast(1)
        return base.copy(sets = sets, calories = base.calories * sets / base.sets)
    }
}
