package com.hdgagent.prisma2048.data

import com.hdgagent.prisma2048.engine.GameSessionState
import com.hdgagent.prisma2048.engine.GameSnapshot
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.Tile
import com.hdgagent.prisma2048.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PrismaJsonCodecTest {

    @Test
    fun userSettingsRoundTripPreservesAllFields() {
        val original = UserSettings(
            themeId = ThemeId.KYOTO_SAKURA,
            language = AppLanguage.EN,
            soundEnabled = false,
            hapticsEnabled = true,
            reducedMotion = true
        )
        val encoded = PrismaJsonCodec.encodeSettings(original)
        val decoded = PrismaJsonCodec.decodeSettings(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun playerStatsRoundTripPreservesMapsSetsAndNullableFields() {
        val original = PlayerStats(
            bestScores = mapOf(
                GameMode.CLASSIC to 12400,
                GameMode.PRISMA to 34820,
                GameMode.BLITZ to 6400,
                GameMode.FROST to 9150
            ),
            highestTile = 4096,
            totalGames = 42,
            totalMerges = 1890,
            bestCombo = 9,
            totalScore = 512345L,
            dailyStreak = 5,
            lastDailyCompleted = "2026-12-29",
            visitedThemes = setOf(ThemeId.CORAL_SUN, ThemeId.AURORA_GLASS, ThemeId.NEON_ARCADE),
            unlockedAchievements = setOf(
                AchievementId.FIRST_SPARK,
                AchievementId.LEGEND_2048,
                AchievementId.FEVER_MASTER,
                AchievementId.ZAP_CLEANER
            )
        )

        val encoded = PrismaJsonCodec.encodeStats(original)
        val decoded = PrismaJsonCodec.decodeStats(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun gameSessionStateRoundTripPreservesTilesHistoryAndFrostFlags() {
        val tiles = listOf(
            Tile(id = 1, value = 2, row = 0, col = 0, prevRow = 0, prevCol = 2, isNew = false),
            Tile(id = 2, value = 64, row = 1, col = 3, prevRow = 1, prevCol = 2, mergedFromIds = 10L to 11L),
            Tile(id = 3, value = 8, row = 2, col = 1, isNew = true, isFrozen = true)
        )
        val snapshot = GameSnapshot(
            tiles = listOf(Tile(id = 10, value = 32, row = 1, col = 2)),
            score = 800,
            moveCount = 19,
            comboCount = 2,
            feverCharge = 0.55f,
            feverMovesRemaining = 0,
            feverTriggersInGame = 1,
            prismEnergy = 72,
            hasWon2048 = false,
            endlessMode = false,
            dailyCompleted = false,
            nextTileId = 15L
        )
        val session = GameSessionState(
            mode = GameMode.FROST,
            gridSize = 4,
            tiles = tiles,
            score = 1240,
            moveCount = 20,
            comboCount = 3,
            feverCharge = 0.8f,
            feverMovesRemaining = 4,
            feverTriggersInGame = 2,
            prismEnergy = 85,
            undoCharges = 3,
            history = listOf(snapshot),
            timeRemainingSeconds = null,
            isGameOver = false,
            hasWon2048 = false,
            endlessMode = false,
            showWinOverlay = false,
            dailyDateKey = "",
            dailyCompleted = false,
            nextTileId = 25L,
            rngStep = 22
        )

        val encoded = PrismaJsonCodec.encodeSession(session)
        val decoded = PrismaJsonCodec.decodeSession(encoded)
        assertNotNull(decoded)
        assertEquals(session.mode, decoded!!.mode)
        assertEquals(session.tiles, decoded.tiles)
        assertEquals(session.score, decoded.score)
        assertEquals(session.moveCount, decoded.moveCount)
        assertEquals(session.comboCount, decoded.comboCount)
        assertEquals(session.feverCharge, decoded.feverCharge, 0.001f)
        assertEquals(session.feverMovesRemaining, decoded.feverMovesRemaining)
        assertEquals(session.feverTriggersInGame, decoded.feverTriggersInGame)
        assertEquals(session.prismEnergy, decoded.prismEnergy)
        assertEquals(session.undoCharges, decoded.undoCharges)
        assertEquals(session.history.size, decoded.history.size)
        assertEquals(session.history.first().tiles, decoded.history.first().tiles)
        assertEquals(session.nextTileId, decoded.nextTileId)
        assertEquals(session.rngStep, decoded.rngStep)
    }

    @Test
    fun corruptJsonFallsBackGracefullyWithoutThrowing() {
        assertEquals(UserSettings(), PrismaJsonCodec.decodeSettings("{not valid json"))
        assertEquals(UserSettings(), PrismaJsonCodec.decodeSettings(null))
        assertEquals(PlayerStats(), PrismaJsonCodec.decodeStats("[[[corrupt"))
        assertEquals(PlayerStats(), PrismaJsonCodec.decodeStats(""))
        assertNull(PrismaJsonCodec.decodeSession("{{bad}}"))
        assertNull(PrismaJsonCodec.decodeSession("""{"mode":"UNKNOWN","tiles":[]}"""))
    }
}
