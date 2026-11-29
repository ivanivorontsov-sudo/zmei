package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ArcadeExtendedColors(
    val boardVoid: Color = BoardVoidColor,
    val gridLine: Color = GridLineColor,
    val snakeHead: Color = NeonCyan,
    val snakeTail: Color = NeonCyanDeep,
    val foodMagenta: Color = NeonMagenta,
    val bonusGold: Color = ArcadeGold,
    val zenLime: Color = AcidLime,
    val borderGlow: Color = ArcadeOutlineBright
)

val LocalArcadeColors = staticCompositionLocalOf { ArcadeExtendedColors() }

private val NeonArcadeDarkScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = OnNeonCyan,
    primaryContainer = NeonCyanContainer,
    onPrimaryContainer = OnNeonCyanContainer,
    secondary = NeonMagenta,
    onSecondary = OnNeonMagenta,
    secondaryContainer = NeonMagentaContainer,
    onSecondaryContainer = OnNeonMagentaContainer,
    tertiary = ArcadeGold,
    onTertiary = OnArcadeGold,
    tertiaryContainer = ArcadeGoldContainer,
    onTertiaryContainer = OnArcadeGoldContainer,
    background = ArcadeVoidBlack,
    onBackground = IceWhite,
    surface = ArcadeSurfaceDark,
    onSurface = IceWhite,
    surfaceVariant = ArcadeSurfaceElevated,
    onSurfaceVariant = SlateBlueText,
    surfaceContainerLowest = ArcadeVoidBlack,
    surfaceContainerLow = ArcadeSurfaceDark,
    surfaceContainer = ArcadeSurfaceElevated,
    surfaceContainerHigh = ArcadeSurfaceHighest,
    surfaceContainerHighest = ArcadeSurfaceHighest,
    outline = ArcadeOutline,
    outlineVariant = ArcadeOutlineBright,
    error = NeonCoralError,
    onError = OnNeonCoralError
)

private val ArcadeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NeonSnakeTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalArcadeColors provides ArcadeExtendedColors()
    ) {
        MaterialTheme(
            colorScheme = NeonArcadeDarkScheme,
            typography = ArcadeTypography,
            shapes = ArcadeShapes,
            content = content
        )
    }
}
