package com.example

import com.example.data.GameDifficulty
import com.example.game.Direction
import com.example.game.GameStatus
import com.example.game.GridPoint
import com.example.game.SnakeEngine
import com.example.game.SnakeGameState
import com.example.game.TickEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeEngineTest {

    @Test
    fun `prevents immediate 180 degree reverse and allows buffered 2-step turn`() {
        val state = SnakeEngine.createInitialState(GameDifficulty.CLASSIC, Random(42))
            .copy(status = GameStatus.RUNNING)

        // Direct reverse RIGHT -> LEFT must be ignored
        val reversed = SnakeEngine.enqueueDirection(state, Direction.LEFT)
        assertTrue(reversed.queuedDirections.isEmpty())

        // Rapid double turn UP then LEFT must queue cleanly
        val afterUp = SnakeEngine.enqueueDirection(state, Direction.UP)
        val afterLeft = SnakeEngine.enqueueDirection(afterUp, Direction.LEFT)
        assertEquals(listOf(Direction.UP, Direction.LEFT), afterLeft.queuedDirections)
    }

    @Test
    fun `eating food grows snake and increments score`() {
        val state = SnakeGameState(
            snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(6, 5),
            difficulty = GameDifficulty.TURBO,
            status = GameStatus.RUNNING
        )

        val outcome = SnakeEngine.step(state, Random(7))
        assertEquals(TickEvent.ATE_FOOD, outcome.event)
        assertEquals(4, outcome.state.snake.size)
        assertEquals(GridPoint(6, 5), outcome.state.snake.first())
        assertEquals(GameDifficulty.TURBO.pointsPerFood, outcome.state.score)
        assertEquals(1, outcome.state.foodEaten)
    }

    @Test
    fun `classic mode crashes on wall while zen mode wraps around`() {
        val edgeClassic = SnakeGameState(
            snake = listOf(GridPoint(19, 10), GridPoint(18, 10), GridPoint(17, 10)),
            direction = Direction.RIGHT,
            food = GridPoint(2, 2),
            difficulty = GameDifficulty.CLASSIC,
            status = GameStatus.RUNNING
        )
        val classicOutcome = SnakeEngine.step(edgeClassic, Random(1))
        assertEquals(TickEvent.CRASHED, classicOutcome.event)
        assertEquals(GameStatus.GAME_OVER, classicOutcome.state.status)

        val edgeZen = edgeClassic.copy(difficulty = GameDifficulty.ZEN)
        val zenOutcome = SnakeEngine.step(edgeZen, Random(1))
        assertEquals(GameStatus.RUNNING, zenOutcome.state.status)
        assertEquals(GridPoint(0, 10), zenOutcome.state.snake.first())
    }
}
