package com.hdgagent.prisma2048.engine

import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.PowerUpType
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.Tile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private fun customSession(
        mode: GameMode = GameMode.PRISMA,
        tiles: List<Tile>,
        score: Int = 0,
        moveCount: Int = 0,
        comboCount: Int = 0,
        feverCharge: Float = 0f,
        feverMovesRemaining: Int = 0,
        feverTriggersInGame: Int = 0,
        prismEnergy: Int = if (mode.hasPowerUps) GameConstants.INITIAL_PRISM_ENERGY else 0,
        undoCharges: Int = if (mode.hasPowerUps) GameConstants.INITIAL_UNDO_CHARGES else 0,
        timeRemainingSeconds: Int? = mode.timedSeconds,
        hasWon2048: Boolean = false,
        endlessMode: Boolean = false,
        dailyDateKey: String = if (mode.isDaily) "2026-12-29" else "",
        dailyCompleted: Boolean = false
    ): GameSessionState = GameSessionState(
        mode = mode,
        gridSize = mode.gridSize,
        tiles = tiles,
        score = score,
        moveCount = moveCount,
        comboCount = comboCount,
        feverCharge = feverCharge,
        feverMovesRemaining = feverMovesRemaining,
        feverTriggersInGame = feverTriggersInGame,
        prismEnergy = prismEnergy,
        undoCharges = undoCharges,
        timeRemainingSeconds = timeRemainingSeconds,
        hasWon2048 = hasWon2048,
        endlessMode = endlessMode,
        dailyDateKey = dailyDateKey,
        dailyCompleted = dailyCompleted,
        nextTileId = (tiles.maxOfOrNull { it.id } ?: 0L) + 10L
    )

    @Test
    fun createNewSessionSpawnsTwoValidTilesAcrossAllGridSizes() {
        val engine = GameEngine(Random(123))
        for (mode in GameMode.entries) {
            val session = engine.createNewSession(mode, dailyDateKey = "2026-12-29")
            assertEquals(mode.gridSize, session.gridSize)
            assertEquals(2, session.tiles.size)
            assertTrue(session.tiles.all { it.value == 2 || it.value == 4 })
            assertTrue(session.tiles.all { it.row in 0 until mode.gridSize && it.col in 0 until mode.gridSize })
            assertEquals(2, session.tiles.map { it.row to it.col }.toSet().size)
            assertFalse(session.isGameOver)
            assertEquals(mode.timedSeconds, session.timeRemainingSeconds)
            if (mode.hasPowerUps) {
                assertEquals(GameConstants.INITIAL_PRISM_ENERGY, session.prismEnergy)
                assertEquals(GameConstants.INITIAL_UNDO_CHARGES, session.undoCharges)
            } else {
                assertEquals(0, session.prismEnergy)
                assertEquals(0, session.undoCharges)
            }
        }
    }

    @Test
    fun slideAndMergeWorksInAllFourDirectionsWithPrevCoordsAndMergedIds() {
        val engine = GameEngine(Random(7))

        // LEFT: [_, 2, _, 2] -> [4, _, _, _] + 1 spawned
        val leftSession = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 1),
                Tile(id = 2, value = 2, row = 0, col = 3)
            )
        )
        val leftRes = engine.move(leftSession, Direction.LEFT, PlayerStats(), Random(1))
        assertTrue(leftRes.changed)
        val mergedLeft = leftRes.session.tiles.first { it.value == 4 && !it.isNew }
        assertEquals(0, mergedLeft.row)
        assertEquals(0, mergedLeft.col)
        assertEquals(0, mergedLeft.prevRow)
        assertEquals(1, mergedLeft.prevCol)
        assertEquals(1L to 2L, mergedLeft.mergedFromIds)

        // RIGHT: [4, _, 4, _] -> [_, _, _, 8] + 1 spawned
        val rightSession = customSession(
            tiles = listOf(
                Tile(id = 1, value = 4, row = 2, col = 0),
                Tile(id = 2, value = 4, row = 2, col = 2)
            )
        )
        val rightRes = engine.move(rightSession, Direction.RIGHT, PlayerStats(), Random(2))
        assertTrue(rightRes.changed)
        val mergedRight = rightRes.session.tiles.first { it.value == 8 && !it.isNew }
        assertEquals(2, mergedRight.row)
        assertEquals(3, mergedRight.col)
        assertEquals(2L to 1L, mergedRight.mergedFromIds)

        // UP: col 1 rows (1, 3) both 8 -> (0, 1) value 16
        val upSession = customSession(
            tiles = listOf(
                Tile(id = 1, value = 8, row = 1, col = 1),
                Tile(id = 2, value = 8, row = 3, col = 1)
            )
        )
        val upRes = engine.move(upSession, Direction.UP, PlayerStats(), Random(3))
        assertTrue(upRes.changed)
        val mergedUp = upRes.session.tiles.first { it.value == 16 && !it.isNew }
        assertEquals(0, mergedUp.row)
        assertEquals(1, mergedUp.col)
        assertEquals(1L to 2L, mergedUp.mergedFromIds)

        // DOWN: col 3 rows (0, 2) both 16 -> (3, 3) value 32
        val downSession = customSession(
            tiles = listOf(
                Tile(id = 1, value = 16, row = 0, col = 3),
                Tile(id = 2, value = 16, row = 2, col = 3)
            )
        )
        val downRes = engine.move(downSession, Direction.DOWN, PlayerStats(), Random(4))
        assertTrue(downRes.changed)
        val mergedDown = downRes.session.tiles.first { it.value == 32 && !it.isNew }
        assertEquals(3, mergedDown.row)
        assertEquals(3, mergedDown.col)
        assertEquals(2L to 1L, mergedDown.mergedFromIds)
    }

    @Test
    fun eachTileMergesAtMostOncePerMove() {
        val engine = GameEngine(Random(99))

        // [2, 2, 2, 2] sliding LEFT must become [4, 4, _, _] (NOT [8, _, _, _])
        val rowFourTwos = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 2, row = 0, col = 1),
                Tile(id = 3, value = 2, row = 0, col = 2),
                Tile(id = 4, value = 2, row = 0, col = 3)
            )
        )
        val res1 = engine.move(rowFourTwos, Direction.LEFT, PlayerStats(), Random(1))
        val row0 = res1.session.tiles.filter { it.row == 0 && !it.isNew }.sortedBy { it.col }
        assertEquals(listOf(4, 4), row0.map { it.value })
        assertEquals(listOf(0, 1), row0.map { it.col })
        assertEquals(2, res1.effect?.merges?.size)

        // [2, 2, 4, _] sliding LEFT must become [4, 4, _, _] (NOT [8, _, _, _])
        val cascadeRow = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 1, col = 0),
                Tile(id = 2, value = 2, row = 1, col = 1),
                Tile(id = 3, value = 4, row = 1, col = 2)
            )
        )
        val res2 = engine.move(cascadeRow, Direction.LEFT, PlayerStats(), Random(1))
        val row1 = res2.session.tiles.filter { it.row == 1 && !it.isNew }.sortedBy { it.col }
        assertEquals(listOf(4, 4), row1.map { it.value })
        assertEquals(1, res2.effect?.merges?.size)
    }

    @Test
    fun noOpMoveDoesNotChangeBoardComboOrFever() {
        val engine = GameEngine(Random(10))
        val session = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 4, row = 0, col = 1)
            ),
            comboCount = 3,
            feverMovesRemaining = 2
        )
        val res = engine.move(session, Direction.LEFT, PlayerStats())
        assertFalse(res.changed)
        assertNull(res.effect)
        assertEquals(session, res.session)
    }

    @Test
    fun comboMultiplierScalesCapsAt3xAndResetsOnNonMergeMove() {
        assertEquals(1.0, GameEngine.comboMultiplierFor(0), 0.001)
        assertEquals(1.0, GameEngine.comboMultiplierFor(1), 0.001)
        assertEquals(1.25, GameEngine.comboMultiplierFor(2), 0.001)
        assertEquals(1.50, GameEngine.comboMultiplierFor(3), 0.001)
        assertEquals(2.75, GameEngine.comboMultiplierFor(8), 0.001)
        assertEquals(3.0, GameEngine.comboMultiplierFor(9), 0.001)
        assertEquals(3.0, GameEngine.comboMultiplierFor(15), 0.001)

        val engine = GameEngine(Random(42))
        // Start at comboCount = 2 -> next merge gives comboCount = 3 (1.5x) -> 16+16=32 * 1.5 = 48
        val s1 = customSession(
            tiles = listOf(
                Tile(id = 1, value = 16, row = 0, col = 0),
                Tile(id = 2, value = 16, row = 0, col = 1)
            ),
            comboCount = 2
        )
        val r1 = engine.move(s1, Direction.LEFT, PlayerStats(), Random(5))
        assertEquals(3, r1.session.comboCount)
        assertEquals(48, r1.session.score)

        // Move with no merge resets combo to 0
        val s2 = customSession(
            tiles = listOf(Tile(id = 1, value = 32, row = 0, col = 0)),
            comboCount = 4
        )
        val r2 = engine.move(s2, Direction.RIGHT, PlayerStats(), Random(5))
        assertTrue(r2.changed)
        assertEquals(0, r2.session.comboCount)
    }

    @Test
    fun feverActivationAppliesDoubleScoreAndDecaysOverFiveMoves() {
        val engine = GameEngine(Random(11))
        val sessionNearFever = customSession(
            tiles = listOf(
                Tile(id = 1, value = 32, row = 0, col = 0),
                Tile(id = 2, value = 32, row = 0, col = 1)
            ),
            feverCharge = 0.90f
        )

        val triggerRes = engine.move(sessionNearFever, Direction.LEFT, PlayerStats(), Random(1))
        assertTrue(triggerRes.changed)
        assertNotNull(triggerRes.effect)
        assertTrue(triggerRes.effect!!.triggeredFever)
        assertEquals(GameConstants.FEVER_DURATION_MOVES, triggerRes.session.feverMovesRemaining)
        assertEquals(1.0f, triggerRes.session.feverCharge, 0.001f)
        // 64 * 1.0 (combo 1) * 2.0 (fever) = 128
        assertEquals(128, triggerRes.session.score)
        assertTrue(AchievementId.FEVER_FIRST in triggerRes.stats.unlockedAchievements)

        // Run 5 subsequent valid moves and verify Fever counts down 4 -> 3 -> 2 -> 1 -> 0
        var s = customSession(
            tiles = listOf(Tile(id = 1, value = 128, row = 0, col = 0)),
            feverMovesRemaining = 5,
            feverCharge = 1.0f
        )
        val dirs = listOf(Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP, Direction.RIGHT)
        for (step in 1..5) {
            // Keep simple movable board to observe exact decay
            s = s.copy(tiles = listOf(Tile(id = 100L + step, value = 128, row = 0, col = 0)))
            val dir = if (step % 2 == 1) Direction.RIGHT else Direction.DOWN
            val res = engine.move(s, dir, PlayerStats(), Random(step))
            assertTrue("Move $step should succeed", res.changed)
            assertEquals(5 - step, res.session.feverMovesRemaining)
            s = res.session
        }
        assertEquals(0, s.feverMovesRemaining)
        assertEquals(0f, s.feverCharge, 0.001f)
    }

    @Test
    fun dailyModeUsesDeterministicSeedPerUtcDate() {
        val engineA = GameEngine()
        val engineB = GameEngine()

        val day1A = engineA.createNewSession(GameMode.DAILY, dailyDateKey = "2026-12-29")
        val day1B = engineB.createNewSession(GameMode.DAILY, dailyDateKey = "2026-12-29")
        assertEquals(day1A.tiles, day1B.tiles)
        assertEquals("2026-12-29", day1A.dailyDateKey)

        // Same move on both sessions produces identical spawned tile
        val moveA = engineA.move(day1A, Direction.LEFT, PlayerStats())
        val moveB = engineB.move(day1B, Direction.LEFT, PlayerStats())
        assertEquals(moveA.session.tiles, moveB.session.tiles)

        // Different UTC dates produce different seeds
        assertNotEquals(
            GameEngine.dailySeedForDate("2026-12-29"),
            GameEngine.dailySeedForDate("2026-12-30")
        )

        // Verify UTC streak date boundary checks (including year boundary)
        assertTrue(GameEngine.isPreviousUtcDay("2026-12-28", "2026-12-29"))
        assertTrue(GameEngine.isPreviousUtcDay("2026-12-31", "2027-01-01"))
        assertFalse(GameEngine.isPreviousUtcDay("2026-12-27", "2026-12-29"))
    }

    @Test
    fun frostModeBlocksBehindIceThawsAdjacentOnMergeAndDetectsAllFrozenGameOver() {
        val engine = GameEngine(Random(21))

        // Row 0: [frozen 8 at col 0, 2 at col 1, 2 at col 2]
        // Sliding LEFT: 2+2 merge at (0, 1) -> adjacent to frozen (0, 0) -> thaws (0, 0)!
        val frostSession = customSession(
            mode = GameMode.FROST,
            tiles = listOf(
                Tile(id = 1, value = 8, row = 0, col = 0, isFrozen = true),
                Tile(id = 2, value = 2, row = 0, col = 1),
                Tile(id = 3, value = 2, row = 0, col = 2)
            )
        )
        val res = engine.move(frostSession, Direction.LEFT, PlayerStats(), Random(2))
        assertTrue(res.changed)
        assertNotNull(res.effect)
        assertEquals(1, res.effect!!.thawedCount)

        val tileAt00 = res.session.tiles.first { it.row == 0 && it.col == 0 }
        assertEquals(8, tileAt00.value)
        assertFalse("Frozen tile adjacent to merge must thaw", tileAt00.isFrozen)
        // Score includes 4 (merge) + 50 (thaw bonus) = 54
        assertEquals(54, res.session.score)

        // Frozen tile blocks sliding tiles behind it
        val blockedSession = customSession(
            mode = GameMode.FROST,
            tiles = listOf(
                Tile(id = 1, value = 4, row = 0, col = 1, isFrozen = true),
                Tile(id = 2, value = 4, row = 0, col = 2, isFrozen = false)
            )
        )
        val blockedMove = engine.move(blockedSession, Direction.LEFT, PlayerStats(), Random(3))
        assertFalse("Non-frozen tile directly behind frozen tile cannot pass or merge with it", blockedMove.changed)

        // Even with empty cells, if ALL tiles on board are frozen, canMove must be false!
        val allFrozen = listOf(
            Tile(id = 1, value = 2, row = 0, col = 0, isFrozen = true),
            Tile(id = 2, value = 2, row = 0, col = 1, isFrozen = true)
        )
        assertFalse(engine.canMove(allFrozen, 4))
    }

    @Test
    fun classicModeRejectsAllPowerUps() {
        val engine = GameEngine(Random(33))
        val classic = customSession(
            mode = GameMode.CLASSIC,
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 4, row = 0, col = 1)
            )
        )
        val moved = engine.move(classic, Direction.DOWN, PlayerStats(), Random(1)).session
        assertTrue(moved.history.isEmpty())
        assertFalse(engine.applyUndo(moved, PlayerStats()).changed)
        assertFalse(engine.applySwap(moved, 1L, 2L, PlayerStats()).changed)
        assertFalse(engine.applyZapLow(moved, PlayerStats()).changed)
    }

    @Test
    fun undoRestoresSnapshotDecrementsChargesAndRevivesBoardFullGameOver() {
        val engine = GameEngine(Random(5))
        // Nearly full board with only one legal merge left -> after merge it can be undone
        val start = customSession(
            mode = GameMode.PRISMA,
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 2, row = 0, col = 1)
            )
        )
        val afterMove = engine.move(start, Direction.LEFT, PlayerStats(), Random(1))
        assertEquals(1, afterMove.session.history.size)
        assertEquals(4, afterMove.session.score)

        // Force gameOver on board full (not timed out) and undo
        val forcedGameOver = afterMove.session.copy(isGameOver = true)
        val undoRes = engine.applyUndo(forcedGameOver, afterMove.stats)
        assertTrue(undoRes.changed)
        assertEquals(PowerUpType.UNDO, undoRes.effect?.powerUpUsed)
        assertEquals(0, undoRes.session.score)
        assertEquals(GameConstants.INITIAL_UNDO_CHARGES - 1, undoRes.session.undoCharges)
        assertFalse(undoRes.session.isGameOver)
        assertEquals(2, undoRes.session.tiles.size)

        // Blitz timeout at 0 seconds cannot be undone
        val blitzTimeout = afterMove.session.copy(
            mode = GameMode.BLITZ,
            timeRemainingSeconds = 0,
            isGameOver = true
        )
        assertFalse(engine.applyUndo(blitzTimeout, PlayerStats()).changed)
    }

    @Test
    fun swapPowerUpSwapsTwoMovableTilesDeductsEnergyAndRejectsFrozen() {
        val engine = GameEngine(Random(8))
        val session = customSession(
            mode = GameMode.FROST,
            tiles = listOf(
                Tile(id = 1, value = 16, row = 0, col = 0, isFrozen = false),
                Tile(id = 2, value = 64, row = 3, col = 2, isFrozen = false),
                Tile(id = 3, value = 8, row = 1, col = 1, isFrozen = true)
            ),
            prismEnergy = 70
        )

        // Reject swapping with frozen tile
        assertFalse(engine.applySwap(session, 1L, 3L, PlayerStats()).changed)

        // Valid swap succeeds
        val swapRes = engine.applySwap(session, 1L, 2L, PlayerStats())
        assertTrue(swapRes.changed)
        assertEquals(70 - GameConstants.SWAP_ENERGY_COST, swapRes.session.prismEnergy)
        assertEquals(PowerUpType.SWAP, swapRes.effect?.powerUpUsed)
        assertTrue(AchievementId.TACTICAL_SWAP in swapRes.stats.unlockedAchievements)

        val t1 = swapRes.session.tiles.first { it.id == 1L }
        val t2 = swapRes.session.tiles.first { it.id == 2L }
        assertEquals(3 to 2, t1.row to t1.col)
        assertEquals(0 to 0, t1.prevRow to t1.prevCol)
        assertEquals(0 to 0, t2.row to t2.col)
        assertEquals(3 to 2, t2.prevRow to t2.prevCol)

        // Insufficient energy (only 10 left, needs 60)
        assertFalse(engine.applySwap(swapRes.session, 1L, 2L, swapRes.stats).changed)
    }

    @Test
    fun zapLowShattersAllTwosAwardsAchievementAndNeverEmptiesBoard() {
        val engine = GameEngine(Random(9))
        val session = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 2, row = 2, col = 3),
                Tile(id = 3, value = 128, row = 1, col = 1)
            ),
            prismEnergy = 95
        )

        val zapRes = engine.applyZapLow(session, PlayerStats(), Random(1))
        assertTrue(zapRes.changed)
        assertEquals(95 - GameConstants.ZAP_LOW_ENERGY_COST, zapRes.session.prismEnergy)
        assertEquals(1, zapRes.session.tiles.size)
        assertEquals(128, zapRes.session.tiles.first().value)
        assertEquals(PowerUpType.ZAP_LOW, zapRes.effect?.powerUpUsed)
        assertEquals(setOf(0 to 0, 2 to 3), zapRes.effect?.zappedPositions?.toSet())
        assertTrue(AchievementId.ZAP_CLEANER in zapRes.stats.unlockedAchievements)

        // If every tile is a 2, Zap spawns a fresh tile so board isn't empty
        val allTwos = customSession(
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 2, row = 1, col = 1)
            ),
            prismEnergy = 90
        )
        val zapAllRes = engine.applyZapLow(allTwos, PlayerStats(), Random(2))
        assertTrue(zapAllRes.changed)
        assertEquals(1, zapAllRes.session.tiles.size)
        assertFalse(zapAllRes.session.isGameOver)
    }

    @Test
    fun prismEnergyStartsAtZeroAndRewardsHigherTileMergesAndCombos() {
        val engine = GameEngine(Random(77))
        val fresh = engine.createNewSession(GameMode.PRISMA)
        assertEquals(0, fresh.prismEnergy)
        assertEquals(3, fresh.undoCharges)

        // Small merge 2+2=4 yields +1 energy (no instant skill spam)
        val small = customSession(
            tiles = listOf(Tile(1, 2, 0, 0), Tile(2, 2, 0, 1)),
            prismEnergy = 0
        )
        val smallRes = engine.move(small, Direction.LEFT, PlayerStats(), Random(1))
        assertEquals(1, smallRes.session.prismEnergy)

        // High merge 64+64=128 at combo 3 yields +10 (tile) + 1 (combo 3) = +11 energy
        val big = customSession(
            tiles = listOf(Tile(1, 64, 0, 0), Tile(2, 64, 0, 1)),
            comboCount = 2,
            prismEnergy = 0
        )
        val bigRes = engine.move(big, Direction.LEFT, PlayerStats(), Random(1))
        assertEquals(11, bigRes.session.prismEnergy)
    }

    @Test
    fun blitzModeGrantsBonusSecondsCapsAt180AndEndsAtZero() {
        val engine = GameEngine(Random(14))
        // Row 0: 2+2=4 (+1s), Row 1: 64+64=128 (+2s) => +3s total
        val blitz = customSession(
            mode = GameMode.BLITZ,
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0),
                Tile(id = 2, value = 2, row = 0, col = 1),
                Tile(id = 3, value = 64, row = 1, col = 0),
                Tile(id = 4, value = 64, row = 1, col = 1)
            ),
            timeRemainingSeconds = 179
        )
        val res = engine.move(blitz, Direction.LEFT, PlayerStats(), Random(1))
        assertEquals(GameConstants.BLITZ_MAX_SECONDS, res.session.timeRemainingSeconds)

        // Tick down to 0
        val oneSecLeft = res.session.copy(timeRemainingSeconds = 1)
        val expired = engine.tickBlitzSecond(oneSecLeft)
        assertEquals(0, expired.timeRemainingSeconds)
        assertTrue(expired.isGameOver)
    }

    @Test
    fun mini3x3AndMega5x5GridBoundariesAndGameOverDetectionWork() {
        val engine = GameEngine(Random(17))

        // Full 3x3 board with no adjacent matches is game over
        val full3x3 = listOf(
            Tile(1, 2, 0, 0), Tile(2, 4, 0, 1), Tile(3, 8, 0, 2),
            Tile(4, 16, 1, 0), Tile(5, 32, 1, 1), Tile(6, 64, 1, 2),
            Tile(7, 128, 2, 0), Tile(8, 256, 2, 1), Tile(9, 512, 2, 2)
        )
        assertFalse(engine.canMove(full3x3, 3))

        // 5x5 slide across full span col 4 -> col 0
        val mega = customSession(
            mode = GameMode.MEGA_5X5,
            tiles = listOf(
                Tile(1, 32, 4, 4),
                Tile(2, 32, 4, 2)
            )
        )
        val res = engine.move(mega, Direction.LEFT, PlayerStats(), Random(1))
        assertTrue(res.changed)
        val merged = res.session.tiles.first { it.value == 64 && !it.isNew }
        assertEquals(4 to 0, merged.row to merged.col)
    }

    @Test
    fun reaching2048TriggersWinOverlayOnceAndDailyHeroStreak() {
        val engine = GameEngine(Random(25))
        val dailySession = customSession(
            mode = GameMode.DAILY,
            tiles = listOf(
                Tile(1, 1024, 0, 0),
                Tile(2, 1024, 0, 1)
            ),
            dailyDateKey = "2026-12-29"
        )
        val initialStats = PlayerStats(dailyStreak = 2, lastDailyCompleted = "2026-12-28")
        val winRes = engine.move(dailySession, Direction.LEFT, initialStats, Random(1))

        assertTrue(winRes.session.hasWon2048)
        assertTrue(winRes.session.showWinOverlay)
        assertTrue(winRes.session.dailyCompleted)
        assertTrue(winRes.effect!!.reached2048Now)
        assertEquals(3, winRes.stats.dailyStreak)
        assertEquals("2026-12-29", winRes.stats.lastDailyCompleted)
        assertTrue(AchievementId.LEGEND_2048 in winRes.stats.unlockedAchievements)
        assertTrue(AchievementId.DAILY_HERO in winRes.stats.unlockedAchievements)

        // Subsequent 2048 merge in endless mode does not re-fire reached2048Now
        val endlessSession = winRes.session.copy(
            endlessMode = true,
            showWinOverlay = false,
            tiles = listOf(
                Tile(10, 1024, 0, 0),
                Tile(11, 1024, 0, 1)
            )
        )
        val secondRes = engine.move(endlessSession, Direction.LEFT, winRes.stats, Random(2))
        assertFalse(secondRes.effect!!.reached2048Now)
        assertFalse(secondRes.session.showWinOverlay)
        assertEquals(3, secondRes.stats.dailyStreak)
    }

    @Test
    fun allRemainingAchievementsUnlockCorrectly() {
        val engine = GameEngine(Random(31))

        // Triple fusion + high tile milestones + combo + fever master + blitz scorer + world explorer
        val tripleSession = customSession(
            mode = GameMode.BLITZ,
            tiles = listOf(
                Tile(1, 4096, 0, 0), Tile(2, 4096, 0, 1), // 8192
                Tile(3, 128, 1, 0), Tile(4, 128, 1, 1),   // 256 (during fever -> FEVER_MASTER)
                Tile(5, 64, 2, 0), Tile(6, 64, 2, 1)      // 128 -> 3 merges in 1 move -> TRIPLE_FUSION
            ),
            comboCount = 7, // -> combo 8!
            feverMovesRemaining = 3,
            score = 500
        )
        val baseStats = PlayerStats(visitedThemes = ThemeId.entries.toSet())
        val res = engine.move(tripleSession, Direction.LEFT, baseStats, Random(1))

        val unlocked = res.stats.unlockedAchievements
        val expected = listOf(
            AchievementId.FIRST_SPARK,
            AchievementId.REACH_128,
            AchievementId.REACH_512,
            AchievementId.REACH_1024,
            AchievementId.LEGEND_2048,
            AchievementId.BEYOND_4096,
            AchievementId.TRANSCEND_8192,
            AchievementId.COMBO_3,
            AchievementId.COMBO_5,
            AchievementId.COMBO_8,
            AchievementId.FEVER_MASTER,
            AchievementId.TRIPLE_FUSION,
            AchievementId.BLITZ_SCORER,
            AchievementId.WORLD_EXPLORER
        )
        for (id in expected) {
            assertTrue("Expected $id to be unlocked", id in unlocked)
        }
        assertEquals(18, AchievementId.entries.size)
    }

    @Test
    fun undoHistoryCapsAtFiveSnapshots() {
        val engine = GameEngine(Random(55))
        var session = customSession(
            mode = GameMode.PRISMA,
            tiles = listOf(Tile(id = 1, value = 2, row = 0, col = 0))
        )
        var stats = PlayerStats()
        val directions = listOf(
            Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP,
            Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP
        )
        var validMoves = 0
        for (dir in directions) {
            val res = engine.move(session, dir, stats, Random(validMoves + 100))
            if (res.changed) {
                session = res.session
                stats = res.stats
                validMoves++
            }
        }
        assertTrue("Expected at least 6 valid moves, got $validMoves", validMoves >= 6)
        assertEquals(GameConstants.MAX_UNDO_HISTORY, session.history.size)
    }

    @Test
    fun frostModeSpawnsFrozenTileEverySixthMoveUpToCap() {
        val engine = GameEngine(Random(77))
        var session = customSession(
            mode = GameMode.FROST,
            tiles = listOf(Tile(id = 1, value = 2, row = 0, col = 0)),
            moveCount = GameConstants.FROST_SPAWN_INTERVAL - 1
        )
        val res = engine.move(session, Direction.RIGHT, PlayerStats(), Random(77))
        assertTrue(res.changed)
        assertEquals(GameConstants.FROST_SPAWN_INTERVAL, res.session.moveCount)
        assertEquals(1, res.session.tiles.count { it.isFrozen })

        // When already at MAX_FROZEN_TILES, no additional frozen tile spawns
        val cappedSession = customSession(
            mode = GameMode.FROST,
            tiles = listOf(
                Tile(id = 1, value = 2, row = 0, col = 0, isFrozen = true),
                Tile(id = 2, value = 4, row = 0, col = 1, isFrozen = true),
                Tile(id = 3, value = 8, row = 0, col = 2, isFrozen = true),
                Tile(id = 4, value = 16, row = 3, col = 0, isFrozen = false)
            ),
            moveCount = GameConstants.FROST_SPAWN_INTERVAL * 2 - 1
        )
        val cappedRes = engine.move(cappedSession, Direction.RIGHT, PlayerStats(), Random(78))
        assertTrue(cappedRes.changed)
        assertEquals(GameConstants.MAX_FROZEN_TILES, cappedRes.session.tiles.count { it.isFrozen })
    }

    @Test
    fun dailyStreakResetsToOneWhenDayIsSkipped() {
        val engine = GameEngine(Random(88))
        val daily = customSession(
            mode = GameMode.DAILY,
            tiles = listOf(Tile(1, 1024, 0, 0), Tile(2, 1024, 0, 1)),
            dailyDateKey = "2026-12-29"
        )
        val statsWithGap = PlayerStats(dailyStreak = 6, lastDailyCompleted = "2026-12-26")
        val res = engine.move(daily, Direction.LEFT, statsWithGap, Random(1))
        assertEquals(1, res.stats.dailyStreak)
        assertEquals("2026-12-29", res.stats.lastDailyCompleted)
    }

    @Test
    fun multiModeSimulationPreservesAllBoardAndStateInvariants() {
        val dirs = Direction.entries
        for (mode in GameMode.entries) {
            val rng = Random(1000 + mode.ordinal)
            val engine = GameEngine(rng)
            var session = engine.createNewSession(mode, dailyDateKey = "2026-12-29")
            var stats = PlayerStats()

            for (step in 0 until 150) {
                if (session.isGameOver) break
                val dir = dirs[rng.nextInt(dirs.size)]
                val prevScore = session.score
                val res = engine.move(session, dir, stats)
                session = res.session
                stats = res.stats

                // Invariant 1: No duplicate cell coordinates
                val coords = session.tiles.map { it.row to it.col }
                assertEquals("Duplicate coordinates in $mode at step $step", coords.size, coords.toSet().size)

                // Invariant 2: All tile IDs strictly unique
                val ids = session.tiles.map { it.id }
                assertEquals("Duplicate tile IDs in $mode at step $step", ids.size, ids.toSet().size)

                // Invariant 3: Coordinates within grid bounds and values valid powers of 2
                for (t in session.tiles) {
                    assertTrue(t.row in 0 until session.gridSize)
                    assertTrue(t.col in 0 until session.gridSize)
                    assertTrue("Tile value ${t.value} must be power of 2 >= 2", t.value >= 2 && (t.value and (t.value - 1)) == 0)
                }

                // Invariant 4: Resource bounds and monotonic score
                assertTrue(session.score >= prevScore)
                assertTrue(session.prismEnergy in 0..GameConstants.MAX_PRISM_ENERGY)
                assertTrue(session.feverCharge in 0f..1f)
                assertTrue(session.feverMovesRemaining in 0..GameConstants.FEVER_DURATION_MOVES)
                assertTrue(session.history.size <= GameConstants.MAX_UNDO_HISTORY)

                if (session.isGameOver && (session.timeRemainingSeconds == null || session.timeRemainingSeconds!! > 0)) {
                    assertFalse("GameOver without timeout implies canMove == false", engine.canMove(session.tiles, session.gridSize))
                }
            }
        }
    }
}
