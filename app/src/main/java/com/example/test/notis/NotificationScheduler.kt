package com.example.test.notis

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit


object ReminderScheduler {

    private const val FOOD_WORK_MIDDAY = "food_reminder_midday"
    private const val FOOD_WORK_EOD = "food_reminder_eod"
    private const val WORK_WEIGHT = "weight_reminder"
    private const val WORK_EXERCISE_THU = "workout_reminder_thu"
    private const val WORK_EXERCISE_SUN = "workout_reminder_sun"

    fun scheduleAll(context: Context) {
        scheduleDaily(
            context = context,
            workName = FOOD_WORK_MIDDAY,
            hour = 15,
            workerClass = FoodReminderWorker::class.java,
            inputData = workDataOf(FoodReminderWorker.KEY_VARIANT to NotificationHelper.VARIANT_FOOD_MIDDAY)
        )
        scheduleDaily(
            context = context,
            workName = FOOD_WORK_EOD,
            hour = 22,
            workerClass = FoodReminderWorker::class.java,
            inputData = workDataOf(FoodReminderWorker.KEY_VARIANT to NotificationHelper.VARIANT_FOOD_EOD)
        )
        scheduleDaily(
            context = context,
            workName = WORK_WEIGHT,
            hour = 22,
            workerClass = WeightReminderWorker::class.java,
            inputData = Data.EMPTY
        )
        scheduleWeekly(
            context = context,
            workName = WORK_EXERCISE_THU,
            dayOfWeek = DayOfWeek.THURSDAY,
            hour = 10,
            workerClass = ExerciseReminderWorker::class.java,
            inputData = workDataOf(
                ExerciseReminderWorker.KEY_VARIANT to NotificationHelper.VARIANT_EXERCISE_MIDWEEK
            )
        )
        scheduleWeekly(
            context = context,
            workName = WORK_EXERCISE_SUN,
            dayOfWeek = DayOfWeek.SUNDAY,
            hour = 10,
            workerClass = ExerciseReminderWorker::class.java,
            inputData = workDataOf(
                ExerciseReminderWorker.KEY_VARIANT to NotificationHelper.VARIANT_EXERCISE_EOWEEK
            )
        )
    }


    private fun scheduleDaily(
        context: Context,
        workName: String,
        hour: Int,
        workerClass: Class<out ListenableWorker>,
        inputData: Data,
    ) {
        val now = LocalDateTime.now()
        var next = now.withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delayMs = Duration.between(now, next).toMillis()

        val request = PeriodicWorkRequest.Builder(workerClass, 24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    private fun scheduleWeekly(
        context: Context,
        workName: String,
        dayOfWeek: DayOfWeek,
        hour: Int,
        workerClass: Class<out ListenableWorker>,
        inputData: Data,
    ) {
        val now = LocalDateTime.now()
        var next = now.with(TemporalAdjusters.nextOrSame(dayOfWeek))
            .withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusWeeks(1)
        val delayMs = Duration.between(now, next).toMillis()

        val request = PeriodicWorkRequest.Builder(workerClass, 7, TimeUnit.DAYS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}