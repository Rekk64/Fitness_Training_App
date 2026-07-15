package com.example.fitness_tracking_app.Process

import SessionManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.fitness_tracking_app.ApiBackend.ApiService
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.R
import com.example.fitness_tracking_app.databinding.ActivityRecordDetailsBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class ActivityRecordDetails : AppCompatActivity() {
    private lateinit var binding: ActivityRecordDetailsBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var apiService: ApiService

    private val inputDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val outputDateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        apiService = RetrofitClient.create()

        binding.backButton.setOnClickListener {
            finish() // Just go back instead of creating new MainActivity
        }

        fetchActivityRecords()
    }

    private fun fetchActivityRecords() {
        val userId = sessionManager.getCurrentUser()
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getActivityRecords(userId = userId)
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    parseAndDisplayRecords(response)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    Toast.makeText(
                        this@ActivityRecordDetails,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.emptyStateText.visibility = View.VISIBLE
                    binding.emptyStateText.text = "Failed to load records"
                }
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.scrollView.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun parseAndDisplayRecords(response: String) {
        binding.recordsContainer.removeAllViews()

        // Debug raw response
        Log.d("DATA_DEBUG", "Raw response: ${response.replace("\n", "\\n")}")

        if (response.isBlank() || response.contains("error", true)) {
            showEmptyState("No activity records found")
            return
        }

        // Clean and split records
        val records = response.trim()
            .split("|||")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (records.isEmpty()) {
            showEmptyState("No records available")
            return
        }

        for (record in records) {
            try {
                // Process each field, trimming whitespace
                val fields = record.split("|").map { it.trim() }

                if (fields.size < 5) {  // Ensure we have all required fields
                    Log.w("RECORD_ERROR", "Incomplete record: $record")
                    continue
                }

                val activityName = fields[0]
                val calories = fields[3]
                val dateStr = fields[4]

                // Inflate card view
                val cardView = layoutInflater.inflate(
                    R.layout.item_activity_record,
                    binding.recordsContainer,
                    false
                ) as CardView

                // Set activity data
                cardView.findViewById<TextView>(R.id.txtActivity).text = activityName

                // Format date
                cardView.findViewById<TextView>(R.id.txtDate).text = try {
                    val date = inputDateFormat.parse(dateStr)
                    outputDateFormat.format(date)
                } catch (e: Exception) {
                    Log.w("DATE_ERROR", "Failed to parse date: $dateStr")
                    dateStr  // Fallback to raw string
                }

                cardView.findViewById<TextView>(R.id.txtCalories).text = "$calories cal"

                // Set activity icon
                val iconRes = getActivityIcon(activityName)
                cardView.findViewById<ImageView>(R.id.imgActivityIcon).setImageResource(iconRes)

                binding.recordsContainer.addView(cardView)

            } catch (e: Exception) {
                Log.e("RECORD_ERROR", "Failed to process record: $record", e)
                continue
            }
        }
    }

    private fun showEmptyState(message: String) {
        binding.emptyStateText.visibility = View.VISIBLE
        binding.emptyStateText.text = message
    }

    private fun getActivityIcon(activityName: String): Int {
        return when (activityName.trim().lowercase()) {
            "walk", "walking" -> R.drawable.ic_walking
            "run", "running" -> R.drawable.ic_running
            "cycle", "cycling", "bike", "bicycling" -> R.drawable.ic_bicycling
            "lift", "weight", "weights", "weightlifting" -> R.drawable.ic_weightlifting
            else -> {
                Log.d("ICON_DEBUG", "Using default icon for: $activityName")
                R.drawable.baseline_home_24
            }
        }
    }
}