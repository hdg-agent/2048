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
    swapBannerPickFirst = "Touchez une 1re tuile à échanger",
    swapBannerPickSecond = "Touchez la 2e tuile pour inverser",
    doubleFusionCallout = "DOUBLE FUSION !",
    tripleFusionCallout = "TRIPLE FUSION !",
    megaFusionCallout = "MÉGA FUSION !",
    feverTriggeredCallout = "MODE PRISME !",
    thawedCallout = "DÉGEL !",
    zappedCallout = "ÉCLAIR !",
    newBestRibbon = "NOUVEAU RECORD !",
    victoryTitle = "SUPERNOVA 2048 !",
    victorySubtitle = "Vous avez forgé la tuile prismatique. Prêt à repousser les limites ?",
    continueEndlessButton = "Continuer en infini",
    playAgainButton = "Rejouer",
    gameOverTitle = "Partie terminée",
    gameOverBlitzTitle = "Temps écoulé !",
    gameOverSubtitle = "Chaque fusion vous rapproche de votre prochain record.",
    rescueUndoButton = "Sauver avec Annuler",
    finalScoreLabel = "Score final",
    bestComboLabel = "Meilleur combo",
    confirmNewGameTitle = "Nouvelle partie ?",
    confirmNewGameBody = "Votre progression actuelle sur ce plateau sera réinitialisée.",
    confirmNewGameAction = "Recommencer",
    achievementUnlockedHeader = "SUCCÈS DÉBLOQUÉ",
    modesSheetTitle = "Modes de jeu",
    modesSheetSubtitle = "7 façons de maîtriser la grille",
    modeBestFormat = { best -> if (best > 0) "Record : $best" else "Aucun record" },
    themesSheetTitle = "Studio de thèmes",
    themesSheetSubtitle = "5 univers chromatiques façonnés à la main",
    statsSheetTitle = "Trophées & Statistiques",
    statsSheetSubtitle = "Votre parcours prismatique",
    statTotalGames = "Parties",
    statTotalMerges = "Fusions",
    statDailyStreak = "Série Défi",
    statBestCombo = "Combo Max",
    achievementsHeader = "Succès",
    achievementsProgressFormat = { unlocked, total -> "$unlocked / $total débloqués" },
    settingsSheetTitle = "Réglages & Guide",
    languageLabel = "Langue",
    soundLabel = "Synthétiseur audio",
    soundDescription = "Accords harmoniques pentatoniques à chaque fusion",
    hapticsLabel = "Retours haptiques",
    hapticsDescription = "Impulsions tactiles graduées selon la valeur des tuiles",
    reducedMotionLabel = "Mouvements réduits",
    reducedMotionDescription = "Désactive secousses, bokeh animé et particules intenses",
    howToPlayHeader = "Comment jouer",
    helpRules = listOf(
        HelpRuleCopy(
            title = "Glissez & Fusionnez",
            body = "Balayez dans 4 directions pour faire glisser toutes les tuiles. Deux tuiles identiques fusionnent en doublant leur valeur jusqu'à 2048 et au-delà."
        ),
        HelpRuleCopy(
            title = "Combos & Mode Prisme",
            body = "Enchaînez les fusions sans interruption pour grimper le multiplicateur jusqu'à ×3 et remplir la jauge Prisme : 5 coups en points doublés !"
        ),
        HelpRuleCopy(
            title = "Pouvoirs tactiques",
            body = "Cumulez de l'énergie Prisme en fusionnant pour utiliser Annuler, Échanger deux tuiles (30⚡) ou Éclair 2 pour pulvériser tous les 2 (45⚡)."
        ),
        HelpRuleCopy(
            title = "Tuiles givrées (Mode Givre)",
            body = "Les tuiles gelées restent ancrées jusqu'à ce qu'une fusion adjacente les fasse fondre avec un bonus de points."
        )
    ),
    aboutTagline = "PRISMA 2048 • v1.0.0",
    aboutPrivacyBadge = "100% Hors-ligne • Zéro pub • Zéro traceur",
    cdOpenModes = "Choisir un mode de jeu",
    cdOpenThemes = "Changer de thème",
    cdOpenStats = "Voir trophées et statistiques",
    cdOpenSettings = "Ouvrir réglages et aide",
    cdNewGame = "Nouvelle partie",
    modes = mapOf(
        GameMode.PRISMA to ModeCopy(
            title = "Prisma 4×4",
            badge = "SIGNATURE",
            description = "L'expérience phare : combos, Mode Prisme ×2 et pouvoirs tactiques."
        ),
        GameMode.CLASSIC to ModeCopy(
            title = "Classique 4×4",
            badge = "PUR",
            description = "Le 2048 pur et authentique, sans pouvoirs ni artifices."
        ),
        GameMode.DAILY to ModeCopy(
            title = "Défi du Jour",
            badge = "QUOTIDIEN",
            description = "Même tirage déterministe chaque jour pour entretenir votre série."
        ),
        GameMode.BLITZ to ModeCopy(
            title = "Blitz 2 min",
            badge = "CHRONO",
            description = "120 secondes intenses : chaque fusion ajoute du temps bonus !"
        ),
        GameMode.FROST to ModeCopy(
            title = "Givre 4×4",
            badge = "TACTIQUE",
            description = "Des tuiles gelées verrouillent la grille. Fusionnez à côté pour dégeler !"
        ),
        GameMode.MINI_3X3 to ModeCopy(
            title = "Mini 3×3",
            badge = "NERVEUX",
            description = "Grille ultra-compacte où chaque glissement compte."
        ),
        GameMode.MEGA_5X5 to ModeCopy(
            title = "Méga 5×5",
            badge = "GRAND FORMAT",
            description = "Vaste plateau pour viser 4096, 8192 et des combos géants."
        )
    ),
    themes = mapOf(
        ThemeId.CORAL_SUN to ThemeCopy(
            name = "Soleil Corail",
            subtitle = "Albâtre ensoleillé, céramique chaude et spectre coucher de soleil",
            tag = "CLAIR"
        ),
        ThemeId.AURORA_GLASS to ThemeCopy(
            name = "Aurore Boréale",
            subtitle = "Ardoise de fjord nordique, verre dépoli et éclats bioluminescents",
            tag = "SOMBRE"
        ),
        ThemeId.KYOTO_SAKURA to ThemeCopy(
            name = "Kyoto Sakura",
            subtitle = "Papier washi crème, pétales de cerisier, matcha et feuille d'or",
            tag = "CLAIR"
        ),
        ThemeId.NEON_ARCADE to ThemeCopy(
            name = "Néon Arcade",
            subtitle = "Graphite minuit, lime électrique, cyan laser et chrome vif",
            tag = "SOMBRE"
        ),
        ThemeId.HIGH_CONTRAST to ThemeCopy(
            name = "Haut Contraste",
            subtitle = "Palette Okabe-Ito daltonien-compatible + motifs géométriques",
            tag = "ACCESSIBLE"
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
    swapBannerPickFirst = "Tap the 1st tile to swap",
    swapBannerPickSecond = "Tap the 2nd tile to swap positions",
    doubleFusionCallout = "DOUBLE FUSION!",
    tripleFusionCallout = "TRIPLE FUSION!",
    megaFusionCallout = "MEGA FUSION!",
    feverTriggeredCallout = "PRISM FEVER!",
    thawedCallout = "THAWED!",
    zappedCallout = "ZAPPED!",
    newBestRibbon = "NEW BEST!",
    victoryTitle = "2048 SUPERNOVA!",
    victorySubtitle = "You forged the prismatic tile. Ready to push into endless territory?",
    continueEndlessButton = "Continue Endless",
    playAgainButton = "Play Again",
    gameOverTitle = "Game Over",
    gameOverBlitzTitle = "Time's Up!",
    gameOverSubtitle = "Every merge sharpens your next high-score run.",
    rescueUndoButton = "Rescue with Undo",
    finalScoreLabel = "Final Score",
    bestComboLabel = "Best Combo",
    confirmNewGameTitle = "Start a new game?",
    confirmNewGameBody = "Your current board progress in this mode will be reset.",
    confirmNewGameAction = "Restart",
    achievementUnlockedHeader = "ACHIEVEMENT UNLOCKED",
    modesSheetTitle = "Game Modes",
    modesSheetSubtitle = "7 distinct ways to master the grid",
    modeBestFormat = { best -> if (best > 0) "Best: $best" else "No record yet" },
    themesSheetTitle = "Theme Studio",
    themesSheetSubtitle = "5 handcrafted visual worlds",
    statsSheetTitle = "Trophies & Stats",
    statsSheetSubtitle = "Your prismatic journey",
    statTotalGames = "Games",
    statTotalMerges = "Merges",
    statDailyStreak = "Daily Streak",
    statBestCombo = "Best Combo",
    achievementsHeader = "Achievements",
    achievementsProgressFormat = { unlocked, total -> "$unlocked / $total unlocked" },
    settingsSheetTitle = "Settings & Guide",
    languageLabel = "Language",
    soundLabel = "Procedural Audio",
    soundDescription = "Pentatonic harmonic marimba chimes scaling with every merge",
    hapticsLabel = "Tactile Haptics",
    hapticsDescription = "Graduated vibration pulses tuned to tile values and combos",
    reducedMotionLabel = "Reduced Motion",
    reducedMotionDescription = "Disables screen shake, drifting bokeh, and intense bursts",
    howToPlayHeader = "How to Play",
    helpRules = listOf(
        HelpRuleCopy(
            title = "Swipe & Merge",
            body = "Swipe in any of 4 directions to glide all tiles. Matching numbers fuse and double on impact—build your way to 2048 and beyond."
        ),
        HelpRuleCopy(
            title = "Combos & Prism Fever",
            body = "Chain merges on consecutive moves to ramp your multiplier up to ×3 and charge Prism Fever for 5 moves of double points!"
        ),
        HelpRuleCopy(
            title = "Tactical Power-Ups",
            body = "Earn Prism Energy with every merge to trigger Undo, Swap any two tiles (30⚡), or Zap 2s to shatter all value-2 tiles (45⚡)."
        ),
        HelpRuleCopy(
            title = "Frozen Tiles (Frost Mode)",
            body = "Ice-locked tiles stay anchored until an adjacent merge thaws them for bonus points."
        )
    ),
    aboutTagline = "PRISMA 2048 • v1.0.0",
    aboutPrivacyBadge = "100% Offline • Zero Ads • Zero Trackers",
    cdOpenModes = "Choose game mode",
    cdOpenThemes = "Open theme studio",
    cdOpenStats = "Open trophies and stats",
    cdOpenSettings = "Open settings and guide",
    cdNewGame = "Start new game",
    modes = mapOf(
        GameMode.PRISMA to ModeCopy(
            title = "Prisma 4×4",
            badge = "SIGNATURE",
            description = "The flagship experience: combos, 2× Prism Fever, and tactical power-ups."
        ),
        GameMode.CLASSIC to ModeCopy(
            title = "Classic 4×4",
            badge = "PURE",
            description = "Pure, timeless 2048 without power-ups or modifiers."
        ),
        GameMode.DAILY to ModeCopy(
            title = "Daily Challenge",
            badge = "DAILY",
            description = "Same deterministic board seed every day—build your winning streak."
        ),
        GameMode.BLITZ to ModeCopy(
            title = "Blitz 2 Min",
            badge = "TIMED",
            description = "120 high-voltage seconds where every merge adds bonus time!"
        ),
        GameMode.FROST to ModeCopy(
            title = "Frost 4×4",
            badge = "TACTICAL",
            description = "Crystalline frozen tiles lock spots until adjacent merges thaw them."
        ),
        GameMode.MINI_3X3 to ModeCopy(
            title = "Mini 3×3",
            badge = "TIGHT",
            description = "Ultra-compact puzzle grid where every single swipe matters."
        ),
        GameMode.MEGA_5X5 to ModeCopy(
            title = "Mega 5×5",
            badge = "EPIC",
            description = "Expansive board crafted for 4096, 8192, and gigantic combos."
        )
    ),
    themes = mapOf(
        ThemeId.CORAL_SUN to ThemeCopy(
            name = "Coral Sun",
            subtitle = "Sunlit alabaster, tactile terracotta ceramic & sunset spectrum",
            tag = "LIGHT"
        ),
        ThemeId.AURORA_GLASS to ThemeCopy(
            name = "Aurora Glass",
            subtitle = "Deep Nordic fjord slate, frosted cells & bioluminescent mint-gold",
            tag = "DARK"
        ),
        ThemeId.KYOTO_SAKURA to ThemeCopy(
            name = "Kyoto Sakura",
            subtitle = "Warm washi paper, sakura petals, matcha jade & gold leaf",
            tag = "LIGHT"
        ),
        ThemeId.NEON_ARCADE to ThemeCopy(
            name = "Neon Arcade",
            subtitle = "Midnight charcoal graphite, razor citrus lime, cyan & laser gold",
            tag = "DARK"
        ),
        ThemeId.HIGH_CONTRAST to ThemeCopy(
            name = "High Contrast",
            subtitle = "Okabe-Ito colorblind-safe spectrum + geometric tile watermarks",
            tag = "ACCESSIBLE"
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
