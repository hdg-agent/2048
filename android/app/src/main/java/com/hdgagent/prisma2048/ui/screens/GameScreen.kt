package com.hdgagent.prisma2048.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.ui.components.AchievementToastBanner
import com.hdgagent.prisma2048.ui.components.FeverProgressBar
import com.hdgagent.prisma2048.ui.components.GameOverOverlay
import com.hdgagent.prisma2048.ui.components.NewGameConfirmOverlay
import com.hdgagent.prisma2048.ui.components.PowerUpDock
import com.hdgagent.prisma2048.ui.components.PrismaGameBoard
import com.hdgagent.prisma2048.ui.components.PrismaTopBar
import com.hdgagent.prisma2048.ui.components.ScoreAndStatusStrip
import com.hdgagent.prisma2048.ui.components.SwapModeBanner
import com.hdgagent.prisma2048.ui.components.VictorySupernovaOverlay
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.i18n.prismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.vfx.AmbientLivingBackdrop
import com.hdgagent.prisma2048.ui.vfx.PrismaVfxEngine
import com.hdgagent.prisma2048.ui.vfx.VfxCanvasOverlay
import com.hdgagent.prisma2048.viewmodel.GameViewModel

private enum class ActiveSheet {
    NONE,
    MODES,
    THEMES,
    STATS,
    SETTINGS
}

@Composable
fun PrismaGameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.settings.language) {
        prismaStrings(uiState.settings.language)
    }

    CompositionLocalProvider(LocalPrismaStrings provides strings) {
        PrismaGameContent(
            uiState = uiState,
            onSwipe = viewModel::onSwipe,
            onNewGame = { viewModel.newGame() },
            onSwitchMode = viewModel::switchMode,
            onContinueEndless = viewModel::continueEndless,
            onUseUndo = viewModel::useUndo,
            onToggleSwap = viewModel::toggleSwapMode,
            onTileTapped = viewModel::onTileTapped,
            onUseZapLow = viewModel::useZapLow,
            onSelectTheme = viewModel::selectTheme,
            onSelectLanguage = viewModel::setLanguage,
            onToggleSound = viewModel::toggleSound,
            onToggleHaptics = viewModel::toggleHaptics,
            onToggleReducedMotion = viewModel::toggleReducedMotion,
            onDismissAchievement = viewModel::dismissAchievementBanner,
            onClearLastEffect = viewModel::clearLastEffect,
            modifier = modifier
        )
    }
}

@Composable
private fun PrismaGameContent(
    uiState: GameUiState,
    onSwipe: (com.hdgagent.prisma2048.model.Direction) -> Unit,
    onNewGame: () -> Unit,
    onSwitchMode: (com.hdgagent.prisma2048.model.GameMode) -> Unit,
    onContinueEndless: () -> Unit,
    onUseUndo: () -> Unit,
    onToggleSwap: () -> Unit,
    onTileTapped: (Long) -> Unit,
    onUseZapLow: () -> Unit,
    onSelectTheme: (com.hdgagent.prisma2048.model.ThemeId) -> Unit,
    onSelectLanguage: (com.hdgagent.prisma2048.model.AppLanguage) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleReducedMotion: () -> Unit,
    onDismissAchievement: () -> Unit,
    onClearLastEffect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val vfxEngine = remember { PrismaVfxEngine() }

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var showNewGameConfirm by remember { mutableStateOf(false) }
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    val highestTileOnBoard = remember(uiState.tiles) {
        uiState.tiles.maxOfOrNull { it.value } ?: 2
    }
    val feverActive = uiState.feverMovesRemaining > 0

    // Dispatch every new MoveEffect to the 60/120fps Canvas VFX Engine once
    LaunchedEffect(uiState.lastEffect?.id) {
        val effect = uiState.lastEffect ?: return@LaunchedEffect
        vfxEngine.triggerMoveEffect(
            effect = effect,
            palette = palette,
            strings = strings,
            reducedMotion = uiState.settings.reducedMotion
        )
        onClearLastEffect()
    }

    // Clear active VFX cleanly when switching modes
    LaunchedEffect(uiState.mode) {
        vfxEngine.clear()
    }

    val requestNewGame: () -> Unit = {
        if (uiState.moveCount > 3 && !uiState.isGameOver) {
            showNewGameConfirm = true
        } else {
            vfxEngine.clear()
            onNewGame()
        }
    }

    val showInlineComboInFeverBar = uiState.mode.timedSeconds != null || uiState.mode.isDaily

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
    ) {
        // 1. Living ambient bokeh backdrop reactive to board state & Fever Mode
        AmbientLivingBackdrop(
            highestTile = highestTileOnBoard,
            feverActive = feverActive,
            reducedMotion = uiState.settings.reducedMotion
        )

        // 2. Adaptive ergonomic layout (Portrait one-handed OR Landscape/Tablet 2-pane)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWideLandscape = maxWidth > maxHeight && maxWidth >= 580.dp

            if (isWideLandscape) {
                // Studio 2-pane layout for tablets & landscape phones
                val boardSide = min(maxHeight - 12.dp, maxWidth * 0.52f).coerceAtLeast(240.dp)
                Row(
                    modifier = Modifier
                        .widthIn(max = 980.dp)
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrismaTopBar(
                                mode = uiState.mode,
                                unlockedAchievementsCount = uiState.stats.unlockedAchievements.size,
                                totalAchievementsCount = AchievementId.entries.size,
                                onOpenModes = { activeSheet = ActiveSheet.MODES },
                                onOpenThemes = { activeSheet = ActiveSheet.THEMES },
                                onOpenStats = { activeSheet = ActiveSheet.STATS },
                                onOpenSettings = { activeSheet = ActiveSheet.SETTINGS }
                            )
                            ScoreAndStatusStrip(uiState = uiState)
                            FeverProgressBar(
                                feverCharge = uiState.feverCharge,
                                feverMovesRemaining = uiState.feverMovesRemaining,
                                comboCount = uiState.comboCount,
                                showInlineCombo = showInlineComboInFeverBar,
                                reducedMotion = uiState.settings.reducedMotion
                            )
                            SwapModeBanner(
                                visible = uiState.swapModeActive,
                                hasFirstSelection = uiState.selectedSwapTileId != null,
                                onCancel = onToggleSwap
                            )
                        }

                        PowerUpDock(
                            uiState = uiState,
                            onUndo = onUseUndo,
                            onToggleSwap = onToggleSwap,
                            onZapLow = onUseZapLow,
                            onNewGame = requestNewGame
                        )
                    }

                    Box(
                        modifier = Modifier.size(boardSide),
                        contentAlignment = Alignment.Center
                    ) {
                        PrismaGameBoard(
                            gridSize = uiState.gridSize,
                            tiles = uiState.tiles,
                            feverActive = feverActive,
                            swapModeActive = uiState.swapModeActive,
                            selectedSwapTileId = uiState.selectedSwapTileId,
                            reducedMotion = uiState.settings.reducedMotion,
                            vfxEngine = vfxEngine,
                            overlayOriginInRoot = overlayOriginInRoot,
                            onSwipe = onSwipe,
                            onTileTapped = onTileTapped,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                // Ergonomic one-handed portrait layout (phones & portrait tablets)
                val reservedVertical = if (uiState.mode.hasPowerUps) 215.dp else 175.dp
                val boardSide = min(
                    min(maxWidth, 480.dp),
                    (maxHeight - reservedVertical).coerceAtLeast(240.dp)
                )

                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrismaTopBar(
                            mode = uiState.mode,
                            unlockedAchievementsCount = uiState.stats.unlockedAchievements.size,
                            totalAchievementsCount = AchievementId.entries.size,
                            onOpenModes = { activeSheet = ActiveSheet.MODES },
                            onOpenThemes = { activeSheet = ActiveSheet.THEMES },
                            onOpenStats = { activeSheet = ActiveSheet.STATS },
                            onOpenSettings = { activeSheet = ActiveSheet.SETTINGS }
                        )
                        ScoreAndStatusStrip(uiState = uiState)
                        FeverProgressBar(
                            feverCharge = uiState.feverCharge,
                            feverMovesRemaining = uiState.feverMovesRemaining,
                            comboCount = uiState.comboCount,
                            showInlineCombo = showInlineComboInFeverBar,
                            reducedMotion = uiState.settings.reducedMotion
                        )
                    }

                    // Centerpiece square Game Board + contextual Swap banner
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SwapModeBanner(
                            visible = uiState.swapModeActive,
                            hasFirstSelection = uiState.selectedSwapTileId != null,
                            onCancel = onToggleSwap
                        )
                        PrismaGameBoard(
                            gridSize = uiState.gridSize,
                            tiles = uiState.tiles,
                            feverActive = feverActive,
                            swapModeActive = uiState.swapModeActive,
                            selectedSwapTileId = uiState.selectedSwapTileId,
                            reducedMotion = uiState.settings.reducedMotion,
                            vfxEngine = vfxEngine,
                            overlayOriginInRoot = overlayOriginInRoot,
                            onSwipe = onSwipe,
                            onTileTapped = onTileTapped,
                            modifier = Modifier.size(boardSide)
                        )
                    }

                    PowerUpDock(
                        uiState = uiState,
                        onUndo = onUseUndo,
                        onToggleSwap = onToggleSwap,
                        onZapLow = onUseZapLow,
                        onNewGame = requestNewGame
                    )
                }
            }
        }

        // 3. 60/120fps Canvas VFX Overlay (particles, shockwaves, floating popups, confetti!)
        VfxCanvasOverlay(engine = vfxEngine)

        // 4. Victory 2048 Supernova Modal
        VictorySupernovaOverlay(
            visible = uiState.showWinOverlay,
            score = uiState.score,
            moves = uiState.moveCount,
            reducedMotion = uiState.settings.reducedMotion,
            onContinueEndless = onContinueEndless,
            onNewGame = {
                vfxEngine.clear()
                onNewGame()
            }
        )

        // 5. Game Over Summary Modal
        GameOverOverlay(
            uiState = uiState,
            onPlayAgain = {
                vfxEngine.clear()
                onNewGame()
            },
            onRescueUndo = onUseUndo
        )

        // 6. Restart confirmation modal
        NewGameConfirmOverlay(
            visible = showNewGameConfirm,
            onConfirm = {
                showNewGameConfirm = false
                vfxEngine.clear()
                onNewGame()
            },
            onDismiss = { showNewGameConfirm = false }
        )

        // 7. Animated Achievement Unlocked Toast Banner at top
        AchievementToastBanner(
            achievementId = uiState.pendingAchievementBanner,
            onDismiss = onDismissAchievement,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }

    // 8. Bottom Sheets (Modes, Theme Studio, Trophies & Stats, Settings & Help)
    when (activeSheet) {
        ActiveSheet.NONE -> Unit
        ActiveSheet.MODES -> ModeSelectorSheet(
            currentMode = uiState.mode,
            dailyDateKey = uiState.dailyDateKey,
            stats = uiState.stats,
            onSelectMode = onSwitchMode,
            onDismiss = { activeSheet = ActiveSheet.NONE }
        )
        ActiveSheet.THEMES -> ThemeStudioSheet(
            currentTheme = uiState.settings.themeId,
            onSelectTheme = onSelectTheme,
            onDismiss = { activeSheet = ActiveSheet.NONE }
        )
        ActiveSheet.STATS -> AchievementsStatsSheet(
            stats = uiState.stats,
            onDismiss = { activeSheet = ActiveSheet.NONE }
        )
        ActiveSheet.SETTINGS -> SettingsHelpSheet(
            settings = uiState.settings,
            onSelectLanguage = onSelectLanguage,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onToggleReducedMotion = onToggleReducedMotion,
            onDismiss = { activeSheet = ActiveSheet.NONE }
        )
    }
}
