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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// 1. Simplified Steps
sealed interface GoalStep {
    data object Loading : GoalStep      // Initial — while checking for existing goal
    data object Choice : GoalStep       // Only shown if a goal already exists
    data object Manual : GoalStep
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
    val timeframeWeeks: String = "12",

    val editCalories: String = "",
    val editProteinPct: String = "30",
    val editCarbsPct: String = "40",
    val editFatPct: String = "30",
)


class MacroCalcViewModel(
    app: Application,
    savedState: SavedStateHandle
) : AndroidViewModel(app) {

    @OptIn(SavedStateHandleSaveableApi::class)
    var step by savedState.saveable { mutableStateOf<GoalStep>(GoalStep.Loading) }
        private set

    @OptIn(SavedStateHandleSaveableApi::class)
    var form by savedState.saveable { mutableStateOf(GoalForm()) }
        private set

    var existingGoal by mutableStateOf<UserGoal?>(null)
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
    init {
        viewModelScope.launch {
            existingGoal = Repo.getActiveGoal().first()
            // Only set step if we're still at Loading (fresh start,
            // not restored via process death)
            if (step == GoalStep.Loading) {
                step = if (existingGoal != null) GoalStep.Choice
                else GoalStep.Details
            }

            // After process death on Summary step, recalc is lost — rehydrate from DB
            if (step == GoalStep.Summary && calculatedGoal == null) {
                calculatedGoal = existingGoal
            }
        }
    }
    val isLastStep: Boolean get() = step is GoalStep.Summary

    val canGoNext: Boolean
        get() = when (step) {
            GoalStep.Manual -> validateManual()
            GoalStep.Details -> form.currentWeight.isNotBlank() && form.heightCm.isNotBlank() && form.age.isNotBlank()
            GoalStep.Target -> form.targetWeight.isNotBlank() && form.timeframeWeeks.isNotBlank()
            GoalStep.Summary -> true
            GoalStep.Choice, GoalStep.Loading -> false
        }

    val canGoBack: Boolean
        get() = when (step) {
            GoalStep.Manual -> true
            GoalStep.Details -> existingGoal != null  // back to Choice
            GoalStep.Target -> true
            else -> false
        }

    fun chooseManual() {
        existingGoal?.let { g ->
            form = form.copy(
                editCalories  = g.calories?.toInt()?.toString() ?: "",
                editProteinPct = g.proteinPct?.toInt()?.toString() ?: "30",
                editCarbsPct   = g.carbsPct?.toInt()?.toString() ?: "40",
                editFatPct     = g.fatPct?.toInt()?.toString() ?: "30",
            )
        }
        step = GoalStep.Manual
    }

    fun chooseRecalculate() {
        form = GoalForm()      // fresh form — user answers from scratch
        step = GoalStep.Details
    }

    private fun validateManual(): Boolean {
        val cal = form.editCalories.toFloatOrNull() ?: return false
        if (cal <= 0f) return false

        val p = form.editProteinPct.toFloatOrNull() ?: return false
        val c = form.editCarbsPct.toFloatOrNull() ?: return false
        val f = form.editFatPct.toFloatOrNull() ?: return false
        if (p < 0f || c < 0f || f < 0f) return false

        // Allow tiny floating-point drift — e.g. 33.3 + 33.3 + 33.4 = 100
        return kotlin.math.abs((p + c + f) - 100f) < 0.01f
    }

    fun next() {
        if (step == GoalStep.Details) step = GoalStep.Target
    }

    fun back() {
        step = when (step) {
            GoalStep.Manual -> GoalStep.Choice
            GoalStep.Details -> if (existingGoal != null) GoalStep.Choice else GoalStep.Details
            GoalStep.Target -> GoalStep.Details
            else -> step
        }
    }

    fun saveManual() {
        val existing = existingGoal ?: return
        val cal = form.editCalories.toFloatOrNull() ?: return
        val pPct = form.editProteinPct.toFloatOrNull() ?: return
        val cPct = form.editCarbsPct.toFloatOrNull() ?: return
        val fPct = form.editFatPct.toFloatOrNull() ?: return

        val pG = cal * pPct / 100f / 4f
        val cG = cal * cPct / 100f / 4f
        val fG = cal * fPct / 100f / 9f

        viewModelScope.launch {
            saveState = SaveState.Saving
            try {
                val updated = existing.copy(
                    mode = "MANUAL_GRAMS",
                    calories = cal,
                    proteinPct = pPct,
                    carbsPct   = cPct,
                    fatPct     = fPct,
                    proteinG = pG,
                    carbsG   = cG,
                    fatG     = fG,
                )
                Repo.upsertGoal(updated)
                calculatedGoal = updated
                step = GoalStep.Summary
                saveState = SaveState.Idle
            } catch (e: Exception) {
                saveState = SaveState.Error(e.message ?: "Save failed")
            }
        }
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
                    maintenanceCalories = tdee,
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