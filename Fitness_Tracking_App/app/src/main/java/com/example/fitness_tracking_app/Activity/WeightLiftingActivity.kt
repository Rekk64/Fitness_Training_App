package com.example.fitness_tracking_app.Activity

import SessionManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitness_tracking_app.ApiBackend.ApiService
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.Method.WeightliftingUtil
import com.example.fitness_tracking_app.Process.ActivityRecord
import com.example.fitness_tracking_app.Process.MainActivity
import com.example.fitness_tracking_app.Process.User
import com.example.fitness_tracking_app.databinding.ActivityWeightLiftingBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WeightLiftingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeightLiftingBinding
    private lateinit var currentUser: User
    private var sets = 0
    private var weightPerSet = 0.0
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeightLiftingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)

        currentUser = intent.getParcelableExtra("WEIGHTLIFTER_USER_DATA") ?: run {
            Toast.makeText(this, "User data required", Toast.LENGTH_SHORT).show()
            Log.e("WeightLifting", "No user data provided")
            finish()
            return
        }

        setupClickListeners()
        updateUI()

        binding.backBtn.setOnClickListener {
            startActivity(Intent(this,MainActivity::class.java))
        }
    }

    private fun setupClickListeners() {
        binding.btnIncreaseSets.setOnClickListener {
            sets++
            updateUI()
        }

        binding.btnDecreaseSets.setOnClickListener {
            if (sets > 0) sets--
            updateUI()
        }

        binding.btnIncreaseWeight.setOnClickListener {
            weightPerSet += 2.5
            updateUI()
        }

        binding.btnDecreaseWeight.setOnClickListener {
            if (weightPerSet >= 2.5) {
                weightPerSet -= 2.5
            } else {
                weightPerSet = 0.0
            }
            updateUI()
        }

        binding.btnSave.setOnClickListener {
            saveWorkout()
        }

        binding.btnReset.setOnClickListener {
            resetWorkout()
        }
    }

    private fun updateUI() {
        binding.tvSets.text = sets.toString()
        binding.tvWeight.text = "%.1f".format(weightPerSet)

        val totalWeight = WeightliftingUtil.calculateTotalWeightLifted(sets, weightPerSet)
        binding.tvTotalWeight.text = "%.1f kg".format(totalWeight)

        val caloriesBurned = WeightliftingUtil.calculateCaloriesBurned(
            currentUser.weight,
            sets,
            weightPerSet
        )
        binding.tvCalories.text = "%.1f cal".format(caloriesBurned)
    }

    private fun resetWorkout() {
        sets = 0
        weightPerSet = 0.0
        updateUI()
        Toast.makeText(this, "Workout reset", Toast.LENGTH_SHORT).show()
    }

    private fun saveWorkout() {
        if (sets == 0 || weightPerSet == 0.0) {
            Toast.makeText(this, "Please complete at least 1 set with weight", Toast.LENGTH_SHORT).show()
            return
        }

        val totalWeight = WeightliftingUtil.calculateTotalWeightLifted(sets, weightPerSet)
        val calories = WeightliftingUtil.calculateCaloriesBurned(
            currentUser.weight,
            sets,
            weightPerSet
        )
        val date = WeightliftingUtil.getCurrentDateTime()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.create().saveActivityRecord(
                    activityId = 4,
                    userId = sessionManager.getCurrentUser(),
                    sets = sets,
                    weight = totalWeight,
                    duration = 0,
                    steps = 0,
                    distance = 0.0,
                    caloriesBurned = calories,
                    recordDate = date
                )

                runOnUiThread {
                    if (response.contains("success", true)) {
                        Toast.makeText(
                            this@WeightLiftingActivity,
                            "Activity Saved Successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Navigate to detail screen
                        val intent = Intent(
                            this@WeightLiftingActivity,
                            MainActivity::class.java
                        )
                        startActivity(intent)

                        resetWorkout()
                    } else {
                        Toast.makeText(
                            this@WeightLiftingActivity,
                            "Error: $response",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@WeightLiftingActivity, "Network error", Toast.LENGTH_SHORT)
                        .show()
                    Log.e("WeightLifting", "Save error", e)
                }
            }
        }
    }
}