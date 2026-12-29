package com.hdgagent.prisma2048.engine

import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.MergeEvent
import com.hdgagent.prisma2048.model.MoveEffect
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.PowerUpType
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.Tile
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object GameConstants {
    const val MAX_UNDO_HISTORY = 5
    const val INITIAL_UNDO_CHARGES = 3
    const val INITIAL_PRISM_ENERGY = 0
    const val MAX_PRISM_ENERGY = 100
    const val SWAP_ENERGY_COST = 60
    const val ZAP_LOW_ENERGY_COST = 85
    const val FEVER_DURATION_MOVES = 5
    const val BLITZ_MAX_SECONDS = 180
    const val FROST_SPAWN_INTERVAL = 6
    const val MAX_FROZEN_TILES = 3
    const val THAW_BONUS_BASE_POINTS = 50
    const val THAW_ENERGY_BONUS = 4
    const val BLITZ_ACHIEVEMENT_SCORE = 3000
    const val WIN_TILE_VALUE = 2048
}

data class GameSnapshot(
    val tiles: List<Tile>,
    val score: Int,
    val moveCount: Int,
    val comboCount: Int,
    val feverCharge: Float,
    val feverMovesRemaining: Int,
    val feverTriggersInGame: Int,
    val prismEnergy: Int,
    val hasWon2048: Boolean,
    val endlessMode: Boolean,
    val dailyCompleted: Boolean,
    val nextTileId: Long
)

data class GameSessionState(
    val mode: GameMode,
    val gridSize: Int = mode.gridSize,
    val tiles: List<Tile> = emptyList(),
    val score: Int = 0,
    val moveCount: Int = 0,
    val comboCount: Int = 0,
    val feverCharge: Float = 0f,
    val feverMovesRemaining: Int = 0,
    val feverTriggersInGame: Int = 0,
    val prismEnergy: Int = if (mode.hasPowerUps) GameConstants.INITIAL_PRISM_ENERGY else 0,
    val undoCharges: Int = if (mode.hasPowerUps) GameConstants.INITIAL_UNDO_CHARGES else 0,
    val history: List<GameSnapshot> = emptyList(),
    val timeRemainingSeconds: Int? = mode.timedSeconds,
    val isGameOver: Boolean = false,
    val hasWon2048: Boolean = false,
    val endlessMode: Boolean = false,
    val showWinOverlay: Boolean = false,
    val dailyDateKey: String = "",
    val dailyCompleted: Boolean = false,
    val nextTileId: Long = 1L,
    val rngStep: Int = 0
)

data class EngineActionResult(
    val session: GameSessionState,
    val stats: PlayerStats,
    val changed: Boolean,
    val effect: MoveEffect? = null
)

class GameEngine(
    private val defaultRandom: Random = Random.Default
) {
    private var effectIdCounter = 1L

    private fun nextEffectId(): Long = effectIdCounter++

    fun createNewSession(
        mode: GameMode,
        dailyDateKey: String = todayUtcDateKey(),
        random: Random? = null
    ): GameSessionState {
        val dateKey = if (mode.isDaily) dailyDateKey else ""
        var session = GameSessionState(
            mode = mode,
            gridSize = mode.gridSize,
            tiles = emptyList(),
            score = 0,
            moveCount = 0,
            comboCount = 0,
            feverCharge = 0f,
            feverMovesRemaining = 0,
            feverTriggersInGame = 0,
            prismEnergy = if (mode.hasPowerUps) GameConstants.INITIAL_PRISM_ENERGY else 0,
            undoCharges = if (mode.hasPowerUps) GameConstants.INITIAL_UNDO_CHARGES else 0,
            history = emptyList(),
            timeRemainingSeconds = mode.timedSeconds,
            isGameOver = false,
            hasWon2048 = false,
            endlessMode = false,
            showWinOverlay = false,
            dailyDateKey = dateKey,
            dailyCompleted = false,
            nextTileId = 1L,
            rngStep = 0
        )

        repeat(2) {
            val spawned = spawnTile(session, freezeNewTile = false, overrideRandom = random)
            if (spawned != null) {
                session = spawned
            }
        }
        return session.copy(isGameOver = !canMove(session.tiles, session.gridSize))
    }

    fun move(
        session: GameSessionState,
        direction: Direction,
        stats: PlayerStats,
        random: Random? = null
    ): EngineActionResult {
        if (session.isGameOver) {
            return EngineActionResult(session, stats, changed = false)
        }
        if (session.mode.timedSeconds != null && (session.timeRemainingSeconds ?: 0) <= 0) {
            return EngineActionResult(session.copy(isGameOver = true), stats, changed = false)
        }

        val gridSize = session.gridSize
        val grid = Array(gridSize) { arrayOfNulls<Tile>(gridSize) }
        for (tile in session.tiles) {
            if (tile.row in 0 until gridSize && tile.col in 0 until gridSize) {
                grid[tile.row][tile.col] = tile
            }
        }

        val resultTiles = mutableListOf<Tile>()
        val rawMerges = mutableListOf<RawMerge>()
        var nextId = session.nextTileId
        var moved = false

        for (lineIndex in 0 until gridSize) {
            val coords = lineCoordinates(gridSize, direction, lineIndex)
            var segStart = 0
            while (segStart < gridSize) {
                val (sr, sc) = coords[segStart]
                val startTile = grid[sr][sc]
                if (startTile != null && startTile.isFrozen) {
                    resultTiles.add(
                        startTile.copy(
                            prevRow = startTile.row,
                            prevCol = startTile.col,
                            isNew = false,
                            mergedFromIds = null
                        )
                    )
                    segStart++
                    continue
                }

                var segEnd = segStart
                val segmentTiles = mutableListOf<Tile>()
                while (segEnd < gridSize) {
                    val (r, c) = coords[segEnd]
                    val tile = grid[r][c]
                    if (tile != null && tile.isFrozen) {
                        break
                    }
                    if (tile != null) {
                        segmentTiles.add(tile)
                    }
                    segEnd++
                }

                var writePos = segStart
                var idx = 0
                while (idx < segmentTiles.size) {
                    val current = segmentTiles[idx]
                    val (destRow, destCol) = coords[writePos]
                    if (idx + 1 < segmentTiles.size && segmentTiles[idx + 1].value == current.value) {
                        val partner = segmentTiles[idx + 1]
                        val mergedValue = current.value * 2
                        val mergedTile = Tile(
                            id = nextId++,
                            value = mergedValue,
                            row = destRow,
                            col = destCol,
                            prevRow = current.row,
                            prevCol = current.col,
                            isNew = false,
                            mergedFromIds = current.id to partner.id,
                            isFrozen = false
                        )
                        resultTiles.add(mergedTile)
                        rawMerges.add(RawMerge(mergedValue, destRow, destCol))
                        moved = true
                        idx += 2
                    } else {
                        if (current.row != destRow || current.col != destCol) {
                            moved = true
                        }
                        resultTiles.add(
                            current.copy(
                                row = destRow,
                                col = destCol,
                                prevRow = current.row,
                                prevCol = current.col,
                                isNew = false,
                                mergedFromIds = null
                            )
                        )
                        idx += 1
                    }
                    writePos++
                }

                segStart = segEnd
            }
        }

        if (!moved) {
            return EngineActionResult(session, stats, changed = false)
        }

        // Save undo snapshot of pre-move board state
        val updatedHistory = if (session.mode.hasPowerUps) {
            (session.history + session.toSnapshot()).takeLast(GameConstants.MAX_UNDO_HISTORY)
        } else {
            emptyList()
        }

        // Thaw frozen tiles orthogonally adjacent to any merge cell
        var thawedCount = 0
        val processedTiles = if (session.mode.hasIceBlocks && rawMerges.isNotEmpty()) {
            val mergeCoords = rawMerges.map { it.row to it.col }.toSet()
            resultTiles.map { tile ->
                if (tile.isFrozen && isOrthogonallyAdjacentToAny(tile.row, tile.col, mergeCoords)) {
                    thawedCount++
                    tile.copy(isFrozen = false)
                } else {
                    tile
                }
            }
        } else {
            resultTiles
        }

        // Combo computation
        val hadMerge = rawMerges.isNotEmpty()
        val newCombo = if (hadMerge) session.comboCount + 1 else 0
        val comboMultiplier = comboMultiplierFor(newCombo)

        // Fever computation
        val wasFeverActive = session.feverMovesRemaining > 0
        var triggeredFever = false
        var newFeverMovesRemaining: Int
        var newFeverCharge: Float
        var newFeverTriggersInGame = session.feverTriggersInGame

        if (wasFeverActive) {
            newFeverMovesRemaining = (session.feverMovesRemaining - 1).coerceAtLeast(0)
            newFeverCharge = if (newFeverMovesRemaining > 0) {
                newFeverMovesRemaining.toFloat() / GameConstants.FEVER_DURATION_MOVES
            } else {
                0f
            }
        } else if (hadMerge) {
            var chargeDelta = 0f
            for (m in rawMerges) {
                chargeDelta += 0.035f + 0.014f * log2Int(m.value)
            }
            if (rawMerges.size > 1) {
                chargeDelta += 0.03f * (rawMerges.size - 1)
            }
            chargeDelta += 0.012f * min(newCombo, 5)

            val candidateCharge = session.feverCharge + chargeDelta
            if (candidateCharge >= 1.0f) {
                triggeredFever = true
                newFeverMovesRemaining = GameConstants.FEVER_DURATION_MOVES
                newFeverCharge = 1.0f
                newFeverTriggersInGame++
            } else {
                newFeverMovesRemaining = 0
                newFeverCharge = candidateCharge.coerceIn(0f, 1f)
            }
        } else {
            newFeverMovesRemaining = 0
            newFeverCharge = (session.feverCharge - 0.025f).coerceAtLeast(0f)
        }

        val isFeverScoringMove = wasFeverActive || triggeredFever
        val feverMultiplier = if (isFeverScoringMove) 2.0 else 1.0
        val totalMultiplier = comboMultiplier * feverMultiplier

        val mergeEvents = rawMerges.map { raw ->
            val pts = (raw.value * totalMultiplier).roundToInt()
            MergeEvent(
                value = raw.value,
                row = raw.row,
                col = raw.col,
                pointsEarned = pts,
                comboCount = newCombo,
                isFever = isFeverScoringMove
            )
        }

        val thawBonusPoints = if (thawedCount > 0) {
            (thawedCount * GameConstants.THAW_BONUS_BASE_POINTS * totalMultiplier).roundToInt()
        } else {
            0
        }
        val totalPointsGained = mergeEvents.sumOf { it.pointsEarned } + thawBonusPoints
        val newScore = session.score + totalPointsGained
        val newMoveCount = session.moveCount + 1

        // Balanced Prism energy gain: small merges trickle slowly; big tiles & chains earn real power
        val newPrismEnergy = if (session.mode.hasPowerUps) {
            var energyGain = 0
            for (raw in rawMerges) {
                energyGain += prismEnergyForMerge(raw.value)
            }
            if (newCombo >= 3 && hadMerge) {
                energyGain += (newCombo - 2).coerceAtMost(4)
            }
            energyGain += thawedCount * GameConstants.THAW_ENERGY_BONUS
            (session.prismEnergy + energyGain).coerceIn(0, GameConstants.MAX_PRISM_ENERGY)
        } else {
            0
        }

        // Blitz bonus seconds
        val newTimeRemaining = session.timeRemainingSeconds?.let { currentSec ->
            if (rawMerges.isEmpty()) {
                currentSec
            } else {
                val bonusSec = rawMerges.fold(0) { acc, m -> acc + if (m.value >= 64) 2 else 1 }
                min(GameConstants.BLITZ_MAX_SECONDS, currentSec + bonusSec)
            }
        }

        // Prepare session before spawning next tile
        val preSpawnSession = session.copy(
            tiles = processedTiles,
            score = newScore,
            moveCount = newMoveCount,
            comboCount = newCombo,
            feverCharge = newFeverCharge,
            feverMovesRemaining = newFeverMovesRemaining,
            feverTriggersInGame = newFeverTriggersInGame,
            prismEnergy = newPrismEnergy,
            history = updatedHistory,
            timeRemainingSeconds = newTimeRemaining,
            nextTileId = nextId
        )

        val currentFrozenCount = processedTiles.count { it.isFrozen }
        val emptyCellsBeforeSpawn = (gridSize * gridSize) - processedTiles.size
        val shouldFreezeSpawn = session.mode.hasIceBlocks &&
            newMoveCount % GameConstants.FROST_SPAWN_INTERVAL == 0 &&
            currentFrozenCount < GameConstants.MAX_FROZEN_TILES &&
            emptyCellsBeforeSpawn >= 3

        val postSpawnSession = spawnTile(
            session = preSpawnSession,
            freezeNewTile = shouldFreezeSpawn,
            overrideRandom = random
        ) ?: preSpawnSession

        val highestTileOnBoard = postSpawnSession.tiles.maxOfOrNull { it.value } ?: 0
        val reached2048Now = !session.hasWon2048 && highestTileOnBoard >= GameConstants.WIN_TILE_VALUE
        val nowHasWon = session.hasWon2048 || reached2048Now
        val nowDailyCompleted = session.dailyCompleted || (session.mode.isDaily && reached2048Now)
        val nowShowWinOverlay = if (reached2048Now && !session.endlessMode) true else session.showWinOverlay
        val boardGameOver = !canMove(postSpawnSession.tiles, gridSize) ||
            (postSpawnSession.mode.timedSeconds != null && (postSpawnSession.timeRemainingSeconds ?: 0) <= 0)

        val finalSession = postSpawnSession.copy(
            isGameOver = boardGameOver,
            hasWon2048 = nowHasWon,
            showWinOverlay = nowShowWinOverlay,
            dailyCompleted = nowDailyCompleted
        )

        // Update player stats and evaluate achievements
        var updatedStats = updateStatsAfterMove(
            stats = stats,
            mode = finalSession.mode,
            newScore = finalSession.score,
            pointsGained = totalPointsGained,
            highestTileOnBoard = highestTileOnBoard,
            mergesCount = mergeEvents.size,
            comboCount = newCombo,
            dailyCompletedNow = nowDailyCompleted && !session.dailyCompleted,
            dailyDateKey = finalSession.dailyDateKey
        )

        val unlockedNow = evaluateAchievements(
            existing = updatedStats.unlockedAchievements,
            stats = updatedStats,
            mode = finalSession.mode,
            score = finalSession.score,
            highestTileOnBoard = highestTileOnBoard,
            comboCount = newCombo,
            merges = mergeEvents,
            triggeredFever = triggeredFever,
            isFeverMove = isFeverScoringMove,
            feverTriggersInGame = newFeverTriggersInGame,
            dailyCompleted = nowDailyCompleted,
            powerUpUsed = null
        )

        if (unlockedNow.isNotEmpty()) {
            updatedStats = updatedStats.copy(
                unlockedAchievements = updatedStats.unlockedAchievements + unlockedNow
            )
        }

        val hasNoteworthyEffect = mergeEvents.isNotEmpty() ||
            thawedCount > 0 ||
            triggeredFever ||
            reached2048Now ||
            unlockedNow.isNotEmpty()

        val effect = if (hasNoteworthyEffect) {
            MoveEffect(
                id = nextEffectId(),
                merges = mergeEvents,
                totalPointsGained = totalPointsGained,
                comboCount = newCombo,
                multiMergeCount = mergeEvents.size,
                triggeredFever = triggeredFever,
                feverMovesRemaining = newFeverMovesRemaining,
                thawedCount = thawedCount,
                reached2048Now = reached2048Now,
                unlockedAchievements = unlockedNow,
                powerUpUsed = null,
                zappedPositions = emptyList()
            )
        } else {
            null
        }

        return EngineActionResult(
            session = finalSession,
            stats = updatedStats,
            changed = true,
            effect = effect
        )
    }

    fun applyUndo(session: GameSessionState, stats: PlayerStats): EngineActionResult {
        if (!session.mode.hasPowerUps || session.undoCharges <= 0 || session.history.isEmpty()) {
            return EngineActionResult(session, stats, changed = false)
        }
        // Cannot undo out of a Blitz timer expiration
        if (session.mode.timedSeconds != null && (session.timeRemainingSeconds ?: 0) <= 0) {
            return EngineActionResult(session, stats, changed = false)
        }

        val snapshot = session.history.last()
        val remainingHistory = session.history.dropLast(1)
        val restoredTiles = snapshot.tiles.map {
            it.copy(
                prevRow = it.row,
                prevCol = it.col,
                isNew = false,
                mergedFromIds = null
            )
        }

        val restoredSession = session.copy(
            tiles = restoredTiles,
            score = snapshot.score,
            moveCount = snapshot.moveCount,
            comboCount = snapshot.comboCount,
            feverCharge = snapshot.feverCharge,
            feverMovesRemaining = snapshot.feverMovesRemaining,
            feverTriggersInGame = snapshot.feverTriggersInGame,
            prismEnergy = snapshot.prismEnergy,
            undoCharges = session.undoCharges - 1,
            history = remainingHistory,
            isGameOver = !canMove(restoredTiles, session.gridSize),
            hasWon2048 = snapshot.hasWon2048,
            endlessMode = snapshot.endlessMode,
            showWinOverlay = false,
            dailyCompleted = snapshot.dailyCompleted,
            nextTileId = snapshot.nextTileId
        )

        val effect = MoveEffect(
            id = nextEffectId(),
            merges = emptyList(),
            totalPointsGained = 0,
            comboCount = restoredSession.comboCount,
            multiMergeCount = 0,
            triggeredFever = false,
            feverMovesRemaining = restoredSession.feverMovesRemaining,
            thawedCount = 0,
            reached2048Now = false,
            unlockedAchievements = emptyList(),
            powerUpUsed = PowerUpType.UNDO,
            zappedPositions = emptyList()
        )

        return EngineActionResult(restoredSession, stats, changed = true, effect = effect)
    }

    fun applySwap(
        session: GameSessionState,
        tileIdA: Long,
        tileIdB: Long,
        stats: PlayerStats
    ): EngineActionResult {
        if (!session.mode.hasPowerUps || session.isGameOver) {
            return EngineActionResult(session, stats, changed = false)
        }
        if (session.prismEnergy < GameConstants.SWAP_ENERGY_COST || tileIdA == tileIdB) {
            return EngineActionResult(session, stats, changed = false)
        }

        val tileA = session.tiles.find { it.id == tileIdA }
        val tileB = session.tiles.find { it.id == tileIdB }
        if (tileA == null || tileB == null || tileA.isFrozen || tileB.isFrozen) {
            return EngineActionResult(session, stats, changed = false)
        }

        val updatedHistory = (session.history + session.toSnapshot()).takeLast(GameConstants.MAX_UNDO_HISTORY)
        val swappedTiles = session.tiles.map { tile ->
            when (tile.id) {
                tileA.id -> tile.copy(
                    row = tileB.row,
                    col = tileB.col,
                    prevRow = tileA.row,
                    prevCol = tileA.col,
                    isNew = false,
                    mergedFromIds = null
                )
                tileB.id -> tile.copy(
                    row = tileA.row,
                    col = tileA.col,
                    prevRow = tileB.row,
                    prevCol = tileB.col,
                    isNew = false,
                    mergedFromIds = null
                )
                else -> tile.copy(
                    prevRow = tile.row,
                    prevCol = tile.col,
                    isNew = false,
                    mergedFromIds = null
                )
            }
        }

        val newSession = session.copy(
            tiles = swappedTiles,
            prismEnergy = (session.prismEnergy - GameConstants.SWAP_ENERGY_COST).coerceAtLeast(0),
            history = updatedHistory,
            isGameOver = !canMove(swappedTiles, session.gridSize)
        )

        val unlockedNow = evaluateAchievements(
            existing = stats.unlockedAchievements,
            stats = stats,
            mode = newSession.mode,
            score = newSession.score,
            highestTileOnBoard = swappedTiles.maxOfOrNull { it.value } ?: 0,
            comboCount = newSession.comboCount,
            merges = emptyList(),
            triggeredFever = false,
            isFeverMove = false,
            feverTriggersInGame = newSession.feverTriggersInGame,
            dailyCompleted = newSession.dailyCompleted,
            powerUpUsed = PowerUpType.SWAP
        )
        val updatedStats = if (unlockedNow.isNotEmpty()) {
            stats.copy(unlockedAchievements = stats.unlockedAchievements + unlockedNow)
        } else {
            stats
        }

        val effect = MoveEffect(
            id = nextEffectId(),
            merges = emptyList(),
            totalPointsGained = 0,
            comboCount = newSession.comboCount,
            multiMergeCount = 0,
            triggeredFever = false,
            feverMovesRemaining = newSession.feverMovesRemaining,
            thawedCount = 0,
            reached2048Now = false,
            unlockedAchievements = unlockedNow,
            powerUpUsed = PowerUpType.SWAP,
            zappedPositions = emptyList()
        )

        return EngineActionResult(newSession, updatedStats, changed = true, effect = effect)
    }

    fun applyZapLow(
        session: GameSessionState,
        stats: PlayerStats,
        random: Random? = null
    ): EngineActionResult {
        if (!session.mode.hasPowerUps || session.isGameOver) {
            return EngineActionResult(session, stats, changed = false)
        }
        if (session.prismEnergy < GameConstants.ZAP_LOW_ENERGY_COST) {
            return EngineActionResult(session, stats, changed = false)
        }

        val lowTiles = session.tiles.filter { it.value == 2 }
        if (lowTiles.isEmpty()) {
            return EngineActionResult(session, stats, changed = false)
        }

        val updatedHistory = (session.history + session.toSnapshot()).takeLast(GameConstants.MAX_UNDO_HISTORY)
        val zappedPositions = lowTiles.map { it.row to it.col }
        val survivingTiles = session.tiles
            .filterNot { it.value == 2 }
            .map {
                it.copy(
                    prevRow = it.row,
                    prevCol = it.col,
                    isNew = false,
                    mergedFromIds = null
                )
            }

        var updatedSession = session.copy(
            tiles = survivingTiles,
            prismEnergy = (session.prismEnergy - GameConstants.ZAP_LOW_ENERGY_COST).coerceAtLeast(0),
            history = updatedHistory
        )

        // Ensure board is never left completely empty if all tiles were 2s
        if (updatedSession.tiles.isEmpty()) {
            updatedSession = spawnTile(updatedSession, freezeNewTile = false, overrideRandom = random)
                ?: updatedSession
        }

        updatedSession = updatedSession.copy(
            isGameOver = !canMove(updatedSession.tiles, updatedSession.gridSize)
        )

        val unlockedNow = evaluateAchievements(
            existing = stats.unlockedAchievements,
            stats = stats,
            mode = updatedSession.mode,
            score = updatedSession.score,
            highestTileOnBoard = updatedSession.tiles.maxOfOrNull { it.value } ?: 0,
            comboCount = updatedSession.comboCount,
            merges = emptyList(),
            triggeredFever = false,
            isFeverMove = false,
            feverTriggersInGame = updatedSession.feverTriggersInGame,
            dailyCompleted = updatedSession.dailyCompleted,
            powerUpUsed = PowerUpType.ZAP_LOW
        )
        val updatedStats = if (unlockedNow.isNotEmpty()) {
            stats.copy(unlockedAchievements = stats.unlockedAchievements + unlockedNow)
        } else {
            stats
        }

        val effect = MoveEffect(
            id = nextEffectId(),
            merges = emptyList(),
            totalPointsGained = 0,
            comboCount = updatedSession.comboCount,
            multiMergeCount = 0,
            triggeredFever = false,
            feverMovesRemaining = updatedSession.feverMovesRemaining,
            thawedCount = 0,
            reached2048Now = false,
            unlockedAchievements = unlockedNow,
            powerUpUsed = PowerUpType.ZAP_LOW,
            zappedPositions = zappedPositions
        )

        return EngineActionResult(updatedSession, updatedStats, changed = true, effect = effect)
    }

    fun tickBlitzSecond(session: GameSessionState): GameSessionState {
        val current = session.timeRemainingSeconds ?: return session
        if (session.isGameOver || session.showWinOverlay) return session
        val next = (current - 1).coerceAtLeast(0)
        return session.copy(
            timeRemainingSeconds = next,
            isGameOver = next == 0 || session.isGameOver
        )
    }

    fun canMove(tiles: List<Tile>, gridSize: Int): Boolean {
        if (tiles.isEmpty()) return false
        val grid = Array(gridSize) { arrayOfNulls<Tile>(gridSize) }
        for (tile in tiles) {
            if (tile.row in 0 until gridSize && tile.col in 0 until gridSize) {
                grid[tile.row][tile.col] = tile
            }
        }

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val tile = grid[r][c] ?: continue
                if (tile.isFrozen) continue
                // Check all 4 orthogonal neighbors
                if (r > 0) {
                    val up = grid[r - 1][c]
                    if (up == null || (!up.isFrozen && up.value == tile.value)) return true
                }
                if (r + 1 < gridSize) {
                    val down = grid[r + 1][c]
                    if (down == null || (!down.isFrozen && down.value == tile.value)) return true
                }
                if (c > 0) {
                    val left = grid[r][c - 1]
                    if (left == null || (!left.isFrozen && left.value == tile.value)) return true
                }
                if (c + 1 < gridSize) {
                    val right = grid[r][c + 1]
                    if (right == null || (!right.isFrozen && right.value == tile.value)) return true
                }
            }
        }
        return false
    }

    private fun spawnTile(
        session: GameSessionState,
        freezeNewTile: Boolean,
        overrideRandom: Random?
    ): GameSessionState? {
        val occupied = session.tiles.map { it.row to it.col }.toHashSet()
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until session.gridSize) {
            for (c in 0 until session.gridSize) {
                if ((r to c) !in occupied) {
                    emptyCells.add(r to c)
                }
            }
        }
        if (emptyCells.isEmpty()) return null

        val rng = when {
            overrideRandom != null -> overrideRandom
            session.mode.isDaily -> deterministicDailyStepRandom(session.dailyDateKey, session.rngStep)
            else -> defaultRandom
        }

        val (row, col) = emptyCells[rng.nextInt(emptyCells.size)]
        val value = if (rng.nextDouble() < 0.9) 2 else 4
        val newTile = Tile(
            id = session.nextTileId,
            value = value,
            row = row,
            col = col,
            prevRow = row,
            prevCol = col,
            isNew = true,
            mergedFromIds = null,
            isFrozen = freezeNewTile
        )
        return session.copy(
            tiles = session.tiles + newTile,
            nextTileId = session.nextTileId + 1L,
            rngStep = session.rngStep + 1
        )
    }

    private fun updateStatsAfterMove(
        stats: PlayerStats,
        mode: GameMode,
        newScore: Int,
        pointsGained: Int,
        highestTileOnBoard: Int,
        mergesCount: Int,
        comboCount: Int,
        dailyCompletedNow: Boolean,
        dailyDateKey: String
    ): PlayerStats {
        val currentBest = stats.bestScores[mode] ?: 0
        val updatedBestScores = if (newScore > currentBest) {
            stats.bestScores + (mode to newScore)
        } else {
            stats.bestScores
        }

        var dailyStreak = stats.dailyStreak
        var lastDailyCompleted = stats.lastDailyCompleted
        if (dailyCompletedNow && dailyDateKey.isNotBlank() && lastDailyCompleted != dailyDateKey) {
            dailyStreak = if (lastDailyCompleted != null && isPreviousUtcDay(lastDailyCompleted, dailyDateKey)) {
                stats.dailyStreak + 1
            } else {
                1
            }
            lastDailyCompleted = dailyDateKey
        }

        return stats.copy(
            bestScores = updatedBestScores,
            highestTile = maxOf(stats.highestTile, highestTileOnBoard),
            totalMerges = stats.totalMerges + mergesCount,
            bestCombo = maxOf(stats.bestCombo, comboCount),
            totalScore = stats.totalScore + pointsGained.toLong(),
            dailyStreak = dailyStreak,
            lastDailyCompleted = lastDailyCompleted
        )
    }

    private fun evaluateAchievements(
        existing: Set<AchievementId>,
        stats: PlayerStats,
        mode: GameMode,
        score: Int,
        highestTileOnBoard: Int,
        comboCount: Int,
        merges: List<MergeEvent>,
        triggeredFever: Boolean,
        isFeverMove: Boolean,
        feverTriggersInGame: Int,
        dailyCompleted: Boolean,
        powerUpUsed: PowerUpType?
    ): List<AchievementId> {
        val newlyUnlocked = mutableListOf<AchievementId>()
        fun check(id: AchievementId, condition: Boolean) {
            if (condition && id !in existing) {
                newlyUnlocked.add(id)
            }
        }

        val maxTile = maxOf(stats.highestTile, highestTileOnBoard)
        check(AchievementId.FIRST_SPARK, stats.totalMerges >= 1 || merges.isNotEmpty())
        check(AchievementId.REACH_128, maxTile >= 128)
        check(AchievementId.REACH_512, maxTile >= 512)
        check(AchievementId.REACH_1024, maxTile >= 1024)
        check(AchievementId.LEGEND_2048, maxTile >= 2048)
        check(AchievementId.BEYOND_4096, maxTile >= 4096)
        check(AchievementId.TRANSCEND_8192, maxTile >= 8192)
        check(AchievementId.COMBO_3, comboCount >= 3 || stats.bestCombo >= 3)
        check(AchievementId.COMBO_5, comboCount >= 5 || stats.bestCombo >= 5)
        check(AchievementId.COMBO_8, comboCount >= 8 || stats.bestCombo >= 8)
        check(AchievementId.FEVER_FIRST, triggeredFever)
        check(
            AchievementId.FEVER_MASTER,
            feverTriggersInGame >= 3 || (isFeverMove && merges.any { it.value >= 256 })
        )
        check(AchievementId.TRIPLE_FUSION, merges.size >= 3)
        check(AchievementId.TACTICAL_SWAP, powerUpUsed == PowerUpType.SWAP)
        check(AchievementId.ZAP_CLEANER, powerUpUsed == PowerUpType.ZAP_LOW)
        check(AchievementId.DAILY_HERO, mode == GameMode.DAILY && dailyCompleted)
        check(AchievementId.BLITZ_SCORER, mode == GameMode.BLITZ && score >= GameConstants.BLITZ_ACHIEVEMENT_SCORE)
        check(AchievementId.WORLD_EXPLORER, stats.visitedThemes.size >= ThemeId.entries.size)

        return newlyUnlocked
    }

    private fun lineCoordinates(
        gridSize: Int,
        direction: Direction,
        lineIndex: Int
    ): List<Pair<Int, Int>> = when (direction) {
        Direction.LEFT -> List(gridSize) { col -> lineIndex to col }
        Direction.RIGHT -> List(gridSize) { step -> lineIndex to (gridSize - 1 - step) }
        Direction.UP -> List(gridSize) { row -> row to lineIndex }
        Direction.DOWN -> List(gridSize) { step -> (gridSize - 1 - step) to lineIndex }
    }

    private fun isOrthogonallyAdjacentToAny(
        row: Int,
        col: Int,
        targets: Set<Pair<Int, Int>>
    ): Boolean {
        return (row - 1 to col) in targets ||
            (row + 1 to col) in targets ||
            (row to col - 1) in targets ||
            (row to col + 1) in targets
    }

    private fun GameSessionState.toSnapshot(): GameSnapshot = GameSnapshot(
        tiles = tiles,
        score = score,
        moveCount = moveCount,
        comboCount = comboCount,
        feverCharge = feverCharge,
        feverMovesRemaining = feverMovesRemaining,
        feverTriggersInGame = feverTriggersInGame,
        prismEnergy = prismEnergy,
        hasWon2048 = hasWon2048,
        endlessMode = endlessMode,
        dailyCompleted = dailyCompleted,
        nextTileId = nextTileId
    )

    private data class RawMerge(
        val value: Int,
        val row: Int,
        val col: Int
    )

    companion object {
        private const val FNV_OFFSET_BASIS = -3750763034362895579L // 0xcbf29ce484222325UL
        private const val FNV_PRIME = 1099511628211L // 0x100000001b3UL
        private const val GOLDEN_GAMMA = -7046029254386353131L // 0x9e3779b97f4a7c15UL

        fun comboMultiplierFor(comboCount: Int): Double {
            if (comboCount <= 1) return 1.0
            return min(3.0, 1.0 + 0.25 * (comboCount - 1))
        }

        fun prismEnergyForMerge(mergedValue: Int): Int = when {
            mergedValue >= 512 -> 18
            mergedValue >= 256 -> 14
            mergedValue >= 128 -> 10
            mergedValue >= 64 -> 7
            mergedValue >= 32 -> 5
            mergedValue >= 16 -> 3
            mergedValue >= 8 -> 2
            else -> 1
        }

        fun log2Int(value: Int): Int {
            if (value <= 1) return 0
            return 31 - Integer.numberOfLeadingZeros(value)
        }

        fun todayUtcDateKey(epochMillis: Long = System.currentTimeMillis()): String {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = epochMillis
            }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        }

        fun dailySeedForDate(dateKey: String): Long {
            val input = "PRISMA2048-DAILY-$dateKey"
            var hash = FNV_OFFSET_BASIS
            for (ch in input) {
                hash = hash xor ch.code.toLong()
                hash *= FNV_PRIME
            }
            return hash
        }

        fun deterministicDailyStepRandom(dateKey: String, step: Int): Random {
            val seed = dailySeedForDate(dateKey) xor (step.toLong() * GOLDEN_GAMMA)
            return Random(seed)
        }

        fun isPreviousUtcDay(previousDateKey: String, currentDateKey: String): Boolean {
            val prevParts = previousDateKey.split("-")
            if (prevParts.size != 3) return false
            val year = prevParts[0].toIntOrNull() ?: return false
            val month = prevParts[1].toIntOrNull() ?: return false
            val day = prevParts[2].toIntOrNull() ?: return false

            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val nextKey = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            return nextKey == currentDateKey
        }
    }
}
