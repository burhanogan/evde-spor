package com.example.evdespor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.evdespor.data.local.entity.CustomMealEntity
import com.example.evdespor.data.local.entity.ExerciseCompletionEntity
import com.example.evdespor.data.local.entity.MealLogEntity
import com.example.evdespor.data.local.entity.UserProfileEntity
import com.example.evdespor.data.local.entity.WaterIntakeEntity
import com.example.evdespor.data.local.entity.WeightEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): UserProfileEntity?

    @Upsert
    suspend fun upsert(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries ORDER BY date ASC, id ASC")
    fun observeAll(): Flow<List<WeightEntryEntity>>

    @Insert
    suspend fun insert(entry: WeightEntryEntity)

    @Query("DELETE FROM weight_entries")
    suspend fun deleteAll()
}

@Dao
interface TrackingDao {
    // --- Su ---
    @Query("SELECT glasses FROM water_intake WHERE date = :date")
    fun observeWater(date: String): Flow<Int?>

    @Upsert
    suspend fun upsertWater(entity: WaterIntakeEntity)

    // --- Antrenman ---
    @Query("SELECT exerciseId FROM exercise_completions WHERE date = :date")
    fun observeCompletedExerciseIds(date: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(entity: ExerciseCompletionEntity)

    @Query("DELETE FROM exercise_completions WHERE date = :date AND exerciseId = :exerciseId")
    suspend fun deleteCompletion(date: String, exerciseId: String)

    // --- Öğünler ---
    @Query("SELECT * FROM meal_logs WHERE date = :date")
    fun observeMealLogs(date: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE date = :date AND mealType = :mealType LIMIT 1")
    suspend fun getMealLog(date: String, mealType: String): MealLogEntity?

    @Upsert
    suspend fun upsertMealLog(entity: MealLogEntity)

    // --- Seri (streak) ---
    @Query(
        """
        SELECT date FROM water_intake WHERE glasses > 0
        UNION
        SELECT date FROM exercise_completions
        UNION
        SELECT date FROM meal_logs WHERE eaten = 1
        """
    )
    fun observeActiveDates(): Flow<List<String>>

    // --- Tüm geçmiş (istatistik ve rozetler) ---
    @Query("SELECT * FROM water_intake")
    fun observeAllWater(): Flow<List<WaterIntakeEntity>>

    @Query("SELECT * FROM exercise_completions")
    fun observeAllCompletions(): Flow<List<ExerciseCompletionEntity>>

    @Query("SELECT * FROM meal_logs")
    fun observeAllMealLogs(): Flow<List<MealLogEntity>>

    // --- Menü dışı öğünler ---
    @Query("SELECT * FROM custom_meals WHERE date = :date ORDER BY createdAt ASC")
    fun observeCustomMeals(date: String): Flow<List<CustomMealEntity>>

    @Query("SELECT * FROM custom_meals")
    fun observeAllCustomMeals(): Flow<List<CustomMealEntity>>

    @Insert
    suspend fun insertCustomMeal(entity: CustomMealEntity)

    @Query("DELETE FROM custom_meals WHERE id = :id")
    suspend fun deleteCustomMeal(id: Long)

    @Query("DELETE FROM custom_meals")
    suspend fun deleteAllCustomMeals()

    // --- Sıfırlama ---
    @Query("DELETE FROM water_intake")
    suspend fun deleteAllWater()

    @Query("DELETE FROM exercise_completions")
    suspend fun deleteAllCompletions()

    @Query("DELETE FROM meal_logs")
    suspend fun deleteAllMealLogs()
}
