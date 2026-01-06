package com.example.ex1

class GameManager(private val callback: GameCallback, private val initialLives: Int = 3) {

    var lives: Int = initialLives
        private set

    var score: Int = 0
        private set

    val isGameOver: Boolean
        get() = lives <= 0

    fun reduceLife() {
        if (lives > 0) {
            lives--
            callback.onLifeLost(lives)
            if (lives <= 0) {
                callback.onGameOver()
            }
        }
    }

    fun addScore(points: Int) {
        score += points
        callback.onScoreUpdate(score)
    }

    fun checkCollision(
        playerLane: Int,
        objectLane: Int,
        playerY: Float,
        objectY: Float,
        objectHeight: Int
    ): Boolean {
        val collisionThreshold = 50
        return (playerLane == objectLane && objectY > playerY - objectHeight + collisionThreshold)
    }
}