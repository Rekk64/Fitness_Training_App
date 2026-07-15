package com.example.fitness_tracking_app.Process

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import android.util.Log
import com.example.fitness_tracking_app.ApiBackend.ApiService
import SessionManager

class DailyCheckService : Service() {
    private lateinit var apiService: ApiService
    private lateinit var sessionManager: SessionManager
    private var currentUserId: String = "0"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        apiService = RetrofitClient.create()
        sessionManager = SessionManager(this)
        currentUserId = sessionManager.getCurrentUser().toString()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        CoroutineScope(Dispatchers.IO).launch {
            checkDailyGoal()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private suspend fun checkDailyGoal() {
        try {
            val response = apiService.getCurrentGoal(
                phpFunction = "getCurrentGoal",
                userId = currentUserId.toInt()
            )

            if (response.startsWith("error")) {
                Log.e("DailyCheck", "Error getting goal: $response")
                return
            }

            val parts = response.split("|")
            val goal = parts[0].toDouble()
            val burned = parts[1].toDouble()
            val achieved = parts[2].toInt() == 1

            // Send appropriate notification
            if (achieved) {
                NotificationUtils.sendGoalNotification(
                    applicationContext,
                    isAchieved = true
                )
            } else {
                NotificationUtils.sendGoalNotification(
                    applicationContext,
                    isAchieved = false
                )
            }

            Log.d("DailyCheck", "Goal check completed. Achieved: $achieved")

        } catch (e: Exception) {
            Log.e("DailyCheck", "Error checking daily goal", e)
        }
    }
}