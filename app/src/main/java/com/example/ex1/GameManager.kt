package com.example.ex1

class GameManager(private val initialLives: Int = 3) {

    var lives: Int = initialLives
        private set

    val isGameOver: Boolean
        get() = lives <= 0

    fun reduceLife() {
        if (lives > 0) {
            lives--
        }
    }
}
