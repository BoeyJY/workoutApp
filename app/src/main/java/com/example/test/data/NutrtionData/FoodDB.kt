package com.example.test.data.NutrtionData

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File

@Database(entities =
[
//    Food::class,
//    food_aliases::class,
//    food_barcodes::class,
//    food_servings::class,
    CachedFoods::class,
    logged_foods::class,
    UserCreatedFoods::class,
    WeightLog::class,
    UserGoal::class,
    UserProfile::class
], version = 8, exportSchema = false)

abstract class FoodDB : RoomDatabase(){
    abstract fun NutritionDAO() : NutritionDAO

    companion object {
        @Volatile
        private var INSTANCE: FoodDB? = null

fun getInstance(context: Context): FoodDB =
    return INSTANCE?: synchronized(this){
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                CREATE TABLE IF NOT EXISTS `weightLogs` (
                    `date` TEXT NOT NULL,
                    `weight` REAL NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`date`)
                )
            """.trimIndent())

                // 2. Copy existing rows (preserve everything; id is discarded)
                db.execSQL("""
                INSERT OR IGNORE INTO `weightLogs` (`date`, `weight`, `createdAt`)
                SELECT `date`, `weight`, `createdAt` FROM `weightLog`
            """.trimIndent())

                // 3. Drop the old table (its unique index dies with it)
                db.execSQL("DROP TABLE `weightLog`")

                // 4. Rename — this is atomic in SQLite
                db.execSQL("ALTER TABLE `weightLogs` RENAME TO `weightLog`")
            }
        }
//                val dbFile = context.getDatabasePath("lethio-food-db.sqlite")
        val instance = Room.databaseBuilder(
            context.applicationContext,
            FoodDB::class.java,
            "nutrition" // The name of the Room database
        )
//            .fallbackToDestructiveMigration(true)
//            .createFromAsset("lethio_db.sqlite")
            .addMigrations(MIGRATION_7_8)
            .build()
        INSTANCE = instance
        instance

//                INSTANCE = instance
//                instance
    }

    }
}