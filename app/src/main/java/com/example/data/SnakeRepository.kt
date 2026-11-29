package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class PlayerStatsSummary(
    val bestScore: Int = 0,
    val totalGames: Int = 0,
    val maxLength: Int = 3,
    val bestClassic: Int = 0,
    val bestTurbo: Int = 0,
    val bestZen: Int = 0
)

class SnakeRepository(
    private val gameRunDao: GameRunDao,
    private val preferencesRepository: PlayerPreferencesRepository
) {
    val preferences: Flow<PlayerPreferences> = preferencesRepository.preferencesFlow

    val topRuns: Flow<List<GameRunEntity>> = gameRunDao.observeTopRuns(25)

    val recentRuns: Flow<List<GameRunEntity>> = gameRunDao.observeRecentRuns(20)

    val bestScore: Flow<Int> = gameRunDao.observeBestScore().map { it ?: 0 }

    val statsSummary: Flow<PlayerStatsSummary> = combine(
        gameRunDao.observeBestScore(),
        gameRunDao.observeTotalGames(),
        gameRunDao.observeMaxLength(),
        gameRunDao.observeBestScoreByDifficulty(GameDifficulty.CLASSIC.id),
        gameRunDao.observeBestScoreByDifficulty(GameDifficulty.TURBO.id),
        gameRunDao.observeBestScoreByDifficulty(GameDifficulty.ZEN.id)
    ) { values ->
        PlayerStatsSummary(
            bestScore = (values[0] as Int?) ?: 0,
            totalGames = (values[1] as Int?) ?: 0,
            maxLength = (values[2] as Int?) ?: 3,
            bestClassic = (values[3] as Int?) ?: 0,
            bestTurbo = (values[4] as Int?) ?: 0,
            bestZen = (values[5] as Int?) ?: 0
        )
    }

    suspend fun recordRun(
        playerName: String,
        score: Int,
        snakeLength: Int,
        foodEaten: Int,
        difficulty: GameDifficulty,
        durationSec: Int
    ) {
        gameRunDao.insertRun(
            GameRunEntity(
                playerName = playerName.trim().ifBlank { PlayerPreferences.DEFAULT_PLAYER_NAME },
                score = score,
                snakeLength = snakeLength,
                foodEaten = foodEaten,
                difficulty = difficulty.id,
                durationSec = durationSec.coerceAtLeast(1)
            )
        )
    }

    suspend fun clearAllRuns() = gameRunDao.clearAllRuns()

    suspend fun updatePlayerName(name: String) = preferencesRepository.setPlayerName(name)

    suspend fun setShowDpad(enabled: Boolean) = preferencesRepository.setShowDpad(enabled)

    suspend fun setHapticsEnabled(enabled: Boolean) = preferencesRepository.setHapticsEnabled(enabled)

    suspend fun setLastDifficulty(difficulty: GameDifficulty) =
        preferencesRepository.setLastDifficulty(difficulty)
}
