package com.example.evdespor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.evdespor.data.local.dao.TrackingDao
import com.example.evdespor.data.local.dao.UserDao
import com.example.evdespor.data.local.dao.WeightDao
import com.example.evdespor.data.local.entity.CustomMealEntity
import com.example.evdespor.data.local.entity.ExerciseCompletionEntity
import com.example.evdespor.data.local.entity.MealLogEntity
import com.example.evdespor.data.local.entity.UserProfileEntity
import com.example.evdespor.data.local.entity.WaterIntakeEntity
import com.example.evdespor.data.local.entity.WeightEntryEntity

@Database(
    entities = [
        UserProfileEntity::class,
        WeightEntryEntity::class,
        WaterIntakeEntity::class,
        ExerciseCompletionEntity::class,
        MealLogEntity::class,
        CustomMealEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun weightDao(): WeightDao
    abstract fun trackingDao(): TrackingDao

    companion object {
        private const val DATABASE_NAME = "evde_spor.db"

        /** Sürüm 1 → 2: mevcut veriler korunarak "custom_meals" tablosu eklenir. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `custom_meals` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`date` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`calories` INTEGER NOT NULL, `proteinG` INTEGER NOT NULL, " +
                        "`carbsG` INTEGER NOT NULL, `fatG` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
