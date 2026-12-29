package com.hdgagent.prisma2048.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.UserSettings
import com.hdgagent.prisma2048.ui.components.GameModeIcon
import com.hdgagent.prisma2048.ui.components.IconCheck
import com.hdgagent.prisma2048.ui.components.IconClose
import com.hdgagent.prisma2048.ui.components.IconFlame
import com.hdgagent.prisma2048.ui.components.IconLock
import com.hdgagent.prisma2048.ui.components.IconModes
import com.hdgagent.prisma2048.ui.components.IconSnowflake
import com.hdgagent.prisma2048.ui.components.IconSparkles
import com.hdgagent.prisma2048.ui.components.IconTrophy
import com.hdgagent.prisma2048.ui.components.IconZap
import com.hdgagent.prisma2048.ui.components.MiniTilePreview
import com.hdgagent.prisma2048.ui.components.formatNumber
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaThemes

private val OrderedModes = listOf(
    GameMode.PRISMA,
    GameMode.DAILY,
    GameMode.BLITZ,
    GameMode.FROST,
    GameMode.CLASSIC,
    GameMode.MINI_3X3,
    GameMode.MEGA_5X5
)

private val OrderedThemes = listOf(
    ThemeId.CORAL_SUN,
    ThemeId.AURORA_GLASS,
    ThemeId.KYOTO_SAKURA,
    ThemeId.NEON_ARCADE,
    ThemeId.HIGH_CONTRAST
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeSelectorSheet(
    currentMode: GameMode,
    dailyDateKey: String,
    stats: PlayerStats,
    onSelectMode: (GameMode) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCardElevated,
        contentColor = palette.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.textMuted.copy(alpha = 0.45f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            SheetHeader(
                title = strings.modesSheetTitle,
                subtitle = strings.modesSheetSubtitle,
                onDismiss = onDismiss
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(OrderedModes, key = { it.name }) { mode ->
                    val isSelected = mode == currentMode
                    val copy = strings.modeCopy(mode)
                    val best = stats.bestScores[mode] ?: 0
                    val shape = RoundedCornerShape(18.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(
                                if (isSelected) palette.accentPrimary.copy(alpha = 0.12f) else palette.surfaceCard
                            )
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) palette.accentPrimary else palette.surfaceBorder,
                                shape = shape
                            )
                            .clickable(role = Role.Button) {
                                onSelectMode(mode)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (isSelected) palette.accentPrimary else palette.surfaceCardElevated
                                )
                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            GameModeIcon(
                                mode = mode,
                                tint = if (isSelected) Color.White else palette.accentPrimary,
                                size = 22.dp
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = copy.title,
                                    style = TextStyle(
                                        color = palette.textPrimary,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.accentSecondary.copy(alpha = 0.16f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (mode.isDaily && dailyDateKey.isNotBlank()) dailyDateKey else copy.badge,
                                        style = TextStyle(
                                            color = palette.accentPrimary,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = copy.description,
                                style = TextStyle(
                                    color = palette.textSecondary,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.modeBestFormat(best),
                                style = TextStyle(
                                    color = if (best > 0) palette.accentTertiary else palette.textMuted,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                IconCheck(tint = Color.White, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioSheet(
    currentTheme: ThemeId,
    onSelectTheme: (ThemeId) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCardElevated,
        contentColor = palette.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.textMuted.copy(alpha = 0.45f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            SheetHeader(
                title = strings.themesSheetTitle,
                subtitle = strings.themesSheetSubtitle,
                onDismiss = onDismiss
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(OrderedThemes, key = { it.name }) { themeId ->
                    val worldPalette = PrismaThemes.paletteFor(themeId)
                    val copy = strings.themeCopy(themeId)
                    val isSelected = themeId == currentTheme
                    val shape = RoundedCornerShape(20.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(
                                Brush.linearGradient(
                                    listOf(worldPalette.backgroundTop, worldPalette.backgroundBottom)
                                )
                            )
                            .border(
                                width = if (isSelected) 2.4.dp else 1.2.dp,
                                color = if (isSelected) worldPalette.accentPrimary else worldPalette.surfaceBorder,
                                shape = shape
                            )
                            .clickable(role = Role.Button) { onSelectTheme(themeId) }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        text = copy.name,
                                        style = TextStyle(
                                            color = worldPalette.textPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(worldPalette.accentPrimary.copy(alpha = 0.18f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = copy.tag,
                                            style = TextStyle(
                                                color = worldPalette.accentPrimary,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.6.sp
                                            )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = copy.subtitle,
                                    style = TextStyle(
                                        color = worldPalette.textSecondary,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2
                                )
                            }

                            if (isSelected) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(worldPalette.accentPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconCheck(tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(11.dp))

                        // Live tactile mini-board swatch with 4 iconic tiles rendered in that world's exact style!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(worldPalette.boardSurface)
                                .border(1.dp, worldPalette.boardBorder, RoundedCornerShape(14.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(2, 16, 128, 2048).forEach { value ->
                                MiniTilePreview(
                                    value = value,
                                    palette = worldPalette,
                                    size = 46.dp,
                                    cornerRadius = 11.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsStatsSheet(
    stats: PlayerStats,
    onDismiss: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val allAchievements = AchievementId.entries
    val unlockedCount = stats.unlockedAchievements.size
    val totalCount = allAchievements.size
    val progress by animateFloatAsState(
        targetValue = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f,
        label = "achProgress"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCardElevated,
        contentColor = palette.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.textMuted.copy(alpha = 0.45f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            SheetHeader(
                title = strings.statsSheetTitle,
                subtitle = strings.statsSheetSubtitle,
                onDismiss = onDismiss
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Top Bento Stats Overview
                item(key = "stats_bento") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Highest Tile showcase card
                            Row(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.surfaceCard)
                                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
                                    .padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniTilePreview(
                                    value = stats.highestTile.coerceAtLeast(2),
                                    palette = palette,
                                    size = 44.dp,
                                    cornerRadius = 11.dp
                                )
                                Column {
                                    Text(
                                        text = strings.highestTileLabel,
                                        style = TextStyle(
                                            color = palette.textMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.7.sp
                                        )
                                    )
                                    Text(
                                        text = if (stats.highestTile > 0) "${stats.highestTile}" else "—",
                                        style = TextStyle(
                                            color = palette.textPrimary,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }

                            BentoStatCard(
                                label = strings.statBestCombo,
                                value = "×${stats.bestCombo}",
                                accent = palette.accentSecondary,
                                modifier = Modifier.weight(0.85f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BentoStatCard(
                                label = strings.statTotalGames,
                                value = formatNumber(stats.totalGames),
                                accent = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            BentoStatCard(
                                label = strings.statTotalMerges,
                                value = formatNumber(stats.totalMerges),
                                accent = palette.accentPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            BentoStatCard(
                                label = strings.statDailyStreak,
                                value = "${stats.dailyStreak}🔥",
                                accent = palette.accentTertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Achievements header & visual progress bar
                item(key = "ach_progress") {
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.achievementsHeader,
                                style = TextStyle(
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            )
                            Text(
                                text = strings.achievementsProgressFormat(unlockedCount, totalCount),
                                style = TextStyle(
                                    color = palette.accentPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.surfaceCard)
                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(palette.feverSpectrum))
                            )
                        }
                    }
                }

                // All 18 Achievements
                items(allAchievements, key = { it.name }) { id ->
                    val unlocked = id in stats.unlockedAchievements
                    val copy = strings.achievementCopy(id)
                    val shape = RoundedCornerShape(16.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (unlocked) 1f else 0.65f)
                            .clip(shape)
                            .background(
                                if (unlocked) palette.accentSecondary.copy(alpha = 0.12f) else palette.surfaceCard
                            )
                            .border(
                                width = if (unlocked) 1.4.dp else 1.dp,
                                color = if (unlocked) palette.accentSecondary.copy(alpha = 0.7f) else palette.surfaceBorder,
                                shape = shape
                            )
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (unlocked) {
                                        Brush.linearGradient(listOf(palette.accentPrimary, palette.accentSecondary))
                                    } else {
                                        Brush.linearGradient(listOf(palette.surfaceBorder, palette.surfaceBorder))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (unlocked) {
                                IconTrophy(tint = Color.White, modifier = Modifier.size(19.dp))
                            } else {
                                IconLock(tint = palette.textMuted, modifier = Modifier.size(17.dp))
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = copy.title,
                                style = TextStyle(
                                    color = palette.textPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = copy.description,
                                style = TextStyle(
                                    color = palette.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            )
                        }

                        if (unlocked) {
                            IconSparkles(tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceCard)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = palette.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = TextStyle(
                color = accent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHelpSheet(
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleReducedMotion: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCardElevated,
        contentColor = palette.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = palette.textMuted.copy(alpha = 0.45f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetHeader(
                title = strings.settingsSheetTitle,
                subtitle = null,
                onDismiss = onDismiss
            )

            // Instant Bilingual FR / EN Segmented Control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.languageLabel,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceCardElevated)
                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LanguageChip(
                        label = "FR",
                        selected = settings.language == AppLanguage.FR,
                        onClick = { onSelectLanguage(AppLanguage.FR) }
                    )
                    LanguageChip(
                        label = "EN",
                        selected = settings.language == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) }
                    )
                }
            }

            // Toggle Switches
            SettingSwitchRow(
                title = strings.soundLabel,
                description = strings.soundDescription,
                checked = settings.soundEnabled,
                onCheckedChange = { onToggleSound() }
            )
            SettingSwitchRow(
                title = strings.hapticsLabel,
                description = strings.hapticsDescription,
                checked = settings.hapticsEnabled,
                onCheckedChange = { onToggleHaptics() }
            )
            SettingSwitchRow(
                title = strings.reducedMotionLabel,
                description = strings.reducedMotionDescription,
                checked = settings.reducedMotion,
                onCheckedChange = { onToggleReducedMotion() }
            )

            Spacer(Modifier.height(4.dp))

            // Concise illustrated How to Play
            Text(
                text = strings.howToPlayHeader,
                style = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            )

            strings.helpRules.forEachIndexed { idx, rule ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        when (idx) {
                            0 -> IconModes(tint = palette.accentPrimary, modifier = Modifier.size(18.dp))
                            1 -> IconFlame(tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                            2 -> IconZap(tint = palette.energyColor, modifier = Modifier.size(18.dp))
                            else -> IconSnowflake(tint = palette.frostTint, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rule.title,
                            style = TextStyle(
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = rule.body,
                            style = TextStyle(
                                color = palette.textSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }

            // Clean Privacy & Version Footer
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = strings.aboutTagline,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = strings.aboutPrivacyBadge,
                    style = TextStyle(
                        color = palette.accentTertiary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) palette.accentPrimary else Color.Transparent)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = if (selected) Color.White else palette.textSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black
            )
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalPrismaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceCard)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = description,
                style = TextStyle(
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accentPrimary,
                uncheckedThumbColor = palette.textMuted,
                uncheckedTrackColor = palette.surfaceCardElevated,
                uncheckedBorderColor = palette.surfaceBorder
            )
        )
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String?,
    onDismiss: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black
                )
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.surfaceCard)
                .border(1.dp, palette.surfaceBorder, CircleShape)
                .semantics { contentDescription = strings.closeLabel }
                .clickable(role = Role.Button, onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            IconClose(tint = palette.textSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
