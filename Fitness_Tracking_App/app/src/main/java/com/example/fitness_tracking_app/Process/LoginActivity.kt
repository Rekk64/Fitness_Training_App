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
import com.example.fitness_tracking_app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var apiService: ApiService
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Retrofit service (auto-detects emulator)
        apiService = RetrofitClient.create()

        binding.loginBtn.setOnClickListener {
            if (validateInputs()) {
                loginUser()
            }
        }

        binding.registerPrompt.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validateInputs(): Boolean {
        val email = binding.loginEmail.text.toString().trim()
        val password = binding.loginPassword.text.toString().trim()

        return when {
            email.isEmpty() -> {
                Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show()
                false
            }
            password.isEmpty() -> {
                Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show()
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    private fun loginUser() {
        lifecycleScope.launch {
            try {
                val response = apiService.loginUser(
                    email = binding.loginEmail.text.toString(),
                    password = binding.loginPassword.text.toString()
                ).trim()

                if (response.contains("|")) {
                    val parts = response.split("|")
                    if (parts.size == 6) {
                        val user = User(
                            id = parts[0].toInt(), // Temporary, we'll get this later
                            username = parts[1],
                            email = parts[2],
                            password = parts[3],
                            weight = parts[4].toDouble(),
                            height = parts[5].toDouble()
                        )

                        sessionManager.saveCurrentUser(user.id)

                        // Store user data in SharedPreferences
                        getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putInt("USER_ID", user.id)
                            .apply {
                                putString("USERNAME", user.username)
                                putString("EMAIL", user.email)
                                putFloat("WEIGHT", user.weight.toFloat())
                                putFloat("HEIGHT", user.height.toFloat())
                                apply()
                            }

                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Login failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}