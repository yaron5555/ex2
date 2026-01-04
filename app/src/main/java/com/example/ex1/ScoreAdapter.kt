package com.example.ex1


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textview.MaterialTextView


class ScoreAdapter(
    private val scores: ArrayList<Score>,
    private val callback: callback_score
) : RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder>() {

    class ScoreViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val lblName: MaterialTextView = view.findViewById(R.id.score_LBL_name)
        val lblScore: MaterialTextView = view.findViewById(R.id.score_LBL_score)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val score = scores[position]
        holder.lblName.text = score.name
        holder.lblScore.text = score.score.toString()

        holder.itemView.setOnClickListener {
            callback.highScoreItemClicked(score.lat, score.lon)
        }
    }

    override fun getItemCount(): Int {
        return scores.size
    }
}