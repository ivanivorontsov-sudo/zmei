package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameRunDao {
    @Query("SELECT * FROM game_runs ORDER BY score DESC, playedAtMillis DESC LIMIT :limit")
    fun observeTopRuns(limit: Int = 25): Flow<List<GameRunEntity>>

    @Query("SELECT * FROM game_runs ORDER BY playedAtMillis DESC LIMIT :limit")
    fun observeRecentRuns(limit: Int = 20): Flow<List<GameRunEntity>>

    @Query("SELECT MAX(score) FROM game_runs")
    fun observeBestScore(): Flow<Int?>

    @Query("SELECT MAX(score) FROM game_runs WHERE difficulty = :difficulty")
    fun observeBestScoreByDifficulty(difficulty: String): Flow<Int?>

    @Query("SELECT COUNT(*) FROM game_runs")
    fun observeTotalGames(): Flow<Int>

    @Query("SELECT MAX(snakeLength) FROM game_runs")
    fun observeMaxLength(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: GameRunEntity)

    @Query("DELETE FROM game_runs")
    suspend fun clearAllRuns()
}
