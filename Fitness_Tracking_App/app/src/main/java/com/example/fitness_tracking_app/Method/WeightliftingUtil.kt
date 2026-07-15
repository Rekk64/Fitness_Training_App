package com.example.fitness_tracking_app.Method

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeightliftingUtil {
    companion object {
        /**
         * Calculates total weight lifted (sets × weight per set)
         * @param sets Number of sets performed
         * @param weightPerSet Weight used per set in kg
         * @return Total weight lifted in kg
         * @throws IllegalArgumentException if inputs are negative
         */
        fun calculateTotalWeightLifted(sets: Int, weightPerSet: Double): Double {
            if (sets < 0 || weightPerSet < 0) {
                throw IllegalArgumentException("Values cannot be negative")
            }
            return sets * weightPerSet
        }

        /**
         * Estimates calories burned during weight lifting
         * @param bodyWeight User's weight in kg
         * @param sets Number of sets performed
         * @param weightPerSet Weight used per set in kg
         * @return Estimated calories burned
         */
        fun calculateCaloriesBurned(
            bodyWeight: Double,
            sets: Int,
            weightPerSet: Double
        ): Double {
            require(bodyWeight > 0 && sets >= 0 && weightPerSet >= 0) {
                "Invalid input values"
            }

            // Constants for calculation
            val metValue = 5.0          // MET for weight training
            val secondsPerSet = 45.0    // Average time per set in seconds
            val calPerKg = 0.1          // Additional calories per kg lifted

            // Calculate components
            val durationHours = (sets * secondsPerSet) / 3600
            val baseCalories = metValue * bodyWeight * durationHours
            val weightCalories = calculateTotalWeightLifted(sets, weightPerSet) * calPerKg

            return baseCalories + weightCalories
        }

        /**
         * Gets current date and time in standard format
         * @return Formatted date string (yyyy-MM-dd HH:mm:ss)
         */
        fun getCurrentDateTime(): String {
            return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        }
    }
}