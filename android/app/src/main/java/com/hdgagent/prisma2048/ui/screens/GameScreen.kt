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
import androidx.compose.runtime.mutableIntStateOf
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
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.ui.components.AchievementToastBanner
import com.hdgagent.prisma2048.ui.components.CompanionMood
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
import kotlinx.coroutines.delay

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
            onClearBlockedMove = viewModel::clearBlockedMoveEvent,
            onCompanionTapped = viewModel::onCompanionTapped,
            modifier = modifier
        )
    }
}

@Composable
private fun PrismaGameContent(
    uiState: GameUiState,
    onSwipe: (Direction) -> Unit,
    onNewGame: () -> Unit,
    onSwitchMode: (GameMode) -> Unit,
    onContinueEndless: () -> Unit,
    onUseUndo: () -> Unit,
    onToggleSwap: () -> Unit,
    onTileTapped: (Long) -> Unit,
    onUseZapLow: () -> Unit,
    onSelectTheme: (ThemeId) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleReducedMotion: () -> Unit,
    onDismissAchievement: () -> Unit,
    onClearLastEffect: () -> Unit,
    onClearBlockedMove: () -> Unit,
    onCompanionTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val vfxEngine = remember { PrismaVfxEngine() }

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var showNewGameConfirm by remember { mutableStateOf(false) }
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    // Living Companion "Lumi" reactive gaze, expression pulses & celebratory bursts
    var lastSwipeDirection by remember { mutableStateOf<Direction?>(null) }
    var gazePulseSeq by remember { mutableIntStateOf(0) }
    var happyPulseMood by remember { mutableStateOf<CompanionMood?>(null) }
    var happyPulseSeq by remember { mutableIntStateOf(0) }
    var companionBurstKey by remember { mutableIntStateOf(0) }

    val highestTileOnBoard = remember(uiState.tiles) {
        uiState.tiles.maxOfOrNull { it.value } ?: 2
    }
    val feverActive = uiState.feverMovesRemaining > 0
    val emptyCellCount = ((uiState.gridSize * uiState.gridSize) - uiState.tiles.size).coerceAtLeast(0)

    val companionMood = when {
        uiState.showWinOverlay -> CompanionMood.VICTORY
        uiState.isGameOver -> CompanionMood.GAME_OVER
        feverActive -> CompanionMood.FEVER
        happyPulseMood != null -> happyPulseMood!!
        uiState.tiles.isNotEmpty() && emptyCellCount <= 2 -> CompanionMood.WORRIED
        else -> CompanionMood.IDLE
    }

    // Return Lumi's pupils gently forward after glancing at a swipe or bump
    LaunchedEffect(gazePulseSeq) {
        if (gazePulseSeq > 0) {
            delay(1350L)
            lastSwipeDirection = null
        }
    }

    // Hold happy/excited merge smile briefly before returning to ambient state
    LaunchedEffect(happyPulseSeq) {
        if (happyPulseSeq > 0) {
            val holdMs = if (happyPulseMood == CompanionMood.EXCITED) 1450L else 1100L
            delay(holdMs)
            happyPulseMood = null
        }
    }

    // Dispatch every new MoveEffect to the 60/120fps Canvas VFX Engine & update Lumi's mood!
    LaunchedEffect(uiState.lastEffect?.id) {
        val effect = uiState.lastEffect ?: return@LaunchedEffect
        vfxEngine.triggerMoveEffect(
            effect = effect,
            palette = palette,
            strings = strings,
            reducedMotion = uiState.settings.reducedMotion
        )
        when {
            effect.triggeredFever || effect.reached2048Now -> {
                companionBurstKey++
                happyPulseMood = CompanionMood.EXCITED
                happyPulseSeq++
            }
            effect.comboCount >= 3 || effect.multiMergeCount >= 2 || effect.merges.any { it.value >= 128 } -> {
                happyPulseMood = CompanionMood.EXCITED
                happyPulseSeq++
            }
            effect.merges.isNotEmpty() || effect.powerUpUsed != null -> {
                happyPulseMood = CompanionMood.HAPPY
                happyPulseSeq++
            }
        }
        onClearLastEffect()
    }

    // React to blocked wall-bump events: Lumi glances toward the wall, then clear event after spring recoil settles
    LaunchedEffect(uiState.blockedMoveEvent?.first) {
        val bump = uiState.blockedMoveEvent ?: return@LaunchedEffect
        lastSwipeDirection = bump.second
        gazePulseSeq++
        delay(620L)
        onClearBlockedMove()
    }

    // Clear active VFX & reset companion pulses cleanly when switching modes
    LaunchedEffect(uiState.mode) {
        vfxEngine.clear()
        lastSwipeDirection = null
        happyPulseMood = null
    }

    val handleSwipe: (Direction) -> Unit = { dir ->
        lastSwipeDirection = dir
        gazePulseSeq++
        onSwipe(dir)
    }

    val handleCompanionTap: (Offset) -> Unit = { centerInRoot ->
        onCompanionTapped()
        happyPulseMood = CompanionMood.HAPPY
        happyPulseSeq++
        if (centerInRoot != Offset.Zero) {
            vfxEngine.triggerCompanionSparkle(
                origin = centerInRoot - overlayOriginInRoot,
                palette = palette,
                reducedMotion = uiState.settings.reducedMotion
            )
        }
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
        // 1. Living illustrated scenic world backdrop reactive to board state & Fever Mode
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
                                onOpenSettings = { activeSheet = ActiveSheet.SETTINGS },
                                companionMood = companionMood,
                                companionLookDirection = lastSwipeDirection,
                                feverActive = feverActive,
                                reducedMotion = uiState.settings.reducedMotion,
                                companionTapBurstKey = companionBurstKey,
                                onCompanionTap = handleCompanionTap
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
                            onSwipe = handleSwipe,
                            onTileTapped = onTileTapped,
                            modifier = Modifier.fillMaxSize(),
                            blockedMoveEvent = uiState.blockedMoveEvent
                        )
                    }
                }
            } else {
                // Ergonomic one-handed portrait layout (phones & portrait tablets)
                val reservedVertical = if (uiState.mode.hasPowerUps) 232.dp else 188.dp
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
                            onOpenSettings = { activeSheet = ActiveSheet.SETTINGS },
                            companionMood = companionMood,
                            companionLookDirection = lastSwipeDirection,
                            feverActive = feverActive,
                            reducedMotion = uiState.settings.reducedMotion,
                            companionTapBurstKey = companionBurstKey,
                            onCompanionTap = handleCompanionTap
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
                            onSwipe = handleSwipe,
                            onTileTapped = onTileTapped,
                            modifier = Modifier.size(boardSide),
                            blockedMoveEvent = uiState.blockedMoveEvent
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

        // 3. 60/120fps Canvas VFX Overlay (particles, shockwaves, floating popups, Lumi sparkles!)
        VfxCanvasOverlay(engine = vfxEngine)

        // 4. Victory 2048 Supernova Modal starring crowned Lumi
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

        // 5. Game Over Summary Modal starring expressive Lumi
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

    // 8. Boutique Bottom Sheets (Mode Gallery, Scenic Theme Studio, Trophy Cabinet, Visual Settings)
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
            onDismiss = { activeSheet = ActiveSheet.NONE },
            reducedMotion = uiState.settings.reducedMotion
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
