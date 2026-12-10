package com.example.test.data.MacroCalcData
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.example.test.BuildConfig
import com.example.test.data.NutrtionData.NutritionRepo
import com.example.test.data.NutrtionData.UserProfile
import com.example.test.data.NutrtionData.UserGoal
import com.example.test.data.NutrtionData.WeightLog
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// 1. Simplified Steps
sealed interface GoalStep {
    data object Details : GoalStep // Weight, Height, Age, Sex, Activity
    data object Target : GoalStep  // Target Weight, Timeframe

    data object Summary : GoalStep
}

sealed interface SaveState {
    data object Idle : SaveState
    data object Saving : SaveState
    data class Error(val msg: String) : SaveState
}

// 2. Simplified Form
data class GoalForm(
    // Step 1: Details
    val currentWeight: String = "",
    val heightCm: String = "",
    val age: String = "",
    val sex: String = "Male",
    val activityLevel: String = "Moderate",

    // Step 2: Target
    val targetWeight: String = "",
    val timeframeWeeks: String = "12"
)

class MacroCalcViewModel(
    app: Application,
    savedState: SavedStateHandle
) : AndroidViewModel(app) {

    @OptIn(SavedStateHandleSaveableApi::class)
    var step by savedState.saveable { mutableStateOf<GoalStep>(GoalStep.Details) }
        private set

    @OptIn(SavedStateHandleSaveableApi::class)
    var form by savedState.saveable { mutableStateOf(GoalForm()) }
        private set

    var saveState by mutableStateOf<SaveState>(SaveState.Idle)
        private set

    var calculatedGoal by mutableStateOf<UserGoal?>(null)
        private set

    private val Repo = NutritionRepo(app, apiKey =
        BuildConfig.USDA_APIKEY)

    fun updateForm(block: (GoalForm) -> GoalForm) {
        form = block(form)
    }

    val isLastStep: Boolean get() = step is GoalStep.Summary

    val canGoNext: Boolean
        get() = when (step) {
            GoalStep.Details -> form.currentWeight.isNotBlank() && form.heightCm.isNotBlank() && form.age.isNotBlank()
            GoalStep.Target -> form.targetWeight.isNotBlank() && form.timeframeWeeks.isNotBlank()
            GoalStep.Summary -> true
        }

    fun next() {
        if (step == GoalStep.Details) step = GoalStep.Target
    }

    fun back() {
        if (step == GoalStep.Target) step = GoalStep.Details
    }

    fun save() {
        viewModelScope.launch {
            saveState = SaveState.Saving
            try {
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val weight = form.currentWeight.toFloatOrNull() ?: 70f
                val height = form.heightCm.toFloatOrNull() ?: 170f
                val age = form.age.toIntOrNull() ?: 30
                val targetWeight = form.targetWeight.toFloatOrNull() ?: weight
                val weeks = form.timeframeWeeks.toIntOrNull()?.coerceAtLeast(1) ?: 12
                val targetDate = LocalDate.now().plusWeeks(weeks.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
                // --- TDEE Calculation ---
                val bmr = if (form.sex == "Male") {
                    (10 * weight) + (6.25f * height) - (5 * age) + 5
                } else {
                    (10 * weight) + (6.25f * height) - (5 * age) - 161
                }

                val multiplier = when (form.activityLevel) {
                    "Sedentary" -> 1.2f
                    "Light" -> 1.375f
                    "Moderate" -> 1.55f
                    "Active" -> 1.725f
                    "Very Active" -> 1.9f
                    else -> 1.55f
                }
                val tdee = bmr * multiplier

                // --- Target Calculation ---
                val weightDiff = weight - targetWeight
                val totalCalorieDiff = weightDiff * 7700f // ~7700 kcal per kg
                val dailyAdjustment = totalCalorieDiff / (weeks * 7f)
                val targetCalories = (tdee - dailyAdjustment).coerceAtLeast(1200f)

                // --- Macro Split (Default 30/40/30) ---
                val proteinG = (targetCalories * 0.30f) / 4f
                val carbsG = (targetCalories * 0.40f) / 4f
                val fatG = (targetCalories * 0.30f) / 9f

                // --- Save to DB ---
                val goal = UserGoal(
                    date = today,
                    mode = "AUTO_TDEE",
                    calories = targetCalories,
                    proteinPct = 30f,
                    carbsPct = 40f,
                    fatPct = 30f,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    activityLevel = form.activityLevel,
                    goalType = if (weightDiff > 0) "LOSS" else if (weightDiff < 0) "GAIN" else "MAINTAIN",
                    targetWeight = targetWeight,
                    targetDate = targetDate
                )

                val profile = UserProfile(
                    height = height,
                    birthYear = LocalDate.now().year - age,
                    sex = form.sex
                )

                // Save everything atomically
                Repo.saveGoalAndProfile(goal, profile)
                Repo.upsertWeight(WeightLog(date = today, weight = weight))


                calculatedGoal = goal
                step = GoalStep.Summary
                saveState = SaveState.Idle

            } catch (e: Exception) {
                saveState = SaveState.Error(e.message ?: "Failed to save")
            }
        }
    }
}