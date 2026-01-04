package com.example.ex1

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_SWITCH_sensors: SwitchMaterial
    private lateinit var menu_SWITCH_fast: SwitchMaterial
    private lateinit var menu_BTN_start: MaterialButton

    private lateinit var menu_BTN_scores: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        findViews()
        initViews()
    }

    private fun findViews() {
        menu_SWITCH_sensors = findViewById(R.id.menu_SWITCH_sensors)
        menu_SWITCH_fast = findViewById(R.id.menu_SWITCH_fast)
        menu_BTN_start = findViewById(R.id.menu_BTN_start)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {
        menu_BTN_start.setOnClickListener {
            startGame()
        }

        menu_BTN_scores.setOnClickListener {
            val intent = Intent(this, HighScoreActivity::class.java)
            startActivity(intent)
        }
    }
    private fun startGame() {
        val intent = Intent(this, MainActivity::class.java)

        intent.putExtra("KEY_SENSOR", menu_SWITCH_sensors.isChecked)
        intent.putExtra("KEY_FAST", menu_SWITCH_fast.isChecked)

        startActivity(intent)
        finish()
    }
}