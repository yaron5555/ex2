package com.example.ex1.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ex1.MenuActivity
import com.example.ex1.R
import com.example.ex1.Score
import com.example.ex1.ScoreAdapter
import com.example.ex1.callback_score
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textview.MaterialTextView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken



class ListFragment : Fragment() {

    private lateinit var list_LBL_title: MaterialTextView
    private lateinit var list_TIL_name: TextInputLayout
    private lateinit var list_EDT_name: TextInputEditText
    private lateinit var list_BTN_enter: MaterialButton
    private lateinit var list_LST_scores: RecyclerView
    private lateinit var list_BTN_back: MaterialButton

    private lateinit var scoreAdapter: ScoreAdapter
    private var scoreList: ArrayList<Score> = ArrayList()

    var itemClickedListener: ((Double, Double) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_list, container, false)

        findViews(view)
        initViews()

        return view
    }

    private fun findViews(view: View) {
        list_LBL_title = view.findViewById(R.id.list_LBL_title)
        list_TIL_name = view.findViewById(R.id.list_TIL_name)
        list_EDT_name = view.findViewById(R.id.list_EDT_name)
        list_BTN_enter = view.findViewById(R.id.list_BTN_enter)
        list_LST_scores = view.findViewById(R.id.list_LST_scores)
        list_BTN_back = view.findViewById(R.id.list_BTN_back)
    }

    private fun initViews() {
        scoreList = loadScores()
        scoreList.sortByDescending { it.score }

        val currentScore = arguments?.getInt("SCORE", 0) ?: 0
        val currentLat = arguments?.getDouble("LAT", 0.0) ?: 0.0
        val currentLon = arguments?.getDouble("LON", 0.0) ?: 0.0

        if (currentScore == 0) {
            list_TIL_name.visibility = View.GONE
            list_BTN_enter.visibility = View.GONE
            list_LBL_title.text = "High Scores"
        } else {
            list_TIL_name.visibility = View.VISIBLE
            list_BTN_enter.visibility = View.VISIBLE
            list_LBL_title.text = "Your Score: $currentScore"
        }

        scoreAdapter = ScoreAdapter(scoreList, object : callback_score {
            override fun highScoreItemClicked(lat: Double, lon: Double) {
                itemClickedListener?.invoke(lat, lon)
            }
        })

        list_LST_scores.layoutManager = LinearLayoutManager(requireContext())
        list_LST_scores.adapter = scoreAdapter

        list_BTN_enter.setOnClickListener {
            val name = list_EDT_name.text.toString()
            if (name.isNotEmpty()) {
                addScore(name, currentScore, currentLat, currentLon)
            }
        }
//Back to menu
        list_BTN_back.setOnClickListener {
            val intent = android.content.Intent(requireContext(), MenuActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }
    private fun addScore(name: String, score: Int, lat: Double, lon: Double) {
        val newScore = Score(name, score, lat, lon)
        scoreList.add(newScore)
        //Sort the list
        scoreList.sortByDescending { it.score }
        //Top 10
         if (scoreList.size > 10) scoreList.removeAt(scoreList.size - 1)

        scoreAdapter.notifyDataSetChanged()
        saveScores(scoreList)

        list_TIL_name.visibility = View.GONE
        list_BTN_enter.visibility = View.GONE
        list_LBL_title.text = "High Scores"
    }
    private fun loadScores(): ArrayList<Score> {
        val sharedPreferences = requireContext().getSharedPreferences("MyScores", AppCompatActivity.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPreferences.getString("SCORES_LIST", null)
        val type = object : TypeToken<ArrayList<Score>>() {}.type
        return if (json == null) ArrayList() else gson.fromJson(json, type)
    }

    private fun saveScores(scores: ArrayList<Score>) {
        val sharedPreferences = requireContext().getSharedPreferences("MyScores", AppCompatActivity.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        val gson = Gson()
        val json = gson.toJson(scores)
        editor.putString("SCORES_LIST", json)
        editor.apply()
    }
}