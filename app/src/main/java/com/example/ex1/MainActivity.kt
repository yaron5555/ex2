package com.example.ex1

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import kotlin.random.Random

class MainActivity : AppCompatActivity(), GameCallback {

    companion object {
        private const val DELAY = 30L
        private const val BASE_SPEED = 12f
        private const val HIGH_SPEED = 22f
        private const val OBJECT_GAP = 500f
        private const val TAG_COIN = "COIN"
        private const val AFEKA_LAT = 32.1151
        private const val AFEKA_LON = 34.8178
    }

    // Managers
    private lateinit var gameManager: GameManager

    // UI Views
    private lateinit var mouseView: AppCompatImageView
    private lateinit var scoreLabel: MaterialTextView
    private lateinit var heart1: AppCompatImageView
    private lateinit var heart2: AppCompatImageView
    private lateinit var heart3: AppCompatImageView
    private lateinit var btnLeft: MaterialButton
    private lateinit var btnRight: MaterialButton

    // Data Structures
    private val laneViews = ArrayList<View>()
    private val fallingObjects = ArrayList<AppCompatImageView>()

    // Logic Variables
    private var mouseLane = 2
    private val handler = Handler(Looper.getMainLooper())
    private var isGameRunning = false
    private var objectSpeed = BASE_SPEED

    // Sensors
    private lateinit var sensorManager: SensorManager
    private var accSensor: Sensor? = null
    private var isSensorMode = false
    private var lastSensorTimestamp: Long = 0

    // Location
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        SignalManager.init(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        gameManager = GameManager(this, 3)

        initViews()
        initSensors()

        isSensorMode = intent.getBooleanExtra("KEY_SENSOR", false)
        if (intent.getBooleanExtra("KEY_FAST", false)) {
            objectSpeed = HIGH_SPEED
        }

        updateControlsVisibility()

        btnLeft.setOnClickListener { moveLeft() }
        btnRight.setOnClickListener { moveRight() }

        mouseView.post {
            startGame()
        }
    }

    private fun initViews() {
        mouseView = findViewById(R.id.main_mouse)
        scoreLabel = findViewById(R.id.main_LBL_score)
        heart1 = findViewById(R.id.main_heart1)
        heart2 = findViewById(R.id.main_heart2)
        heart3 = findViewById(R.id.main_heart3)
        btnLeft = findViewById(R.id.main_b_l)
        btnRight = findViewById(R.id.main_b_r)

        laneViews.add(findViewById(R.id.lane_0))
        laneViews.add(findViewById(R.id.lane_1))
        laneViews.add(findViewById(R.id.lane_2))
        laneViews.add(findViewById(R.id.lane_3))
        laneViews.add(findViewById(R.id.lane_4))

        fallingObjects.add(findViewById(R.id.main_cat1))
        fallingObjects.add(findViewById(R.id.main_cat2))
        fallingObjects.add(findViewById(R.id.main_cat3))
        fallingObjects.add(findViewById(R.id.main_cat4))
        fallingObjects.add(findViewById(R.id.main_coin))

        findViewById<View>(R.id.main_coin).tag = TAG_COIN
    }

    private fun initSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    private fun startGame() {
        isGameRunning = true
        updateLivesUI(3)
        updateMousePosition()

        var startY = -OBJECT_GAP

        for (obj in fallingObjects) {
            obj.visibility = View.VISIBLE
            resetObjectPosition(obj)
            obj.y = startY
            startY -= OBJECT_GAP
        }

        handler.post(gameRunnable)
    }

    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!isGameRunning) return

            for (obj in fallingObjects) {
                obj.y += objectSpeed
                if (obj.y > findViewById<View>(R.id.main).height) {
                    resetObjectPosition(obj)
                }
            }

            gameManager.addScore(1)
            checkCollisions()
            handler.postDelayed(this, DELAY)
        }
    }

    private fun resetObjectPosition(view: View) {
        view.y = -200f

        var randomLane = Random.nextInt(5)
        var attempts = 0

        while (isLaneOccupied(randomLane, view) && attempts < 5) {
            randomLane = Random.nextInt(5)
            attempts++
        }

        val laneX = laneViews[randomLane].x
        val laneW = laneViews[randomLane].width
        view.x = laneX + (laneW / 2) - (view.width / 2)

        view.setTag(R.id.lane_0, randomLane)
    }

    private fun isLaneOccupied(lane: Int, currentView: View): Boolean {
        for (other in fallingObjects) {
            if (other == currentView) continue

            if (other.y < 300) {
                val otherLane = other.getTag(R.id.lane_0) as? Int
                if (otherLane == lane) {
                    return true
                }
            }
        }
        return false
    }

    private fun updateMousePosition() {
        val laneX = laneViews[mouseLane].x
        val laneW = laneViews[mouseLane].width
        mouseView.x = laneX + (laneW / 2) - (mouseView.width / 2)
    }

    private fun moveLeft() {
        if (mouseLane > 0) {
            mouseLane--
            updateMousePosition()
        }
    }

    private fun moveRight() {
        if (mouseLane < 4) {
            mouseLane++
            updateMousePosition()
        }
    }

    private fun checkCollisions() {
        val playerY = mouseView.y
        for (obj in fallingObjects) {
            val objLane = obj.getTag(R.id.lane_0) as? Int ?: continue

            if (gameManager.checkCollision(mouseLane, objLane, playerY, obj.y, obj.height)) {
                if (obj.tag == TAG_COIN) {
                    collectCoin(obj)
                } else {
                    handleCrash(obj)
                }
            }
        }
    }

    private fun collectCoin(view: View) {
        gameManager.addScore(100)
        SignalManager.getInstance().toast(getString(R.string.bonus))
        resetObjectPosition(view)
    }

    private fun handleCrash(view: View) {
        resetObjectPosition(view)
        SignalManager.getInstance().vibrate()
        SignalManager.getInstance().playSound(R.raw.cat, 2000)
        SignalManager.getInstance().toast(getString(R.string.crash))
        gameManager.reduceLife()
    }

    //Interface Implementations
    override fun onScoreUpdate(score: Int) {
        scoreLabel.text = "$score"
    }

    override fun onLifeLost(lives: Int) {
        updateLivesUI(lives)
    }

    override fun onGameOver() {
        isGameRunning = false
        handler.removeCallbacks(gameRunnable)
        SignalManager.getInstance().toast(getString(R.string.game_over))
        checkAndFetchLocation()
    }

    private fun updateLivesUI(lives: Int) {
        heart3.visibility = if (lives >= 1) View.VISIBLE else View.INVISIBLE
        heart2.visibility = if (lives >= 2) View.VISIBLE else View.INVISIBLE
        heart1.visibility = if (lives >= 3) View.VISIBLE else View.INVISIBLE
    }

    //Location Logic (Updated)
    private fun checkAndFetchLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    moveToHighScore(location.latitude, location.longitude)
                } else {
                    moveToHighScore(AFEKA_LAT, AFEKA_LON)
                }
            }
        } else {
            // Afeka
            moveToHighScore(AFEKA_LAT, AFEKA_LON)
        }
    }

    private fun moveToHighScore(lat: Double, lon: Double) {
        val intent = Intent(this, HighScoreActivity::class.java)
        intent.putExtra("KEY_SCORE", gameManager.score)
        intent.putExtra("KEY_LAT", lat)
        intent.putExtra("KEY_LON", lon)
        startActivity(intent)
        finish()
    }

    //Sensors
    private fun updateControlsVisibility() {
        val visibility = if (isSensorMode) View.INVISIBLE else View.VISIBLE
        btnLeft.visibility = visibility
        btnRight.visibility = visibility
    }

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            if (event == null || !isGameRunning) return
            val x = event.values[0]

            if (System.currentTimeMillis() - lastSensorTimestamp > 300) {
                if (x > 2.0) {
                    moveLeft()
                    lastSensorTimestamp = System.currentTimeMillis()
                } else if (x < -2.0) {
                    moveRight()
                    lastSensorTimestamp = System.currentTimeMillis()
                }
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    //Lifecycle
    override fun onPause() {
        super.onPause()
        isGameRunning = false
        handler.removeCallbacks(gameRunnable)
        if (isSensorMode) {
            sensorManager.unregisterListener(sensorEventListener)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!gameManager.isGameOver) {
            isGameRunning = true
            handler.post(gameRunnable)
            if (isSensorMode && accSensor != null) {
                sensorManager.registerListener(sensorEventListener, accSensor, SensorManager.SENSOR_DELAY_GAME)
            }
        }
    }
}