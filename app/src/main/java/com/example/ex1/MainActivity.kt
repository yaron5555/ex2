package com.example.ex1

import android.content.Context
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
import com.google.android.material.button.MaterialButton
import kotlin.random.Random

class MainActivity : AppCompatActivity() {


    private lateinit var mouseView: AppCompatImageView
    private lateinit var cat1View: AppCompatImageView
    private lateinit var cat2View: AppCompatImageView
    private lateinit var heart1: AppCompatImageView
    private lateinit var heart2: AppCompatImageView
    private lateinit var heart3: AppCompatImageView
    private lateinit var btnLeft: MaterialButton
    private lateinit var btnRight: MaterialButton
    private lateinit var mainLayout: RelativeLayout


    private val gameManager = GameManager(initialLives = 3)

    private val handler = Handler(Looper.getMainLooper())
    private var screenHeight = 0
    private var mouseLane = 1


    private var cat1Lane = 1
    private var cat2Lane = 1

    private var marginPixels = 0
    private var catSpeed = 15
    private var isGameRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()

        val density = resources.displayMetrics.density
        marginPixels = (25 * density).toInt()

        mainLayout.post {
            screenHeight = mainLayout.height
            startGame()
        }

        btnLeft.setOnClickListener {
            if (mouseLane > 0) {
                mouseLane--
                updateMousePosition()
            }
        }

        btnRight.setOnClickListener {
            if (mouseLane < 2) {
                mouseLane++
                updateMousePosition()
            }
        }
    }

    private fun initViews() {
        mainLayout = findViewById(R.id.main)
        mouseView = findViewById(R.id.main_mouse)
        cat1View = findViewById(R.id.main_cat1)
        cat2View = findViewById(R.id.main_cat2)
        heart1 = findViewById(R.id.main_heart1)
        heart2 = findViewById(R.id.main_heart2)
        heart3 = findViewById(R.id.main_heart3)
        btnLeft = findViewById(R.id.main_b_l)
        btnRight = findViewById(R.id.main_b_r)
    }

    private fun updateMousePosition() {
        val params = mouseView.layoutParams as RelativeLayout.LayoutParams
        params.removeRule(RelativeLayout.ALIGN_PARENT_START)
        params.removeRule(RelativeLayout.ALIGN_PARENT_END)
        params.removeRule(RelativeLayout.CENTER_HORIZONTAL)
        params.marginStart = 0
        params.marginEnd = 0

        when (mouseLane) {
            0 -> {
                params.addRule(RelativeLayout.ALIGN_PARENT_START)
                params.marginStart = marginPixels
            }
            1 -> params.addRule(RelativeLayout.CENTER_HORIZONTAL)
            2 -> {
                params.addRule(RelativeLayout.ALIGN_PARENT_END)
                params.marginEnd = marginPixels
            }
        }
        mouseView.layoutParams = params
    }

    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!isGameRunning) return

            moveCatDown(cat1View, 1)
            moveCatDown(cat2View, 2)

            checkCollisions()

            handler.postDelayed(this, 20)
        }
    }

    private fun moveCatDown(cat: View, catNumber: Int) {
        val params = cat.layoutParams as RelativeLayout.LayoutParams
        params.topMargin += catSpeed

        if (params.topMargin > screenHeight) {
            resetCatPosition(cat, params, catNumber)
        } else {
            cat.layoutParams = params
        }
    }

    private fun resetCatPosition(cat: View, params: RelativeLayout.LayoutParams, catNumber: Int) {
        params.topMargin = -300

        params.removeRule(RelativeLayout.ALIGN_PARENT_START)
        params.removeRule(RelativeLayout.ALIGN_PARENT_END)
        params.removeRule(RelativeLayout.CENTER_HORIZONTAL)
        params.marginStart = 0
        params.marginEnd = 0

        val randomLane = Random.nextInt(3)

        if (catNumber == 1) {
            cat1Lane = randomLane
        } else {
            cat2Lane = randomLane
        }

        when (randomLane) {
            0 -> {
                params.addRule(RelativeLayout.ALIGN_PARENT_START)
                params.marginStart = marginPixels
            }
            1 -> params.addRule(RelativeLayout.CENTER_HORIZONTAL)
            2 -> {
                params.addRule(RelativeLayout.ALIGN_PARENT_END)
                params.marginEnd = marginPixels
            }
        }

        cat.layoutParams = params
    }

    private fun checkCollisions() {
        val collisionThreshold = screenHeight - 250

        val params1 = cat1View.layoutParams as RelativeLayout.LayoutParams
        if (cat1Lane == mouseLane && params1.topMargin > collisionThreshold) {
            handleCrash(cat1View, 1)
        }

        val params2 = cat2View.layoutParams as RelativeLayout.LayoutParams
        if (cat2Lane == mouseLane && params2.topMargin > collisionThreshold) {
            handleCrash(cat2View, 2)
        }
    }

    private fun handleCrash(cat: View, catNumber: Int) {
        val params = cat.layoutParams as RelativeLayout.LayoutParams
        resetCatPosition(cat, params, catNumber)


        gameManager.reduceLife()
        updateLivesUI()
        vibrateLogic()


        if (gameManager.isGameOver) {
            gameOver()
        } else {
            Toast.makeText(this, "Crash", Toast.LENGTH_SHORT).show()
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
        val lives = gameManager.lives
        if (lives < 3) heart3.visibility = View.INVISIBLE
        if (lives < 2) heart2.visibility = View.INVISIBLE
        if (lives < 1) heart1.visibility = View.INVISIBLE
    }

    private fun startGame() {
        isGameRunning = true
        heart1.visibility = View.VISIBLE
        heart2.visibility = View.VISIBLE
        heart3.visibility = View.VISIBLE

        mouseLane = 1
        updateMousePosition()

        val params1 = cat1View.layoutParams as RelativeLayout.LayoutParams
        resetCatPosition(cat1View, params1, 1)

        val params2 = cat2View.layoutParams as RelativeLayout.LayoutParams
        resetCatPosition(cat2View, params2, 2)
        params2.topMargin = -1000
        cat2View.layoutParams = params2

        handler.post(gameRunnable)
    }

    private fun gameOver() {
        isGameRunning = false
        Toast.makeText(this, "Game Over", Toast.LENGTH_LONG).show()
    }
}