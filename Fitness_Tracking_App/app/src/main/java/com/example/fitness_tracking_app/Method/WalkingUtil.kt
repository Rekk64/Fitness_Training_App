package com.example.fitness_tracking_app.Method

class WalkingUtil {
    fun stepsToKm(
        steps: Int,
        heightInCm: Double,
        stepLengthFactor: Double = 0.413
    ): Double {
        require(steps >= 0) { "Steps cannot be negative" }
        require(heightInCm > 0) { "Height must be positive" }

        val stepLengthInMeters = (heightInCm / 100) * stepLengthFactor
        return (steps * stepLengthInMeters) / 1000
    }
}