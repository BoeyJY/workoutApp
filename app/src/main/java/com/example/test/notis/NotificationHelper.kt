package com.example.test.notis

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.test.MainActivity
import com.example.test.R

object NotificationHelper {

    const val CHANNEL_REMINDERS = "reminders"
    const val VARIANT_FOOD_MIDDAY = "midday"
    const val VARIANT_FOOD_EOD = "eod"

    const val VARIANT_EXERCISE_MIDWEEK = "exercise_midweek"
    const val VARIANT_EXERCISE_EOWEEK = "exercise_eoweek"

    private const val WEIGHT_REMINDER_ID = 1003
    private const val EXERCISE_MIDWEEK_ID = 1004
    private const val EXERCISE_EOWEEK_ID = 1005
    private const val FOOD_REMINDER_MIDDAY_ID = 1001
    private const val FOOD_REMINDER_EOD_ID = 1002


    fun createNotificationChannel(context: Context){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Daily Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders to log your meal today"
        }
        manager.createNotificationChannel(channel)
    }

    fun showFoodReminder(context: Context, variant: String){
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager


        val (id, title, text) = when (variant) {
            VARIANT_FOOD_EOD -> Triple(
                FOOD_REMINDER_EOD_ID,
                "Last chance to log today's food",
                "Your food log is still empty. Tap to log before midnight."
            )
            else -> Triple(
                FOOD_REMINDER_MIDDAY_ID,
                "Don't forget to log your food",
                "You haven't logged anything today yet. Tap to log a meal."
            )
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "FoodLog?navDate={navDate}")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.baseline_local_fire_department_24)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(id, notification)
    }


    fun showWeightReminder(context: Context){
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // No dedicated WeightLog screen exists — the WeightCard lives on Home.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to",
//                "HomePage"
                "GoalHomePage"
            )
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.outline_monitor_weight_24)
            .setContentTitle("Log your weight today")
            .setContentText("A quick weigh-in helps keep your targets accurate.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(WEIGHT_REMINDER_ID, notification)
    }


    fun showWorkoutReminder(context: Context, variant: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val (id, title, text) = when (variant) {
            VARIANT_EXERCISE_EOWEEK -> Triple(
                EXERCISE_EOWEEK_ID,
                "Last chance to work out this week",
                "You haven't logged a workout yet. It's not too late to get a session in."
            )
            else -> Triple(
                EXERCISE_MIDWEEK_ID,
                "No workout logged this week yet",
                "Halfway through the week, how about an exercise session."
            )
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "LogWorkout?navDate={navDate}")
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.outline_fitness_center_24)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(id, notification)
    }

}