package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_runs")
data class GameRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val playerName: String,
    val score: Int,
    val snakeLength: Int,
    val foodEaten: Int,
    val difficulty: String,
    val durationSec: Int,
    val playedAtMillis: Long = System.currentTimeMillis()
)
