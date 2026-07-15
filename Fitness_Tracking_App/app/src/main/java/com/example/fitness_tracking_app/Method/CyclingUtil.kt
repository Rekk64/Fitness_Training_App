package com.example.fitness_tracking_app.Method

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CyclingUtil {
    //        fun calculateSpeed(distance: Double, time: Double): Double {
//            if (time == 0.0) {
//                throw IllegalArgumentException("Time cannot be zero")
//            }
//            return distance / time
//        }
//
//        fun calculateCaloriesBurned_for_cycling(
//            totalDistanceInMeters: Double,
//            weightInKg: Double,
//            heightInCm: Double,
//            cyclingSpeedKMH: Double = 20.0
//        ): Double {
//            val cyclingTimeInHours = totalDistanceInMeters / 1000 / cyclingSpeedKMH
//            val caloriesBurned = cyclingSpeedKMH * weightInKg * cyclingTimeInHours
//            return caloriesBurned
//        }
    companion object {
        fun calculateSpeed(distance: Double, time: Double): Double {
            if (time == 0.0) {
                throw IllegalArgumentException("Time cannot be zero")
            }
            return distance / time
        }

        fun calculateCaloriesBurned_for_cycling(
            totalDistanceInMeters: Double,
            weightInKg: Double, heightInCm: Double,
            cyclingSpeedKMH: Double = 20.0
        ): Double {
            val walkingTimeInHours =
                totalDistanceInMeters / 1000 / cyclingSpeedKMH //Distance (km)/ Speed (km/h)
            val caloriesBurned = cyclingSpeedKMH * weightInKg * walkingTimeInHours
            return caloriesBurned
        }

        fun getCurrentDateTime(): String {
            return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        }
    }
}