package com.example.fitness_tracking_app.Process

import SessionManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fitness_tracking_app.ApiBackend.ApiService
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.databinding.ActivityGoalSetUpBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoalSetUp : AppCompatActivity() {
    private lateinit var binding: ActivityGoalSetUpBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var apiService: ApiService
    private var currentUserId: String = "0" // Changed to String to match API expectations

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoalSetUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize session manager and API service
        sessionManager = SessionManager(this)
        apiService = RetrofitClient.create()
        currentUserId = sessionManager.getCurrentUser().toString() ?: "0" // Ensure String type

        // Set up button click listener
        binding.buttonSetGoal.setOnClickListener {
            setOrUpdateGoal()
        }

        binding.backBtn.setOnClickListener {
            startActivity(Intent(this,MainActivity::class.java))
        }

        // Check if user already has a goal set
        checkExistingGoal()

        NotificationUtils.createNotificationChannel(this)
    }


    private fun setOrUpdateGoal() {
        val goalText = binding.editTextGoal.text.toString()
        if (goalText.isBlank()) {
            Toast.makeText(this, "Please enter a calorie goal", Toast.LENGTH_SHORT).show()
            return
        }

        val calorieGoal = goalText.toDoubleOrNull()
        if (calorieGoal == null || calorieGoal <= 0) {
            Toast.makeText(this, "Please enter a valid positive number", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // First check if goal exists
                val hasGoal = apiService.checkGoalStatus(
                    phpFunction = "checkGoalStatus",
                    userId = currentUserId.toInt()
                ) == "true"

                val result = if (hasGoal) {
                    // Update existing goal
                    apiService.updateGoal(
                        phpFunction = "updateGoal",
                        userId = currentUserId.toInt(),
                        calorie = calorieGoal
                    )
                } else {
                    // Set new goal
                    apiService.setGoal(
                        phpFunction = "setGoal",
                        userId = currentUserId.toInt(),
                        calorie = calorieGoal
                    )
                }

                withContext(Dispatchers.Main) {
                    if (result == "success") {
                        Toast.makeText(
                            this@GoalSetUp,
                            if (hasGoal) "Goal updated successfully" else "Goal set successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadCurrentGoal()
                    } else {
                        Toast.makeText(
                            this@GoalSetUp,
                            "Error: ${result.substringAfter("|")}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@GoalSetUp,
                        "Network error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun checkExistingGoal() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val hasGoal = apiService.checkGoalStatus(
                    phpFunction = "checkGoalStatus",
                    userId = currentUserId.toInt()
                ) == "true"

                withContext(Dispatchers.Main) {
                    if (hasGoal) {
                        loadCurrentGoal()
                    } else {
                        binding.textViewGoalStatus.text = "No goal set yet"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@GoalSetUp,
                        "Failed to check goal status",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun loadCurrentGoal() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getCurrentGoal(
                    phpFunction = "getCurrentGoal",
                    userId = currentUserId.toInt()
                ).takeIf { it.isNotBlank() } ?: run {
                    withContext(Dispatchers.Main) {
                        binding.textViewGoalStatus.text = "No goal data received"
                    }
                    return@launch
                }

                if (response.startsWith("error")) {
                    withContext(Dispatchers.Main) {
                        binding.textViewGoalStatus.text = "Error: ${response.substringAfter("|")}"
                    }
                    return@launch
                }

                val parts = response.split("|")
                if (parts.size < 4) {
                    withContext(Dispatchers.Main) {
                        binding.textViewGoalStatus.text = "Invalid data format"
                    }
                    return@launch
                }

                val goal = parts[0].toDoubleOrNull() ?: 0.0
                val burned = parts[1].toDoubleOrNull() ?: 0.0
                val achieved = parts[2].toIntOrNull() == 1
                val date = parts.getOrNull(3) ?: ""

                withContext(Dispatchers.Main) {
                    binding.editTextGoal.setText(goal.toString())
                    binding.textViewGoalStatus.text = buildString {
                        append("Current Goal: $goal cal\n")
                        append("Burned Today: $burned cal\n")
                        append("Status: ")
                        if (achieved) {
                            append("Achieved!")
                        } else {
                            append("${String.format("%.1f", (goal - burned).coerceAtLeast(0.0))} cal remaining")
                        }
                    }

                    NotificationUtils.sendGoalNotification(
                        context = this@GoalSetUp,
                        isAchieved = achieved,
                        remainingCalories = goal - burned
                    )
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.textViewGoalStatus.text = when (e) {
                        is NumberFormatException -> "Invalid number format in response"
                        else -> "Error loading goal"
                    }
                    Log.e("GoalSetup", "Error loading goal", e)
                }
            }
        }
    }
}