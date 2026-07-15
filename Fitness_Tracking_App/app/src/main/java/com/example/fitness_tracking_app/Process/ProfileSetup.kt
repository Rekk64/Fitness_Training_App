package com.example.fitness_tracking_app.Process

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.fitness_tracking_app.ApiBackend.ApiService
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.R
import com.example.fitness_tracking_app.databinding.ActivityProfileBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileSetup : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var apiService: ApiService
    private var currentUserId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize SharedPreferences and API service
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        apiService = RetrofitClient.create()
        // Get current user ID
        currentUserId = sharedPreferences.getInt("USER_ID", -1)

        // Load current user data into fields
        populateUserData()

        binding.btnEditProfile.setOnClickListener {
            if (validateInputs()) {
                updateProfile()
            }
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun populateUserData() {
        binding.txtUsername.setText(sharedPreferences.getString("USERNAME", ""))
        binding.txtEmail.setText(sharedPreferences.getString("EMAIL", ""))
        binding.txtWeight.setText(sharedPreferences.getFloat("WEIGHT", 0f).toString())
        binding.txtHeight.setText(sharedPreferences.getFloat("HEIGHT", 0f).toString())
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        with(binding) {
            if (txtUsername.text.isNullOrEmpty()) {
                txtUsername.error = "Name is required"
                isValid = false
            }

            if (txtEmail.text.isNullOrEmpty()) {
                txtEmail.error = "Email is required"
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(txtEmail.text.toString()).matches()) {
                txtEmail.error = "Invalid email format"
                isValid = false
            }

            if (txtWeight.text.isNullOrEmpty()) {
                txtWeight.error = "Weight is required"
                isValid = false
            }

            if (txtHeight.text.isNullOrEmpty()) {
                txtHeight.error = "Height is required"
                isValid = false
            }
        }

        return isValid
    }

    private fun updateProfile() {
        val newUsername = binding.txtUsername.text.toString()
        val newEmail = binding.txtEmail.text.toString()
        val newWeight = binding.txtWeight.text.toString().toDoubleOrNull() ?: 0.0
        val newHeight = binding.txtHeight.text.toString().toDoubleOrNull() ?: 0.0
        val currentEmail = sharedPreferences.getString("EMAIL", "") ?: ""

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.editProfile(
                    username = newUsername,
                    email = currentEmail, // Using original email as identifier
                    weight = newWeight,
                    height = newHeight
                )

                withContext(Dispatchers.Main) {
                    if (response == "success") {
                        // Update local preferences
                        sharedPreferences.edit().apply {
                            putString("USERNAME", newUsername)
                            putString("EMAIL", newEmail)
                            putFloat("WEIGHT", newWeight.toFloat())
                            putFloat("HEIGHT", newHeight.toFloat())
                            apply()
                        }

                        Toast.makeText(
                            this@ProfileSetup,
                            "Profile updated successfully. Please login again.",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Log out the user after successful update
                        performLogout()
                    } else {
                        Toast.makeText(
                            this@ProfileSetup,
                            "Update failed: $response",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@ProfileSetup,
                        "Network error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun performLogout() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Call the logout API
                val response = apiService.logoutUser()

                withContext(Dispatchers.Main) {
                    if (response == "logout successful") {
                        // Clear local preferences
                        sharedPreferences.edit().clear().apply()

                        // Navigate to login screen
                        val intent = Intent(this@ProfileSetup, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@ProfileSetup,
                            "Logout failed: $response",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // Even if network fails, clear local session
                    sharedPreferences.edit().clear().apply()
                    Toast.makeText(
                        this@ProfileSetup,
                        "Logged out locally (network error: ${e.message})",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@ProfileSetup, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}