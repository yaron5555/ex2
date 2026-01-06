package com.example.ex1

interface GameCallback {
    fun onGameOver()
    fun onScoreUpdate(score: Int)
    fun onLifeLost(lives: Int)
}