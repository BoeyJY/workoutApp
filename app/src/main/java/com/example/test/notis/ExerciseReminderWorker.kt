package com.example.test.notis

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.test.data.ExerciseDB
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

class ExerciseReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params){

    override suspend fun doWork(): Result {
        val variant = inputData.getString(KEY_VARIANT) ?: NotificationHelper.VARIANT_EXERCISE_MIDWEEK

        return try {
            val today = LocalDate.now()
            val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val weekEnd = weekStart.plusDays(6)
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE

            val hasWorkoutThisWeek = ExerciseDB.getInstance(applicationContext)
                .exerciseDao()
                .hasWeeklySession(
                    start = weekStart.format(formatter),
                    end = weekEnd.format(formatter)
                )
            if (!hasWorkoutThisWeek) {
                NotificationHelper.showWorkoutReminder(applicationContext, variant)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }


    }




    companion object {
        const val KEY_VARIANT = "variant"
    }
}