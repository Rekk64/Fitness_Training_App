package com.example.fitness_tracking_app.Method

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RunningUtil {
    companion object{
        fun calculateSpeed(distance:Double, time:Double): Double{
            if(time == 0.0){
                throw IllegalArgumentException("Time cannot be zero")
            }
            return distance / time
        }
        fun calculateCaloriesBurned_for_running(totalDistanceInMeters: Double,
                                                weightInKg: Double, heightInCm: Double,
                                                runningSpeedKMH: Double=7.0): Double
        {
            val runningTimeInHours = totalDistanceInMeters / 1000 / runningSpeedKMH //Distance (km)/ Speed (km/h)
            val caloriesBurned = runningSpeedKMH * weightInKg * runningTimeInHours
            return caloriesBurned
        }

        fun getCurrentDateTime(): String {
            return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        }
    }
}