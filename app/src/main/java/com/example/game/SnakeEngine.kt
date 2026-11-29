package com.example.game

import com.example.data.GameDifficulty
import kotlin.random.Random

data class GridPoint(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: Direction): Boolean =
        (this == UP && other == DOWN) ||
            (this == DOWN && other == UP) ||
            (this == LEFT && other == RIGHT) ||
            (this == RIGHT && other == LEFT)
}

enum class GameStatus {
    READY,
    RUNNING,
    PAUSED,
    GAME_OVER
}

enum class TickEvent {
    NONE,
    ATE_FOOD,
    ATE_BONUS,
    CRASHED
}

data class BonusOrb(
    val position: GridPoint,
    val ticksRemaining: Int,
    val maxTicks: Int = BONUS_DURATION_TICKS
) {
    val progress: Float
        get() = (ticksRemaining.toFloat() / maxTicks.toFloat()).coerceIn(0f, 1f)

    companion object {
        const val BONUS_DURATION_TICKS = 42
    }
}

data class BurstEffect(
    val position: GridPoint,
    val isBonus: Boolean,
    val id: Long
)

data class SnakeGameState(
    val gridSize: Int = GRID_SIZE,
    val snake: List<GridPoint> = initialSnake(),
    val direction: Direction = Direction.RIGHT,
    val queuedDirections: List<Direction> = emptyList(),
    val food: GridPoint = GridPoint(14, 10),
    val bonusOrb: BonusOrb? = null,
    val score: Int = 0,
    val foodEaten: Int = 0,
    val difficulty: GameDifficulty = GameDifficulty.CLASSIC,
    val status: GameStatus = GameStatus.READY,
    val isNewRecord: Boolean = false,
    val lastBurst: BurstEffect? = null,
    val tickCount: Long = 0L
) {
    val currentTickMs: Long
        get() = (difficulty.baseTickMs - foodEaten * difficulty.speedStepMs)
            .coerceAtLeast(difficulty.minTickMs)

    companion object {
        const val GRID_SIZE = 20

        fun initialSnake(): List<GridPoint> = listOf(
            GridPoint(10, 10),
            GridPoint(9, 10),
            GridPoint(8, 10)
        )
    }
}

data class StepOutcome(
    val state: SnakeGameState,
    val event: TickEvent
)

object SnakeEngine {

    fun createInitialState(
        difficulty: GameDifficulty,
        random: Random = Random.Default
    ): SnakeGameState {
        val snake = SnakeGameState.initialSnake()
        val food = spawnEmptyCell(
            gridSize = SnakeGameState.GRID_SIZE,
            occupied = snake.toSet(),
            random = random
        ) ?: GridPoint(14, 10)
        return SnakeGameState(
            snake = snake,
            direction = Direction.RIGHT,
            queuedDirections = emptyList(),
            food = food,
            bonusOrb = null,
            score = 0,
            foodEaten = 0,
            difficulty = difficulty,
            status = GameStatus.READY,
            isNewRecord = false,
            lastBurst = null,
            tickCount = 0L
        )
    }

    fun enqueueDirection(state: SnakeGameState, requested: Direction): SnakeGameState {
        val queue = state.queuedDirections
        if (queue.size >= 2) return state
        val referenceDir = queue.lastOrNull() ?: state.direction
        if (requested == referenceDir || requested.isOpposite(referenceDir)) {
            return state
        }
        return state.copy(queuedDirections = queue + requested)
    }

    fun step(
        state: SnakeGameState,
        random: Random = Random.Default
    ): StepOutcome {
        if (state.status != GameStatus.RUNNING) {
            return StepOutcome(state, TickEvent.NONE)
        }

        val nextDirection = state.queuedDirections.firstOrNull() ?: state.direction
        val remainingQueue = if (state.queuedDirections.isNotEmpty()) {
            state.queuedDirections.drop(1)
        } else {
            emptyList()
        }

        val head = state.snake.first()
        var nextX = head.x + nextDirection.dx
        var nextY = head.y + nextDirection.dy

        if (state.difficulty.wrapWalls) {
            nextX = (nextX + state.gridSize) % state.gridSize
            nextY = (nextY + state.gridSize) % state.gridSize
        } else if (nextX !in 0 until state.gridSize || nextY !in 0 until state.gridSize) {
            return StepOutcome(
                state = state.copy(
                    direction = nextDirection,
                    queuedDirections = emptyList(),
                    status = GameStatus.GAME_OVER
                ),
                event = TickEvent.CRASHED
            )
        }

        val newHead = GridPoint(nextX, nextY)
        val ateFood = newHead == state.food
        val ateBonus = state.bonusOrb?.position == newHead

        // Tail vacates its cell unless the snake grows this tick
        val collisionBody = if (ateFood) state.snake else state.snake.dropLast(1)
        if (newHead in collisionBody) {
            return StepOutcome(
                state = state.copy(
                    direction = nextDirection,
                    queuedDirections = emptyList(),
                    status = GameStatus.GAME_OVER
                ),
                event = TickEvent.CRASHED
            )
        }

        val grownSnake = if (ateFood) {
            listOf(newHead) + state.snake
        } else {
            listOf(newHead) + state.snake.dropLast(1)
        }

        val nextTickCount = state.tickCount + 1L
        var nextFood = state.food
        var nextFoodEaten = state.foodEaten
        var nextScore = state.score
        var nextBonus = state.bonusOrb?.let { orb ->
            if (ateBonus) {
                null
            } else {
                val left = orb.ticksRemaining - 1
                if (left > 0) orb.copy(ticksRemaining = left) else null
            }
        }
        var burst = state.lastBurst
        var tickEvent = TickEvent.NONE

        if (ateBonus) {
            nextScore += state.difficulty.bonusPoints
            burst = BurstEffect(position = newHead, isBonus = true, id = nextTickCount)
            tickEvent = TickEvent.ATE_BONUS
        }

        if (ateFood) {
            nextFoodEaten += 1
            nextScore += state.difficulty.pointsPerFood
            burst = BurstEffect(position = newHead, isBonus = false, id = nextTickCount)
            tickEvent = TickEvent.ATE_FOOD

            val occupied = buildSet {
                addAll(grownSnake)
                nextBonus?.let { add(it.position) }
            }
            val spawnedFood = spawnEmptyCell(state.gridSize, occupied, random)
            if (spawnedFood == null) {
                // Board filled completely — glorious finish!
                return StepOutcome(
                    state = state.copy(
                        snake = grownSnake,
                        direction = nextDirection,
                        queuedDirections = emptyList(),
                        score = nextScore,
                        foodEaten = nextFoodEaten,
                        bonusOrb = null,
                        status = GameStatus.GAME_OVER,
                        lastBurst = burst,
                        tickCount = nextTickCount
                    ),
                    event = TickEvent.ATE_BONUS
                )
            }
            nextFood = spawnedFood

            // Spawn timed bonus orb every 5th apple if not already active
            if (nextFoodEaten % 5 == 0 && nextBonus == null) {
                val bonusOccupied = occupied + nextFood
                val bonusPos = spawnEmptyCell(state.gridSize, bonusOccupied, random)
                if (bonusPos != null) {
                    nextBonus = BonusOrb(
                        position = bonusPos,
                        ticksRemaining = BonusOrb.BONUS_DURATION_TICKS
                    )
                }
            }
        }

        return StepOutcome(
            state = state.copy(
                snake = grownSnake,
                direction = nextDirection,
                queuedDirections = remainingQueue,
                food = nextFood,
                bonusOrb = nextBonus,
                score = nextScore,
                foodEaten = nextFoodEaten,
                lastBurst = burst,
                tickCount = nextTickCount
            ),
            event = tickEvent
        )
    }

    private fun spawnEmptyCell(
        gridSize: Int,
        occupied: Set<GridPoint>,
        random: Random
    ): GridPoint? {
        val totalCells = gridSize * gridSize
        if (occupied.size >= totalCells) return null

        // Fast rejection sampling when board has plenty of open cells
        if (occupied.size < totalCells * 3 / 4) {
            repeat(40) {
                val candidate = GridPoint(random.nextInt(gridSize), random.nextInt(gridSize))
                if (candidate !in occupied) return candidate
            }
        }

        val free = ArrayList<GridPoint>(totalCells - occupied.size)
        for (x in 0 until gridSize) {
            for (y in 0 until gridSize) {
                val pt = GridPoint(x, y)
                if (pt !in occupied) free.add(pt)
            }
        }
        return if (free.isEmpty()) null else free[random.nextInt(free.size)]
    }
}
