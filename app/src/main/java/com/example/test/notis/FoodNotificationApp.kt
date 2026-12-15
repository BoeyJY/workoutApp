package com.example.test.notis

import android.app.Application

class FoodNotificationApp: Application(){
    override fun onCreate(){
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        ReminderScheduler.scheduleAll(this)
    }
}