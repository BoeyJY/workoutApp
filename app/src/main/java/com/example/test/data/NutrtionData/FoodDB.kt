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
//        val MIGRATION_6_8 = object : Migration(6, 8) {
//            override fun migrate(db: SupportSQLiteDatabase) {
//                db.execSQL("""
//            CREATE TABLE IF NOT EXISTS `weightLog` (
//                `date` TEXT NOT NULL,
//                `weight` REAL NOT NULL,
//                `createdAt` INTEGER NOT NULL,
//                PRIMARY KEY(`date`)
//            )
//        """.trimIndent())
//
//                // ── user_goals ───────────────────────────────────────────
//                db.execSQL("""
//            CREATE TABLE IF NOT EXISTS `userGoal` (
//                `id` INTEGER NOT NULL,
//                `date` TEXT NOT NULL,
//                `mode` TEXT NOT NULL,
//                `calories` REAL,
//                `proteinPct` REAL,
//                `carbsPct` REAL,
//                `fatPct` REAL,
//                `proteinG` REAL,
//                `carbsG` REAL,
//                `fatG` REAL,
//                `activityLevel` TEXT,
//                `goalType` TEXT,
//                `createdAt` INTEGER NOT NULL,
//                PRIMARY KEY(`id`)
//            )
//        """.trimIndent())
//
//                // ── user_profile ─────────────────────────────────────────
//                db.execSQL("""
//            CREATE TABLE IF NOT EXISTS `userProfile` (
//                `id` INTEGER NOT NULL,
//                `height` REAL,
//                `birthYear` INTEGER,
//                `sex` TEXT,
//                PRIMARY KEY(`id`)
//            )
//        """.trimIndent())
//            }
//        }
//                val dbFile = context.getDatabasePath("lethio-food-db.sqlite")
        val instance = Room.databaseBuilder(
            context.applicationContext,
            FoodDB::class.java,
            "nutrition" // The name of the Room database
        )
//            .fallbackToDestructiveMigration(true)
//            .createFromAsset("lethio_db.sqlite")
//            .addMigrations(MIGRATION_6_8)
            .build()
        INSTANCE = instance
        instance

//                INSTANCE = instance
//                instance
    }

    }
}