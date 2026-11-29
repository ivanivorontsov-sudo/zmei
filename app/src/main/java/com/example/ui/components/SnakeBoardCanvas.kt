package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.BonusOrb
import com.example.game.Direction
import com.example.game.GridPoint
import com.example.game.SnakeGameState
import com.example.ui.theme.LocalArcadeColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SnakeBoardCanvas(
    gameState: SnakeGameState,
    onDirectionSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val arcadeColors = LocalArcadeColors.current
    val colorScheme = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(label = "neon_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "food_pulse"
    )
    val orbAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )

    val burstProgress = remember { Animatable(1f) }
    var activeBurst by remember { mutableStateOf(gameState.lastBurst) }
    LaunchedEffect(gameState.lastBurst?.id) {
        val burst = gameState.lastBurst
        if (burst != null) {
            activeBurst = burst
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
    }

    val boardShape = RoundedCornerShape(18.dp)
    val frameGlowColor = if (gameState.difficulty.wrapWalls) {
        arcadeColors.zenLime.copy(alpha = 0.55f)
    } else {
        colorScheme.primary.copy(alpha = 0.55f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(boardShape)
            .border(width = 1.75.dp, color = frameGlowColor, shape = boardShape)
            .testTag("snake_board_canvas")
            .pointerInput(Unit) {
                var accumX = 0f
                var accumY = 0f
                val thresholdPx = 32f
                detectDragGestures(
                    onDragStart = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDragEnd = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDragCancel = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumX += dragAmount.x
                        accumY += dragAmount.y
                        if (abs(accumX) >= thresholdPx || abs(accumY) >= thresholdPx) {
                            val dir = if (abs(accumX) > abs(accumY)) {
                                if (accumX > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (accumY > 0f) Direction.DOWN else Direction.UP
                            }
                            onDirectionSwipe(dir)
                            // Reset accumulators so continuous L-shaped swipes work effortlessly
                            accumX = 0f
                            accumY = 0f
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = gameState.gridSize
            val cellW = size.width / grid
            val cellH = size.height / grid

            // 1. Deep arcade void with subtle central ambient glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colorScheme.primary.copy(alpha = 0.08f),
                        arcadeColors.boardVoid
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.72f
                )
            )

            // 2. Retro neon cyber-grid
            val gridColor = arcadeColors.gridLine
            for (i in 1 until grid) {
                val x = i * cellW
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                val y = i * cellH
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }

            // 3. Regular energy diamond food with multi-layer bloom
            drawNeonFood(
                point = gameState.food,
                cellW = cellW,
                cellH = cellH,
                pulse = pulse,
                coreColor = arcadeColors.foodMagenta,
                highlightColor = colorScheme.onSurface
            )

            // 4. Optional timed golden bonus orb with countdown ring
            gameState.bonusOrb?.let { orb ->
                drawBonusOrb(
                    orb = orb,
                    cellW = cellW,
                    cellH = cellH,
                    pulse = pulse,
                    angleDeg = orbAngle,
                    goldColor = arcadeColors.bonusGold,
                    highlightColor = colorScheme.onSurface
                )
            }

            // 5. Particle burst on food/bonus pickup
            val burst = activeBurst
            val bp = burstProgress.value
            if (burst != null && bp < 1f) {
                drawBurst(
                    point = burst.position,
                    cellW = cellW,
                    cellH = cellH,
                    progress = bp,
                    color = if (burst.isBonus) arcadeColors.bonusGold else arcadeColors.foodMagenta
                )
            }

            // 6. Glowing neon snake body + head with directional eyes
            drawNeonSnake(
                snake = gameState.snake,
                direction = gameState.direction,
                cellW = cellW,
                cellH = cellH,
                headColor = arcadeColors.snakeHead,
                tailColor = arcadeColors.snakeTail,
                eyeColor = arcadeColors.boardVoid,
                coreHighlight = colorScheme.onSurface
            )
        }
    }
}

private fun DrawScope.drawNeonFood(
    point: GridPoint,
    cellW: Float,
    cellH: Float,
    pulse: Float,
    coreColor: Color,
    highlightColor: Color
) {
    val cx = (point.x + 0.5f) * cellW
    val cy = (point.y + 0.5f) * cellH
    val radius = minOf(cellW, cellH) * 0.42f * pulse

    // Soft outer halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor.copy(alpha = 0.52f),
                coreColor.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = radius * 2.5f
        ),
        radius = radius * 2.5f,
        center = Offset(cx, cy)
    )

    // Crisp neon diamond
    val diamond = Path().apply {
        moveTo(cx, cy - radius * 1.05f)
        lineTo(cx + radius * 1.05f, cy)
        lineTo(cx, cy + radius * 1.05f)
        lineTo(cx - radius * 1.05f, cy)
        close()
    }
    drawPath(path = diamond, color = coreColor)

    // Bright inner star core
    drawCircle(
        color = highlightColor.copy(alpha = 0.85f),
        radius = radius * 0.34f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawBonusOrb(
    orb: BonusOrb,
    cellW: Float,
    cellH: Float,
    pulse: Float,
    angleDeg: Float,
    goldColor: Color,
    highlightColor: Color
) {
    val cx = (orb.position.x + 0.5f) * cellW
    val cy = (orb.position.y + 0.5f) * cellH
    val baseRadius = minOf(cellW, cellH) * 0.44f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                goldColor.copy(alpha = 0.55f),
                goldColor.copy(alpha = 0.15f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = baseRadius * 2.8f
        ),
        radius = baseRadius * 2.8f,
        center = Offset(cx, cy)
    )

    // Countdown arc around the bonus orb
    val arcRadius = baseRadius * 1.25f
    drawArc(
        color = goldColor,
        startAngle = -90f + angleDeg * 0.15f,
        sweepAngle = 360f * orb.progress,
        useCenter = false,
        topLeft = Offset(cx - arcRadius, cy - arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )

    drawCircle(
        color = goldColor,
        radius = baseRadius * 0.72f * pulse,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = highlightColor.copy(alpha = 0.9f),
        radius = baseRadius * 0.28f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawBurst(
    point: GridPoint,
    cellW: Float,
    cellH: Float,
    progress: Float,
    color: Color
) {
    val cx = (point.x + 0.5f) * cellW
    val cy = (point.y + 0.5f) * cellH
    val maxR = minOf(cellW, cellH) * 2.1f
    val alpha = (1f - progress).coerceIn(0f, 1f)

    drawCircle(
        color = color.copy(alpha = alpha * 0.6f),
        radius = maxR * progress,
        center = Offset(cx, cy),
        style = Stroke(width = 3f * alpha + 1f)
    )

    val rayCount = 8
    val sparkDist = maxR * 0.95f * progress
    for (i in 0 until rayCount) {
        val rad = Math.toRadians((i * (360.0 / rayCount)))
        val sx = cx + cos(rad).toFloat() * sparkDist
        val sy = cy + sin(rad).toFloat() * sparkDist
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = minOf(cellW, cellH) * 0.14f * alpha,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawNeonSnake(
    snake: List<GridPoint>,
    direction: Direction,
    cellW: Float,
    cellH: Float,
    headColor: Color,
    tailColor: Color,
    eyeColor: Color,
    coreHighlight: Color
) {
    if (snake.isEmpty()) return
    val total = snake.size.coerceAtLeast(1)

    // Draw from tail to head so the glowing head sits cleanly on top
    for (index in snake.lastIndex downTo 0) {
        val seg = snake[index]
        val fraction = if (total == 1) 0f else index.toFloat() / (total - 1).toFloat()
        val segColor = lerp(headColor, tailColor, fraction)
        val inset = minOf(cellW, cellH) * (0.07f + fraction * 0.08f)
        val left = seg.x * cellW + inset
        val top = seg.y * cellH + inset
        val segW = (cellW - inset * 2f).coerceAtLeast(2f)
        val segH = (cellH - inset * 2f).coerceAtLeast(2f)
        val corner = minOf(segW, segH) * if (index == 0) 0.38f else 0.30f

        // Outer neon bloom pass
        val cx = (seg.x + 0.5f) * cellW
        val cy = (seg.y + 0.5f) * cellH
        drawCircle(
            color = segColor.copy(alpha = if (index == 0) 0.28f else 0.14f),
            radius = minOf(cellW, cellH) * if (index == 0) 0.95f else 0.72f,
            center = Offset(cx, cy)
        )

        // Core neon body segment
        drawRoundRect(
            color = segColor,
            topLeft = Offset(left, top),
            size = Size(segW, segH),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Subtle inner glossy highlight on head and upper body
        if (index < 6) {
            val innerInset = inset + minOf(cellW, cellH) * 0.14f
            drawRoundRect(
                color = coreHighlight.copy(alpha = (0.28f - index * 0.04f).coerceAtLeast(0.05f)),
                topLeft = Offset(seg.x * cellW + innerInset, seg.y * cellH + innerInset),
                size = Size(
                    (cellW - innerInset * 2f).coerceAtLeast(1f),
                    (cellH - innerInset * 2f).coerceAtLeast(1f)
                ),
                cornerRadius = CornerRadius(corner * 0.5f, corner * 0.5f)
            )
        }
    }

    // Directional eyes on the snake head
    val head = snake.first()
    val hcx = (head.x + 0.5f) * cellW
    val hcy = (head.y + 0.5f) * cellH
    val eyeOffsetForward = minOf(cellW, cellH) * 0.18f
    val eyeOffsetSide = minOf(cellW, cellH) * 0.21f
    val eyeRadius = minOf(cellW, cellH) * 0.11f

    val (eye1, eye2) = when (direction) {
        Direction.RIGHT -> Offset(hcx + eyeOffsetForward, hcy - eyeOffsetSide) to
            Offset(hcx + eyeOffsetForward, hcy + eyeOffsetSide)

        Direction.LEFT -> Offset(hcx - eyeOffsetForward, hcy - eyeOffsetSide) to
            Offset(hcx - eyeOffsetForward, hcy + eyeOffsetSide)

        Direction.UP -> Offset(hcx - eyeOffsetSide, hcy - eyeOffsetForward) to
            Offset(hcx + eyeOffsetSide, hcy - eyeOffsetForward)

        Direction.DOWN -> Offset(hcx - eyeOffsetSide, hcy + eyeOffsetForward) to
            Offset(hcx + eyeOffsetSide, hcy + eyeOffsetForward)
    }

    drawCircle(color = eyeColor, radius = eyeRadius, center = eye1)
    drawCircle(color = eyeColor, radius = eyeRadius, center = eye2)
}
