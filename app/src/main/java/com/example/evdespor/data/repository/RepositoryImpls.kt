package com.example.evdespor.data.repository

import androidx.room.withTransaction
import com.example.evdespor.data.catalog.ExerciseCatalog
import com.example.evdespor.data.catalog.FoodCatalog
import com.example.evdespor.data.catalog.MealCatalog
import com.example.evdespor.data.catalog.QuoteCatalog
import com.example.evdespor.data.local.AppDatabase
import com.example.evdespor.data.local.dao.TrackingDao
import com.example.evdespor.data.local.entity.CustomMealEntity
import com.example.evdespor.data.local.entity.ExerciseCompletionEntity
import com.example.evdespor.data.local.entity.MealLogEntity
import com.example.evdespor.data.local.entity.WaterIntakeEntity
import com.example.evdespor.data.local.entity.WeightEntryEntity
import com.example.evdespor.data.mapper.toDomain
import com.example.evdespor.data.mapper.toDomainOrNull
import com.example.evdespor.data.mapper.toEntity
import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.Exercise
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FoodItem
import com.example.evdespor.domain.model.Meal
import com.example.evdespor.domain.model.MealLog
import com.example.evdespor.domain.model.MealType
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import com.example.evdespor.domain.repository.CatalogRepository
import com.example.evdespor.domain.repository.ProfileRepository
import com.example.evdespor.domain.repository.TrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class ProfileRepositoryImpl(private val database: AppDatabase) : ProfileRepository {

    private val userDao = database.userDao()
    private val weightDao = database.weightDao()
    private val trackingDao = database.trackingDao()

    override fun observeProfile(): Flow<UserProfile?> =
        userDao.observeProfile().map { it?.toDomain() }.distinctUntilChanged()

    override suspend fun getProfile(): UserProfile? = userDao.getProfile()?.toDomain()

    override suspend fun saveProfile(profile: UserProfile) = userDao.upsert(profile.toEntity())

    override fun observeWeightHistory(): Flow<List<WeightEntry>> =
        weightDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addWeightEntry(weightKg: Float, date: LocalDate) =
        weightDao.insert(WeightEntryEntity(weightKg = weightKg, date = date.toString()))

    override suspend fun resetAll() {
        database.withTransaction {
            userDao.deleteAll()
            weightDao.deleteAll()
            trackingDao.deleteAllWater()
            trackingDao.deleteAllCompletions()
            trackingDao.deleteAllMealLogs()
            trackingDao.deleteAllCustomMeals()
        }
    }
}

class TrackingRepositoryImpl(private val dao: TrackingDao) : TrackingRepository {

    override fun observeWaterGlasses(date: LocalDate): Flow<Int> =
        dao.observeWater(date.toString()).map { it ?: 0 }

    override suspend fun setWaterGlasses(date: LocalDate, glasses: Int) =
        dao.upsertWater(WaterIntakeEntity(date.toString(), glasses.coerceAtLeast(0)))

    override fun observeCompletedExerciseIds(date: LocalDate): Flow<Set<String>> =
        dao.observeCompletedExerciseIds(date.toString()).map { it.toSet() }

    override suspend fun setExerciseCompleted(date: LocalDate, exerciseId: String, completed: Boolean) {
        if (completed) {
            dao.insertCompletion(ExerciseCompletionEntity(date.toString(), exerciseId))
        } else {
            dao.deleteCompletion(date.toString(), exerciseId)
        }
    }

    override fun observeMealLogs(date: LocalDate): Flow<Map<MealType, MealLog>> =
        dao.observeMealLogs(date.toString()).map { list ->
            list.mapNotNull { it.toDomainOrNull() }.associateBy { it.type }
        }

    override suspend fun setMealEaten(date: LocalDate, type: MealType, eaten: Boolean) {
        val current = dao.getMealLog(date.toString(), type.name)
        dao.upsertMealLog(
            MealLogEntity(
                date = date.toString(),
                mealType = type.name,
                variantIndex = current?.variantIndex ?: 0,
                eaten = eaten
            )
        )
    }

    override suspend fun setMealVariant(date: LocalDate, type: MealType, variantIndex: Int) {
        val current = dao.getMealLog(date.toString(), type.name)
        dao.upsertMealLog(
            MealLogEntity(
                date = date.toString(),
                mealType = type.name,
                variantIndex = variantIndex,
                eaten = current?.eaten ?: false
            )
        )
    }

    override fun observeActiveDates(): Flow<Set<LocalDate>> =
        dao.observeActiveDates().map { dates -> dates.map(LocalDate::parse).toSet() }

    override fun observeWaterHistory(): Flow<Map<LocalDate, Int>> =
        dao.observeAllWater().map { list -> list.associate { LocalDate.parse(it.date) to it.glasses } }

    override fun observeCompletionHistory(): Flow<Map<LocalDate, Set<String>>> =
        dao.observeAllCompletions().map { list ->
            list.groupBy({ LocalDate.parse(it.date) }, { it.exerciseId }).mapValues { it.value.toSet() }
        }

    override fun observeMealHistory(): Flow<Map<LocalDate, Map<MealType, MealLog>>> =
        dao.observeAllMealLogs().map { list ->
            list.groupBy { LocalDate.parse(it.date) }.mapValues { (_, logs) ->
                logs.mapNotNull { it.toDomainOrNull() }.associateBy { it.type }
            }
        }

    override fun observeCustomMeals(date: LocalDate): Flow<List<CustomMeal>> =
        dao.observeCustomMeals(date.toString()).map { list -> list.map { it.toDomain() } }

    override fun observeCustomMealHistory(): Flow<Map<LocalDate, List<CustomMeal>>> =
        dao.observeAllCustomMeals().map { list -> list.map { it.toDomain() }.groupBy { it.date } }

    override suspend fun addCustomMeal(
        date: LocalDate, name: String, calories: Int, proteinG: Int, carbsG: Int, fatG: Int
    ) = dao.insertCustomMeal(
        CustomMealEntity(
            date = date.toString(), name = name, calories = calories,
            proteinG = proteinG, carbsG = carbsG, fatG = fatG,
            createdAt = System.currentTimeMillis()
        )
    )

    override suspend fun deleteCustomMeal(id: Long) = dao.deleteCustomMeal(id)
}

class CatalogRepositoryImpl : CatalogRepository {
    override fun getExercises(): List<Exercise> = ExerciseCatalog.exercises

    override fun getMealOptions(goal: FitnessGoal, type: MealType): List<Meal> =
        MealCatalog.options(goal, type)

    override fun getQuotes(): List<String> = QuoteCatalog.quotes

    override fun getFoods(): List<FoodItem> = FoodCatalog.foods
}
