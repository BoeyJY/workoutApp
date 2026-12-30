package com.example.test.data.NutrtionData

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "weightLog"
)
data class WeightLog(
    @PrimaryKey val date: String,                                  // "yyyy-MM-dd", one per day
    val weight: Float,
    val createdAt: Long = System.currentTimeMillis(),
)


@Entity(tableName = "userGoal")
data class UserGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,                         // "yyyy-MM-dd"
    val mode: String,                                  // "MANUAL_PCT" | "MANUAL_GRAMS" | "AUTO_TDEE"

    // MANUAL_*: user-defined. AUTO_TDEE: nullable, computed later.
    val calories: Float? = null,
    val maintenanceCalories: Float? = null,

    // MANUAL_PCT + AUTO_TDEE: stored as inputs so re-editing preserves precision
    val proteinPct: Float? = null,
    val carbsPct: Float? = null,
    val fatPct: Float? = null,

    // MANUAL_GRAMS: stored directly
    val proteinG: Float? = null,
    val carbsG: Float? = null,
    val fatG: Float? = null,

    // AUTO_TDEE only
    val activityLevel: String? = null,                 // "sedentary" | "light" | "moderate" | "active" | "very_active"
    val goalType: String? = null,                      // "LOSS" | "MAINTAIN" | "GAIN"
    val targetWeight: Float? = null,
    val targetDate: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "userProfile")
data class UserProfile(
    @PrimaryKey val id: Long = 1,                      // singleton row
    val height: Float? = null,
    val birthYear: Int? = null,
    val sex: String? = null,                           // "male" | "female" | "other"
)