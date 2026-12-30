package com.example.test.data.download

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.test.BuildConfig
import com.example.test.data.Exercise
import com.example.test.data.ExerciseRepo
import com.example.test.data.MuscleSetCount
import com.example.test.data.NutrtionData.DailyMacros
import com.example.test.data.NutrtionData.NutritionRepo
import com.example.test.data.NutrtionData.NutritionViewModel
import com.example.test.data.NutrtionData.UserGoal
import com.example.test.data.NutrtionData.WeightLog
import com.example.test.data.WeeklyVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale

data class DashboardState(
    val macros: DailyMacros = DailyMacros(),
    val weeklyVolume: List<WeeklyVolume> = emptyList(),
    val muscleSets: List<MuscleSetCount> = emptyList(),
)

data class StreakState(
    val foodStreak: Int = 0,
    val exerciseStreak: Int = 0,
    val foodDaysThisWeek: Set<LocalDate> = emptySet(),
    val exerciseDaysThisWeek: Set<LocalDate> = emptySet()
)


class DownloadViewModel(application: Application) : AndroidViewModel(application) {
    private val nutritionRepo = NutritionRepo(application, BuildConfig.USDA_APIKEY)
    private val exerciseRepo = ExerciseRepo(application)

//    init {
//        viewModelScope.launch {
//            repo.refreshExercisesFromNetwork()
////            repo.getAllExercises()
//        }
//    }

    private val weeksBack = 8  // how many weeks to chart
    private val startDate: String = LocalDate.now()
        .minusWeeks(weeksBack.toLong())
        .format(DateTimeFormatter.ISO_LOCAL_DATE)

    val dashboard: StateFlow<DashboardState> = combine(
        nutritionRepo.getDailyMacrosFlow(today()),
        exerciseRepo.getWeeklyVolume(startDate),
        exerciseRepo.getSetsPerMuscle(startOfThisWeek()),
    ) { macros, volume, muscles ->
        DashboardState(macros, volume, muscles)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardState()
    )

    private fun today() = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    private fun startOfThisWeek(): String {
        val now = LocalDate.now()
        return now.minusDays((now.dayOfWeek.value - 1).toLong())  // Monday
            .format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

//    private val _selectedDate = MutableStateFlow(
//        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//        .format(Date()))
//    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()
//
//    val dailyMacros: StateFlow<DailyMacros> = _selectedDate
//        .flatMapLatest { date -> nutritionRepo.getDailyMacrosFlow(date) }
//        .stateIn(
//            scope = viewModelScope,
//            started = SharingStarted.WhileSubscribed(5_000),
//            initialValue = DailyMacros(0f, 0f, 0f, 0f)
//        )

//    fun setDate(newDate: String) { _selectedDate.value = newDate }

    val recentWeights: StateFlow<List<WeightLog>> = nutritionRepo.getRecentWeights(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val latestWeight: StateFlow<WeightLog?> = nutritionRepo.getLatestWeight()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun logWeight(weight: Float, date: String = today()) {
        viewModelScope.launch {
            nutritionRepo.upsertWeight(WeightLog(date = date, weight = weight))
        }
    }

    private val achievementPrefs =
        application.getSharedPreferences("achievements_prefs", Context.MODE_PRIVATE)

    private val unlockedAchievementIds = MutableStateFlow(
        achievementPrefs.getStringSet("unlocked_ids", emptySet()).orEmpty().toSet()
    )

    private fun saveUnlocked(ids: Set<String>) {
        achievementPrefs.edit().putStringSet("unlocked_ids", ids).apply()
        unlockedAchievementIds.value = ids
    }

    val achievements: StateFlow<List<Achievement>> = combine(
        nutritionRepo.getDistinctFoodLogDates(),
        nutritionRepo.getTotalFoodLogsCount(),
        exerciseRepo.getDistinctWorkoutDates(),
        exerciseRepo.getTotalSetsCount(),
        unlockedAchievementIds
    ) { foodDates, totalFood, workoutDates, totalSets, unlockedIds ->
        val foodStreak = calculateCurrentStreak(foodDates)
        val workoutStreak = calculateWeeklyStreak(workoutDates)

        // 1. Build a map of current progress using the Template IDs
        val currentProgressMap = mapOf(
            "food_streak_3"    to foodStreak,
            "food_streak_7"    to foodStreak,
            "food_streak_14"    to foodStreak,
            "food_streak_28"    to foodStreak,
            "workout_streak_2" to workoutStreak,
            "workout_streak_4" to workoutStreak,
            "workout_streak_8" to workoutStreak,
            "workout_streak_12" to workoutStreak,
            "workout_streak_16" to workoutStreak,
            "total_food_50"    to totalFood,
            "total_sets_100"   to totalSets
        )
        val newlyUnlocked = mutableSetOf<String>()

        val list = AchievementDefinitions.ALL.map { template ->
            val progress = currentProgressMap[template.id] ?: 0
            val alreadyUnlocked = template.id in unlockedIds
            val unlockedNow = alreadyUnlocked || progress >= template.targetProgress

            if (unlockedNow && !alreadyUnlocked) newlyUnlocked.add(template.id)

            Achievement(
                template = template,
                currentProgress = currentProgressMap[template.id] ?: 0
            )
        }
        if (newlyUnlocked.isNotEmpty()) saveUnlocked(unlockedIds + newlyUnlocked)

        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )


    val closestAchievement: StateFlow<Achievement?> = achievements
        .map { list ->
            // 1. Filter out completed ones (so we encourage the next goal)
            // 2. Sort by progress fraction descending
            // 3. Take the highest one. Fallback to the first one if they are ALL unlocked.
            list.filter { !it.isUnlocked }
                .maxByOrNull { it.progressFraction }
                ?: list.firstOrNull()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )


    val streakState: StateFlow<StreakState> = combine(
        nutritionRepo.getDistinctFoodLogDates(),
        exerciseRepo.getDistinctWorkoutDates()
    ) { foodDates, workoutDates ->
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val currentWeek = (0..6).map { LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .plusDays(it.toLong()) }

        // Parse DB strings to LocalDate, filter for current week, and convert to Set
        val foodThisWeek = foodDates.mapNotNull { runCatching { LocalDate.parse(it, formatter) }.getOrNull() }
            .filter { it in currentWeek }.toSet()

        val workoutThisWeek = workoutDates.mapNotNull { runCatching { LocalDate.parse(it, formatter) }.getOrNull() }
            .filter { it in currentWeek }.toSet()

        StreakState(
            foodStreak = calculateCurrentStreak(foodDates),
            exerciseStreak = calculateWeeklyStreak(workoutDates),
            foodDaysThisWeek = foodThisWeek,
            exerciseDaysThisWeek = workoutThisWeek
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StreakState()
    )

    sealed interface DownloadState {
        data object NotStarted : DownloadState
        data object Downloading : DownloadState
        data object Success : DownloadState
        data class Error(val message: String) : DownloadState
    }

    private val _downloadState =
        MutableStateFlow<DownloadState>(DownloadState.NotStarted)

    val downloadState: StateFlow<DownloadState> =
        _downloadState.asStateFlow()
    fun refreshExercisesFromNetwork() {
        viewModelScope.launch {
            _downloadState.value = DownloadState.Downloading
            try {
                val success = exerciseRepo.refreshExercisesFromNetwork()

                _downloadState.value =
                    if (success) {
                        DownloadState.Success
                    } else {
                        DownloadState.Error(
                            "Download failed. Please try again."
                        )
                    }
            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error(
                    e.message ?: "An unexpected error occurred."
                )
            }

        }
    }



    var showDialog by mutableStateOf(false)
        private set
    var dbReady by mutableStateOf<Boolean?>(null)
        private set
    fun dbReady() {
        viewModelScope.launch {
            dbReady = exerciseRepo.dbReady()
            println("dbready ${dbReady}")
            showDialog = !exerciseRepo.dbReady()
        }
    }

    fun dismissDialog(){
        showDialog = false
    }

    //
    var ex = "testing"
     fun getExerciseByName() {
        viewModelScope.launch{
            val th = exerciseRepo.getExerciseByName("Ab Crunch Machine")
            ex = th.id
        }
     }

    private fun calculateCurrentStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val parsedDates = dates.mapNotNull {
            runCatching { LocalDate.parse(it, formatter) }.getOrNull()
        }.distinct().sortedDescending()

        if (parsedDates.isEmpty()) return 0

        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        // If the latest log is older than yesterday, the streak is broken.
        if (parsedDates.first() < yesterday) return 0

        var streak = 1
        var expectedDate = parsedDates.first().minusDays(1)

        for (i in 1 until parsedDates.size) {
            if (parsedDates[i] == expectedDate) {
                streak++
                expectedDate = expectedDate.minusDays(1)
            } else if (parsedDates[i] < expectedDate) {
                break // Gap found
            }
        }
        return streak
    }

    private fun calculateWeeklyStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE

        // Map each date to the Monday of its week, then remove duplicates
        val weekStarts = dates.mapNotNull { dateStr ->
            runCatching { LocalDate.parse(dateStr, formatter) }.getOrNull()
        }.map { date ->
            date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        }.distinct().sortedDescending()

        if (weekStarts.isEmpty()) return 0

        val today = LocalDate.now()
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val lastWeekStart = currentWeekStart.minusWeeks(1)

        // If the most recent workout was before last week, the streak is broken.
        // (We allow last week so the streak doesn't break on a Monday morning
        // before the user has had a chance to work out this week)
        if (weekStarts.first() < lastWeekStart) return 0

        var streak = 1
        var expectedWeekStart = weekStarts.first().minusWeeks(1)

        for (i in 1 until weekStarts.size) {
            if (weekStarts[i] == expectedWeekStart) {
                streak++
                expectedWeekStart = expectedWeekStart.minusWeeks(1)
            } else if (weekStarts[i] < expectedWeekStart) {
                break // Gap found (missed a week)
            }
        }
        return streak
    }

    val activeGoal: StateFlow<UserGoal?> = nutritionRepo.getActiveGoal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
        //
}

