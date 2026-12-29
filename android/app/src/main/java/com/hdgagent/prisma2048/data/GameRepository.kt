package com.hdgagent.prisma2048.data

import android.content.Context
import android.content.SharedPreferences
import com.hdgagent.prisma2048.engine.GameConstants
import com.hdgagent.prisma2048.engine.GameSessionState
import com.hdgagent.prisma2048.engine.GameSnapshot
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.Tile
import com.hdgagent.prisma2048.model.UserSettings
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure JSON serialization codec using org.json (zero extra runtime dependencies).
 */
object PrismaJsonCodec {

    fun encodeSettings(settings: UserSettings): String {
        val obj = JSONObject()
        obj.put("themeId", settings.themeId.name)
        obj.put("language", settings.language.name)
        obj.put("soundEnabled", settings.soundEnabled)
        obj.put("hapticsEnabled", settings.hapticsEnabled)
        obj.put("reducedMotion", settings.reducedMotion)
        return obj.toString()
    }

    fun decodeSettings(raw: String?): UserSettings {
        if (raw.isNullOrBlank()) return UserSettings()
        return runCatching {
            val obj = JSONObject(raw)
            val theme = parseEnum(obj.optString("themeId"), ThemeId.CORAL_SUN)
            val language = parseEnum(obj.optString("language"), AppLanguage.FR)
            UserSettings(
                themeId = theme,
                language = language,
                soundEnabled = obj.optBoolean("soundEnabled", true),
                hapticsEnabled = obj.optBoolean("hapticsEnabled", true),
                reducedMotion = obj.optBoolean("reducedMotion", false)
            )
        }.getOrDefault(UserSettings())
    }

    fun encodeStats(stats: PlayerStats): String {
        val obj = JSONObject()
        val bestObj = JSONObject()
        for ((mode, score) in stats.bestScores) {
            bestObj.put(mode.name, score)
        }
        obj.put("bestScores", bestObj)
        obj.put("highestTile", stats.highestTile)
        obj.put("totalGames", stats.totalGames)
        obj.put("totalMerges", stats.totalMerges)
        obj.put("bestCombo", stats.bestCombo)
        obj.put("totalScore", stats.totalScore)
        obj.put("dailyStreak", stats.dailyStreak)
        if (stats.lastDailyCompleted != null) {
            obj.put("lastDailyCompleted", stats.lastDailyCompleted)
        }
        val themesArr = JSONArray()
        for (t in stats.visitedThemes) {
            themesArr.put(t.name)
        }
        obj.put("visitedThemes", themesArr)
        val achArr = JSONArray()
        for (a in stats.unlockedAchievements) {
            achArr.put(a.name)
        }
        obj.put("unlockedAchievements", achArr)
        return obj.toString()
    }

    fun decodeStats(raw: String?): PlayerStats {
        if (raw.isNullOrBlank()) return PlayerStats()
        return runCatching {
            val obj = JSONObject(raw)
            val bestScores = mutableMapOf<GameMode, Int>()
            val bestObj = obj.optJSONObject("bestScores")
            if (bestObj != null) {
                val keys = bestObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val mode = GameMode.entries.find { it.name == key }
                    if (mode != null) {
                        bestScores[mode] = bestObj.optInt(key, 0)
                    }
                }
            }

            val visitedThemes = mutableSetOf<ThemeId>()
            val themesArr = obj.optJSONArray("visitedThemes")
            if (themesArr != null) {
                for (i in 0 until themesArr.length()) {
                    val name = themesArr.optString(i)
                    ThemeId.entries.find { it.name == name }?.let { visitedThemes.add(it) }
                }
            }
            if (visitedThemes.isEmpty()) {
                visitedThemes.add(ThemeId.CORAL_SUN)
            }

            val achievements = mutableSetOf<AchievementId>()
            val achArr = obj.optJSONArray("unlockedAchievements")
            if (achArr != null) {
                for (i in 0 until achArr.length()) {
                    val name = achArr.optString(i)
                    AchievementId.entries.find { it.name == name }?.let { achievements.add(it) }
                }
            }

            val lastDaily = if (obj.has("lastDailyCompleted") && !obj.isNull("lastDailyCompleted")) {
                obj.optString("lastDailyCompleted").takeIf { it.isNotBlank() }
            } else {
                null
            }

            PlayerStats(
                bestScores = bestScores,
                highestTile = obj.optInt("highestTile", 0),
                totalGames = obj.optInt("totalGames", 0),
                totalMerges = obj.optInt("totalMerges", 0),
                bestCombo = obj.optInt("bestCombo", 0),
                totalScore = obj.optLong("totalScore", 0L),
                dailyStreak = obj.optInt("dailyStreak", 0),
                lastDailyCompleted = lastDaily,
                visitedThemes = visitedThemes,
                unlockedAchievements = achievements
            )
        }.getOrDefault(PlayerStats())
    }

    fun encodeSession(session: GameSessionState): String {
        val obj = JSONObject()
        obj.put("mode", session.mode.name)
        obj.put("gridSize", session.gridSize)
        obj.put("tiles", encodeTiles(session.tiles))
        obj.put("score", session.score)
        obj.put("moveCount", session.moveCount)
        obj.put("comboCount", session.comboCount)
        obj.put("feverCharge", session.feverCharge.toDouble())
        obj.put("feverMovesRemaining", session.feverMovesRemaining)
        obj.put("feverTriggersInGame", session.feverTriggersInGame)
        obj.put("prismEnergy", session.prismEnergy)
        obj.put("undoCharges", session.undoCharges)
        val histArr = JSONArray()
        for (snap in session.history) {
            histArr.put(encodeSnapshot(snap))
        }
        obj.put("history", histArr)
        if (session.timeRemainingSeconds != null) {
            obj.put("timeRemainingSeconds", session.timeRemainingSeconds)
        }
        obj.put("isGameOver", session.isGameOver)
        obj.put("hasWon2048", session.hasWon2048)
        obj.put("endlessMode", session.endlessMode)
        obj.put("showWinOverlay", session.showWinOverlay)
        obj.put("dailyDateKey", session.dailyDateKey)
        obj.put("dailyCompleted", session.dailyCompleted)
        obj.put("nextTileId", session.nextTileId)
        obj.put("rngStep", session.rngStep)
        return obj.toString()
    }

    fun decodeSession(raw: String?): GameSessionState? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val mode = GameMode.entries.find { it.name == obj.optString("mode") } ?: return null
            val tiles = decodeTiles(obj.optJSONArray("tiles"))
            if (tiles.isEmpty()) return null

            val history = mutableListOf<GameSnapshot>()
            val histArr = obj.optJSONArray("history")
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    val snapObj = histArr.optJSONObject(i) ?: continue
                    history.add(decodeSnapshot(snapObj))
                }
            }

            val timeRem = if (obj.has("timeRemainingSeconds") && !obj.isNull("timeRemainingSeconds")) {
                obj.optInt("timeRemainingSeconds")
            } else {
                mode.timedSeconds
            }

            GameSessionState(
                mode = mode,
                gridSize = obj.optInt("gridSize", mode.gridSize),
                tiles = tiles,
                score = obj.optInt("score", 0),
                moveCount = obj.optInt("moveCount", 0),
                comboCount = obj.optInt("comboCount", 0),
                feverCharge = obj.optDouble("feverCharge", 0.0).toFloat().coerceIn(0f, 1f),
                feverMovesRemaining = obj.optInt("feverMovesRemaining", 0),
                feverTriggersInGame = obj.optInt("feverTriggersInGame", 0),
                prismEnergy = obj.optInt(
                    "prismEnergy",
                    if (mode.hasPowerUps) GameConstants.INITIAL_PRISM_ENERGY else 0
                ),
                undoCharges = obj.optInt(
                    "undoCharges",
                    if (mode.hasPowerUps) GameConstants.INITIAL_UNDO_CHARGES else 0
                ),
                history = history.takeLast(GameConstants.MAX_UNDO_HISTORY),
                timeRemainingSeconds = timeRem,
                isGameOver = obj.optBoolean("isGameOver", false),
                hasWon2048 = obj.optBoolean("hasWon2048", false),
                endlessMode = obj.optBoolean("endlessMode", false),
                showWinOverlay = obj.optBoolean("showWinOverlay", false),
                dailyDateKey = obj.optString("dailyDateKey", ""),
                dailyCompleted = obj.optBoolean("dailyCompleted", false),
                nextTileId = obj.optLong("nextTileId", (tiles.maxOfOrNull { it.id } ?: 0L) + 1L),
                rngStep = obj.optInt("rngStep", 0)
            )
        }.getOrNull()
    }

    private fun encodeTiles(tiles: List<Tile>): JSONArray {
        val arr = JSONArray()
        for (tile in tiles) {
            val t = JSONObject()
            t.put("id", tile.id)
            t.put("value", tile.value)
            t.put("row", tile.row)
            t.put("col", tile.col)
            t.put("prevRow", tile.prevRow)
            t.put("prevCol", tile.prevCol)
            t.put("isNew", tile.isNew)
            t.put("isFrozen", tile.isFrozen)
            tile.mergedFromIds?.let { (a, b) ->
                t.put("mergedFromA", a)
                t.put("mergedFromB", b)
            }
            arr.put(t)
        }
        return arr
    }

    private fun decodeTiles(arr: JSONArray?): List<Tile> {
        if (arr == null) return emptyList()
        val list = mutableListOf<Tile>()
        for (i in 0 until arr.length()) {
            val t = arr.optJSONObject(i) ?: continue
            val row = t.optInt("row", 0)
            val col = t.optInt("col", 0)
            val merged = if (t.has("mergedFromA") && t.has("mergedFromB")) {
                t.optLong("mergedFromA") to t.optLong("mergedFromB")
            } else {
                null
            }
            list.add(
                Tile(
                    id = t.optLong("id", (i + 1).toLong()),
                    value = t.optInt("value", 2),
                    row = row,
                    col = col,
                    prevRow = t.optInt("prevRow", row),
                    prevCol = t.optInt("prevCol", col),
                    isNew = t.optBoolean("isNew", false),
                    mergedFromIds = merged,
                    isFrozen = t.optBoolean("isFrozen", false)
                )
            )
        }
        return list
    }

    private fun encodeSnapshot(snap: GameSnapshot): JSONObject {
        val obj = JSONObject()
        obj.put("tiles", encodeTiles(snap.tiles))
        obj.put("score", snap.score)
        obj.put("moveCount", snap.moveCount)
        obj.put("comboCount", snap.comboCount)
        obj.put("feverCharge", snap.feverCharge.toDouble())
        obj.put("feverMovesRemaining", snap.feverMovesRemaining)
        obj.put("feverTriggersInGame", snap.feverTriggersInGame)
        obj.put("prismEnergy", snap.prismEnergy)
        obj.put("hasWon2048", snap.hasWon2048)
        obj.put("endlessMode", snap.endlessMode)
        obj.put("dailyCompleted", snap.dailyCompleted)
        obj.put("nextTileId", snap.nextTileId)
        return obj
    }

    private fun decodeSnapshot(obj: JSONObject): GameSnapshot {
        val tiles = decodeTiles(obj.optJSONArray("tiles"))
        return GameSnapshot(
            tiles = tiles,
            score = obj.optInt("score", 0),
            moveCount = obj.optInt("moveCount", 0),
            comboCount = obj.optInt("comboCount", 0),
            feverCharge = obj.optDouble("feverCharge", 0.0).toFloat().coerceIn(0f, 1f),
            feverMovesRemaining = obj.optInt("feverMovesRemaining", 0),
            feverTriggersInGame = obj.optInt("feverTriggersInGame", 0),
            prismEnergy = obj.optInt("prismEnergy", GameConstants.INITIAL_PRISM_ENERGY),
            hasWon2048 = obj.optBoolean("hasWon2048", false),
            endlessMode = obj.optBoolean("endlessMode", false),
            dailyCompleted = obj.optBoolean("dailyCompleted", false),
            nextTileId = obj.optLong("nextTileId", (tiles.maxOfOrNull { it.id } ?: 0L) + 1L)
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(value: String?, fallback: T): T {
        if (value.isNullOrBlank()) return fallback
        return enumValues<T>().find { it.name == value } ?: fallback
    }
}

class GameRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): UserSettings {
        return PrismaJsonCodec.decodeSettings(prefs.getString(KEY_SETTINGS, null))
    }

    fun saveSettings(settings: UserSettings) {
        prefs.edit().putString(KEY_SETTINGS, PrismaJsonCodec.encodeSettings(settings)).apply()
    }

    fun loadStats(): PlayerStats {
        return PrismaJsonCodec.decodeStats(prefs.getString(KEY_STATS, null))
    }

    fun saveStats(stats: PlayerStats) {
        prefs.edit().putString(KEY_STATS, PrismaJsonCodec.encodeStats(stats)).apply()
    }

    fun loadLastMode(): GameMode {
        val raw = prefs.getString(KEY_LAST_MODE, null)
        return GameMode.entries.find { it.name == raw } ?: GameMode.PRISMA
    }

    fun saveLastMode(mode: GameMode) {
        prefs.edit().putString(KEY_LAST_MODE, mode.name).apply()
    }

    fun loadSession(mode: GameMode): GameSessionState? {
        val raw = prefs.getString(sessionKey(mode), null)
        return PrismaJsonCodec.decodeSession(raw)
    }

    fun saveSession(session: GameSessionState) {
        prefs.edit().putString(sessionKey(session.mode), PrismaJsonCodec.encodeSession(session)).apply()
    }

    fun clearSession(mode: GameMode) {
        prefs.edit().remove(sessionKey(mode)).apply()
    }

    private fun sessionKey(mode: GameMode): String = "session_${mode.name}"

    companion object {
        private const val PREFS_NAME = "prisma_2048_prefs"
        private const val KEY_SETTINGS = "user_settings"
        private const val KEY_STATS = "player_stats"
        private const val KEY_LAST_MODE = "last_mode"
    }
}
