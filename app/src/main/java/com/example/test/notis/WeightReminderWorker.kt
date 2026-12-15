package com.example.test.notis

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.test.data.NutrtionData.FoodDB
import java.time.LocalDate
import java.time.format.DateTimeFormatter


class WeightReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val dao = FoodDB.getInstance(applicationContext).NutritionDAO()
            val weight = dao.getWeightByDate(today)

            if (weight == null) {
                NotificationHelper.showWeightReminder(applicationContext)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}