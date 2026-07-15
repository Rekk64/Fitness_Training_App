package com.example.fitness_tracking_app.ApiBackend

import android.os.Build
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory

class RetrofitClient {
    companion object {
        private const val EMULATOR_BASE_URL = "http://10.0.2.2:8080/fitness_tracker/"
        private const val PHONE_BASE_URL = "http://192.168.0.197:8080/fitness_tracker/"

        fun create(isEmulator: Boolean = Build.FINGERPRINT.contains("generic")): ApiService {
            return Retrofit.Builder()
                .baseUrl(if (isEmulator) EMULATOR_BASE_URL else PHONE_BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create()) // For plain String responses
                .build()
                .create(ApiService::class.java)
        }
    }
}