package com.example.ex1

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // GameManager
    private lateinit var gameManager: GameManager

    // Game view
    private lateinit var mouseView: AppCompatImageView
    private lateinit var cat1View: AppCompatImageView
    private lateinit var cat2View: AppCompatImageView
    private lateinit var cat3View: AppCompatImageView
    private lateinit var cat4View: AppCompatImageView

    private lateinit var coinView: AppCompatImageView
    private lateinit var heart1: AppCompatImageView
    private lateinit var heart2: AppCompatImageView
    private lateinit var heart3: AppCompatImageView
    private lateinit var btnLeft: MaterialButton
    private lateinit var btnRight: MaterialButton
    private lateinit var scoreLabel: MaterialTextView
    private lateinit var mainLayout: RelativeLayout

    // Game logic
    private var isGameRunning = false
    private var score = 0

    // Movement and layout
    private var screenHeight = 0
    private var screenWidth = 0
    private var laneWidth = 0f
    private var mouseLane = 2 // Center lane (0-4)
    private val laneCount = 5

    // Loops
    private val handler = Handler(Looper.getMainLooper())
    private var catSpeed = 15
    private var baseSpeed = 15
    private val frameDelay = 20L

    // Sensors
    private lateinit var sensorManager: SensorManager
    private var accSensor: Sensor? = null
    private var isSensorMode = false
    private var lastSensorTimestamp: Long = 0

    // Sound
    private var crashPlayer: MediaPlayer? = null

    // Location
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        initViews()
        initSensors()
        initSound()

        isSensorMode = intent.getBooleanExtra("KEY_SENSOR", false)
        val isFast = intent.getBooleanExtra("KEY_FAST", false)
        if (isFast) {
            baseSpeed = 25
            catSpeed = 25
        }

        updateControlsVisibility()

        mainLayout.post {
            screenHeight = mainLayout.height
            screenWidth = mainLayout.width
            laneWidth = screenWidth / laneCount.toFloat()
            startGame()
        }

        btnLeft.setOnClickListener { moveLeft() }
        btnRight.setOnClickListener { moveRight() }
    }

    private fun initViews() {
        mainLayout = findViewById(R.id.main)
        mouseView = findViewById(R.id.main_mouse)
        cat1View = findViewById(R.id.main_cat1)
        cat2View = findViewById(R.id.main_cat2)
        cat3View = findViewById(R.id.main_cat3)
        cat4View = findViewById(R.id.main_cat4)

        coinView = findViewById(R.id.main_coin)
        heart1 = findViewById(R.id.main_heart1)
        heart2 = findViewById(R.id.main_heart2)
        heart3 = findViewById(R.id.main_heart3)
        btnLeft = findViewById(R.id.main_b_l)
        btnRight = findViewById(R.id.main_b_r)
        scoreLabel = findViewById(R.id.main_LBL_score)
    }

    private fun initSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    private fun initSound() {
        crashPlayer = MediaPlayer.create(this, R.raw.cat)
    }

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            if (event == null || !isGameRunning) return

            val x = event.values[0]
            val y = event.values[1]

            if (System.currentTimeMillis() - lastSensorTimestamp > 300) {
                if (x > 3.0) {
                    moveLeft()
                    lastSensorTimestamp = System.currentTimeMillis()
                } else if (x < -3.0) {
                    moveRight()
                    lastSensorTimestamp = System.currentTimeMillis()
                }
            }

            // Logic for speed
            if (y < 4.0) {
                catSpeed = (baseSpeed * 2)
            } else if (y > 7.5) {
                catSpeed = (baseSpeed / 2)
                if (catSpeed < 5) catSpeed = 5
            } else {
                catSpeed = baseSpeed
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun updateControlsVisibility() {
        if (isSensorMode) {
            btnLeft.visibility = View.INVISIBLE
            btnRight.visibility = View.INVISIBLE
        } else {
            btnLeft.visibility = View.VISIBLE
            btnRight.visibility = View.VISIBLE
        }
    }

    private fun moveLeft() {
        if (mouseLane > 0) {
            mouseLane--
            updateMousePosition()
        }
    }

    private fun moveRight() {
        if (mouseLane < laneCount - 1) {
            mouseLane++
            updateMousePosition()
        }
    }

    private fun updateMousePosition() {
        val targetX = (mouseLane * laneWidth) + (laneWidth / 2) - (mouseView.width / 2)
        mouseView.x = targetX
    }

    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!isGameRunning) return

            moveObjectDown(cat1View)
            moveObjectDown(cat2View)
            moveObjectDown(cat3View)
            moveObjectDown(cat4View)
            moveObjectDown(coinView)

            score += 1
            updateScoreUI()
            checkCollisions()

            handler.postDelayed(this, frameDelay)
        }
    }

    private fun moveObjectDown(view: View) {
        view.y += catSpeed
        if (view.y > screenHeight) {
            resetObjectPosition(view)
        }
    }

    private fun resetObjectPosition(view: View) {
        view.y = -300f

        val allObjects = listOf(cat1View, cat2View, cat3View, cat4View, coinView)
        val occupiedLanes = mutableListOf<Int>()

        for (obj in allObjects) {
            if (obj != view && obj.y < 150) {
                val lane = obj.tag as? Int
                if (lane != null) occupiedLanes.add(lane)
            }
        }

        var randomLane = Random.nextInt(laneCount)
        var attempts = 0
        while (occupiedLanes.contains(randomLane) && attempts < 10) {
            randomLane = Random.nextInt(laneCount)
            attempts++
        }

        val targetX = (randomLane * laneWidth) + (laneWidth / 2) - (view.width / 2)
        view.x = targetX
        view.tag = randomLane
    }

    private fun checkCollisions() {
        val mouseRectY = screenHeight - mouseView.height - 80

        checkObjectCollision(cat1View, isGood = false, mouseRectY)
        checkObjectCollision(cat2View, isGood = false, mouseRectY)
        checkObjectCollision(cat3View, isGood = false, mouseRectY)
        checkObjectCollision(cat4View, isGood = false, mouseRectY)
        checkObjectCollision(coinView, isGood = true, mouseRectY)
    }

    private fun checkObjectCollision(view: View, isGood: Boolean, mouseRectY: Int) {
        val objectLane = view.tag as? Int ?: return

        if (view.y + view.height > mouseRectY && view.y < mouseRectY + mouseView.height) {
            if (objectLane == mouseLane) {
                if (isGood) {
                    collectCoin(view)
                } else {
                    handleCrash(view)
                }
            }
        }
    }

    private fun collectCoin(view: View) {
        score += 100
        updateScoreUI()
        resetObjectPosition(view)
        Toast.makeText(this, "+100 Bonus!", Toast.LENGTH_SHORT).show()
    }

    private fun handleCrash(view: View) {
        resetObjectPosition(view)

        if (crashPlayer != null) {
            if (crashPlayer!!.isPlaying) {
                crashPlayer!!.pause()
            }
            crashPlayer!!.seekTo(2000)
            crashPlayer!!.start()
        }

        gameManager.reduceLife()
        updateLivesUI()
        vibrateLogic()

        if (gameManager.isGameOver) {
            Toast.makeText(this, "GAME OVER!", Toast.LENGTH_SHORT).show()
            gameOver()
        } else {
            Toast.makeText(this, "CRASH!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun vibrateLogic() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(500)
            }
        }
    }

    private fun updateLivesUI() {
        val currentLives = gameManager.lives
        if (currentLives < 3) heart1.visibility = View.INVISIBLE
        if (currentLives < 2) heart2.visibility = View.INVISIBLE
        if (currentLives < 1) heart3.visibility = View.INVISIBLE
    }

    private fun updateScoreUI() {
        scoreLabel.text = "$score"
    }

    private fun startGame() {
        gameManager = GameManager(initialLives = 3)

        isGameRunning = true
        heart1.visibility = View.VISIBLE
        heart2.visibility = View.VISIBLE
        heart3.visibility = View.VISIBLE
        score = 0

        updateLivesUI()

        mouseLane = 2
        updateMousePosition()

        resetObjectPosition(cat1View)
        resetObjectPosition(cat2View)
        resetObjectPosition(cat3View)
        resetObjectPosition(cat4View)
        resetObjectPosition(coinView)

        cat1View.y = -300f
        cat2View.y = -800f
        cat3View.y = -1300f
        cat4View.y = -1800f
        coinView.y = -2200f

        if (isSensorMode && accSensor != null) {
            sensorManager.registerListener(sensorEventListener, accSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        handler.post(gameRunnable)
    }

    private fun gameOver() {
        isGameRunning = false
        if (isSensorMode) {
            sensorManager.unregisterListener(sensorEventListener)
        }

        crashPlayer?.release()
        crashPlayer = null

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            moveToHighScore(32.1133, 34.8180)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                moveToHighScore(location.latitude, location.longitude)
            } else {

                moveToHighScore(32.1133, 34.8180)
            }
        }
    }

    private fun moveToHighScore(lat: Double, lon: Double) {
        val intent = Intent(this, HighScoreActivity::class.java)
        intent.putExtra("KEY_SCORE", score)
        intent.putExtra("KEY_LAT", lat)
        intent.putExtra("KEY_LON", lon)
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (isGameRunning && isSensorMode && accSensor != null) {
            sensorManager.registerListener(sensorEventListener, accSensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        if (isSensorMode) {
            sensorManager.unregisterListener(sensorEventListener)
        }
        isGameRunning = false
        handler.removeCallbacks(gameRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        crashPlayer?.release()
    }
}