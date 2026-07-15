package com.example.fitness_tracking_app.Method

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JoggingUtil {
    companion object {
        // Speed calculation remains the same as running
        fun calculateSpeed(distance: Double, time: Double): Double {
            if (time == 0.0) {
                throw IllegalArgumentException("Time cannot be zero")
            }
            return distance / time
        }

        // Adjusted calorie calculation for jogging
        fun calculateCaloriesBurned_for_jogging(
            totalDistanceInMeters: Double,
            weightInKg: Double,heightInCm: Double,
            joggingSpeedKMH: Double = 6.0 // Default jogging speed (6 km/h)
        ): Double {
            val distanceInKm = totalDistanceInMeters / 1000
            val joggingTimeInHours = distanceInKm / joggingSpeedKMH
            val metValue = 7.0 // MET for jogging
            return metValue * weightInKg * joggingTimeInHours
        }

        fun getCurrentDateTime(): String {
            return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        }
    }
}