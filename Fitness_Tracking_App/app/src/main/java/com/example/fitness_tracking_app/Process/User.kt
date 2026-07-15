package com.example.fitness_tracking_app.Process

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: Int = 0,
    val username: String,
    val email: String,
    val password: String, // Consider security implications
    var weight: Double,
    var height: Double
) : Parcelable

@Parcelize
data class ActivityRecord(
    val id: Int = 0,
    val activityId: Int,
    val userId: Int,
    val sets: Int = 0,
    val weight: Double = 0.0,
    val duration: Int = 0,   // in minutes
    val steps: Int = 0,
    val distance: Double = 0.0, // in km
    val caloriesBurned: Double = 0.0,
    val recordDate: String = ""
) : Parcelable {
    // Helper property to get activity name based on ID
    val activityName: String
        get() = when (activityId) {
            1 -> "Walking"
            2 -> "Running"
            3 -> "Cycling"
            4 -> "Weightlifting"
            else -> "Unknown Activity"
        }
}

@Parcelize
data class GoalStatus(
    val userId: Int = 0,
    val goal: Double,
    val burned: Double,
    val achieved: Boolean,
    val setupDate: String
) : Parcelable {

    // Helper property to calculate remaining calories
    val remaining: Double
        get() = if (achieved) 0.0 else goal - burned

    // Helper property for progress percentage
    val progressPercent: Int
        get() = (burned / goal * 100).toInt().coerceAtMost(100)

    companion object {
        fun fromString(response: String): GoalStatus {
            val parts = response.split("|")
            if (parts[0] == "error") throw Exception(parts[1])

            return GoalStatus(
                userId = parts.getOrNull(4)?.toIntOrNull() ?: 0,
                goal = parts[0].toDouble(),
                burned = parts[1].toDouble(),
                achieved = parts[2] == "1",
                setupDate = parts[3]
            )
        }
    }
}