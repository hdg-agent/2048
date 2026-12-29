package com.hdgagent.prisma2048.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.engine.GameConstants
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.AppLanguage
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.PlayerStats
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.model.UserSettings
import com.hdgagent.prisma2048.ui.components.AchievementMedalIcon
import com.hdgagent.prisma2048.ui.components.GameModeIcon
import com.hdgagent.prisma2048.ui.components.IconCalendar
import com.hdgagent.prisma2048.ui.components.IconCheck
import com.hdgagent.prisma2048.ui.components.IconClose
import com.hdgagent.prisma2048.ui.components.IconCrown
import com.hdgagent.prisma2048.ui.components.IconFlame
import com.hdgagent.prisma2048.ui.components.IconGlobe
import com.hdgagent.prisma2048.ui.components.IconHaptics
import com.hdgagent.prisma2048.ui.components.IconLock
import com.hdgagent.prisma2048.ui.components.IconMotion
import com.hdgagent.prisma2048.ui.components.IconSound
import com.hdgagent.prisma2048.ui.components.IconSparkles
import com.hdgagent.prisma2048.ui.components.IconSwap
import com.hdgagent.prisma2048.ui.components.IconUndo
import com.hdgagent.prisma2048.ui.components.IconZap
import com.hdgagent.prisma2048.ui.components.MiniTilePreview
import com.hdgagent.prisma2048.ui.components.PrismLogoMark
import com.hdgagent.prisma2048.ui.components.bouncingClickable
import com.hdgagent.prisma2048.ui.components.formatNumber
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaThemes
import com.hdgagent.prisma2048.ui.vfx.WorldSceneryCanvas

private val GridModes = listOf(
    GameMode.PRISMA,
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

private val MilestoneTileValues = listOf(64, 128, 256, 512, 1024, 2048, 4096)

/**
 * Illustrated Boutique Mode Gallery:
 * Top Featured Daily Challenge Hero Card + 2-column illustrated visual grid for the other 6 modes.
 */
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
    val modePairs = remember { GridModes.chunked(2) }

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
                .padding(bottom = 18.dp)
        ) {
            SheetHeader(
                title = strings.modesSheetTitle,
                subtitle = strings.modesSheetSubtitle,
                onDismiss = onDismiss
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Featured Daily Challenge Hero Card
                item(key = "daily_hero") {
                    DailyHeroModeCard(
                        dailyDateKey = dailyDateKey,
                        streak = stats.dailyStreak,
                        bestScore = stats.bestScores[GameMode.DAILY] ?: 0,
                        isSelected = currentMode == GameMode.DAILY,
                        onClick = {
                            onSelectMode(GameMode.DAILY)
                            onDismiss()
                        }
                    )
                }

                // 2-Column Illustrated Visual Mode Grid
                items(modePairs, key = { pair -> pair.joinToString("_") { it.name } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { mode ->
                            IllustratedModeCard(
                                mode = mode,
                                bestScore = stats.bestScores[mode] ?: 0,
                                isSelected = mode == currentMode,
                                onClick = {
                                    onSelectMode(mode)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyHeroModeCard(
    dailyDateKey: String,
    streak: Int,
    bestScore: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val copy = strings.modeCopy(GameMode.DAILY)
    val shape = RoundedCornerShape(24.dp)
    val heroStart = palette.accentPrimary
    val heroMid = palette.accentSecondary
    val heroEnd = palette.accentTertiary

    Box(
        modifier = Modifier
            .bouncingClickable(pressedScale = 0.96f, onClick = onClick)
            .fillMaxWidth()
            .shadow(
                elevation = if (isSelected) 12.dp else 6.dp,
                shape = shape,
                ambientColor = heroStart.copy(alpha = 0.35f),
                spotColor = heroMid.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(heroStart, heroMid, heroEnd)
                )
            )
            .border(
                width = if (isSelected) 2.5.dp else 1.2.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.32f),
                shape = shape
            )
    ) {
        // Decorative sunlit/aurora sweeping arcs & radial glow in background
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val glowR = (h * 0.95f).coerceAtLeast(1f)
            if (glowR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.20f),
                        radius = glowR
                    ),
                    radius = glowR,
                    center = Offset(w * 0.88f, h * 0.20f)
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = h * 0.65f,
                center = Offset(w * 0.92f, h * 0.92f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = h * 0.45f,
                center = Offset(w * 0.10f, h * 0.12f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            // Subtle warm bottom scrim for rock-solid white typography legibility
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.04f), Color.Black.copy(alpha = 0.22f))
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Frosted jewel medallion holding Daily Calendar emblem
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.3.dp, Color.White.copy(alpha = 0.52f), RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) {
                IconCalendar(tint = Color.White, modifier = Modifier.size(28.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (dailyDateKey.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.24f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = dailyDateKey,
                                style = TextStyle(
                                    fontFamily = PrismaThemes.displayFontFamily,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                    }
                    if (streak > 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            IconFlame(tint = Color(0xFFFFE58F), modifier = Modifier.size(11.dp))
                            Text(
                                text = "$streak",
                                style = TextStyle(
                                    fontFamily = PrismaThemes.displayFontFamily,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                    }
                }

                Text(
                    text = copy.title,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    IconCrown(tint = Color(0xFFFFE58F), modifier = Modifier.size(14.dp))
                    Text(
                        text = if (bestScore > 0) formatNumber(bestScore) else "—",
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            // Bold selection emblem
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else Color.White.copy(alpha = 0.22f))
                    .border(1.4.dp, Color.White.copy(alpha = if (isSelected) 1f else 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    IconCheck(tint = heroStart, modifier = Modifier.size(17.dp))
                } else {
                    IconSparkles(tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun IllustratedModeCard(
    mode: GameMode,
    bestScore: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val copy = strings.modeCopy(mode)
    val accent = modeAccentColor(mode, palette)
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .bouncingClickable(pressedScale = 0.94f, onClick = onClick)
            .height(142.dp)
            .shadow(
                elevation = if (isSelected) 9.dp else 3.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.28f),
                spotColor = accent.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(palette.surfaceCard)
            .border(
                width = if (isSelected) 2.2.dp else 1.15.dp,
                color = if (isSelected) accent else palette.surfaceBorder,
                shape = shape
            )
    ) {
        // Curated color wash & tactile corner geometric backdrop motif
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val washAlpha = when {
                isSelected && palette.isDark -> 0.26f
                isSelected -> 0.18f
                palette.isDark -> 0.15f
                else -> 0.11f
            }
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = washAlpha), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            val orbR = (w * 0.52f).coerceAtLeast(1f)
            if (orbR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = washAlpha * 0.95f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.16f),
                        radius = orbR
                    ),
                    radius = orbR,
                    center = Offset(w * 0.88f, h * 0.16f)
                )
            }
            drawCircle(
                color = accent.copy(alpha = 0.14f),
                radius = w * 0.34f,
                center = Offset(w * 0.94f, h * 0.94f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top micro-badge + active checkmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = if (palette.isDark) 0.26f else 0.16f))
                        .border(0.9.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = copy.badge,
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1
                    )
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        IconCheck(tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
            }

            // Centered sculpted emblem medallion
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(48.dp)
                    .shadow(
                        elevation = if (isSelected) 6.dp else 2.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = accent.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) {
                            Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.80f)))
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    palette.surfaceCardElevated,
                                    accent.copy(alpha = if (palette.isDark) 0.22f else 0.12f)
                                )
                            )
                        }
                    )
                    .border(
                        width = 1.1.dp,
                        color = if (isSelected) Color.White.copy(alpha = 0.45f) else accent.copy(alpha = 0.32f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                GameModeIcon(
                    mode = mode,
                    tint = if (isSelected) Color.White else accent,
                    size = 26.dp
                )
            }

            // Bottom title + golden crown best score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = copy.title,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (bestScore > 0) {
                    Spacer(Modifier.width(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        IconCrown(tint = palette.accentSecondary, modifier = Modifier.size(12.dp))
                        Text(
                            text = formatNumber(bestScore),
                            style = TextStyle(
                                fontFamily = PrismaThemes.displayFontFamily,
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun modeAccentColor(mode: GameMode, palette: PrismaPalette): Color = when (mode) {
    GameMode.PRISMA -> palette.accentPrimary
    GameMode.BLITZ -> Color(0xFFF97316)
    GameMode.FROST -> if (palette.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    GameMode.CLASSIC -> palette.accentSecondary
    GameMode.MINI_3X3 -> palette.accentTertiary
    GameMode.MEGA_5X5 -> if (palette.isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    GameMode.DAILY -> palette.accentPrimary
}

/**
 * Scenic Postcard Theme Studio:
 * Each of the 5 Worlds renders as a living miniature illustrated landscape postcard
 * (`WorldSceneryCanvas(..., isMiniature = true)`) with a floating name pill & ceramic mini-tile shelf!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioSheet(
    currentTheme: ThemeId,
    onSelectTheme: (ThemeId) -> Unit,
    onDismiss: () -> Unit,
    reducedMotion: Boolean = false
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val worldPhase = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "studioPostcardPhase")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * kotlin.math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "postcardPhase"
        )
        p
    } else {
        0.65f
    }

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
                .padding(bottom = 18.dp)
        ) {
            SheetHeader(
                title = strings.themesSheetTitle,
                subtitle = strings.themesSheetSubtitle,
                onDismiss = onDismiss
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 14.dp)
            ) {
                items(OrderedThemes, key = { it.name }) { themeId ->
                    val worldPalette = PrismaThemes.paletteFor(themeId)
                    val copy = strings.themeCopy(themeId)
                    val isSelected = themeId == currentTheme
                    val shape = RoundedCornerShape(24.dp)

                    Box(
                        modifier = Modifier
                            .bouncingClickable(pressedScale = 0.96f, onClick = { onSelectTheme(themeId) })
                            .fillMaxWidth()
                            .height(154.dp)
                            .shadow(
                                elevation = if (isSelected) 12.dp else 5.dp,
                                shape = shape,
                                ambientColor = worldPalette.accentPrimary.copy(alpha = 0.30f),
                                spotColor = Color.Black.copy(alpha = 0.18f)
                            )
                            .clip(shape)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.2.dp,
                                color = if (isSelected) worldPalette.accentPrimary else worldPalette.surfaceBorder,
                                shape = shape
                            )
                    ) {
                        // Living miniature illustrated scenic world backdrop
                        WorldSceneryCanvas(
                            palette = worldPalette,
                            phase = worldPhase,
                            feverBoost = if (isSelected) 0.25f else 0f,
                            reducedMotion = reducedMotion,
                            isMiniature = true,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Floating top-left world title pill & top-right selected jewel badge
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .shadow(4.dp, RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .background(worldPalette.surfaceCardElevated.copy(alpha = 0.90f))
                                    .border(1.dp, worldPalette.surfaceBorder.copy(alpha = 0.8f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = copy.name,
                                    style = TextStyle(
                                        fontFamily = PrismaThemes.displayFontFamily,
                                        color = worldPalette.textPrimary,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(worldPalette.accentPrimary.copy(alpha = 0.18f))
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = copy.tag,
                                        style = TextStyle(
                                            fontFamily = PrismaThemes.displayFontFamily,
                                            color = worldPalette.accentPrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .shadow(5.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(worldPalette.accentPrimary)
                                        .border(1.8.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconCheck(tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // 4 crisp 3D MiniTilePreviews resting on a frosted mini ceramic shelf at the bottom
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(worldPalette.boardSurface.copy(alpha = 0.86f))
                                .border(1.dp, worldPalette.boardBorder.copy(alpha = 0.90f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(2, 16, 128, 2048).forEach { value ->
                                MiniTilePreview(
                                    value = value,
                                    palette = worldPalette,
                                    size = 44.dp,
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

/**
 * Collectible Trophy Cabinet:
 * Compact 4-stat bar + Forged-Tile Milestone Shelf (64..4096)
 * + Interactive 1-card Selected Medal Detail Banner + 3-Column Sculpted Collectible Medal Grid!
 */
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
    val medalRows = remember { allAchievements.chunked(3) }
    val unlockedCount = stats.unlockedAchievements.size
    val totalCount = allAchievements.size
    val progress by animateFloatAsState(
        targetValue = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f,
        label = "achProgress"
    )

    var selectedAchievement by remember(stats.unlockedAchievements) {
        mutableStateOf(
            allAchievements.lastOrNull { it in stats.unlockedAchievements } ?: AchievementId.FIRST_SPARK
        )
    }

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
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // 1. Top Compact 4-Stat Bar
                item(key = "compact_stats") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CompactStatPill(
                            label = strings.statTotalGames,
                            value = formatNumber(stats.totalGames),
                            accent = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            label = strings.statTotalMerges,
                            value = formatNumber(stats.totalMerges),
                            accent = palette.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            label = strings.statBestCombo,
                            value = "×${stats.bestCombo}",
                            accent = palette.accentSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            label = strings.statDailyStreak,
                            value = "${stats.dailyStreak}",
                            accent = palette.accentTertiary,
                            showFlame = stats.dailyStreak > 0,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Collectible Forged-Tile Shelf (64 -> 4096)
                item(key = "forged_shelf") {
                    ForgedTileCollectionShelf(
                        highestTile = stats.highestTile,
                        header = strings.forgedTilesHeader
                    )
                }

                // 3. Progress Header + Interactive Selected Medal Detail Banner
                item(key = "ach_banner") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = strings.achievementsHeader,
                                    style = TextStyle(
                                        fontFamily = PrismaThemes.displayFontFamily,
                                        color = palette.textPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                )
                                Text(
                                    text = strings.achievementsProgressFormat(unlockedCount, totalCount),
                                    style = TextStyle(
                                        fontFamily = PrismaThemes.displayFontFamily,
                                        color = palette.accentPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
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

                        // Crisp 1-card detail banner right above the 3-column medal grid
                        AnimatedContent(
                            targetState = selectedAchievement,
                            transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(120)) },
                            label = "medalBanner"
                        ) { activeId ->
                            val isUnlocked = activeId in stats.unlockedAchievements
                            val copy = strings.achievementCopy(activeId)
                            val enamel = medalEnamelColors(activeId, palette)
                            val cardShape = RoundedCornerShape(20.dp)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(cardShape)
                                    .background(
                                        if (isUnlocked) {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    enamel.first.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                                                    palette.surfaceCard
                                                )
                                            )
                                        } else {
                                            Brush.horizontalGradient(listOf(palette.surfaceCard, palette.surfaceCard))
                                        }
                                    )
                                    .border(
                                        width = if (isUnlocked) 1.5.dp else 1.1.dp,
                                        color = if (isUnlocked) enamel.first.copy(alpha = 0.65f) else palette.surfaceBorder,
                                        shape = cardShape
                                    )
                                    .padding(horizontal = 13.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                EnamelMedalDisc(
                                    id = activeId,
                                    unlocked = isUnlocked,
                                    enamel = enamel,
                                    sizeDp = 46
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = copy.title,
                                            style = TextStyle(
                                                fontFamily = PrismaThemes.displayFontFamily,
                                                color = palette.textPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (isUnlocked) {
                                                        enamel.first.copy(alpha = 0.20f)
                                                    } else {
                                                        palette.surfaceBorder.copy(alpha = 0.45f)
                                                    }
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isUnlocked) strings.medalUnlockedTag else strings.medalLockedTag,
                                                style = TextStyle(
                                                    fontFamily = PrismaThemes.displayFontFamily,
                                                    color = if (isUnlocked) enamel.first else palette.textMuted,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.5.sp
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        text = copy.description,
                                        style = TextStyle(
                                            color = palette.textSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. 3-Column Sculpted Collectible Medal Grid (all 18 medals!)
                items(medalRows, key = { row -> row.joinToString("_") { it.name } }) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { id ->
                            val unlocked = id in stats.unlockedAchievements
                            val isSelected = id == selectedAchievement
                            val enamel = medalEnamelColors(id, palette)
                            val copy = strings.achievementCopy(id)
                            val slotShape = RoundedCornerShape(20.dp)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .bouncingClickable(pressedScale = 0.92f) {
                                        selectedAchievement = id
                                    }
                                    .shadow(
                                        elevation = if (isSelected) 7.dp else if (unlocked) 3.dp else 0.dp,
                                        shape = slotShape,
                                        ambientColor = enamel.first.copy(alpha = 0.28f)
                                    )
                                    .clip(slotShape)
                                    .background(
                                        when {
                                            isSelected -> enamel.first.copy(alpha = if (palette.isDark) 0.18f else 0.11f)
                                            unlocked -> palette.surfaceCard
                                            else -> palette.surfaceCard.copy(alpha = 0.72f)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = when {
                                            isSelected -> enamel.first
                                            unlocked -> enamel.first.copy(alpha = 0.36f)
                                            else -> palette.surfaceBorder.copy(alpha = 0.75f)
                                        },
                                        shape = slotShape
                                    )
                                    .padding(horizontal = 6.dp, vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EnamelMedalDisc(
                                    id = id,
                                    unlocked = unlocked,
                                    enamel = enamel,
                                    sizeDp = 52
                                )
                                Text(
                                    text = copy.title,
                                    style = TextStyle(
                                        fontFamily = PrismaThemes.displayFontFamily,
                                        color = if (unlocked || isSelected) palette.textPrimary else palette.textMuted,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (unlocked) FontWeight.ExtraBold else FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnamelMedalDisc(
    id: AchievementId,
    unlocked: Boolean,
    enamel: Pair<Color, Color>,
    sizeDp: Int
) {
    val palette = LocalPrismaPalette.current
    Box(
        modifier = Modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (unlocked) 6.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = enamel.first.copy(alpha = 0.42f),
                    spotColor = enamel.second.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(
                    if (unlocked) {
                        Brush.linearGradient(listOf(enamel.first, enamel.second))
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                palette.boardSurface.copy(alpha = if (palette.isDark) 0.72f else 0.56f),
                                palette.surfaceCard.copy(alpha = 0.85f)
                            )
                        )
                    }
                )
                .border(
                    width = if (unlocked) 1.6.dp else 1.1.dp,
                    color = if (unlocked) Color.White.copy(alpha = 0.55f) else palette.surfaceBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (unlocked) {
                // Glossy upper specular shine on enameled medal
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@Canvas
                    drawOval(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(w * 0.18f, h * 0.08f),
                        size = Size(w * 0.64f, h * 0.30f)
                    )
                }
            }
            AchievementMedalIcon(
                id = id,
                tint = if (unlocked) Color.White else palette.textMuted.copy(alpha = 0.48f),
                modifier = Modifier.size((sizeDp * 0.52f).dp)
            )
        }

        if (!unlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCardElevated)
                    .border(1.dp, palette.surfaceBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconLock(tint = palette.textMuted, modifier = Modifier.size(10.dp))
            }
        }
    }
}

private fun medalEnamelColors(id: AchievementId, palette: PrismaPalette): Pair<Color, Color> = when (id) {
    AchievementId.FIRST_SPARK,
    AchievementId.REACH_128,
    AchievementId.REACH_512 -> Color(0xFFF59E0B) to Color(0xFFEA580C)

    AchievementId.REACH_1024,
    AchievementId.LEGEND_2048 -> palette.accentPrimary to palette.accentSecondary

    AchievementId.BEYOND_4096,
    AchievementId.TRANSCEND_8192 -> Color(0xFF8B5CF6) to Color(0xFFEC4899)

    AchievementId.COMBO_3,
    AchievementId.COMBO_5,
    AchievementId.COMBO_8 -> Color(0xFFF43F5E) to Color(0xFFFB923C)

    AchievementId.FEVER_FIRST,
    AchievementId.FEVER_MASTER,
    AchievementId.TRIPLE_FUSION -> Color(0xFFEC4899) to Color(0xFFF59E0B)

    AchievementId.TACTICAL_SWAP,
    AchievementId.ZAP_CLEANER -> Color(0xFF0EA5E9) to Color(0xFF14B8A6)

    AchievementId.DAILY_HERO,
    AchievementId.BLITZ_SCORER,
    AchievementId.WORLD_EXPLORER -> Color(0xFF10B981) to Color(0xFF06B6D4)
}

@Composable
private fun ForgedTileCollectionShelf(
    highestTile: Int,
    header: String
) {
    val palette = LocalPrismaPalette.current
    val shelfShape = RoundedCornerShape(20.dp)
    val reachedCount = MilestoneTileValues.count { highestTile >= it }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shelfShape)
            .background(palette.surfaceCard)
            .border(1.1.dp, palette.surfaceBorder, shelfShape)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = header,
                style = TextStyle(
                    fontFamily = PrismaThemes.displayFontFamily,
                    color = palette.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black
                )
            )
            Text(
                text = "$reachedCount / ${MilestoneTileValues.size}",
                style = TextStyle(
                    fontFamily = PrismaThemes.displayFontFamily,
                    color = palette.accentSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        // Ceramic recessed tile shelf
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.boardSurface.copy(alpha = if (palette.isDark) 0.78f else 0.62f))
                .border(1.dp, palette.boardBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(horizontal = 7.dp, vertical = 8.dp)
        ) {
            val gap = 5.dp
            val tileSize = ((maxWidth - gap * (MilestoneTileValues.size - 1)) / MilestoneTileValues.size)
                .coerceIn(32.dp, 46.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MilestoneTileValues.forEach { value ->
                    val unlocked = highestTile >= value
                    if (unlocked) {
                        MiniTilePreview(
                            value = value,
                            palette = palette,
                            size = tileSize,
                            cornerRadius = 9.dp
                        )
                    } else {
                        // Frosted silhouette tile slot waiting to be forged
                        Box(
                            modifier = Modifier
                                .size(tileSize)
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.emptyCellColor.copy(alpha = if (palette.isDark) 0.55f else 0.68f))
                                .border(
                                    width = 1.dp,
                                    color = palette.surfaceBorder.copy(alpha = 0.75f),
                                    shape = RoundedCornerShape(9.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = value.toString(),
                                style = TextStyle(
                                    fontFamily = PrismaThemes.displayFontFamily,
                                    color = palette.textMuted.copy(alpha = 0.56f),
                                    fontSize = if (value >= 1024) 9.sp else 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    showFlame: Boolean = false
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.surfaceBorder, shape)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (showFlame) {
                IconFlame(tint = accent, modifier = Modifier.size(12.dp))
            }
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = PrismaThemes.displayFontFamily,
                    color = accent,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = TextStyle(
                color = palette.textMuted,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Boutique Visual Settings & Diagram Mini-Guide Sheet:
 * Ceramic FR/EN pill toggle, 3-card tactile toggle row with sculpted icons,
 * and a purely visual 3-row mini-guide replacing walls of text!
 */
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = strings.settingsSheetTitle,
                subtitle = null,
                onDismiss = onDismiss
            )

            // 1. Tactile 3-Card Toggle Row (Audio · Haptics · Calm Motion)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingToggleTile(
                    label = strings.soundLabel,
                    checked = settings.soundEnabled,
                    accent = palette.accentPrimary,
                    onClick = onToggleSound,
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    IconSound(tint = tint, modifier = Modifier.size(25.dp))
                }

                SettingToggleTile(
                    label = strings.hapticsLabel,
                    checked = settings.hapticsEnabled,
                    accent = palette.accentTertiary,
                    onClick = onToggleHaptics,
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    IconHaptics(tint = tint, modifier = Modifier.size(25.dp))
                }

                SettingToggleTile(
                    label = strings.reducedMotionShortLabel,
                    checked = settings.reducedMotion,
                    accent = palette.accentSecondary,
                    onClick = onToggleReducedMotion,
                    modifier = Modifier.weight(1f)
                ) { tint ->
                    IconMotion(tint = tint, modifier = Modifier.size(25.dp))
                }
            }

            // 2. Ceramic Bilingual FR / EN Pill Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surfaceCard)
                    .border(1.1.dp, palette.surfaceBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    IconGlobe(tint = palette.accentPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        text = strings.languageLabel,
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.surfaceCardElevated)
                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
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

            // 3. Purely Visual 3-Row Mini-Guide Card (zero paragraphs!)
            VisualMiniGuideCard()

            // 4. Clean Boutique Version & Privacy Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                PrismLogoMark(
                    colors = palette.feverSpectrum,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.aboutTagline,
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = palette.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = strings.aboutPrivacyBadge,
                        style = TextStyle(
                            color = palette.accentTertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleTile(
    label: String,
    checked: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(20.dp)
    val borderColor by animateColorAsState(
        targetValue = if (checked) accent else palette.surfaceBorder,
        animationSpec = tween(220),
        label = "toggleTileBorder"
    )
    val bgTint by animateColorAsState(
        targetValue = if (checked) {
            accent.copy(alpha = if (palette.isDark) 0.20f else 0.12f)
        } else {
            palette.surfaceCard
        },
        animationSpec = tween(220),
        label = "toggleTileBg"
    )

    Column(
        modifier = modifier
            .bouncingClickable(pressedScale = 0.92f, role = Role.Switch, onClick = onClick)
            .shadow(
                elevation = if (checked) 5.dp else 1.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.24f)
            )
            .clip(shape)
            .background(bgTint)
            .border(if (checked) 1.8.dp else 1.1.dp, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (checked) {
                        Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.80f)))
                    } else {
                        Brush.linearGradient(
                            listOf(palette.surfaceCardElevated, palette.surfaceCardElevated)
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (checked) Color.White.copy(alpha = 0.45f) else palette.surfaceBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.alpha(if (checked) 1f else 0.55f)) {
                icon(if (checked) Color.White else palette.textMuted)
            }
        }

        Text(
            text = label,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = if (checked) palette.textPrimary else palette.textSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Illuminated ceramic status pill indicator
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(if (checked) accent else palette.surfaceBorder)
        )
    }
}

@Composable
private fun VisualMiniGuideCard() {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.1.dp, palette.surfaceBorder, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Text(
            text = strings.howToPlayHeader,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = palette.textPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Black
            )
        )

        // Row 1: [2] + [2] -> [4] (Fusion)
        VisualGuideRow(tag = strings.guideMergeTag, tagColor = palette.accentPrimary) {
            MiniTilePreview(value = 2, palette = palette, size = 30.dp, cornerRadius = 8.dp)
            GuideOperatorText("+")
            MiniTilePreview(value = 2, palette = palette, size = 30.dp, cornerRadius = 8.dp)
            GuideOperatorText("→")
            MiniTilePreview(value = 4, palette = palette, size = 30.dp, cornerRadius = 8.dp)
        }

        // Row 2: [Flame] ×3 -> [★ ×2] (Combo & Fever)
        VisualGuideRow(tag = strings.guideComboTag, tagColor = palette.accentSecondary) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.accentPrimary.copy(alpha = 0.16f))
                    .border(1.dp, palette.accentPrimary.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconFlame(tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                Text(
                    text = "×3",
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.accentPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                )
            }
            GuideOperatorText("→")
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(palette.feverSpectrum))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconSparkles(tint = Color.White, modifier = Modifier.size(12.dp))
                Text(
                    text = "×2",
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }

        // Row 3: [Undo] 3 · [Swap] 60 · [Zap] 85 (Powers)
        VisualGuideRow(tag = strings.guidePowersTag, tagColor = palette.accentTertiary) {
            GuidePowerBadge(
                value = "${GameConstants.INITIAL_UNDO_CHARGES}",
                tint = palette.accentPrimary
            ) { IconUndo(tint = palette.accentPrimary, modifier = Modifier.size(13.dp)) }

            GuidePowerBadge(
                value = "${GameConstants.SWAP_ENERGY_COST}",
                tint = palette.accentTertiary
            ) { IconSwap(tint = palette.accentTertiary, modifier = Modifier.size(13.dp)) }

            GuidePowerBadge(
                value = "${GameConstants.ZAP_LOW_ENERGY_COST}",
                tint = palette.accentSecondary
            ) { IconZap(tint = palette.accentSecondary, filled = true, modifier = Modifier.size(13.dp)) }
        }
    }
}

@Composable
private fun VisualGuideRow(
    tag: String,
    tagColor: Color,
    diagram: @Composable () -> Unit
) {
    val palette = LocalPrismaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceCardElevated.copy(alpha = if (palette.isDark) 0.72f else 0.92f))
            .border(1.dp, palette.surfaceBorder.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            diagram()
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(tagColor.copy(alpha = 0.14f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = tag,
                style = TextStyle(
                    fontFamily = PrismaThemes.displayFontFamily,
                    color = tagColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GuideOperatorText(symbol: String) {
    val palette = LocalPrismaPalette.current
    Text(
        text = symbol,
        style = TextStyle(
            fontFamily = PrismaThemes.displayFontFamily,
            color = palette.textMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black
        )
    )
}

@Composable
private fun GuidePowerBadge(
    value: String,
    tint: Color,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.36f), RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(
            text = value,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = tint,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            )
        )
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
            .bouncingClickable(pressedScale = 0.92f, role = Role.RadioButton, onClick = onClick)
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.accentPrimary else Color.Transparent)
            .padding(horizontal = 15.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = if (selected) Color.White else palette.textSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black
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
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(listOf(palette.accentPrimary, palette.accentSecondary))
                    )
            )
            Column {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 22.sp,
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
        }
        Box(
            modifier = Modifier
                .bouncingClickable(pressedScale = 0.88f, onClick = onDismiss)
                .size(36.dp)
                .clip(CircleShape)
                .background(palette.surfaceCard)
                .border(1.1.dp, palette.surfaceBorder, CircleShape)
                .semantics { contentDescription = strings.closeLabel },
            contentAlignment = Alignment.Center
        ) {
            IconClose(tint = palette.textSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
