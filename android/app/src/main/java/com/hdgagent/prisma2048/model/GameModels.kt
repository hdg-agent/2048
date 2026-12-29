package com.hdgagent.prisma2048.model

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

enum class GameMode(
    val gridSize: Int,
    val hasPowerUps: Boolean,
    val timedSeconds: Int?,
    val hasIceBlocks: Boolean,
    val isDaily: Boolean
) {
    CLASSIC(4, false, null, false, false),
    PRISMA(4, true, null, false, false),
    DAILY(4, true, null, false, true),
    BLITZ(4, true, 120, false, false),
    MEGA_5X5(5, true, null, false, false),
    MINI_3X3(3, true, null, false, false),
    FROST(4, true, null, true, false)
}

enum class ThemeId {
    CORAL_SUN,
    AURORA_GLASS,
    KYOTO_SAKURA,
    NEON_ARCADE,
    HIGH_CONTRAST
}

enum class AppLanguage {
    FR,
    EN
}

enum class PowerUpType {
    UNDO,
    SWAP,
    ZAP_LOW
}

enum class AchievementId {
    FIRST_SPARK,
    REACH_128,
    REACH_512,
    REACH_1024,
    LEGEND_2048,
    BEYOND_4096,
    TRANSCEND_8192,
    COMBO_3,
    COMBO_5,
    COMBO_8,
    FEVER_FIRST,
    FEVER_MASTER,
    TRIPLE_FUSION,
    TACTICAL_SWAP,
    ZAP_CLEANER,
    DAILY_HERO,
    BLITZ_SCORER,
    WORLD_EXPLORER
}

data class Tile(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val prevRow: Int = row,
    val prevCol: Int = col,
    val isNew: Boolean = false,
    val mergedFromIds: Pair<Long, Long>? = null,
    val isFrozen: Boolean = false
)

data class MergeEvent(
    val value: Int,
    val row: Int,
    val col: Int,
    val pointsEarned: Int,
    val comboCount: Int,
    val isFever: Boolean
)

data class MoveEffect(
    val id: Long,
    val merges: List<MergeEvent>,
    val totalPointsGained: Int,
    val comboCount: Int,
    val multiMergeCount: Int,
    val triggeredFever: Boolean,
    val feverMovesRemaining: Int,
    val thawedCount: Int,
    val reached2048Now: Boolean,
    val unlockedAchievements: List<AchievementId>,
    val powerUpUsed: PowerUpType? = null,
    val zappedPositions: List<Pair<Int, Int>> = emptyList()
)

data class PlayerStats(
    val bestScores: Map<GameMode, Int> = emptyMap(),
    val highestTile: Int = 0,
    val totalGames: Int = 0,
    val totalMerges: Int = 0,
    val bestCombo: Int = 0,
    val totalScore: Long = 0L,
    val dailyStreak: Int = 0,
    val lastDailyCompleted: String? = null,
    val visitedThemes: Set<ThemeId> = setOf(ThemeId.CORAL_SUN),
    val unlockedAchievements: Set<AchievementId> = emptySet()
)

data class UserSettings(
    val themeId: ThemeId = ThemeId.CORAL_SUN,
    val language: AppLanguage = AppLanguage.FR,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false
)

data class GameUiState(
    val mode: GameMode = GameMode.PRISMA,
    val gridSize: Int = 4,
    val tiles: List<Tile> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val moveCount: Int = 0,
    val comboCount: Int = 0,
    val feverCharge: Float = 0f,
    val feverMovesRemaining: Int = 0,
    val prismEnergy: Int = 0,
    val undoCharges: Int = 3,
    val canUndo: Boolean = false,
    val swapModeActive: Boolean = false,
    val selectedSwapTileId: Long? = null,
    val timeRemainingSeconds: Int? = null,
    val isGameOver: Boolean = false,
    val hasWon2048: Boolean = false,
    val endlessMode: Boolean = false,
    val showWinOverlay: Boolean = false,
    val dailyDateKey: String = "",
    val dailyCompleted: Boolean = false,
    val lastEffect: MoveEffect? = null,
    val blockedMoveEvent: Pair<Long, Direction>? = null,
    val pendingAchievementBanner: AchievementId? = null,
    val settings: UserSettings = UserSettings(),
    val stats: PlayerStats = PlayerStats()
)
