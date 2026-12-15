package com.example.test.notis

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.test.data.NutrtionData.FoodDB
import java.time.LocalDate
import java.time.format.DateTimeFormatter


class FoodReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {

        val variant = inputData.getString(KEY_VARIANT) ?: NotificationHelper.VARIANT_FOOD_MIDDAY

        return try {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val dao = FoodDB.getInstance(applicationContext).NutritionDAO()
            val loggedToday = dao.getLoggedFoodsByDate(today)

            if (loggedToday.isEmpty()) {
                NotificationHelper.showFoodReminder(applicationContext, variant)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry() // transient DB issue — try again later
        }
    }

    companion object {
        const val KEY_VARIANT = "variant"
    }
}