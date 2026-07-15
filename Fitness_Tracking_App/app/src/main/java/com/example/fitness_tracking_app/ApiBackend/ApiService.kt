package com.example.fitness_tracking_app.ApiBackend

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface ApiService {
    // Register User
    @FormUrlEncoded
    @POST("register.php")
    suspend fun registerUser(
        @Field("phpFunction") phpFunction: String = "createUser",
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("weight") weight: Double,
        @Field("height") height: Double
    ): String // Returns "true" on success

    // Login User
    @FormUrlEncoded
    @POST("login.php")
    suspend fun loginUser(
        @Field("phpFunction") phpFunction: String = "loginUser",
        @Field("email") email: String,
        @Field("password") password: String
    ): String // Returns "true" on success

    // Logout
    @FormUrlEncoded
    @POST("logout.php")
    suspend fun logoutUser(
        @Field("phpFunction") phpFunction: String = "logoutUser"
    ): String // Returns "logout successful" on success

    @FormUrlEncoded
    @POST("activity_record.php")
    suspend fun saveActivityRecord(
        @Field("phpFunction") phpFunction: String = "saveActivityRecord",
        @Field("activity_id") activityId: Int,
        @Field("user_id") userId: Int,
        @Field("sets") sets: Int = 0,
        @Field("weight") weight: Double = 0.0,
        @Field("duration") duration: Int = 0,
        @Field("steps") steps: Int,
        @Field("distance") distance: Double,
        @Field("caloriesBurned") caloriesBurned: Double,
        @Field("recordDate") recordDate: String
    ): String

    @FormUrlEncoded
    @POST("activity_record.php")
    suspend fun getActivityRecords(
        @Field("phpFunction") phpFunction: String = "getActivityRecords",
        @Field("user_id") userId: Int
    ): String


    // Edit User Profile
    @FormUrlEncoded
    @POST("edit_profile.php")
    suspend fun editProfile(
        @Field("phpFunction") phpFunction: String = "editProfile",
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("weight") weight: Double,
        @Field("height") height: Double
    ): String // Returns "success" on success

    // Goals Related Endpoints - now consolidated in goal_operations.php
    @FormUrlEncoded
    @POST("goal_operation.php")
    suspend fun setGoal(
        @Field("phpFunction") phpFunction: String = "setGoal",
        @Field("user_id") userId: Int,
        @Field("calorie") calorie: Double,  // Changed from calorie_goal to calorie
        @Field("setup_date") setupDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(
            Date()
        )
    ): String // Returns "success" on success, "error|message" on failure

    @FormUrlEncoded
    @POST("goal_operation.php")
    suspend fun updateGoal(
        @Field("phpFunction") phpFunction: String = "updateGoal",
        @Field("user_id") userId: Int,
        @Field("calorie") calorie: Double,  // Changed from calorie_goal to calorie
        @Field("setup_date") setupDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    ): String // Returns "success" on success, "error|message" on failure

    @GET("goal_operation.php")
    suspend fun getCurrentGoal(
        @Query("phpFunction") phpFunction: String = "getCurrentGoal",
        @Query("user_id") userId: Int
    ): String // Returns "calorie|burned|achieved|setup_date|user_id" or "error|message"

    @GET("goal_operation.php")
    suspend fun checkGoalStatus(
        @Query("phpFunction") phpFunction: String = "checkGoalStatus",
        @Query("user_id") userId: Int
    ): String // Returns "true" if goal exists, "false" if not
}