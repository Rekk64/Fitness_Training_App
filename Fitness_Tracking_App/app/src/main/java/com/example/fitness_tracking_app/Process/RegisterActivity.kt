package com.example.fitness_tracking_app.Process

import SessionManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitness_tracking_app.ApiBackend.ApiService
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch


class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var apiService: ApiService
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Retrofit service (auto-detects emulator)
        apiService = RetrofitClient.create()

        binding.registerBtn.setOnClickListener {
            if (validateInputs()) {
                registerUser()
            }
        }

        binding.loginPrompt.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun validateInputs(): Boolean {
        val username = binding.userName.text.toString().trim()
        val email = binding.emailAddress.text.toString().trim()
        val password = binding.passwordHolder.text.toString().trim()
        val weight = binding.weightTv.text.toString().trim()
        val height = binding.heightTv.text.toString().trim()

        //Validation
        return when {
            username.isEmpty() -> {
                binding.userName.error = "Username is required"
                false
            }
            email.isEmpty() -> {
                binding.emailAddress.error = "Email is required"
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.emailAddress.error = "Invalid email format"
                false
            }
            password.isEmpty() -> {
                Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show()
                false
            }
            password.length < 8 -> {
                Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT)
                    .show()
                false
            }
            weight.isEmpty() -> {
                binding.weightTv.error = "Weight is required"
                false
            }
            height.isEmpty() -> {
                binding.heightTv.error = "Height is required"
                false
            }
            else -> true
        }
    }

    private fun registerUser() {
        lifecycleScope.launch {
            try {
                val response = apiService.registerUser(
                    phpFunction = "createUser",
                    username = binding.userName.text.toString(),
                    email = binding.emailAddress.text.toString(),
                    password = binding.passwordHolder.text.toString(),
                    weight = binding.weightTv.text.toString().toDoubleOrNull() ?: 0.0,
                    height = binding.heightTv.text.toString().toDoubleOrNull() ?: 0.0
                ).trim()

                when {
                    response.equals("true", ignoreCase = true) -> {
                        // Simply show success message and navigate to login
                        Toast.makeText(
                            this@RegisterActivity,
                            "Registration successful!!",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    }
                    response.startsWith("This email already registered") -> {
                        Toast.makeText(this@RegisterActivity, response, Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Registration failed: ${response.take(50)}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Network error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                Log.e("RegisterError", "Registration failed", e)
            }
        }
    }
}