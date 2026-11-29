package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameDifficulty
import com.example.game.Direction
import com.example.game.GameStatus
import com.example.ui.theme.ArcadeScoreTextStyle
import com.example.ui.theme.LocalArcadeColors

@Composable
fun ArcadeHudCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = ArcadeScoreTextStyle,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DifficultySelectorRow(
    selected: GameDifficulty,
    enabled: Boolean,
    onSelect: (GameDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val arcadeColors = LocalArcadeColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GameDifficulty.entries.forEach { mode ->
            val isSelected = mode == selected
            val accent = when (mode) {
                GameDifficulty.CLASSIC -> MaterialTheme.colorScheme.primary
                GameDifficulty.TURBO -> MaterialTheme.colorScheme.secondary
                GameDifficulty.ZEN -> arcadeColors.zenLime
            }
            val icon = when (mode) {
                GameDifficulty.CLASSIC -> Icons.Rounded.SportsEsports
                GameDifficulty.TURBO -> Icons.Rounded.Bolt
                GameDifficulty.ZEN -> Icons.Rounded.SelfImprovement
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("mode_chip_${mode.id}")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled) { onSelect(mode) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) {
                    accent.copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) accent else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(mode.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun NeonDPad(
    gameStatus: GameStatus,
    onDirection: (Direction) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DPadDirectionButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.cd_move_up),
            testTag = "dpad_up",
            onClick = { onDirection(Direction.UP) }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DPadDirectionButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_move_left),
                testTag = "dpad_left",
                onClick = { onDirection(Direction.LEFT) }
            )

            // Center Pause / Play Arcade Button
            val isRunning = gameStatus == GameStatus.RUNNING
            val centerTint = if (isRunning) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(centerTint.copy(alpha = 0.16f))
                    .border(1.5.dp, centerTint.copy(alpha = 0.7f), CircleShape)
                    .testTag("dpad_center_pause")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = centerTint),
                        onClick = onCenterAction
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_pause_game),
                    tint = centerTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            DPadDirectionButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_move_right),
                testTag = "dpad_right",
                onClick = { onDirection(Direction.RIGHT) }
            )
        }

        DPadDirectionButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_move_down),
            testTag = "dpad_down",
            onClick = { onDirection(Direction.DOWN) }
        )
    }
}

@Composable
private fun DPadDirectionButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 56.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.25.dp, accent.copy(alpha = 0.45f), shape)
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = accent),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(32.dp)
        )
    }
}
