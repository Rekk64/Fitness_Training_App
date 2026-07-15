package com.example.fitness_tracking_app.Activity

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.Method.WalkingUtil
import com.example.fitness_tracking_app.Process.MainActivity
import com.example.fitness_tracking_app.Process.User
import com.example.fitness_tracking_app.databinding.ActivityWalkingBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WalkingActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityWalkingBinding
    private lateinit var currentUser: User
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var stepsTaken = 0
    private var stepGoal = 0
    private var isCounting = false
    private var initialSteps = 0
    private val walkingUtil = WalkingUtil()
    private val handler = Handler(Looper.getMainLooper())
    private val stepInterval = 1000L

    private val sharedPref by lazy {
        getSharedPreferences("FitnessPrefs", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalkingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize sensor manager
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        // UI Setup
        binding.playBtn.visibility = View.VISIBLE
        binding.pauseBtn.visibility = View.GONE
        binding.cancelBtn.visibility = View.VISIBLE

        currentUser = intent.getParcelableExtra<User>("WALKER_USER_DATA") ?: run {
            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initializeUI()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        stopCounting()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                if (initialSteps == 0) {
                    initialSteps = it.values[0].toInt()
                }
                if (isCounting) {
                    stepsTaken = (it.values[0].toInt() - initialSteps).coerceAtMost(stepGoal)
                    updateUI()
                    if (stepsTaken >= stepGoal && stepGoal > 0) {
                        onGoalReached()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun initializeUI() {
        binding.tvTotalSteps.setText("")
        binding.goalshow.text = "Goal: 0"
        binding.stepTaken.text = "0"
        binding.circularProgressBar.progress = 0f
    }

    private fun setupClickListeners() {
        binding.playBtn.setOnClickListener { startCounting() }
        binding.pauseBtn.setOnClickListener { pauseCounting() }
        binding.cancelBtn.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        binding.goalBtn.setOnClickListener { setStepGoal() }
        binding.resetBtn.setOnClickListener { resetCounting() }
        binding.saveBtn.setOnClickListener { saveProgress() }
    }

    private fun setStepGoal() {
        val input = binding.tvTotalSteps.text.toString()
        stepGoal = input.toIntOrNull() ?: 0

        if (stepGoal <= 0) {
            Toast.makeText(this, "Enter a valid goal (>0)", Toast.LENGTH_SHORT).show()
            return
        }

        binding.goalshow.text = "Goal: $stepGoal"
        sharedPref.edit().putInt("stepGoal", stepGoal).apply()
        updateUI()
    }

    private fun startCounting() {
        if (stepGoal == 0) {
            Toast.makeText(this, "Please set a goal first", Toast.LENGTH_SHORT).show()
            return
        }

        isCounting = true
        binding.walkingAnimation.playAnimation()
        binding.playBtn.visibility = View.GONE
        binding.pauseBtn.visibility = View.VISIBLE
    }

    private fun pauseCounting() {
        isCounting = false
        binding.walkingAnimation.pauseAnimation()
        binding.pauseBtn.visibility = View.GONE
        binding.playBtn.visibility = View.VISIBLE
    }

    private fun stopCounting() {
        isCounting = false
        binding.walkingAnimation.pauseAnimation()
        binding.pauseBtn.visibility = View.GONE
        binding.playBtn.visibility = View.VISIBLE
    }

    private fun resetCounting() {
        stopCounting()
        initialSteps = 0
        stepsTaken = 0
        updateUI()
    }

    private fun onGoalReached() {
        stopCounting()
        Toast.makeText(this, "Goal reached! 🎉", Toast.LENGTH_LONG).show()
    }

    private fun saveProgress() {
        if (stepsTaken <= 0) {
            Toast.makeText(this, "No steps recorded!", Toast.LENGTH_SHORT).show()
            return
        }

        val height = sharedPref.getFloat("userHeight", 170f).toDouble()
        val weight = sharedPref.getFloat("userWeight", 70f).toDouble()
        val distance = walkingUtil.stepsToKm(stepsTaken, height)
        val calories = calculateCaloriesBurned(stepsTaken, weight)
        val date = getCurrentDateTime()

        Log.d("WalkingActivity", "Saving: steps=$stepsTaken, distance=${"%.2f".format(distance)} km, calories=${"%.0f".format(calories)} cal")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.create().saveActivityRecord(
                    activityId = 1,
                    userId = currentUser.id,
                    sets = 0,
                    weight = 0.0,
                    duration = 0,
                    steps = stepsTaken,
                    distance = distance,
                    caloriesBurned = calories,
                    recordDate = date
                )

                runOnUiThread {
                    if (response.contains("success", true)) {
                        Toast.makeText(this@WalkingActivity, "Activity Saved Successfully!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@WalkingActivity, MainActivity::class.java))
                        resetCounting()
                    } else {
                        Toast.makeText(this@WalkingActivity, "Error: $response", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@WalkingActivity, "Network error: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e("WalkingActivity", "Save error", e)
                }
            }
        }
    }

    private fun calculateCaloriesBurned(steps: Int, weightKg: Double): Double {
        // More accurate formula: calories = steps * (weightKg * 0.0005)
        return steps * (weightKg * 0.0005)
    }

    private fun getCurrentDateTime(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }

    private fun updateUI() {
        binding.stepTaken.text = stepsTaken.toString()

        val progress = if (stepGoal > 0) {
            (stepsTaken.toFloat() / stepGoal * 100).coerceAtMost(100f)
        } else 0f

        binding.circularProgressBar.progress = progress

        val height = sharedPref.getFloat("userHeight", 170f)
        val distance = walkingUtil.stepsToKm(stepsTaken, height.toDouble())
        val calories = calculateCaloriesBurned(stepsTaken, sharedPref.getFloat("userWeight", 70f).toDouble())

        binding.distanceTv.text = "%.2f".format(distance)
        binding.caloriesTv.text = "%.0f".format(calories)
    }
}