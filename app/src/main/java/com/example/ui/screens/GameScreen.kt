package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameDifficulty
import com.example.data.PlayerPreferences
import com.example.game.Direction
import com.example.game.GameStatus
import com.example.game.SnakeGameState
import com.example.ui.components.ArcadeHudCard
import com.example.ui.components.DifficultySelectorRow
import com.example.ui.components.NeonDPad
import com.example.ui.components.SnakeBoardCanvas
import com.example.ui.theme.ArcadeScoreLargeStyle
import com.example.ui.theme.LocalArcadeColors

@Composable
fun GameScreen(
    gameState: SnakeGameState,
    bestScore: Int,
    preferences: PlayerPreferences,
    onDirectionInput: (Direction) -> Unit,
    onStartOrResume: () -> Unit,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val liveBest = maxOf(bestScore, gameState.score)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        val isWide = maxWidth >= 640.dp && maxWidth > maxHeight

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    GameBoardWithOverlays(
                        gameState = gameState,
                        onDirectionInput = onDirectionInput,
                        onStartOrResume = onStartOrResume,
                        onRestart = onRestart,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .widthIn(min = 260.dp, max = 340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameHeaderBar(
                        gameState = gameState,
                        onTogglePause = onTogglePause,
                        onRestart = onRestart
                    )
                    HudMetricsRow(
                        score = gameState.score,
                        bestScore = liveBest,
                        snakeLength = gameState.snake.size
                    )
                    BonusOrbBanner(gameState = gameState)
                    DifficultySelectorRow(
                        selected = gameState.difficulty,
                        enabled = gameState.status != GameStatus.RUNNING,
                        onSelect = onSelectDifficulty
                    )
                    if (preferences.showDpad) {
                        Spacer(modifier = Modifier.height(4.dp))
                        NeonDPad(
                            gameStatus = gameState.status,
                            onDirection = onDirectionInput,
                            onCenterAction = onTogglePause
                        )
                    } else {
                        SwipeHintPill()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameHeaderBar(
                    gameState = gameState,
                    onTogglePause = onTogglePause,
                    onRestart = onRestart
                )

                HudMetricsRow(
                    score = gameState.score,
                    bestScore = liveBest,
                    snakeLength = gameState.snake.size
                )

                DifficultySelectorRow(
                    selected = gameState.difficulty,
                    enabled = gameState.status != GameStatus.RUNNING,
                    onSelect = onSelectDifficulty
                )

                BonusOrbBanner(gameState = gameState)

                GameBoardWithOverlays(
                    gameState = gameState,
                    onDirectionInput = onDirectionInput,
                    onStartOrResume = onStartOrResume,
                    onRestart = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                )

                if (preferences.showDpad) {
                    NeonDPad(
                        gameStatus = gameState.status,
                        onDirection = onDirectionInput,
                        onCenterAction = onTogglePause,
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )
                } else {
                    SwipeHintPill(modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun GameHeaderBar(
    gameState: SnakeGameState,
    onTogglePause: () -> Unit,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_neon_snake_emblem),
                contentDescription = stringResource(R.string.cd_app_emblem),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(gameState.difficulty.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = onTogglePause,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_pause_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = if (gameState.status == GameStatus.RUNNING) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = stringResource(R.string.cd_pause_game)
                )
            }

            FilledTonalIconButton(
                onClick = onRestart,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_restart_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_restart_game)
                )
            }
        }
    }
}

@Composable
private fun HudMetricsRow(
    score: Int,
    bestScore: Int,
    snakeLength: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ArcadeHudCard(
            label = stringResource(R.string.hud_score),
            value = score.toString(),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1.1f)
                .testTag("hud_score_card")
        )
        ArcadeHudCard(
            label = stringResource(R.string.hud_best),
            value = bestScore.toString(),
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .weight(1.1f)
                .testTag("hud_best_card")
        )
        ArcadeHudCard(
            label = stringResource(R.string.hud_length),
            value = snakeLength.toString(),
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .weight(0.85f)
                .testTag("hud_length_card")
        )
    }
}

@Composable
private fun BonusOrbBanner(gameState: SnakeGameState) {
    val orb = gameState.bonusOrb
    val gold = LocalArcadeColors.current.bonusGold
    AnimatedVisibility(
        visible = orb != null && gameState.status == GameStatus.RUNNING,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f)
    ) {
        if (orb != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, gold.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "+${gameState.difficulty.bonusPoints}",
                        style = MaterialTheme.typography.labelLarge,
                        color = gold
                    )
                    LinearProgressIndicator(
                        progress = { orb.progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape),
                        color = gold,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }
        }
    }
}

@Composable
private fun GameBoardWithOverlays(
    gameState: SnakeGameState,
    onDirectionInput: (Direction) -> Unit,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        SnakeBoardCanvas(
            gameState = gameState,
            onDirectionSwipe = onDirectionInput,
            modifier = Modifier.fillMaxWidth()
        )

        // Ready Overlay
        AnimatedVisibility(
            visible = gameState.status == GameStatus.READY,
            enter = fadeIn() + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            OverlayCard(borderColor = MaterialTheme.colorScheme.primary) {
                Image(
                    painter = painterResource(R.drawable.ic_neon_snake_emblem),
                    contentDescription = stringResource(R.string.cd_app_emblem),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.overlay_ready_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.overlay_ready_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStartOrResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_start_game),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Paused Overlay
        AnimatedVisibility(
            visible = gameState.status == GameStatus.PAUSED,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            OverlayCard(borderColor = MaterialTheme.colorScheme.tertiary) {
                Text(
                    text = stringResource(R.string.overlay_paused_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.overlay_paused_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStartOrResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_game_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_resume))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_restart_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_restart))
                }
            }
        }

        // Game Over Overlay
        AnimatedVisibility(
            visible = gameState.status == GameStatus.GAME_OVER,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.92f)
        ) {
            OverlayCard(
                borderColor = if (gameState.isNewRecord) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.secondary
                }
            ) {
                if (gameState.isNewRecord) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.badge_new_record),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = stringResource(R.string.overlay_gameover_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = gameState.score.toString(),
                    style = ArcadeScoreLargeStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.records_length_label, gameState.snake.size)} • ${stringResource(R.string.records_food_label, gameState.foodEaten)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_play_again),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlayCard(
    borderColor: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(22.dp)
            .widthIn(max = 310.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.72f)),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

@Composable
private fun SwipeHintPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Swipe,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.hint_swipe_controls),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
