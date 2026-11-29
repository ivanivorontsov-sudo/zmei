package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.GameDifficulty
import com.example.data.GameRunEntity
import com.example.data.PlayerPreferences
import com.example.data.PlayerStatsSummary
import com.example.data.SnakeRepository
import com.example.game.Direction
import com.example.game.GameStatus
import com.example.game.SnakeEngine
import com.example.game.SnakeGameState
import com.example.game.TickEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HapticSignal {
    TURN,
    FOOD,
    BONUS,
    CRASH
}

class SnakeViewModel(
    private val repository: SnakeRepository
) : ViewModel() {

    private val _gameState = MutableStateFlow(SnakeEngine.createInitialState(GameDifficulty.CLASSIC))
    val gameState: StateFlow<SnakeGameState> = _gameState.asStateFlow()

    private val _hapticSignals = MutableSharedFlow<HapticSignal>(extraBufferCapacity = 8)
    val hapticSignals: SharedFlow<HapticSignal> = _hapticSignals.asSharedFlow()

    val preferences: StateFlow<PlayerPreferences> = repository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerPreferences()
    )

    val bestScore: StateFlow<Int> = repository.bestScore.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = 0
    )

    val topRuns: StateFlow<List<GameRunEntity>> = repository.topRuns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    val recentRuns: StateFlow<List<GameRunEntity>> = repository.recentRuns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    val statsSummary: StateFlow<PlayerStatsSummary> = repository.statsSummary.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerStatsSummary()
    )

    private var loopJob: Job? = null
    private var runStartTimeMs: Long = 0L
    private var accumulatedRunMs: Long = 0L

    init {
        viewModelScope.launch {
            val savedPrefs = repository.preferences.first()
            if (_gameState.value.status == GameStatus.READY) {
                _gameState.value = SnakeEngine.createInitialState(savedPrefs.lastDifficulty)
            }
        }
    }

    fun selectDifficulty(difficulty: GameDifficulty) {
        stopLoop()
        accumulatedRunMs = 0L
        runStartTimeMs = 0L
        _gameState.value = SnakeEngine.createInitialState(difficulty)
        viewModelScope.launch {
            repository.setLastDifficulty(difficulty)
        }
    }

    fun startOrResume() {
        val current = _gameState.value
        when (current.status) {
            GameStatus.READY -> {
                accumulatedRunMs = 0L
                runStartTimeMs = System.currentTimeMillis()
                _gameState.update { it.copy(status = GameStatus.RUNNING) }
                launchLoop()
            }

            GameStatus.PAUSED -> {
                runStartTimeMs = System.currentTimeMillis()
                _gameState.update { it.copy(status = GameStatus.RUNNING) }
                launchLoop()
            }

            GameStatus.GAME_OVER -> {
                restartGame(autoStart = true)
            }

            GameStatus.RUNNING -> Unit
        }
    }

    fun togglePause() {
        val current = _gameState.value
        when (current.status) {
            GameStatus.RUNNING -> pauseGame()
            GameStatus.PAUSED -> startOrResume()
            GameStatus.READY -> startOrResume()
            GameStatus.GAME_OVER -> restartGame(autoStart = true)
        }
    }

    fun pauseGame() {
        if (_gameState.value.status != GameStatus.RUNNING) return
        stopLoop()
        if (runStartTimeMs > 0L) {
            accumulatedRunMs += (System.currentTimeMillis() - runStartTimeMs).coerceAtLeast(0L)
            runStartTimeMs = 0L
        }
        _gameState.update { it.copy(status = GameStatus.PAUSED) }
    }

    fun restartGame(autoStart: Boolean = true) {
        stopLoop()
        accumulatedRunMs = 0L
        val difficulty = _gameState.value.difficulty
        val fresh = SnakeEngine.createInitialState(difficulty)
        if (autoStart) {
            runStartTimeMs = System.currentTimeMillis()
            _gameState.value = fresh.copy(status = GameStatus.RUNNING)
            launchLoop()
        } else {
            runStartTimeMs = 0L
            _gameState.value = fresh
        }
    }

    fun onDirectionInput(direction: Direction) {
        val current = _gameState.value
        if (current.status == GameStatus.READY) {
            // Instant start on first swipe/D-Pad press for fluid arcade feel
            val updated = SnakeEngine.enqueueDirection(
                current.copy(status = GameStatus.RUNNING),
                direction
            )
            accumulatedRunMs = 0L
            runStartTimeMs = System.currentTimeMillis()
            _gameState.value = updated
            emitHaptic(HapticSignal.TURN)
            launchLoop()
            return
        }
        if (current.status != GameStatus.RUNNING) return

        val updated = SnakeEngine.enqueueDirection(current, direction)
        if (updated !== current) {
            _gameState.value = updated
            emitHaptic(HapticSignal.TURN)
        }
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            repository.updatePlayerName(name)
        }
    }

    fun setShowDpad(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowDpad(enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllRuns()
        }
    }

    private fun launchLoop() {
        stopLoop()
        loopJob = viewModelScope.launch {
            while (_gameState.value.status == GameStatus.RUNNING) {
                val delayMs = _gameState.value.currentTickMs
                delay(delayMs)
                if (_gameState.value.status != GameStatus.RUNNING) break

                val outcome = SnakeEngine.step(_gameState.value)
                var nextState = outcome.state

                when (outcome.event) {
                    TickEvent.ATE_FOOD -> emitHaptic(HapticSignal.FOOD)
                    TickEvent.ATE_BONUS -> emitHaptic(HapticSignal.BONUS)
                    TickEvent.CRASHED -> emitHaptic(HapticSignal.CRASH)
                    TickEvent.NONE -> Unit
                }

                if (nextState.status == GameStatus.GAME_OVER) {
                    val previousBest = bestScore.value
                    val isNewRecord = nextState.score > 0 && nextState.score > previousBest
                    nextState = nextState.copy(isNewRecord = isNewRecord)
                    _gameState.value = nextState
                    persistCompletedRun(nextState)
                    break
                } else {
                    _gameState.value = nextState
                }
            }
        }
    }

    private fun persistCompletedRun(finalState: SnakeGameState) {
        val totalMs = accumulatedRunMs + if (runStartTimeMs > 0L) {
            (System.currentTimeMillis() - runStartTimeMs).coerceAtLeast(0L)
        } else {
            0L
        }
        runStartTimeMs = 0L
        accumulatedRunMs = 0L

        val durationSec = (totalMs / 1000L).toInt().coerceAtLeast(1)
        val playerName = preferences.value.playerName
        viewModelScope.launch {
            repository.recordRun(
                playerName = playerName,
                score = finalState.score,
                snakeLength = finalState.snake.size,
                foodEaten = finalState.foodEaten,
                difficulty = finalState.difficulty,
                durationSec = durationSec
            )
        }
    }

    private fun emitHaptic(signal: HapticSignal) {
        if (preferences.value.hapticsEnabled) {
            _hapticSignals.tryEmit(signal)
        }
    }

    private fun stopLoop() {
        loopJob?.cancel()
        loopJob = null
    }

    override fun onCleared() {
        stopLoop()
        super.onCleared()
    }

    companion object {
        fun provideFactory(repository: SnakeRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SnakeViewModel(repository) as T
                }
            }
    }
}
