package com.thecourt.game.data.repository

data class GameSettings(
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val brightness: Float = 0.75f,
    val graphics: String = "متوازن",
    val accessibility: Boolean = false,
    val notifications: Boolean = false,
    val darkMode: Boolean = true,
    val materialYou: Boolean = true
)
