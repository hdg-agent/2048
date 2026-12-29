package com.hdgagent.prisma2048.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Top studio header: PRISMA 2048 wordmark, interactive active mode pill,
 * and quick tactile icon actions (Modes, Themes, Trophies, Settings).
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
        // Brand wordmark + quick mode selector pill
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrismLogoMark(
                    colors = palette.feverSpectrum,
                    modifier = Modifier.size(26.dp)
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "PRISMA",
                        style = TextStyle(
                            color = palette.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "2048",
                        style = TextStyle(
                            color = palette.accentPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.4).sp,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            // Clickable Mode Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCard.copy(alpha = 0.9f))
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onOpenModes)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                GameModeIcon(mode = mode, tint = palette.accentPrimary, size = 14.dp)
                Text(
                    text = modeCopy.title,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "▾",
                    style = TextStyle(
                        color = palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Tactile action buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudIconButton(
                contentDesc = strings.cdOpenModes,
                onClick = onOpenModes
            ) {
                IconModes(tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            }
            HudIconButton(
                contentDesc = strings.cdOpenThemes,
                onClick = onOpenThemes
            ) {
                IconPalette(
                    tint = palette.textPrimary,
                    accent = palette.accentPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box {
                HudIconButton(
                    contentDesc = strings.cdOpenStats,
                    onClick = onOpenStats
                ) {
                    IconTrophy(tint = palette.accentSecondary, modifier = Modifier.size(19.dp))
                }
                if (unlockedAchievementsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(palette.accentPrimary)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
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
                IconSettings(tint = palette.textPrimary, modifier = Modifier.size(18.dp))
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
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .size(39.dp)
            .shadow(elevation = 3.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.14f))
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.surfaceBorder, shape)
            .semantics { contentDescription = contentDesc }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Animated Score, Best Score, and live Mode/Combo badge strip.
 */
@Composable
fun ScoreAndStatusStrip(
    uiState: GameUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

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

    // Subtle score pop when score increases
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

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Score card
        StatPillCard(
            label = strings.scoreLabel,
            value = formatNumber(animatedScore),
            accentBorder = if (uiState.feverMovesRemaining > 0) palette.accentSecondary else null,
            valueColor = palette.textPrimary,
            modifier = Modifier
                .weight(1.15f)
                .graphicsLayer {
                    scaleX = scoreScale
                    scaleY = scoreScale
                }
        )

        // Best score card
        StatPillCard(
            label = strings.bestLabel,
            value = formatNumber(animatedBest),
            accentBorder = if (isNewRecord) palette.accentPrimary else null,
            valueColor = if (isNewRecord) palette.accentPrimary else palette.textPrimary,
            modifier = Modifier.weight(1.15f)
        )

        // Contextual 3rd badge: Blitz timer -> Daily date -> Combo multiplier -> Moves counter
        when {
            uiState.mode.timedSeconds != null -> {
                BlitzTimerCard(
                    secondsRemaining = uiState.timeRemainingSeconds ?: 0,
                    reducedMotion = uiState.settings.reducedMotion,
                    modifier = Modifier.weight(0.95f)
                )
            }

            uiState.mode.isDaily -> {
                DailyStatusCard(
                    dateKey = uiState.dailyDateKey,
                    completed = uiState.dailyCompleted,
                    modifier = Modifier.weight(0.95f)
                )
            }

            uiState.comboCount >= 2 -> {
                ComboLiveCard(
                    comboCount = uiState.comboCount,
                    reducedMotion = uiState.settings.reducedMotion,
                    modifier = Modifier.weight(0.95f)
                )
            }

            else -> {
                val highestOnBoard = remember(uiState.tiles) {
                    uiState.tiles.maxOfOrNull { it.value } ?: 0
                }
                StatPillCard(
                    label = if (uiState.mode.hasIceBlocks) strings.frostHintBadge else strings.movesLabel,
                    value = if (uiState.mode.hasIceBlocks) {
                        val frozenCount = uiState.tiles.count { it.isFrozen }
                        if (frozenCount > 0) "❄ $frozenCount" else formatNumber(uiState.moveCount)
                    } else if (uiState.moveCount == 0 && highestOnBoard > 0) {
                        "0"
                    } else {
                        formatNumber(uiState.moveCount)
                    },
                    accentBorder = if (uiState.mode.hasIceBlocks && uiState.tiles.any { it.isFrozen }) palette.frostTint else null,
                    valueColor = if (uiState.mode.hasIceBlocks && uiState.tiles.any { it.isFrozen }) palette.frostTint else palette.textSecondary,
                    modifier = Modifier.weight(0.95f)
                )
            }
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    accentBorder: Color?,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(16.dp)
    val borderColor by animateColorAsState(
        targetValue = accentBorder ?: palette.surfaceBorder,
        animationSpec = tween(250),
        label = "statBorder"
    )
    Column(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.12f))
            .clip(shape)
            .background(palette.surfaceCard)
            .border(if (accentBorder != null) 1.5.dp else 1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = palette.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            ),
            maxLines = 1
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BlitzTimerCard(
    secondsRemaining: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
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
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (isUrgent) palette.dangerColor.copy(alpha = 0.16f) else palette.surfaceCard
    val borderColor = if (isUrgent) palette.dangerColor else palette.surfaceBorder
    val fgColor = if (isUrgent) palette.dangerColor else palette.accentPrimary

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(shape)
            .background(bgColor)
            .border(if (isUrgent) 1.8.dp else 1.dp, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            IconTimer(tint = fgColor, modifier = Modifier.size(11.dp))
            Text(
                text = strings.blitzLabel,
                style = TextStyle(
                    color = fgColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                ),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = formatted,
            style = TextStyle(
                color = fgColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DailyStatusCard(
    dateKey: String,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val shortDate = if (dateKey.length >= 10) dateKey.substring(5) else dateKey.ifBlank { "TODAY" }
    val shape = RoundedCornerShape(16.dp)
    val accent = if (completed) palette.successColor else palette.accentTertiary

    Column(
        modifier = modifier
            .clip(shape)
            .background(if (completed) accent.copy(alpha = 0.14f) else palette.surfaceCard)
            .border(1.3.dp, accent.copy(alpha = 0.65f), shape)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (completed) {
                IconCheck(tint = accent, modifier = Modifier.size(11.dp))
            } else {
                IconCalendar(tint = accent, modifier = Modifier.size(11.dp))
            }
            Text(
                text = if (completed) strings.dailyCompletedBadge else strings.dailyLabel,
                style = TextStyle(
                    color = accent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = shortDate,
            style = TextStyle(
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ComboLiveCard(
    comboCount: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val mult = (1.0 + 0.25 * (comboCount - 1)).coerceAtMost(3.0)
    val multStr = if (mult == mult.toInt().toDouble()) "×${mult.toInt()}" else String.format(Locale.US, "×%.2f", mult).trimEnd('0')

    var targetScale by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(comboCount) {
        if (!reducedMotion) {
            targetScale = 1.13f
            delay(130)
            targetScale = 1f
        }
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "comboCardScale"
    )

    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        palette.accentPrimary.copy(alpha = 0.18f),
                        palette.accentSecondary.copy(alpha = 0.24f)
                    )
                )
            )
            .border(1.6.dp, palette.accentSecondary, shape)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${strings.comboPrefix} ×$comboCount",
            style = TextStyle(
                color = palette.accentPrimary,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = multStr,
            style = TextStyle(
                color = palette.accentSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

/**
 * Sleek Fever Mode progress & active prismatic shimmer bar.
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
    val strings = LocalPrismaStrings.current
    val isActive = feverMovesRemaining > 0

    val displayProgress by animateFloatAsState(
        targetValue = if (isActive) {
            (feverMovesRemaining.toFloat() / GameConstants.FEVER_DURATION_MOVES.toFloat()).coerceIn(0.15f, 1f)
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
            .height(28.dp)
            .clip(shape)
            .background(palette.surfaceCard.copy(alpha = 0.92f))
            .border(
                width = if (isActive) 1.6.dp else 1.dp,
                color = if (isActive) palette.accentSecondary else palette.surfaceBorder,
                shape = shape
            )
    ) {
        // Animated progress fill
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

        // Foreground label & live pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconFlame(
                    tint = if (isActive || displayProgress > 0.35f) Color.White else palette.accentPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isActive) strings.feverActiveFormat(feverMovesRemaining) else strings.feverLabel,
                    style = TextStyle(
                        color = if (isActive || displayProgress > 0.45f) Color.White else palette.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.7.sp
                    )
                )
            }

            if (showInlineCombo && comboCount >= 2) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${strings.comboPrefix} ×$comboCount",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            } else if (!isActive) {
                val pct = (feverCharge * 100f).toInt().coerceIn(0, 100)
                Text(
                    text = "$pct%",
                    style = TextStyle(
                        color = if (displayProgress > 0.88f) Color.White else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }
    }
}

/**
 * Contextual Swap Mode instruction banner that animates cleanly above the board.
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
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onCancel)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = strings.cancelLabel,
                    style = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

/**
 * Bottom tactile Power-Up Dock (Undo, Swap, Zap 2s, Prism Energy meter, and New Game)
 * — or sleek focused Classic footer bar when the active mode disables power-ups.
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
        // Pure, focused Classic mode bottom strip
        val highestTile = remember(uiState.tiles) { uiState.tiles.maxOfOrNull { it.value } ?: 0 }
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
                    size = 36.dp,
                    cornerRadius = 9.dp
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
                        text = "${uiState.moveCount} ${strings.movesLabel.lowercase()}",
                        style = TextStyle(
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            NewGamePillButton(onClick = onNewGame)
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Prism Energy glowing gauge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconZap(tint = palette.energyColor, filled = true, modifier = Modifier.size(14.dp))
            Text(
                text = strings.prismEnergyLabel,
                style = TextStyle(
                    color = palette.textSecondary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
            ) {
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
            Text(
                text = "${uiState.prismEnergy}/${GameConstants.MAX_PRISM_ENERGY}",
                style = TextStyle(
                    color = palette.energyColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        // Tactile 4-button action dock: Undo | Swap | Zap 2s | New Game
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PowerUpButton(
                label = strings.undoLabel,
                badge = "${uiState.undoCharges}",
                enabled = uiState.canUndo,
                active = false,
                accentColor = palette.accentPrimary,
                onClick = onUndo,
                modifier = Modifier.weight(1f)
            ) { tint ->
                IconUndo(tint = tint, modifier = Modifier.size(20.dp))
            }

            PowerUpButton(
                label = strings.swapLabel,
                badge = "${GameConstants.SWAP_ENERGY_COST}⚡",
                enabled = canSwap || uiState.swapModeActive,
                active = uiState.swapModeActive,
                accentColor = palette.accentTertiary,
                onClick = onToggleSwap,
                modifier = Modifier.weight(1f)
            ) { tint ->
                IconSwap(tint = tint, modifier = Modifier.size(20.dp))
            }

            PowerUpButton(
                label = strings.zapLabel,
                badge = "${GameConstants.ZAP_LOW_ENERGY_COST}⚡",
                enabled = canZap,
                active = false,
                accentColor = palette.accentSecondary,
                onClick = onZapLow,
                modifier = Modifier.weight(1f)
            ) { tint ->
                IconZap(tint = tint, filled = true, modifier = Modifier.size(20.dp))
            }

            PowerUpButton(
                label = strings.newGameLabel,
                badge = null,
                enabled = true,
                active = false,
                accentColor = palette.textPrimary,
                onClick = onNewGame,
                modifier = Modifier.weight(0.86f)
            ) { tint ->
                IconRefresh(tint = tint, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun PowerUpButton(
    label: String,
    badge: String?,
    enabled: Boolean,
    active: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(16.dp)
    val bgColor = when {
        active -> accentColor
        else -> palette.surfaceCard
    }
    val borderColor = when {
        active -> accentColor
        enabled -> accentColor.copy(alpha = 0.45f)
        else -> palette.surfaceBorder
    }
    val fgColor = when {
        active -> Color.White
        enabled -> palette.textPrimary
        else -> palette.textMuted
    }
    val iconColor = when {
        active -> Color.White
        enabled -> accentColor
        else -> palette.textMuted
    }

    Box(
        modifier = modifier
            .alpha(if (enabled || active) 1f else 0.50f)
            .shadow(
                elevation = if (active) 7.dp else if (enabled) 3.dp else 0.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(bgColor)
            .border(if (active) 1.8.dp else 1.2.dp, borderColor, shape)
            .clickable(enabled = enabled || active, role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            icon(iconColor)
            Text(
                text = label,
                style = TextStyle(
                    color = fgColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = TextStyle(
                        color = if (active) Color.White.copy(alpha = 0.92f) else accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1
                )
            } else {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NewGamePillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .shadow(3.dp, shape)
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.2.dp, palette.surfaceBorder, shape)
            .semantics { contentDescription = strings.cdNewGame }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        IconRefresh(tint = palette.accentPrimary, modifier = Modifier.size(17.dp))
        Text(
            text = strings.newGameLabel,
            style = TextStyle(
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        )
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
