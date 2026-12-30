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
], version = 10, exportSchema = false)

abstract class FoodDB : RoomDatabase(){
    abstract fun NutritionDAO() : NutritionDAO

    companion object {
        @Volatile
        private var INSTANCE: FoodDB? = null

fun getInstance(context: Context): FoodDB =
    return INSTANCE?: synchronized(this){
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE userGoal ADD COLUMN maintenanceCalories REAL")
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
            .addMigrations(MIGRATION_9_10)
            .build()
        INSTANCE = instance
        instance

//                INSTANCE = instance
//                instance
    }

    }
}