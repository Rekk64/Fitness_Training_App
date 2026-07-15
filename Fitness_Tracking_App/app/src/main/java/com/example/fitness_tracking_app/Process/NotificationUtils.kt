package com.example.fitness_tracking_app.Process

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationUtils {
    const val CHANNEL_ID = "goal_channel"
    const val CHANNEL_NAME = "Goal Notifications"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications about your fitness goals"
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendGoalNotification(
        context: Context,
        isAchieved: Boolean,
        remainingCalories: Double = 0.0
    ) {
        val intent = Intent(context, GoalNotificationReceiver::class.java).apply {
            putExtra("isGoalAchieved", isAchieved)
            putExtra("remaining", remainingCalories)
        }
        context.sendBroadcast(intent)
    }
}