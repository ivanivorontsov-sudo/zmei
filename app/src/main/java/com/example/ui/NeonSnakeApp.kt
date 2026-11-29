package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.GameScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecordsScreen
import androidx.compose.ui.unit.dp

private enum class ArcadeTab(
    val testTag: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    PLAY(
        testTag = "nav_tab_play",
        labelRes = R.string.nav_play,
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports
    ),
    RECORDS(
        testTag = "nav_tab_records",
        labelRes = R.string.nav_records,
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents
    ),
    PROFILE(
        testTag = "nav_tab_profile",
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

@Composable
fun NeonSnakeApp(
    viewModel: SnakeViewModel
) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val bestScore by viewModel.bestScore.collectAsStateWithLifecycle()
    val topRuns by viewModel.topRuns.collectAsStateWithLifecycle()
    val recentRuns by viewModel.recentRuns.collectAsStateWithLifecycle()
    val statsSummary by viewModel.statsSummary.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(ArcadeTab.PLAY) }
    val haptics = LocalHapticFeedback.current

    // Pause active game automatically when app goes to background
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.pauseGame()
    }

    // Play crisp haptic feedback on turns, pickups, and crash
    LaunchedEffect(viewModel) {
        viewModel.hapticSignals.collect { signal ->
            when (signal) {
                HapticSignal.TURN -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticSignal.FOOD -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticSignal.BONUS -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticSignal.CRASH -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    // Back from secondary tabs returns to Play tab
    BackHandler(enabled = currentTab != ArcadeTab.PLAY) {
        currentTab = ArcadeTab.PLAY
    }

    val selectTab: (ArcadeTab) -> Unit = { tab ->
        if (tab != ArcadeTab.PLAY) {
            viewModel.pauseGame()
        }
        currentTab = tab
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        ArcadeTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    TabScreenContent(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        gameState = gameState,
                        bestScore = bestScore,
                        preferences = preferences,
                        topRuns = topRuns,
                        recentRuns = recentRuns,
                        statsSummary = statsSummary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        ArcadeTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabScreenContent(
                    currentTab = currentTab,
                    viewModel = viewModel,
                    gameState = gameState,
                    bestScore = bestScore,
                    preferences = preferences,
                    topRuns = topRuns,
                    recentRuns = recentRuns,
                    statsSummary = statsSummary,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TabScreenContent(
    currentTab: ArcadeTab,
    viewModel: SnakeViewModel,
    gameState: com.example.game.SnakeGameState,
    bestScore: Int,
    preferences: com.example.data.PlayerPreferences,
    topRuns: List<com.example.data.GameRunEntity>,
    recentRuns: List<com.example.data.GameRunEntity>,
    statsSummary: com.example.data.PlayerStatsSummary,
    modifier: Modifier = Modifier
) {
    when (currentTab) {
        ArcadeTab.PLAY -> GameScreen(
            gameState = gameState,
            bestScore = bestScore,
            preferences = preferences,
            onDirectionInput = viewModel::onDirectionInput,
            onStartOrResume = viewModel::startOrResume,
            onTogglePause = viewModel::togglePause,
            onRestart = { viewModel.restartGame(autoStart = true) },
            onSelectDifficulty = viewModel::selectDifficulty,
            modifier = modifier
        )

        ArcadeTab.RECORDS -> RecordsScreen(
            topRuns = topRuns,
            modifier = modifier
        )

        ArcadeTab.PROFILE -> ProfileScreen(
            preferences = preferences,
            stats = statsSummary,
            recentRuns = recentRuns,
            onUpdatePlayerName = viewModel::updatePlayerName,
            onToggleShowDpad = viewModel::setShowDpad,
            onToggleHaptics = viewModel::setHapticsEnabled,
            onClearHistory = viewModel::clearAllHistory,
            modifier = modifier
        )
    }
}
