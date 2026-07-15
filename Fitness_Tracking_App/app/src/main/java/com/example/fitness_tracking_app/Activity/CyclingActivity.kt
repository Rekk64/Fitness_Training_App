package com.example.fitness_tracking_app.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.fitness_tracking_app.ApiBackend.RetrofitClient
import com.example.fitness_tracking_app.Method.CyclingUtil
import com.example.fitness_tracking_app.Process.MainActivity
import com.example.fitness_tracking_app.Process.User
import com.example.fitness_tracking_app.R
import com.example.fitness_tracking_app.databinding.ActivityCyclingBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CyclingActivity : AppCompatActivity(), OnMapReadyCallback {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
        private const val LOCATION_UPDATE_INTERVAL = 2000L
        private const val FASTEST_UPDATE_INTERVAL = 1000L
        private const val MIN_DISPLACEMENT = 1f
        private val TRAIL_COLOR = Color.argb(255, 255, 0, 0)
        private val TRAIL_WIDTH = 12f

        private var isActivityRunning = false
    }

    private lateinit var binding: ActivityCyclingBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var myMaps: GoogleMap

    private var isCycling = false
    private var elapsedTime: Long = 0
    private var timer: CountDownTimer? = null
    private var totalDistance = 0.0

    private val locationList = mutableListOf<LatLng>()
    private var startLocation: Location? = null
    private var lastLocation: Location? = null

    private val currentUser by lazy {
        intent.getParcelableExtra<User>("CYCLIST_USER_DATA") ?: User(
            id = 0,
            username = "",
            email = "",
            password = "",
            weight = 0.0,
            height = 0.0
        ).also { finish() }
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            super.onLocationResult(locationResult)
            if (!isCycling) return

            locationResult.locations.lastOrNull()?.let { location ->
                runOnUiThread {
                    handleNewLocation(location)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (isActivityRunning) {
            finish()
            return
        }
        isActivityRunning = true

        super.onCreate(savedInstanceState)
        binding = ActivityCyclingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        setupLocationClient()
        setupMap()
        setupButtonListeners()

        binding.saveButton.setOnClickListener {
            lifecycleScope.launch {
                saveCyclingData()
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun initializeUI() {
        binding.todayDateTv.text = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        resetStatsUI()
    }

    private fun setupLocationClient() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    private fun setupMap() {
        (supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment)?.getMapAsync(this)
            ?: run {
                Toast.makeText(this, "Map initialization failed", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun setupButtonListeners() {
        binding.startStopBtn.setOnClickListener { startStopTimer() }
        binding.resetButton.setOnClickListener { resetTimer() }
    }

    @SuppressLint("MissingPermission")
    private fun handleNewLocation(location: Location) {
        val newLocation = LatLng(location.latitude, location.longitude)

        if (startLocation == null) {
            startLocation = location
            addStartMarker(newLocation)
            centerCamera(newLocation)
        }

        lastLocation?.let { prevLocation ->
            totalDistance += prevLocation.distanceTo(location) / 1000
            updateCyclingStats()
        }

        locationList.add(newLocation)
        updateMapVisuals(newLocation)
        lastLocation = location
    }

    private fun addStartMarker(position: LatLng) {
        myMaps.addMarker(
            MarkerOptions().position(position)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                .title("Start Point")
        )
    }

    private fun centerCamera(position: LatLng) {
        myMaps.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 18f))
    }

    private fun updateMapVisuals(currentLocation: LatLng) {
        if (!::myMaps.isInitialized) return

        myMaps.clear()

        if (locationList.size > 1) {
            myMaps.addPolyline(
                PolylineOptions()
                    .addAll(locationList)
                    .color(TRAIL_COLOR)
                    .width(TRAIL_WIDTH)
                    .geodesic(true)
                    .jointType(JointType.ROUND)
            )
        }

        startLocation?.let {
            myMaps.addMarker(
                MarkerOptions()
                    .position(LatLng(it.latitude, it.longitude))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                    .title("Start")
            )
        }

        myMaps.addMarker(
            MarkerOptions()
                .position(currentLocation)
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.cycling))
                .title("You are here")
                .anchor(0.5f, 0.5f)
        )

        myMaps.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 18f))
    }

    override fun onMapReady(googleMap: GoogleMap) {
        myMaps = googleMap
        enableMyLocation()
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                myMaps.isMyLocationEnabled = true
                myMaps.uiSettings.isMyLocationButtonEnabled = true
                if (isCycling) startPreciseLocationUpdates()

                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        centerCamera(LatLng(it.latitude, it.longitude))
                    }
                }
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) -> {
                Toast.makeText(
                    this,
                    "Precise location access is required for accurate tracking",
                    Toast.LENGTH_LONG
                ).show()
                requestLocationPermission()
            }
            else -> {
                requestLocationPermission()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startPreciseLocationUpdates() {
        if (!isCycling || !isPermissionGranted()) return

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL
        ).apply {
            setMinUpdateIntervalMillis(FASTEST_UPDATE_INTERVAL)
            setMinUpdateDistanceMeters(MIN_DISPLACEMENT)
            setWaitForAccurateLocation(true)
        }.build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun isPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        }
    }

    private fun startStopTimer() {
        if (isCycling) stopTimer() else startTimer()
    }

    private fun startTimer() {
        if (isCycling) return

        isCycling = true
        binding.startStopBtn.text = "Stop"
        startPreciseLocationUpdates()

        timer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                elapsedTime++
                updateTimeDisplay()
                updateCyclingStats()
            }

            override fun onFinish() {}
        }.start()
    }

    private fun stopTimer() {
        if (!isCycling) return

        isCycling = false
        binding.startStopBtn.text = "Start"
        timer?.cancel()
        timer = null
        stopLocationUpdates()
    }

    private fun resetTimer() {
        stopTimer()
        resetTrackingData()
        resetStatsUI()
    }

    private fun resetTrackingData() {
        elapsedTime = 0
        totalDistance = 0.0
        startLocation = null
        lastLocation = null
        locationList.clear()
    }

    private fun resetStatsUI() {
        binding.timeTv.text = "00:00:00"
        binding.scaleTv.text = "0.00 km"
        binding.calorieTv.text = "0.00 cal"

        if (::myMaps.isInitialized) {
            myMaps.clear()
        }
    }

    private fun updateCyclingStats() {
        val timeHours = elapsedTime / 3600.0
        val currentSpeed = if (timeHours > 0) totalDistance / timeHours else 0.0

        val caloriesBurned = CyclingUtil.calculateCaloriesBurned_for_cycling(
            totalDistance * 1000,
            currentUser.weight,
            currentUser.height,
            currentSpeed
        )

        binding.scaleTv.text = "%.2f km".format(totalDistance)
        binding.calorieTv.text = "%.2f cal".format(caloriesBurned)
    }

    private fun updateTimeDisplay() {
        val hours = (elapsedTime / 3600).toInt()
        val minutes = ((elapsedTime % 3600) / 60).toInt()
        val seconds = (elapsedTime % 60).toInt()

        binding.timeTv.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private suspend fun saveCyclingData() {
        try {
            val currentSpeed = CyclingUtil.calculateSpeed(totalDistance, elapsedTime / 3600.0)
            val caloriesBurned = CyclingUtil.calculateCaloriesBurned_for_cycling(
                totalDistance * 1000,
                currentUser.weight,
                currentUser.height,
                currentSpeed
            )

            val durationMinutes = if (elapsedTime > 0) {
                maxOf(1, (elapsedTime / 60).toInt())
            } else {
                0
            }

            val response = RetrofitClient.create().saveActivityRecord(
                activityId = 3, // Cycling ID
                userId = currentUser.id,
                duration = durationMinutes,
                steps = 0,
                distance = totalDistance,
                caloriesBurned = caloriesBurned,
                recordDate = CyclingUtil.getCurrentDateTime()
            )

            when {
                response.equals("success", ignoreCase = true) -> {
                    Toast.makeText(this, "Activity saved successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                else -> {
                    Toast.makeText(this, "Save failed: $response", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (isCycling) {
            startPreciseLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }

    override fun onDestroy() {
        isActivityRunning = false
        timer?.cancel()
        stopLocationUpdates()
        super.onDestroy()
    }
}