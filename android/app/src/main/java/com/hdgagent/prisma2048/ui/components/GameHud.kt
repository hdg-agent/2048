package com.hdgagent.prisma2048.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.engine.GameConstants
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Clean, distraction-free studio top bar:
 * Faceted Prism emblem + single clickable mode chip on the left,
 * and 3 jewel-crafted icon medallions (Themes, Trophies, Settings) on the right.
 */
@Composable
fun PrismaTopBar(
    mode: GameMode,
    unlockedAchievementsCount: Int,
    totalAchievementsCount: Int,
    onOpenModes: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val modeCopy = strings.modeCopy(mode)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand crystal mark + single compact mode switcher chip (no duplicate Modes button!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            PrismLogoMark(
                colors = palette.feverSpectrum,
                modifier = Modifier.size(32.dp)
            )

            Row(
                modifier = Modifier
                    .shadow(3.dp, RoundedCornerShape(50), ambientColor = Color.Black.copy(alpha = 0.12f))
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCard)
                    .border(1.2.dp, palette.surfaceBorder, RoundedCornerShape(50))
                    .semantics { contentDescription = strings.cdOpenModes }
                    .clickable(role = Role.Button, onClick = onOpenModes)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameModeIcon(mode = mode, tint = palette.accentPrimary, size = 16.dp)
                Text(
                    text = modeCopy.title,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.1.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "▾",
                    style = TextStyle(
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }

        // 3 sculpted studio icon buttons: Themes | Trophies | Settings
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudIconButton(
                contentDesc = strings.cdOpenThemes,
                onClick = onOpenThemes
            ) {
                IconPalette(
                    tint = palette.accentSecondary,
                    accent = palette.accentPrimary,
                    tertiary = palette.accentTertiary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Box {
                HudIconButton(
                    contentDesc = strings.cdOpenStats,
                    onClick = onOpenStats
                ) {
                    IconTrophy(tint = palette.accentSecondary, modifier = Modifier.size(21.dp))
                }
                if (unlockedAchievementsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(palette.accentPrimary)
                            .padding(horizontal = 4.5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (unlockedAchievementsCount == totalAchievementsCount) "★" else "$unlockedAchievementsCount",
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
            HudIconButton(
                contentDesc = strings.cdOpenSettings,
                onClick = onOpenSettings
            ) {
                IconSettings(tint = palette.textPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun HudIconButton(
    contentDesc: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(41.dp)
            .shadow(elevation = 4.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(palette.surfaceCardElevated, palette.surfaceCard)
                )
            )
            .border(1.1.dp, palette.surfaceBorder, shape)
            .semantics { contentDescription = contentDesc }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Calm, icon-driven score row:
 * Crisp rolling Score + golden Crown Best Score (zero redundant text labels),
 * plus a live contextual pill ONLY when Blitz timer, Daily date, Frost ice, or Combo is active.
 */
@Composable
fun ScoreAndStatusStrip(
    uiState: GameUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current

    val animatedScore by animateIntAsState(
        targetValue = uiState.score,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "rollingScore"
    )
    val animatedBest by animateIntAsState(
        targetValue = uiState.bestScore,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "rollingBest"
    )

    var scorePulseTarget by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(uiState.score) {
        if (uiState.score > 0 && !uiState.settings.reducedMotion) {
            scorePulseTarget = 1.07f
            delay(110)
            scorePulseTarget = 1f
        }
    }
    val scoreScale by animateFloatAsState(
        targetValue = scorePulseTarget,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "scoreScale"
    )

    val isNewRecord = uiState.score > 0 && uiState.score >= uiState.bestScore
    val frozenCount = remember(uiState.tiles) { uiState.tiles.count { it.isFrozen } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Primary Score pill — pure big legible numeral, zero word clutter
        val scoreShape = RoundedCornerShape(18.dp)
        val scoreBorder by animateColorAsState(
            targetValue = if (uiState.feverMovesRemaining > 0) palette.accentSecondary else palette.surfaceBorder,
            animationSpec = tween(250),
            label = "scoreBorder"
        )
        Row(
            modifier = Modifier
                .weight(1.1f)
                .graphicsLayer {
                    scaleX = scoreScale
                    scaleY = scoreScale
                }
                .shadow(4.dp, scoreShape, ambientColor = Color.Black.copy(alpha = 0.12f))
                .clip(scoreShape)
                .background(
                    Brush.verticalGradient(listOf(palette.surfaceCardElevated, palette.surfaceCard))
                )
                .border(if (uiState.feverMovesRemaining > 0) 1.6.dp else 1.1.dp, scoreBorder, scoreShape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = formatNumber(animatedScore),
                style = TextStyle(
                    color = palette.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.5).sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Best Score pill — sculpted golden Crown icon + numeral (no "RECORD" text!)
        val bestShape = RoundedCornerShape(18.dp)
        val bestBorder by animateColorAsState(
            targetValue = if (isNewRecord) palette.accentPrimary else palette.surfaceBorder,
            animationSpec = tween(250),
            label = "bestBorder"
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .shadow(3.dp, bestShape, ambientColor = Color.Black.copy(alpha = 0.10f))
                .clip(bestShape)
                .background(palette.surfaceCard.copy(alpha = 0.92f))
                .border(if (isNewRecord) 1.5.dp else 1.dp, bestBorder, bestShape)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)
        ) {
            IconCrown(
                tint = if (isNewRecord) palette.accentPrimary else palette.accentSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatNumber(animatedBest),
                style = TextStyle(
                    color = if (isNewRecord) palette.accentPrimary else palette.textSecondary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                    letterSpacing = (-0.3).sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Dynamic contextual 3rd pill — appears ONLY when genuinely informative!
        when {
            uiState.mode.timedSeconds != null -> {
                BlitzTimerPill(
                    secondsRemaining = uiState.timeRemainingSeconds ?: 0,
                    reducedMotion = uiState.settings.reducedMotion
                )
            }

            uiState.mode.isDaily -> {
                DailyStatusPill(
                    dateKey = uiState.dailyDateKey,
                    completed = uiState.dailyCompleted
                )
            }

            uiState.comboCount >= 2 -> {
                ComboLivePill(
                    comboCount = uiState.comboCount,
                    reducedMotion = uiState.settings.reducedMotion
                )
            }

            uiState.mode.hasIceBlocks && frozenCount > 0 -> {
                FrostCountPill(frozenCount = frozenCount)
            }
        }
    }
}

@Composable
private fun BlitzTimerPill(
    secondsRemaining: Int,
    reducedMotion: Boolean
) {
    val palette = LocalPrismaPalette.current
    val isUrgent = secondsRemaining in 1..15

    val pulseScale = if (isUrgent && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "blitzUrgent")
        val s by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(380, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "blitzPulse"
        )
        s
    } else {
        1f
    }

    val mins = secondsRemaining / 60
    val secs = secondsRemaining % 60
    val formatted = String.format(Locale.US, "%d:%02d", mins, secs)
    val shape = RoundedCornerShape(18.dp)
    val bgColor = if (isUrgent) palette.dangerColor.copy(alpha = 0.16f) else palette.surfaceCard
    val borderColor = if (isUrgent) palette.dangerColor else palette.accentPrimary.copy(alpha = 0.55f)
    val fgColor = if (isUrgent) palette.dangerColor else palette.accentPrimary

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(shape)
            .background(bgColor)
            .border(if (isUrgent) 1.8.dp else 1.2.dp, borderColor, shape)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        IconTimer(tint = fgColor, modifier = Modifier.size(16.dp))
        Text(
            text = formatted,
            style = TextStyle(
                color = fgColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DailyStatusPill(
    dateKey: String,
    completed: Boolean
) {
    val palette = LocalPrismaPalette.current
    val shortDate = if (dateKey.length >= 10) dateKey.substring(5) else dateKey.ifBlank { "•" }
    val shape = RoundedCornerShape(18.dp)
    val accent = if (completed) palette.successColor else palette.accentTertiary

    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (completed) accent.copy(alpha = 0.16f) else palette.surfaceCard)
            .border(1.3.dp, accent.copy(alpha = 0.65f), shape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (completed) {
            IconCheck(tint = accent, modifier = Modifier.size(15.dp))
        } else {
            IconCalendar(tint = accent, modifier = Modifier.size(15.dp))
        }
        Text(
            text = shortDate,
            style = TextStyle(
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ComboLivePill(
    comboCount: Int,
    reducedMotion: Boolean
) {
    val palette = LocalPrismaPalette.current
    var targetScale by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(comboCount) {
        if (!reducedMotion) {
            targetScale = 1.15f
            delay(130)
            targetScale = 1f
        }
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "comboCardScale"
    )

    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(palette.accentPrimary, palette.accentSecondary)
                )
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconFlame(tint = Color.White, modifier = Modifier.size(15.dp))
        Text(
            text = "×$comboCount",
            style = TextStyle(
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun FrostCountPill(frozenCount: Int) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(palette.frostTint.copy(alpha = 0.16f))
            .border(1.3.dp, palette.frostTint.copy(alpha = 0.7f), shape)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        IconSnowflake(tint = palette.frostTint, modifier = Modifier.size(16.dp))
        Text(
            text = "$frozenCount",
            style = TextStyle(
                color = palette.frostTint,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

/**
 * Ultra-slim crystalline Fever ribbon:
 * Silent 8dp glowing light gauge while charging (zero words!),
 * expanding into a radiant prismatic ×2 badge only when Fever ignites!
 */
@Composable
fun FeverProgressBar(
    feverCharge: Float,
    feverMovesRemaining: Int,
    comboCount: Int,
    showInlineCombo: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val isActive = feverMovesRemaining > 0

    val barHeight by animateDpAsState(
        targetValue = if (isActive || (showInlineCombo && comboCount >= 2)) 24.dp else 8.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "feverRibbonHeight"
    )

    val displayProgress by animateFloatAsState(
        targetValue = if (isActive) {
            (feverMovesRemaining.toFloat() / GameConstants.FEVER_DURATION_MOVES.toFloat()).coerceIn(0.18f, 1f)
        } else {
            feverCharge.coerceIn(0f, 1f)
        },
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "feverFill"
    )

    val shimmerOffset = if (isActive && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "feverBarShimmer")
        val x by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "feverShift"
        )
        x
    } else {
        0f
    }

    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(shape)
            .background(palette.boardSurface.copy(alpha = if (palette.isDark) 0.85f else 0.72f))
            .border(
                width = if (isActive) 1.4.dp else 0.8.dp,
                color = if (isActive) palette.accentSecondary else palette.surfaceBorder.copy(alpha = 0.75f),
                shape = shape
            )
    ) {
        if (displayProgress > 0.01f) {
            val fillBrush = if (isActive) {
                Brush.linearGradient(
                    colors = palette.feverSpectrum + palette.feverSpectrum.first(),
                    start = Offset(-300f + shimmerOffset * 600f, 0f),
                    end = Offset(500f + shimmerOffset * 600f, 0f)
                )
            } else {
                Brush.horizontalGradient(
                    listOf(palette.accentPrimary, palette.accentSecondary)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(displayProgress)
                    .clip(shape)
                    .background(fillBrush)
            )
        }

        // Only show compact iconic pill when Fever is burning or inline combo is live
        if (isActive || (showInlineCombo && comboCount >= 2)) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        IconFlame(tint = Color.White, modifier = Modifier.size(13.dp))
                        Text(
                            text = "×2 · $feverMovesRemaining",
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                if (showInlineCombo && comboCount >= 2) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 7.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        IconSparkles(tint = Color.White, modifier = Modifier.size(10.dp))
                        Text(
                            text = "×$comboCount",
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Concise contextual Swap Mode banner above the board.
 */
@Composable
fun SwapModeBanner(
    visible: Boolean,
    hasFirstSelection: Boolean,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + expandVertically(tween(200)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(180)),
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(palette.accentTertiary.copy(alpha = 0.16f))
                .border(1.5.dp, palette.accentTertiary, shape)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconSwap(tint = palette.accentTertiary, modifier = Modifier.size(18.dp))
                Text(
                    text = if (hasFirstSelection) strings.swapBannerPickSecond else strings.swapBannerPickFirst,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, CircleShape)
                    .semantics { contentDescription = strings.cancelLabel }
                    .clickable(role = Role.Button, onClick = onCancel),
                contentAlignment = Alignment.Center
            ) {
                IconClose(tint = palette.textPrimary, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/**
 * Icon-first sculpted Tactile Power-Up Medallion Dock:
 * Zero word clutter underneath buttons — radial charge progress rings communicate readiness at a glance,
 * paired with a compact faceted Prism Gem energy pill.
 */
@Composable
fun PowerUpDock(
    uiState: GameUiState,
    onUndo: () -> Unit,
    onToggleSwap: () -> Unit,
    onZapLow: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

    if (!uiState.mode.hasPowerUps) {
        // Serene, minimalist Classic footer
        val highestTile = remember(uiState.tiles) { uiState.tiles.maxOfOrNull { it.value } ?: 2 }
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniTilePreview(
                    value = highestTile.coerceAtLeast(2),
                    palette = palette,
                    size = 38.dp,
                    cornerRadius = 10.dp
                )
                Text(
                    text = "${formatNumber(uiState.moveCount)}",
                    style = TextStyle(
                        color = palette.textMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            PowerMedallionButton(
                contentDesc = strings.cdNewGame,
                badge = null,
                progress = 0f,
                enabled = true,
                active = false,
                accentColor = palette.textPrimary,
                onClick = onNewGame
            ) { tint ->
                IconRefresh(tint = tint, modifier = Modifier.size(22.dp))
            }
        }
        return
    }

    val canSwap = !uiState.isGameOver &&
        uiState.prismEnergy >= GameConstants.SWAP_ENERGY_COST &&
        uiState.tiles.count { !it.isFrozen } >= 2
    val hasValueTwoTile = remember(uiState.tiles) { uiState.tiles.any { it.value == 2 } }
    val canZap = !uiState.isGameOver &&
        uiState.prismEnergy >= GameConstants.ZAP_LOW_ENERGY_COST &&
        hasValueTwoTile

    val energyFraction by animateFloatAsState(
        targetValue = (uiState.prismEnergy.toFloat() / GameConstants.MAX_PRISM_ENERGY.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "energyMeter"
    )
    val swapProgress by animateFloatAsState(
        targetValue = (uiState.prismEnergy.toFloat() / GameConstants.SWAP_ENERGY_COST.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "swapChargeArc"
    )
    val zapProgress by animateFloatAsState(
        targetValue = (uiState.prismEnergy.toFloat() / GameConstants.ZAP_LOW_ENERGY_COST.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "zapChargeArc"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Slim icon-only Prism Crystal Energy strip (Faceted Gem + Slim Gauge + Numeral — zero words!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            IconPrismGem(
                tint = palette.energyColor,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.boardSurface.copy(alpha = if (palette.isDark) 0.85f else 0.72f))
                    .border(0.8.dp, palette.surfaceBorder, RoundedCornerShape(50))
            ) {
                if (energyFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(energyFraction)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.energyColor, palette.accentSecondary)
                                )
                            )
                    )
                }
            }
            Text(
                text = "${uiState.prismEnergy}",
                style = TextStyle(
                    color = palette.energyColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        // 4 Sculpted Jewel Medallions: Undo | Swap (60) | Zap 2s (85) | Restart — ZERO word labels!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PowerMedallionButton(
                contentDesc = strings.undoLabel,
                badge = "${uiState.undoCharges}",
                progress = if (uiState.undoCharges > 0) uiState.undoCharges.toFloat() / GameConstants.INITIAL_UNDO_CHARGES else 0f,
                enabled = uiState.canUndo,
                active = false,
                accentColor = palette.accentPrimary,
                onClick = onUndo
            ) { tint ->
                IconUndo(tint = tint, modifier = Modifier.size(23.dp))
            }

            PowerMedallionButton(
                contentDesc = strings.swapLabel,
                badge = "${GameConstants.SWAP_ENERGY_COST}",
                progress = swapProgress,
                enabled = canSwap || uiState.swapModeActive,
                active = uiState.swapModeActive,
                accentColor = palette.accentTertiary,
                onClick = onToggleSwap
            ) { tint ->
                IconSwap(tint = tint, modifier = Modifier.size(23.dp))
            }

            PowerMedallionButton(
                contentDesc = strings.zapLabel,
                badge = "${GameConstants.ZAP_LOW_ENERGY_COST}",
                progress = zapProgress,
                enabled = canZap,
                active = false,
                accentColor = palette.accentSecondary,
                onClick = onZapLow
            ) { tint ->
                IconZap(tint = tint, filled = true, modifier = Modifier.size(23.dp))
            }

            PowerMedallionButton(
                contentDesc = strings.cdNewGame,
                badge = null,
                progress = 0f,
                enabled = true,
                active = false,
                accentColor = palette.textPrimary,
                onClick = onNewGame
            ) { tint ->
                IconRefresh(tint = tint, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/**
 * Tactile sculpted circular jewel medallion with live radial charge ring & clean floating counter badge.
 */
@Composable
private fun PowerMedallionButton(
    contentDesc: String,
    badge: String?,
    progress: Float,
    enabled: Boolean,
    active: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val palette = LocalPrismaPalette.current
    val isReady = enabled || active

    Box(
        modifier = modifier.size(62.dp),
        contentAlignment = Alignment.Center
    ) {
        // Tactile circular jewel disc + radial charge arc
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(
                    elevation = if (active) 9.dp else if (enabled) 5.dp else 1.dp,
                    shape = CircleShape,
                    ambientColor = accentColor.copy(alpha = 0.35f),
                    spotColor = accentColor.copy(alpha = 0.30f)
                )
                .clip(CircleShape)
                .background(
                    if (active) {
                        Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.82f)))
                    } else {
                        Brush.verticalGradient(listOf(palette.surfaceCardElevated, palette.surfaceCard))
                    }
                )
                .semantics { contentDescription = contentDesc }
                .clickable(enabled = isReady, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            // Radial charge track & glowing progress arc around perimeter
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 2.6.dp.toPx()
                val inset = strokeW * 0.5f
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                val topLeft = Offset(inset, inset)

                // Soft track border
                drawArc(
                    color = if (active) Color.White.copy(alpha = 0.45f) else palette.surfaceBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW * 0.7f)
                )

                // Live progress arc when power-up charges or holds charges
                if (progress > 0.01f && !active) {
                    drawArc(
                        color = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                // Subtle soft radial ready glow behind icon
                if (enabled && !active && progress >= 0.99f) {
                    val r = size.minDimension * 0.42f
                    if (r > 0.5f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                    }
                }
            }

            Box(modifier = Modifier.alpha(if (isReady) 1f else 0.42f)) {
                icon(
                    when {
                        active -> Color.White
                        enabled -> accentColor
                        else -> palette.textMuted
                    }
                )
            }
        }

        // Crisp floating micro-pill badge in bottom-right (just a clean number — no words!)
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .shadow(2.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(
                        when {
                            active -> palette.surfaceCardElevated
                            enabled -> accentColor
                            else -> palette.surfaceCard
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (enabled || active) accentColor.copy(alpha = 0.7f) else palette.surfaceBorder,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = badge,
                    style = TextStyle(
                        color = when {
                            active -> accentColor
                            enabled -> Color.White
                            else -> palette.textMuted
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

fun formatNumber(value: Int): String {
    val s = value.toString()
    if (s.length <= 3) return s
    val sb = StringBuilder(s.length + 2)
    val mod = s.length % 3
    for (i in s.indices) {
        if (i > 0 && (i - mod) % 3 == 0) sb.append('\u202F')
        sb.append(s[i])
    }
    return sb.toString()
}
