package com.example.fitness_tracking_app.Process

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.fitness_tracking_app.R

class GoalNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.let {
            val notificationManager =
                it.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val (title, message) = when (intent?.getBooleanExtra("isGoalAchieved", false)) {
                true -> Pair("Goal Achieved!", "🎉 Congratulations! You've hit your daily calorie goal!")
                false -> Pair("Keep Going!", "🔥 You're ${intent.getDoubleExtra("remaining", 0.0)} cal away from your goal")
                null -> Pair("Goal Update", "Check your progress towards today's goal")
            }

            NotificationCompat.Builder(it, "goal_channel")
                .setSmallIcon(R.drawable.ic_fitness_icon)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
                .let { notification ->
                    notificationManager.notify(1001, notification)
                }
        }
    }
}