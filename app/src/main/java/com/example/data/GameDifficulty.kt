package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class GameDifficulty(
    val id: String,
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val baseTickMs: Long,
    val minTickMs: Long,
    val speedStepMs: Long,
    val pointsPerFood: Int,
    val bonusPoints: Int,
    val wrapWalls: Boolean
) {
    CLASSIC(
        id = "classic",
        labelRes = R.string.mode_classic,
        descriptionRes = R.string.mode_classic_desc,
        baseTickMs = 145L,
        minTickMs = 75L,
        speedStepMs = 2L,
        pointsPerFood = 10,
        bonusPoints = 50,
        wrapWalls = false
    ),
    TURBO(
        id = "turbo",
        labelRes = R.string.mode_turbo,
        descriptionRes = R.string.mode_turbo_desc,
        baseTickMs = 98L,
        minTickMs = 56L,
        speedStepMs = 2L,
        pointsPerFood = 20,
        bonusPoints = 100,
        wrapWalls = false
    ),
    ZEN(
        id = "zen",
        labelRes = R.string.mode_zen,
        descriptionRes = R.string.mode_zen_desc,
        baseTickMs = 155L,
        minTickMs = 105L,
        speedStepMs = 1L,
        pointsPerFood = 10,
        bonusPoints = 50,
        wrapWalls = true
    );

    companion object {
        fun fromId(raw: String?): GameDifficulty =
            entries.firstOrNull { it.id == raw } ?: CLASSIC
    }
}
