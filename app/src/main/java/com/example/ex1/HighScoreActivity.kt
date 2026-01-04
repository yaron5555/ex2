package com.example.ex1

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.ex1.ui.ListFragment
import com.example.ex1.ui.MapFragment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HighScoreActivity : AppCompatActivity() {

    private lateinit var mapFragment: MapFragment
    private lateinit var listFragment: ListFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_high_score)

        mapFragment = MapFragment()
        listFragment = ListFragment()

        val score = intent.getIntExtra("KEY_SCORE", 0)
        val lat = intent.getDoubleExtra("KEY_LAT", 0.0)
        val lon = intent.getDoubleExtra("KEY_LON", 0.0)

        val bundle = Bundle()
        bundle.putInt("SCORE", score)
        bundle.putDouble("LAT", lat)
        bundle.putDouble("LON", lon)
        listFragment.arguments = bundle
        listFragment.itemClickedListener = { clickedLat, clickedLon ->
            mapFragment.zoomToLocation(clickedLat, clickedLon)
        }

        supportFragmentManager.beginTransaction()
            .add(R.id.main_FRAME_list, listFragment)
            .add(R.id.main_FRAME_map, mapFragment)
            .commit()

        val allScores = loadScores()

        if (score > 0) {
            allScores.add(0, Score("", score, lat, lon))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            mapFragment.zoomToAllMarkers(allScores)
        }, 1000)
    }

    private fun loadScores(): ArrayList<Score> {
        val sharedPreferences = getSharedPreferences("MyScores", MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPreferences.getString("SCORES_LIST", null)
        val type = object : TypeToken<ArrayList<Score>>() {}.type

        return if (json == null) {
            ArrayList()
        } else {
            gson.fromJson(json, type)
        }
    }
}