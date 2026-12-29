package com.hdgagent.prisma2048.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.engine.GameConstants
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.GameMode
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaThemes
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Shared boutique tactile press-bounce modifier: smoothly squashes on press
 * and springs back with joyful ceramic elasticity.
 */
fun Modifier.bouncingClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.90f,
    role: Role? = Role.Button,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.48f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactileBounce"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

/**
 * Boutique studio top bar starring "Lumi" the living Prism Companion + compact tactile Mode chip
 * on the left, and 3 sculpted spring-bouncing jewel buttons (Themes, Trophies, Settings) on the right.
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
    modifier: Modifier = Modifier,
    companionMood: CompanionMood = CompanionMood.IDLE,
    companionLookDirection: Direction? = null,
    feverActive: Boolean = false,
    reducedMotion: Boolean = false,
    companionTapBurstKey: Int = 0,
    onCompanionTap: ((Offset) -> Unit)? = null
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val modeCopy = strings.modeCopy(mode)
    var lumiCenterInRoot by remember { mutableStateOf(Offset.Zero) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Living companion "Lumi" + single compact ceramic mode selector pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        lumiCenterInRoot = Offset(
                            pos.x + coords.size.width * 0.5f,
                            pos.y + coords.size.height * 0.5f
                        )
                    }
                    .semantics { contentDescription = strings.cdCompanionLumi },
                contentAlignment = Alignment.Center
            ) {
                PrismCompanion(
                    mood = companionMood,
                    lookDirection = companionLookDirection,
                    feverActive = feverActive,
                    reducedMotion = reducedMotion,
                    tapBurstKey = companionTapBurstKey,
                    onTap = { onCompanionTap?.invoke(lumiCenterInRoot) },
                    modifier = Modifier.size(42.dp)
                )
            }

            val chipShape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .bouncingClickable(pressedScale = 0.92f, onClick = onOpenModes)
                    .shadow(
                        elevation = 5.dp,
                        shape = chipShape,
                        ambientColor = palette.accentPrimary.copy(alpha = 0.14f),
                        spotColor = Color.Black.copy(alpha = 0.14f)
                    )
                    .clip(chipShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.surfaceCardElevated.copy(alpha = 0.96f),
                                palette.surfaceCard.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .border(1.2.dp, palette.surfaceBorder, chipShape)
                    .semantics { contentDescription = strings.cdOpenModes }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameModeIcon(mode = mode, tint = palette.accentPrimary, size = 16.dp)
                Text(
                    text = modeCopy.title,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 14.sp,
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

        Spacer(Modifier.width(6.dp))

        // 3 sculpted studio jewel buttons with tactile spring press-bounce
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
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.accentPrimary, palette.accentSecondary)
                                )
                            )
                            .padding(horizontal = 4.5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (unlockedAchievementsCount == totalAchievementsCount) "★" else "$unlockedAchievementsCount",
                            style = TextStyle(
                                fontFamily = PrismaThemes.displayFontFamily,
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
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .bouncingClickable(pressedScale = 0.90f, onClick = onClick)
            .size(42.dp)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.surfaceCardElevated.copy(alpha = 0.97f),
                        palette.surfaceCard.copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.15.dp, palette.surfaceBorder, shape)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        // Subtle porcelain top rim gleam
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.65f)
                .height(2.dp)
                .padding(top = 1.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.72f))
        )
        content()
    }
}

/**
 * Calm, icon-driven score row with floating `+pts` micro-delta celebration pill
 * rising gracefully above the Score capsule on every merge!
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
    var lastTrackedScore by remember(uiState.mode) { mutableIntStateOf(uiState.score) }
    var deltaAmount by remember(uiState.mode) { mutableIntStateOf(0) }
    var deltaSeq by remember(uiState.mode) { mutableIntStateOf(0) }

    LaunchedEffect(uiState.score, uiState.mode) {
        val diff = uiState.score - lastTrackedScore
        if (diff > 0) {
            deltaAmount = diff
            deltaSeq++
            if (!uiState.settings.reducedMotion) {
                scorePulseTarget = 1.065f
                delay(110)
                scorePulseTarget = 1f
            }
        }
        lastTrackedScore = uiState.score
    }

    val scoreScale by animateFloatAsState(
        targetValue = scorePulseTarget,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "scoreScale"
    )

    // Floating +pts micro-delta badge progress (0f -> 1f)
    val deltaProgress = remember { Animatable(1f) }
    LaunchedEffect(deltaSeq) {
        if (deltaSeq > 0) {
            deltaProgress.snapTo(0f)
            deltaProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (uiState.settings.reducedMotion) 460 else 820,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val isNewRecord = uiState.score > 0 && uiState.score >= uiState.bestScore
    val frozenCount = remember(uiState.tiles) { uiState.tiles.count { it.isFrozen } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Primary Score pill + rising +pts micro-delta badge
        val scoreShape = RoundedCornerShape(20.dp)
        val scoreBorder by animateColorAsState(
            targetValue = if (uiState.feverMovesRemaining > 0) palette.accentSecondary else palette.surfaceBorder,
            animationSpec = tween(250),
            label = "scoreBorder"
        )
        Box(
            modifier = Modifier.weight(1.12f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scoreScale
                        scaleY = scoreScale
                    }
                    .shadow(
                        elevation = 5.dp,
                        shape = scoreShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f)
                    )
                    .clip(scoreShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.surfaceCardElevated.copy(alpha = 0.96f),
                                palette.surfaceCard.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .border(
                        width = if (uiState.feverMovesRemaining > 0) 1.7.dp else 1.15.dp,
                        color = scoreBorder,
                        shape = scoreShape
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatNumber(animatedScore),
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-0.5).sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Sleek rising +pts badge floating right above the score pill
            val p = deltaProgress.value
            if (deltaAmount > 0 && p < 0.99f) {
                val badgeAlpha = when {
                    p < 0.18f -> (p / 0.18f).coerceIn(0f, 1f)
                    p > 0.62f -> ((1f - p) / 0.38f).coerceIn(0f, 1f)
                    else -> 1f
                }
                val badgeScale = if (uiState.settings.reducedMotion) {
                    1f
                } else {
                    0.82f + 0.24f * (1f - kotlin.math.abs(p - 0.25f) * 1.4f).coerceIn(0f, 1f)
                }
                val risePx = with(androidx.compose.ui.platform.LocalDensity.current) {
                    if (uiState.settings.reducedMotion) {
                        (-10).dp.toPx()
                    } else {
                        (-8).dp.toPx() - p * 22.dp.toPx()
                    }
                }
                val badgeBg = when {
                    uiState.feverMovesRemaining > 0 -> Brush.horizontalGradient(
                        listOf(palette.accentPrimary, palette.accentSecondary)
                    )
                    deltaAmount >= 128 -> Brush.horizontalGradient(
                        listOf(palette.accentPrimary, palette.accentSecondary)
                    )
                    else -> Brush.horizontalGradient(
                        listOf(palette.successColor, palette.accentTertiary)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            translationY = risePx
                            alpha = badgeAlpha
                            scaleX = badgeScale
                            scaleY = badgeScale
                        }
                        .shadow(4.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(badgeBg)
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "+${formatNumber(deltaAmount)}",
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // Best Score pill — sculpted golden Crown icon + display numeral
        val bestShape = RoundedCornerShape(20.dp)
        val bestBorder by animateColorAsState(
            targetValue = if (isNewRecord) palette.accentPrimary else palette.surfaceBorder,
            animationSpec = tween(250),
            label = "bestBorder"
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .shadow(4.dp, bestShape, ambientColor = Color.Black.copy(alpha = 0.10f))
                .clip(bestShape)
                .background(palette.surfaceCard.copy(alpha = 0.92f))
                .border(if (isNewRecord) 1.5.dp else 1.1.dp, bestBorder, bestShape)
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
                    fontFamily = PrismaThemes.displayFontFamily,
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

        // Dynamic contextual 3rd pill — appears ONLY when genuinely informative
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
    val shape = RoundedCornerShape(20.dp)
    val bgColor = if (isUrgent) palette.dangerColor.copy(alpha = 0.16f) else palette.surfaceCard.copy(alpha = 0.94f)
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
                fontFamily = PrismaThemes.displayFontFamily,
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
    val shape = RoundedCornerShape(20.dp)
    val accent = if (completed) palette.successColor else palette.accentTertiary

    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (completed) accent.copy(alpha = 0.16f) else palette.surfaceCard.copy(alpha = 0.94f))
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
                fontFamily = PrismaThemes.displayFontFamily,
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

    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(4.dp, shape, ambientColor = palette.accentPrimary.copy(alpha = 0.3f))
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
                fontFamily = PrismaThemes.displayFontFamily,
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
    val shape = RoundedCornerShape(20.dp)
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
                fontFamily = PrismaThemes.displayFontFamily,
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
 * expanding into a radiant prismatic ×2 liquid glass ribbon when Fever ignites!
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
        targetValue = if (isActive || (showInlineCombo && comboCount >= 2)) 26.dp else 8.dp,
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
            .background(palette.boardSurface.copy(alpha = if (palette.isDark) 0.85f else 0.75f))
            .border(
                width = if (isActive) 1.5.dp else 0.85.dp,
                color = if (isActive) palette.accentSecondary else palette.surfaceBorder.copy(alpha = 0.78f),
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
            ) {
                // Liquid glass specular highlight line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.38f)
                        .background(Color.White.copy(alpha = 0.28f))
                )
            }
        }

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
                                fontFamily = PrismaThemes.displayFontFamily,
                                color = Color.White,
                                fontSize = 12.sp,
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
                                fontFamily = PrismaThemes.displayFontFamily,
                                color = Color.White,
                                fontSize = 11.sp,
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
        val shape = RoundedCornerShape(16.dp)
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
                        fontFamily = PrismaThemes.displayFontFamily,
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
                    .bouncingClickable(pressedScale = 0.88f, onClick = onCancel)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.surfaceBorder, CircleShape)
                    .semantics { contentDescription = strings.cancelLabel },
                contentAlignment = Alignment.Center
            ) {
                IconClose(tint = palette.textPrimary, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/**
 * Sculpted Floating Frosted Ceramic "Pill Dock":
 * Houses an integrated slim luminous Prism Gem bar along its upper rim
 * and 4 tactile spring-press circular medallions with live radial charge arcs
 * and zero word clutter underneath!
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
    val dockShape = RoundedCornerShape(30.dp)

    if (!uiState.mode.hasPowerUps) {
        // Serene frosted ceramic capsule footer for Classic mode
        val highestTile = remember(uiState.tiles) { uiState.tiles.maxOfOrNull { it.value } ?: 2 }
        Row(
            modifier = modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.14f)
                )
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.surfaceCardElevated.copy(alpha = if (palette.isDark) 0.90f else 0.95f),
                            palette.surfaceCard.copy(alpha = if (palette.isDark) 0.84f else 0.89f)
                        )
                    )
                )
                .border(1.2.dp, palette.surfaceBorder, dockShape)
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    size = 40.dp,
                    cornerRadius = 11.dp
                )
                Column {
                    Text(
                        text = strings.movesLabel,
                        style = TextStyle(
                            color = palette.textMuted,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                    )
                    Text(
                        text = formatNumber(uiState.moveCount),
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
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

    val swapThreshold = GameConstants.SWAP_ENERGY_COST.toFloat() / GameConstants.MAX_PRISM_ENERGY.toFloat()
    val zapThreshold = GameConstants.ZAP_LOW_ENERGY_COST.toFloat() / GameConstants.MAX_PRISM_ENERGY.toFloat()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = dockShape,
                ambientColor = palette.accentPrimary.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.18f)
            )
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.surfaceCardElevated.copy(alpha = if (palette.isDark) 0.90f else 0.95f),
                        palette.surfaceCard.copy(alpha = if (palette.isDark) 0.84f else 0.89f)
                    )
                )
            )
            .border(1.25.dp, palette.surfaceBorder, dockShape)
    ) {
        // Subtle frosted ceramic upper specular catch-light along capsule rim
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.78f)
                .height(2.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.78f))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Integrated slim luminous Prism Gem bar along the dock's top rim
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconPrismGem(
                    tint = palette.energyColor,
                    modifier = Modifier.size(16.dp)
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@Canvas
                    val cr = CornerRadius(h * 0.5f, h * 0.5f)

                    // Recessed trough
                    drawRoundRect(
                        color = palette.boardSurface.copy(alpha = if (palette.isDark) 0.88f else 0.76f),
                        cornerRadius = cr
                    )
                    // Luminous energy liquid fill
                    val fillW = (w * energyFraction).coerceIn(0f, w)
                    if (fillW > 1f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(palette.energyColor, palette.accentSecondary)
                            ),
                            size = Size(fillW, h),
                            cornerRadius = cr
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.30f),
                            topLeft = Offset(0f, 0f),
                            size = Size(fillW, h * 0.42f),
                            cornerRadius = cr
                        )
                    }
                    // Subtle Swap (60) & Zap (85) milestone notches
                    listOf(swapThreshold, zapThreshold).forEach { frac ->
                        val nx = w * frac.coerceIn(0.05f, 0.95f)
                        drawLine(
                            color = palette.surfaceCardElevated.copy(alpha = 0.72f),
                            start = Offset(nx, 0f),
                            end = Offset(nx, h),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    drawRoundRect(
                        color = palette.surfaceBorder.copy(alpha = 0.7f),
                        cornerRadius = cr,
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
                Text(
                    text = "${uiState.prismEnergy}",
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.energyColor,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            // 4 Sculpted Tactile Medallions: Undo | Swap (60) | Zap 2s (85) | Restart — ZERO words!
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
}

/**
 * Tactile sculpted circular jewel medallion with spring press-bounce,
 * live radial charge arc, glazed specular sheen, and crisp floating counter badge.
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
        modifier = modifier
            .bouncingClickable(enabled = isReady, pressedScale = 0.88f, onClick = onClick)
            .size(60.dp)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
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
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val strokeW = 2.6.dp.toPx()
                val inset = strokeW * 0.5f
                val arcSize = Size(w - strokeW, h - strokeW)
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

                // Soft radial ready glow behind icon
                if (enabled && !active && progress >= 0.99f) {
                    val r = size.minDimension * 0.42f
                    if (r > 0.5f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                    }
                }

                // Subtle glazed top specular arc
                drawOval(
                    color = Color.White.copy(alpha = if (active) 0.24f else if (palette.isDark) 0.08f else 0.42f),
                    topLeft = Offset(w * 0.22f, h * 0.10f),
                    size = Size(w * 0.56f, h * 0.22f)
                )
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

        // Crisp floating micro-pill badge in bottom-right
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
                        fontFamily = PrismaThemes.displayFontFamily,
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
