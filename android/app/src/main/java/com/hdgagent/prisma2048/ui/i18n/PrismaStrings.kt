package com.hdgagent.prisma2048.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.ThemeId

@Immutable
data class ModeCopy(
    val title: String,
    val badge: String,
    val description: String
)

@Immutable
data class ThemeCopy(
    val name: String,
    val subtitle: String,
    val tag: String
)

@Immutable
data class AchievementCopy(
    val title: String,
    val description: String
)

@Immutable
data class HelpRuleCopy(
    val title: String,
    val body: String
)

@Immutable
data class PrismaStrings(
    val appName: String,
    val scoreLabel: String,
    val bestLabel: String,
    val movesLabel: String,
    val highestTileLabel: String,
    val comboPrefix: String,
    val feverLabel: String,
    val feverActiveFormat: (Int) -> String,
    val prismEnergyLabel: String,
    val undoLabel: String,
    val swapLabel: String,
    val zapLabel: String,
    val newGameLabel: String,
    val cancelLabel: String,
    val closeLabel: String,
    val dailyLabel: String,
    val dailyCompletedBadge: String,
    val blitzLabel: String,
    val frostHintBadge: String,
    val swapBannerPickFirst: String,
    val swapBannerPickSecond: String,
    val doubleFusionCallout: String,
    val tripleFusionCallout: String,
    val megaFusionCallout: String,
    val feverTriggeredCallout: String,
    val thawedCallout: String,
    val zappedCallout: String,
    val newBestRibbon: String,
    // Victory & Game Over overlays
    val victoryTitle: String,
    val victorySubtitle: String,
    val continueEndlessButton: String,
    val playAgainButton: String,
    val gameOverTitle: String,
    val gameOverBlitzTitle: String,
    val gameOverSubtitle: String,
    val rescueUndoButton: String,
    val finalScoreLabel: String,
    val bestComboLabel: String,
    // New Game confirmation
    val confirmNewGameTitle: String,
    val confirmNewGameBody: String,
    val confirmNewGameAction: String,
    // Achievement toast
    val achievementUnlockedHeader: String,
    // Bottom Sheets headers
    val modesSheetTitle: String,
    val modesSheetSubtitle: String,
    val modeBestFormat: (Int) -> String,
    val themesSheetTitle: String,
    val themesSheetSubtitle: String,
    val statsSheetTitle: String,
    val statsSheetSubtitle: String,
    val statTotalGames: String,
    val statTotalMerges: String,
    val statDailyStreak: String,
    val statBestCombo: String,
    val achievementsHeader: String,
    val achievementsProgressFormat: (Int, Int) -> String,
    val settingsSheetTitle: String,
    val languageLabel: String,
    val soundLabel: String,
    val soundDescription: String,
    val hapticsLabel: String,
    val hapticsDescription: String,
    val reducedMotionLabel: String,
    val reducedMotionDescription: String,
    val howToPlayHeader: String,
    val helpRules: List<HelpRuleCopy>,
    val aboutTagline: String,
    val aboutPrivacyBadge: String,
    // Content descriptors
    val cdOpenModes: String,
    val cdOpenThemes: String,
    val cdOpenStats: String,
    val cdOpenSettings: String,
    val cdNewGame: String,
    val cdCompanionLumi: String,
    // Boutique v2.0 visual labels
    val forgedTilesHeader: String,
    val medalUnlockedTag: String,
    val medalLockedTag: String,
    val guideMergeTag: String,
    val guideComboTag: String,
    val guidePowersTag: String,
    val reducedMotionShortLabel: String,
    // Maps
    val modes: Map<GameMode, ModeCopy>,
    val themes: Map<ThemeId, ThemeCopy>,
    val achievements: Map<AchievementId, AchievementCopy>
) {
    fun modeCopy(mode: GameMode): ModeCopy = modes.getValue(mode)
    fun themeCopy(themeId: ThemeId): ThemeCopy = themes.getValue(themeId)
    fun achievementCopy(id: AchievementId): AchievementCopy = achievements.getValue(id)
}

val FrenchStrings = PrismaStrings(
    appName = "PRISMA 2048",
    scoreLabel = "SCORE",
    bestLabel = "RECORD",
    movesLabel = "COUPS",
    highestTileLabel = "MAX",
    comboPrefix = "COMBO",
    feverLabel = "JAUGE PRISME",
    feverActiveFormat = { moves -> "MODE PRISME ×2 • $moves" },
    prismEnergyLabel = "ÉNERGIE PRISME",
    undoLabel = "Annuler",
    swapLabel = "Échanger",
    zapLabel = "Éclair 2",
    newGameLabel = "Nouvelle",
    cancelLabel = "Annuler",
    closeLabel = "Fermer",
    dailyLabel = "DÉFI DU JOUR",
    dailyCompletedBadge = "VALIDÉ",
    blitzLabel = "BLITZ",
    frostHintBadge = "GLACE",
    swapBannerPickFirst = "1re tuile à échanger",
    swapBannerPickSecond = "2e tuile à inverser",
    doubleFusionCallout = "DOUBLE !",
    tripleFusionCallout = "TRIPLE !",
    megaFusionCallout = "MÉGA !",
    feverTriggeredCallout = "PRISME ×2 !",
    thawedCallout = "DÉGEL !",
    zappedCallout = "ÉCLAIR !",
    newBestRibbon = "NOUVEAU RECORD",
    victoryTitle = "SUPERNOVA 2048 !",
    victorySubtitle = "Tuile prismatique forgée.",
    continueEndlessButton = "Mode infini",
    playAgainButton = "Rejouer",
    gameOverTitle = "Partie terminée",
    gameOverBlitzTitle = "Temps écoulé",
    gameOverSubtitle = "Prêt pour un nouveau record ?",
    rescueUndoButton = "Annuler",
    finalScoreLabel = "Score",
    bestComboLabel = "Combo max",
    confirmNewGameTitle = "Nouvelle partie ?",
    confirmNewGameBody = "La grille en cours sera réinitialisée.",
    confirmNewGameAction = "Rejouer",
    achievementUnlockedHeader = "TROPHÉE",
    modesSheetTitle = "Modes",
    modesSheetSubtitle = "",
    modeBestFormat = { best -> if (best > 0) "★ $best" else "—" },
    themesSheetTitle = "Univers",
    themesSheetSubtitle = "",
    statsSheetTitle = "Trophées",
    statsSheetSubtitle = "",
    statTotalGames = "Parties",
    statTotalMerges = "Fusions",
    statDailyStreak = "Série",
    statBestCombo = "Combo",
    achievementsHeader = "Succès",
    achievementsProgressFormat = { unlocked, total -> "$unlocked / $total" },
    settingsSheetTitle = "Réglages",
    languageLabel = "Langue",
    soundLabel = "Audio",
    soundDescription = "Synthétiseur harmonique",
    hapticsLabel = "Haptique",
    hapticsDescription = "Vibrations tactiles",
    reducedMotionLabel = "Mouvements réduits",
    reducedMotionDescription = "Allège les animations",
    howToPlayHeader = "Guide",
    helpRules = listOf(
        HelpRuleCopy(
            title = "Glisser & Fusionner",
            body = "Assemblez deux tuiles identiques jusqu'à 2048 et au-delà."
        ),
        HelpRuleCopy(
            title = "Combos & Prisme ×2",
            body = "Enchaînez les fusions (jusqu'à ×3) pour charger 5 coups doublés."
        ),
        HelpRuleCopy(
            title = "Pouvoirs",
            body = "3 retours · Échange (60) · Éclair sur les 2 (85)."
        ),
        HelpRuleCopy(
            title = "Mode Givre",
            body = "Fusionnez près d'une tuile gelée pour la libérer."
        )
    ),
    aboutTagline = "PRISMA 2048 • v${com.hdgagent.prisma2048.BuildConfig.VERSION_NAME}",
    aboutPrivacyBadge = "Hors-ligne • Zéro pub • Zéro traceur",
    cdOpenModes = "Choisir un mode",
    cdOpenThemes = "Changer d'univers",
    cdOpenStats = "Trophées et stats",
    cdOpenSettings = "Réglages et guide",
    cdNewGame = "Nouvelle partie",
    cdCompanionLumi = "Lumi, compagnon Prisme",
    forgedTilesHeader = "Collection",
    medalUnlockedTag = "OBTENU",
    medalLockedTag = "À DÉBLOQUER",
    guideMergeTag = "Fusion",
    guideComboTag = "Prisme",
    guidePowersTag = "Pouvoirs",
    reducedMotionShortLabel = "Calme",
    modes = mapOf(
        GameMode.PRISMA to ModeCopy(
            title = "Prisma",
            badge = "4×4",
            description = "Combos, Prisme ×2 et pouvoirs."
        ),
        GameMode.CLASSIC to ModeCopy(
            title = "Classique",
            badge = "PUR",
            description = "2048 pur, sans pouvoirs."
        ),
        GameMode.DAILY to ModeCopy(
            title = "Défi du Jour",
            badge = "JOUR",
            description = "Grille unique quotidienne."
        ),
        GameMode.BLITZ to ModeCopy(
            title = "Blitz 2 min",
            badge = "2m",
            description = "120 s + bonus par fusion."
        ),
        GameMode.FROST to ModeCopy(
            title = "Givre",
            badge = "GLACE",
            description = "Dégelez les tuiles bloquées."
        ),
        GameMode.MINI_3X3 to ModeCopy(
            title = "Mini 3×3",
            badge = "3×3",
            description = "Format compact et nerveux."
        ),
        GameMode.MEGA_5X5 to ModeCopy(
            title = "Méga 5×5",
            badge = "5×5",
            description = "Grand plateau pour 4096+."
        )
    ),
    themes = mapOf(
        ThemeId.CORAL_SUN to ThemeCopy(
            name = "Soleil Corail",
            subtitle = "Céramique chaude & coucher de soleil",
            tag = "CLAIR"
        ),
        ThemeId.AURORA_GLASS to ThemeCopy(
            name = "Aurore Boréale",
            subtitle = "Fjord nordique & éclats polaires",
            tag = "SOMBRE"
        ),
        ThemeId.KYOTO_SAKURA to ThemeCopy(
            name = "Kyoto Sakura",
            subtitle = "Washi crème, matcha & feuille d'or",
            tag = "CLAIR"
        ),
        ThemeId.NEON_ARCADE to ThemeCopy(
            name = "Néon Arcade",
            subtitle = "Graphite minuit, cyan & chrome",
            tag = "SOMBRE"
        ),
        ThemeId.HIGH_CONTRAST to ThemeCopy(
            name = "Haut Contraste",
            subtitle = "Okabe-Ito + motifs géométriques",
            tag = "ACCESS."
        )
    ),
    achievements = mapOf(
        AchievementId.FIRST_SPARK to AchievementCopy("Première Étincelle", "Effectuez votre toute première fusion."),
        AchievementId.REACH_128 to AchievementCopy("Éclat Doré", "Forgez une tuile 128."),
        AchievementId.REACH_512 to AchievementCopy("Cœur Solaire", "Forgez une tuile 512."),
        AchievementId.REACH_1024 to AchievementCopy("Lueur Turquoise", "Forgez une tuile 1024."),
        AchievementId.LEGEND_2048 to AchievementCopy("Légende 2048", "Atteignez la mythique tuile 2048 !"),
        AchievementId.BEYOND_4096 to AchievementCopy("Au-delà du Prisme", "Continuez en infini et atteignez 4096."),
        AchievementId.TRANSCEND_8192 to AchievementCopy("Transcendance 8192", "Atteignez la tuile légendaire 8192."),
        AchievementId.COMBO_3 to AchievementCopy("Rythme Parfait", "Réalisez un combo de 3 fusions d'affilée."),
        AchievementId.COMBO_5 to AchievementCopy("Maître du Tempo", "Réalisez un combo de 5 fusions d'affilée."),
        AchievementId.COMBO_8 to AchievementCopy("Symphonie Infinie", "Enchaînez un combo magistral de 8 fusions."),
        AchievementId.FEVER_FIRST to AchievementCopy("Fièvre Prismatique", "Déclenchez le Mode Prisme ×2 pour la première fois."),
        AchievementId.FEVER_MASTER to AchievementCopy("Maître du Prisme", "Déclenchez 3 Modes Prisme en une partie ou fusionnez 256+ en Mode Prisme."),
        AchievementId.TRIPLE_FUSION to AchievementCopy("Triple Réaction", "Fusionnez au moins 3 paires en un seul coup !"),
        AchievementId.TACTICAL_SWAP to AchievementCopy("Coup de Maître", "Utilisez le pouvoir Échanger pour inverser deux tuiles."),
        AchievementId.ZAP_CLEANER to AchievementCopy("Foudre Purificatrice", "Utilisez Éclair 2 pour nettoyer la grille."),
        AchievementId.DAILY_HERO to AchievementCopy("Héros du Jour", "Atteignez 2048 lors d'un Défi du Jour."),
        AchievementId.BLITZ_SCORER to AchievementCopy("Éclair du Chrono", "Dépassez 3 000 points en mode Blitz."),
        AchievementId.WORLD_EXPLORER to AchievementCopy("Explorateur Chromat.", "Essayez les 5 univers visuels dans le Studio.")
    )
)

val EnglishStrings = PrismaStrings(
    appName = "PRISMA 2048",
    scoreLabel = "SCORE",
    bestLabel = "BEST",
    movesLabel = "MOVES",
    highestTileLabel = "MAX",
    comboPrefix = "COMBO",
    feverLabel = "PRISM FEVER",
    feverActiveFormat = { moves -> "PRISM FEVER ×2 • $moves" },
    prismEnergyLabel = "PRISM ENERGY",
    undoLabel = "Undo",
    swapLabel = "Swap",
    zapLabel = "Zap 2s",
    newGameLabel = "New",
    cancelLabel = "Cancel",
    closeLabel = "Close",
    dailyLabel = "DAILY",
    dailyCompletedBadge = "DONE",
    blitzLabel = "BLITZ",
    frostHintBadge = "FROST",
    swapBannerPickFirst = "Pick 1st tile to swap",
    swapBannerPickSecond = "Pick 2nd tile to swap",
    doubleFusionCallout = "DOUBLE!",
    tripleFusionCallout = "TRIPLE!",
    megaFusionCallout = "MEGA!",
    feverTriggeredCallout = "PRISM ×2!",
    thawedCallout = "THAWED!",
    zappedCallout = "ZAP!",
    newBestRibbon = "NEW BEST",
    victoryTitle = "2048 SUPERNOVA!",
    victorySubtitle = "Prismatic tile forged.",
    continueEndlessButton = "Endless Mode",
    playAgainButton = "Play Again",
    gameOverTitle = "Game Over",
    gameOverBlitzTitle = "Time's Up",
    gameOverSubtitle = "Ready for a new record?",
    rescueUndoButton = "Undo",
    finalScoreLabel = "Score",
    bestComboLabel = "Best Combo",
    confirmNewGameTitle = "New game?",
    confirmNewGameBody = "Your current board will reset.",
    confirmNewGameAction = "Restart",
    achievementUnlockedHeader = "TROPHY",
    modesSheetTitle = "Modes",
    modesSheetSubtitle = "",
    modeBestFormat = { best -> if (best > 0) "★ $best" else "—" },
    themesSheetTitle = "Worlds",
    themesSheetSubtitle = "",
    statsSheetTitle = "Trophies",
    statsSheetSubtitle = "",
    statTotalGames = "Games",
    statTotalMerges = "Merges",
    statDailyStreak = "Streak",
    statBestCombo = "Combo",
    achievementsHeader = "Achievements",
    achievementsProgressFormat = { unlocked, total -> "$unlocked / $total" },
    settingsSheetTitle = "Settings",
    languageLabel = "Language",
    soundLabel = "Audio",
    soundDescription = "Harmonic synth chimes",
    hapticsLabel = "Haptics",
    hapticsDescription = "Tactile pulse feedback",
    reducedMotionLabel = "Reduced Motion",
    reducedMotionDescription = "Calmer visual effects",
    howToPlayHeader = "Guide",
    helpRules = listOf(
        HelpRuleCopy(
            title = "Swipe & Merge",
            body = "Match equal tiles to climb to 2048 and beyond."
        ),
        HelpRuleCopy(
            title = "Combos & Prism ×2",
            body = "Chain merges (up to ×3) to charge 5 double-score moves."
        ),
        HelpRuleCopy(
            title = "Power-Ups",
            body = "3 Undos · Swap (60) · Zap all 2s (85)."
        ),
        HelpRuleCopy(
            title = "Frost Mode",
            body = "Merge next to frozen tiles to thaw them."
        )
    ),
    aboutTagline = "PRISMA 2048 • v${com.hdgagent.prisma2048.BuildConfig.VERSION_NAME}",
    aboutPrivacyBadge = "Offline • Zero Ads • Zero Trackers",
    cdOpenModes = "Choose mode",
    cdOpenThemes = "Change world",
    cdOpenStats = "Trophies & stats",
    cdOpenSettings = "Settings & guide",
    cdNewGame = "New game",
    cdCompanionLumi = "Lumi, Prism companion",
    forgedTilesHeader = "Collection",
    medalUnlockedTag = "UNLOCKED",
    medalLockedTag = "LOCKED",
    guideMergeTag = "Merge",
    guideComboTag = "Fever",
    guidePowersTag = "Powers",
    reducedMotionShortLabel = "Calm",
    modes = mapOf(
        GameMode.PRISMA to ModeCopy(
            title = "Prisma",
            badge = "4×4",
            description = "Combos, Prism ×2 & power-ups."
        ),
        GameMode.CLASSIC to ModeCopy(
            title = "Classic",
            badge = "PURE",
            description = "Pure 2048 without power-ups."
        ),
        GameMode.DAILY to ModeCopy(
            title = "Daily",
            badge = "DAY",
            description = "Same seeded board every day."
        ),
        GameMode.BLITZ to ModeCopy(
            title = "Blitz 2m",
            badge = "2m",
            description = "120s rush with merge time bonus."
        ),
        GameMode.FROST to ModeCopy(
            title = "Frost",
            badge = "ICE",
            description = "Thaw locked tiles by merging nearby."
        ),
        GameMode.MINI_3X3 to ModeCopy(
            title = "Mini 3×3",
            badge = "3×3",
            description = "Compact high-tension grid."
        ),
        GameMode.MEGA_5X5 to ModeCopy(
            title = "Mega 5×5",
            badge = "5×5",
            description = "Grand board built for 4096+."
        )
    ),
    themes = mapOf(
        ThemeId.CORAL_SUN to ThemeCopy(
            name = "Coral Sun",
            subtitle = "Warm ceramic & sunset spectrum",
            tag = "LIGHT"
        ),
        ThemeId.AURORA_GLASS to ThemeCopy(
            name = "Aurora Glass",
            subtitle = "Nordic fjord & polar glow",
            tag = "DARK"
        ),
        ThemeId.KYOTO_SAKURA to ThemeCopy(
            name = "Kyoto Sakura",
            subtitle = "Washi cream, matcha & gold leaf",
            tag = "LIGHT"
        ),
        ThemeId.NEON_ARCADE to ThemeCopy(
            name = "Neon Arcade",
            subtitle = "Midnight graphite, cyan & chrome",
            tag = "DARK"
        ),
        ThemeId.HIGH_CONTRAST to ThemeCopy(
            name = "High Contrast",
            subtitle = "Okabe-Ito + geometric marks",
            tag = "ACCESS."
        )
    ),
    achievements = mapOf(
        AchievementId.FIRST_SPARK to AchievementCopy("First Spark", "Complete your very first tile merge."),
        AchievementId.REACH_128 to AchievementCopy("Golden Glint", "Forge a 128 tile."),
        AchievementId.REACH_512 to AchievementCopy("Solar Core", "Forge a 512 tile."),
        AchievementId.REACH_1024 to AchievementCopy("Turquoise Glow", "Forge a 1024 tile."),
        AchievementId.LEGEND_2048 to AchievementCopy("2048 Legend", "Reach the iconic 2048 prismatic tile!"),
        AchievementId.BEYOND_4096 to AchievementCopy("Beyond the Prism", "Push into endless mode and forge 4096."),
        AchievementId.TRANSCEND_8192 to AchievementCopy("8192 Transcendence", "Reach the mythic 8192 tile."),
        AchievementId.COMBO_3 to AchievementCopy("In the Groove", "Hit a 3-move merge combo streak."),
        AchievementId.COMBO_5 to AchievementCopy("Tempo Master", "Hit a 5-move merge combo streak."),
        AchievementId.COMBO_8 to AchievementCopy("Prism Symphony", "Chain an extraordinary 8-move combo."),
        AchievementId.FEVER_FIRST to AchievementCopy("Prism Fever", "Activate 2× Prism Fever mode for the first time."),
        AchievementId.FEVER_MASTER to AchievementCopy("Prism Master", "Trigger Prism Fever 3 times in one game or merge 256+ during Fever."),
        AchievementId.TRIPLE_FUSION to AchievementCopy("Triple Fusion", "Merge 3 or more pairs in a single move!"),
        AchievementId.TACTICAL_SWAP to AchievementCopy("Masterstroke", "Use the Swap power-up to switch two tiles."),
        AchievementId.ZAP_CLEANER to AchievementCopy("Lightning Sweep", "Use Zap 2s to clear low tiles from the board."),
        AchievementId.DAILY_HERO to AchievementCopy("Daily Hero", "Reach 2048 in a Daily Challenge run."),
        AchievementId.BLITZ_SCORER to AchievementCopy("Blitz Sprinter", "Score over 3,000 points in Blitz mode."),
        AchievementId.WORLD_EXPLORER to AchievementCopy("World Explorer", "Experience all 5 visual worlds in Theme Studio.")
    )
)

fun prismaStrings(language: AppLanguage): PrismaStrings = when (language) {
    AppLanguage.FR -> FrenchStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalPrismaStrings = staticCompositionLocalOf { FrenchStrings }
