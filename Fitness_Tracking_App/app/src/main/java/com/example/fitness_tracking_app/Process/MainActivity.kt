package com.example.fitness_tracking_app.Process

import SessionManager
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fitness_tracking_app.Activity.CyclingActivity
import com.example.fitness_tracking_app.Activity.RunningActivity
import com.example.fitness_tracking_app.Activity.WalkingActivity
import com.example.fitness_tracking_app.Activity.WeightLiftingActivity
import com.example.fitness_tracking_app.R
import com.example.fitness_tracking_app.databinding.ActivityHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var currentUser: User
    private lateinit var sessionManager: SessionManager
    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        if (sessionManager.getCurrentUser() == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize user data first
        currentUser = loadUserData()
        verifyUserData()
        setupUI()
        logUserData()

        //Bottom Navigation Menu
        bottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigationView.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_goal -> {
                    startActivity(Intent(this, GoalSetUp::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileSetup::class.java))
                    true
                }
                R.id.nav_activity_record -> {
                    startActivity(Intent(this, ActivityRecordDetails::class.java))
                    true
                }
                else -> false
            }
        }
        scheduleDailyCheck()
    }

    private fun scheduleDailyCheck() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, DailyCheckService::class.java)
        val pendingIntent = PendingIntent.getService(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Set alarm time to trigger daily
        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 10) // Set Notification Time
            set(Calendar.MINUTE, 21)

            // If it's already past, set for next day
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )

        Log.d("Notification", "Daily check scheduled for 8 PM")
    }

    private fun loadUserData(): User {
        return intent.getParcelableExtra<User>("USER_DATA") ?: getCachedUser()
    }

    private fun getCachedUser(): User {
        val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return User(
            id = prefs.getInt("USER_ID", 0),
            username = prefs.getString("USERNAME", "") ?: "",
            email = prefs.getString("EMAIL", "") ?: "",
            password = "",
            weight = prefs.getFloat("WEIGHT", 0f).toDouble(),
            height = prefs.getFloat("HEIGHT", 0f).toDouble()
        ).also {
            if (it.id == 0 || it.id != sessionManager.getCurrentUser()) {
                Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    private fun verifyUserData() {
        if (currentUser.id == 0) {
            Toast.makeText(this, "Invalid user data", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUI() {
        binding.textView3.text = "Greeting ${currentUser.username}!!"
        binding.textView4.text =
            "Weight- ${currentUser.weight}kg • Height - ${currentUser.height}cm"

        binding.runningBtn.setOnClickListener { launchActivity<RunningActivity>("RUNNER_USER_DATA") }
        binding.walkingBtn.setOnClickListener { launchActivity<WalkingActivity>("WALKER_USER_DATA") }
        binding.cyclingBtn.setOnClickListener { launchActivity<CyclingActivity>("CYCLIST_USER_DATA") }
        binding.weightLiftingBtn.setOnClickListener { launchActivity<WeightLiftingActivity>("WEIGHTLIFTER_USER_DATA") }
    }
    private inline fun <reified T : AppCompatActivity> launchActivity(dataKey: String) {
        startActivity(Intent(this, T::class.java).apply {
            putExtra(dataKey, currentUser)
        })
    }

    private fun logUserData() {
        Log.d("USER_FLOW", """
            MainActivity User:
            ID: ${currentUser.id}
            Weight: ${currentUser.weight}kg
            Height: ${currentUser.height}cm
            Source: ${if (intent.hasExtra("USER_DATA")) "Login" else "Cache"}
        """.trimIndent())
    }
}