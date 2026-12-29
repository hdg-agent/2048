package com.hdgagent.prisma2048.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hdgagent.prisma2048.audio.PrismaSoundEngine
import com.hdgagent.prisma2048.data.GameRepository
import com.hdgagent.prisma2048.engine.GameConstants
import com.hdgagent.prisma2048.engine.GameEngine
import com.hdgagent.prisma2048.engine.GameSessionState
import com.hdgagent.prisma2048.haptics.PrismaHaptics
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.model.MoveEffect
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.UserSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val engine = GameEngine()
    private val soundEngine = PrismaSoundEngine()
    private val haptics = PrismaHaptics(application)

    private var currentSession: GameSessionState
    private var currentStats: PlayerStats
    private var currentSettings: UserSettings
    private var swapModeActive: Boolean = false
    private var selectedSwapTileId: Long? = null
    private var lastEffect: MoveEffect? = null
    private var blockedEventCounter: Long = 0L
    private var blockedMoveEvent: Pair<Long, Direction>? = null
    private val achievementQueue = ArrayDeque<AchievementId>()
    private var pendingAchievementBanner: AchievementId? = null

    private var timerJob: Job? = null
    private var timerPaused: Boolean = false

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        currentSettings = repository.loadSettings()
        currentStats = repository.loadStats()
        soundEngine.enabled = currentSettings.soundEnabled
        haptics.enabled = currentSettings.hapticsEnabled

        val initialMode = repository.loadLastMode()
        currentSession = loadOrCreateSession(initialMode)
        publishState()
        syncBlitzTimer()
    }

    fun onSwipe(direction: Direction) {
        if (currentSession.isGameOver || currentSession.showWinOverlay) return

        // Cancel swap selection if the user decides to swipe instead
        if (swapModeActive) {
            swapModeActive = false
            selectedSwapTileId = null
        }

        val result = engine.move(currentSession, direction, currentStats)
        if (!result.changed) {
            blockedMoveEvent = (++blockedEventCounter) to direction
            soundEngine.playBlockedBump()
            haptics.onBlockedBump()
            publishState()
            return
        }

        blockedMoveEvent = null
        currentSession = result.session
        currentStats = result.stats
        lastEffect = result.effect

        val effect = result.effect
        if (effect != null) {
            enqueueAchievements(effect.unlockedAchievements)
            dispatchMoveFeedback(effect)
        } else {
            soundEngine.playSlide()
            haptics.onSlide()
        }

        if (currentSession.isGameOver) {
            soundEngine.playGameOver()
            haptics.onGameOver()
        }

        persistAll()
        publishState()
        syncBlitzTimer()
    }

    fun newGame(mode: GameMode = uiState.value.mode) {
        swapModeActive = false
        selectedSwapTileId = null
        lastEffect = null
        blockedMoveEvent = null

        val today = GameEngine.todayUtcDateKey()
        currentSession = engine.createNewSession(mode, dailyDateKey = today)
        currentStats = currentStats.copy(totalGames = currentStats.totalGames + 1)

        repository.saveLastMode(mode)
        persistAll()
        publishState()
        syncBlitzTimer()
    }

    fun switchMode(mode: GameMode) {
        if (mode == currentSession.mode) return
        // Persist current mode before switching
        repository.saveSession(currentSession)

        swapModeActive = false
        selectedSwapTileId = null
        lastEffect = null
        blockedMoveEvent = null

        currentSession = loadOrCreateSession(mode)
        repository.saveLastMode(mode)
        persistAll()
        publishState()
        syncBlitzTimer()
    }

    fun continueEndless() {
        currentSession = currentSession.copy(
            endlessMode = true,
            showWinOverlay = false
        )
        repository.saveSession(currentSession)
        publishState()
        syncBlitzTimer()
    }

    fun dismissWinOverlay() {
        currentSession = currentSession.copy(
            endlessMode = true,
            showWinOverlay = false
        )
        repository.saveSession(currentSession)
        publishState()
        syncBlitzTimer()
    }

    fun useUndo() {
        swapModeActive = false
        selectedSwapTileId = null

        val result = engine.applyUndo(currentSession, currentStats)
        if (!result.changed) return

        currentSession = result.session
        currentStats = result.stats
        lastEffect = result.effect

        result.effect?.powerUpUsed?.let { type ->
            soundEngine.playPowerUp(type)
            haptics.onPowerUp(type)
        }

        persistAll()
        publishState()
        syncBlitzTimer()
    }

    fun toggleSwapMode() {
        if (!currentSession.mode.hasPowerUps || currentSession.isGameOver) return
        if (swapModeActive) {
            swapModeActive = false
            selectedSwapTileId = null
            publishState()
            return
        }

        val movableCount = currentSession.tiles.count { !it.isFrozen }
        if (currentSession.prismEnergy < GameConstants.SWAP_ENERGY_COST || movableCount < 2) {
            return
        }

        swapModeActive = true
        selectedSwapTileId = null
        publishState()
    }

    fun onTileTapped(tileId: Long) {
        if (!swapModeActive || currentSession.isGameOver) return

        val tappedTile = currentSession.tiles.find { it.id == tileId } ?: return
        if (tappedTile.isFrozen) return

        val firstId = selectedSwapTileId
        if (firstId == null) {
            selectedSwapTileId = tileId
            haptics.onSlide()
            publishState()
            return
        }

        if (firstId == tileId) {
            selectedSwapTileId = null
            publishState()
            return
        }

        val result = engine.applySwap(currentSession, firstId, tileId, currentStats)
        swapModeActive = false
        selectedSwapTileId = null

        if (!result.changed) {
            publishState()
            return
        }

        currentSession = result.session
        currentStats = result.stats
        lastEffect = result.effect

        result.effect?.let { eff ->
            enqueueAchievements(eff.unlockedAchievements)
            eff.powerUpUsed?.let { type ->
                soundEngine.playPowerUp(type)
                haptics.onPowerUp(type)
            }
        }

        persistAll()
        publishState()
    }

    fun useZapLow() {
        if (!currentSession.mode.hasPowerUps || currentSession.isGameOver) return
        swapModeActive = false
        selectedSwapTileId = null

        val result = engine.applyZapLow(currentSession, currentStats)
        if (!result.changed) return

        currentSession = result.session
        currentStats = result.stats
        lastEffect = result.effect

        result.effect?.let { eff ->
            enqueueAchievements(eff.unlockedAchievements)
            eff.powerUpUsed?.let { type ->
                soundEngine.playPowerUp(type)
                haptics.onPowerUp(type)
            }
        }

        persistAll()
        publishState()
    }

    fun selectTheme(themeId: ThemeId) {
        if (currentSettings.themeId == themeId) return
        currentSettings = currentSettings.copy(themeId = themeId)
        val visited = currentStats.visitedThemes + themeId
        var updatedStats = currentStats.copy(visitedThemes = visited)

        if (visited.size >= ThemeId.entries.size &&
            AchievementId.WORLD_EXPLORER !in updatedStats.unlockedAchievements
        ) {
            updatedStats = updatedStats.copy(
                unlockedAchievements = updatedStats.unlockedAchievements + AchievementId.WORLD_EXPLORER
            )
            enqueueAchievements(listOf(AchievementId.WORLD_EXPLORER))
        }
        currentStats = updatedStats

        repository.saveSettings(currentSettings)
        repository.saveStats(currentStats)
        publishState()
    }

    fun setLanguage(language: AppLanguage) {
        if (currentSettings.language == language) return
        currentSettings = currentSettings.copy(language = language)
        repository.saveSettings(currentSettings)
        publishState()
    }

    fun toggleSound() {
        currentSettings = currentSettings.copy(soundEnabled = !currentSettings.soundEnabled)
        soundEngine.enabled = currentSettings.soundEnabled
        repository.saveSettings(currentSettings)
        publishState()
    }

    fun toggleHaptics() {
        currentSettings = currentSettings.copy(hapticsEnabled = !currentSettings.hapticsEnabled)
        haptics.enabled = currentSettings.hapticsEnabled
        repository.saveSettings(currentSettings)
        publishState()
    }

    fun toggleReducedMotion() {
        currentSettings = currentSettings.copy(reducedMotion = !currentSettings.reducedMotion)
        repository.saveSettings(currentSettings)
        publishState()
    }

    fun dismissAchievementBanner() {
        pendingAchievementBanner = if (achievementQueue.isNotEmpty()) {
            achievementQueue.removeFirst()
        } else {
            null
        }
        publishState()
    }

    fun clearLastEffect() {
        if (lastEffect == null) return
        lastEffect = null
        publishState()
    }

    fun clearBlockedMoveEvent() {
        if (blockedMoveEvent == null) return
        blockedMoveEvent = null
        publishState()
    }

    fun onCompanionTapped() {
        soundEngine.playCompanionChirp()
        haptics.onCompanionTap()
    }

    fun pauseTimer() {
        timerPaused = true
        timerJob?.cancel()
        timerJob = null
    }

    fun resumeTimer() {
        timerPaused = false
        syncBlitzTimer()
    }

    override fun onCleared() {
        timerJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }

    private fun loadOrCreateSession(mode: GameMode): GameSessionState {
        val today = GameEngine.todayUtcDateKey()
        val saved = repository.loadSession(mode)
        if (saved != null) {
            // Reset DAILY session if a new UTC day has started
            if (!mode.isDaily || saved.dailyDateKey == today) {
                return saved
            }
        }
        currentStats = currentStats.copy(totalGames = currentStats.totalGames + 1)
        val fresh = engine.createNewSession(mode, dailyDateKey = today)
        repository.saveStats(currentStats)
        repository.saveSession(fresh)
        return fresh
    }

    private fun dispatchMoveFeedback(effect: MoveEffect) {
        when {
            effect.reached2048Now -> {
                soundEngine.playVictory2048()
                haptics.onVictory2048()
            }
            effect.triggeredFever -> {
                soundEngine.playFeverStart()
                haptics.onFeverStart()
            }
            effect.merges.isNotEmpty() -> {
                val maxMerged = effect.merges.maxOf { it.value }
                val isFever = effect.merges.any { it.isFever }
                soundEngine.playMerge(maxMerged, effect.comboCount, isFever)
                haptics.onMerge(maxMerged, effect.comboCount)
                if (effect.thawedCount > 0) {
                    soundEngine.playThaw()
                }
            }
            else -> {
                soundEngine.playSlide()
                haptics.onSlide()
            }
        }
    }

    private fun enqueueAchievements(ids: List<AchievementId>) {
        for (id in ids) {
            if (pendingAchievementBanner == null) {
                pendingAchievementBanner = id
            } else if (pendingAchievementBanner != id && id !in achievementQueue) {
                achievementQueue.addLast(id)
            }
        }
    }

    private fun syncBlitzTimer() {
        val shouldRun = !timerPaused &&
            currentSession.mode.timedSeconds != null &&
            !currentSession.isGameOver &&
            !currentSession.showWinOverlay &&
            (currentSession.timeRemainingSeconds ?: 0) > 0

        if (!shouldRun) {
            timerJob?.cancel()
            timerJob = null
            return
        }

        if (timerJob?.isActive == true) return

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                if (timerPaused || currentSession.isGameOver || currentSession.showWinOverlay) {
                    break
                }
                val ticked = engine.tickBlitzSecond(currentSession)
                currentSession = ticked
                if (ticked.isGameOver) {
                    soundEngine.playGameOver()
                    haptics.onGameOver()
                }
                repository.saveSession(currentSession)
                publishState()
                if (ticked.isGameOver) {
                    break
                }
            }
        }
    }

    private fun persistAll() {
        repository.saveSession(currentSession)
        repository.saveStats(currentStats)
    }

    private fun publishState() {
        val session = currentSession
        val bestForMode = maxOf(
            currentStats.bestScores[session.mode] ?: 0,
            session.score
        )
        val canUndoNow = session.mode.hasPowerUps &&
            session.undoCharges > 0 &&
            session.history.isNotEmpty() &&
            !(session.mode.timedSeconds != null && (session.timeRemainingSeconds ?: 0) <= 0)

        _uiState.value = GameUiState(
            mode = session.mode,
            gridSize = session.gridSize,
            tiles = session.tiles,
            score = session.score,
            bestScore = bestForMode,
            moveCount = session.moveCount,
            comboCount = session.comboCount,
            feverCharge = session.feverCharge,
            feverMovesRemaining = session.feverMovesRemaining,
            prismEnergy = session.prismEnergy,
            undoCharges = session.undoCharges,
            canUndo = canUndoNow,
            swapModeActive = swapModeActive,
            selectedSwapTileId = selectedSwapTileId,
            timeRemainingSeconds = session.timeRemainingSeconds,
            isGameOver = session.isGameOver,
            hasWon2048 = session.hasWon2048,
            endlessMode = session.endlessMode,
            showWinOverlay = session.showWinOverlay,
            dailyDateKey = session.dailyDateKey,
            dailyCompleted = session.dailyCompleted,
            lastEffect = lastEffect,
            blockedMoveEvent = blockedMoveEvent,
            pendingAchievementBanner = pendingAchievementBanner,
            settings = currentSettings,
            stats = currentStats
        )
    }
}
