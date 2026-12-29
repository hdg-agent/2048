package com.hdgagent.prisma2048.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.GameUiState
import com.hdgagent.prisma2048.ui.i18n.LocalPrismaStrings
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaThemes
import kotlinx.coroutines.delay

/**
 * Floating top animated Achievement Unlocked celebration toast banner
 * showcasing each achievement's bespoke sculpted medal icon.
 */
@Composable
fun AchievementToastBanner(
    achievementId: AchievementId?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

    LaunchedEffect(achievementId) {
        if (achievementId != null) {
            delay(3400L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = achievementId != null,
        enter = slideInVertically(
            initialOffsetY = { -it - 40 },
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(tween(220)),
        exit = slideOutVertically(
            targetOffsetY = { -it - 40 },
            animationSpec = tween(220, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (achievementId != null) {
            val copy = strings.achievementCopy(achievementId)
            val shape = RoundedCornerShape(22.dp)
            Row(
                modifier = Modifier
                    .bouncingClickable(pressedScale = 0.96f, onClick = onDismiss)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(14.dp, shape, ambientColor = palette.accentSecondary, spotColor = palette.accentPrimary)
                    .clip(shape)
                    .background(palette.surfaceCardElevated)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.horizontalGradient(palette.feverSpectrum),
                        shape = shape
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(palette.accentPrimary, palette.accentSecondary)
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AchievementMedalIcon(
                        id = achievementId,
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.achievementUnlockedHeader,
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = palette.accentPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.9.sp
                        )
                    )
                    Text(
                        text = copy.title,
                        style = TextStyle(
                            fontFamily = PrismaThemes.displayFontFamily,
                            color = palette.textPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = copy.description,
                        style = TextStyle(
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        ),
                        maxLines = 2
                    )
                }
                IconSparkles(tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * 2048 Victory Supernova celebration overlay starring crowned "Lumi" alongside the forged 2048 gem.
 */
@Composable
fun VictorySupernovaOverlay(
    visible: Boolean,
    score: Int,
    moves: Int,
    reducedMotion: Boolean,
    onContinueEndless: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

    val tilePulse = if (visible && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "winTilePulse")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(920, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "winScale"
        )
        s
    } else {
        1f
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.88f, animationSpec = spring(0.72f, Spring.StiffnessMediumLow)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(30.dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .shadow(24.dp, shape, ambientColor = palette.accentSecondary, spotColor = palette.accentPrimary)
                    .clip(shape)
                    .background(palette.surfaceCardElevated)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(palette.feverSpectrum),
                        shape = shape
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero celebration duo: Crowned Lumi (68dp) + gleaming 2048 tile!
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PrismCompanion(
                        mood = CompanionMood.VICTORY,
                        feverActive = true,
                        reducedMotion = reducedMotion,
                        tapBurstKey = 0,
                        onTap = {},
                        modifier = Modifier.size(68.dp)
                    )
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = tilePulse
                            scaleY = tilePulse
                        }
                    ) {
                        MiniTilePreview(
                            value = 2048,
                            palette = palette,
                            size = 76.dp,
                            cornerRadius = 19.dp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = strings.victoryTitle,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.victorySubtitle,
                    style = TextStyle(
                        color = palette.textSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OverlayStatTile(
                        label = strings.scoreLabel,
                        value = formatNumber(score),
                        modifier = Modifier.weight(1f)
                    )
                    OverlayStatTile(
                        label = strings.movesLabel,
                        value = formatNumber(moves),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                PrimaryPrismaButton(
                    text = strings.continueEndlessButton,
                    brush = Brush.horizontalGradient(listOf(palette.accentPrimary, palette.accentSecondary)),
                    onClick = onContinueEndless,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                SecondaryPrismaButton(
                    text = strings.playAgainButton,
                    onClick = onNewGame,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Playful Game Over summary modal starring expressive "Lumi" (64dp) with dizzy eyes
 * that cheer up with a celebratory hop when tapped or when Rescue Undo is triggered!
 */
@Composable
fun GameOverOverlay(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onRescueUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current
    val visible = uiState.isGameOver && !uiState.showWinOverlay

    var lumiTapCount by remember { mutableIntStateOf(0) }
    var rescueCheered by remember(visible) { mutableStateOf(false) }

    val highestTile = remember(uiState.tiles) {
        uiState.tiles.maxOfOrNull { it.value } ?: 2
    }
    val isBlitzTimeUp = uiState.mode.timedSeconds != null && (uiState.timeRemainingSeconds ?: 0) <= 0
    val isNewBest = uiState.score > 0 && uiState.score >= uiState.bestScore
    val canRescueUndo = uiState.canUndo && uiState.mode.hasPowerUps && uiState.undoCharges > 0 && !isBlitzTimeUp

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.90f, animationSpec = spring(0.75f, Spring.StiffnessMediumLow)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.94f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(30.dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .shadow(22.dp, shape)
                    .clip(shape)
                    .background(palette.surfaceCardElevated)
                    .border(1.5.dp, palette.surfaceBorder, shape)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isNewBest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(palette.accentPrimary, palette.accentSecondary))
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = strings.newBestRibbon,
                            style = TextStyle(
                                fontFamily = PrismaThemes.displayFontFamily,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.9.sp
                            )
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Expressive 64dp Lumi companion with dizzy eyes (cheers up on tap/rescue!)
                PrismCompanion(
                    mood = if (rescueCheered) CompanionMood.HAPPY else CompanionMood.GAME_OVER,
                    feverActive = false,
                    reducedMotion = uiState.settings.reducedMotion,
                    tapBurstKey = lumiTapCount,
                    onTap = {},
                    modifier = Modifier.size(64.dp)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (isBlitzTimeUp) strings.gameOverBlitzTitle else strings.gameOverTitle,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.gameOverSubtitle,
                    style = TextStyle(
                        color = palette.textSecondary,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Highest tile visual spotlight + Score summary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surfaceCard)
                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniTilePreview(
                        value = highestTile,
                        palette = palette,
                        size = 62.dp,
                        cornerRadius = 15.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.finalScoreLabel,
                            style = TextStyle(
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                        Text(
                            text = formatNumber(uiState.score),
                            style = TextStyle(
                                fontFamily = PrismaThemes.displayFontFamily,
                                color = palette.textPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OverlayStatTile(
                        label = strings.bestLabel,
                        value = formatNumber(uiState.bestScore),
                        modifier = Modifier.weight(1f)
                    )
                    OverlayStatTile(
                        label = strings.movesLabel,
                        value = formatNumber(uiState.moveCount),
                        modifier = Modifier.weight(1f)
                    )
                    OverlayStatTile(
                        label = strings.bestComboLabel,
                        value = "×${uiState.stats.bestCombo.coerceAtLeast(uiState.comboCount)}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))

                PrimaryPrismaButton(
                    text = strings.playAgainButton,
                    brush = Brush.horizontalGradient(listOf(palette.accentPrimary, palette.accentSecondary)),
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth()
                )

                if (canRescueUndo) {
                    Spacer(Modifier.height(10.dp))
                    SecondaryPrismaButton(
                        text = "${strings.rescueUndoButton} (${uiState.undoCharges})",
                        onClick = {
                            rescueCheered = true
                            lumiTapCount++
                            onRescueUndo()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Lightweight tactile confirmation dialog before resetting an in-progress board.
 */
@Composable
fun NewGameConfirmOverlay(
    visible: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val strings = LocalPrismaStrings.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.95f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(26.dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .shadow(18.dp, shape)
                    .clip(shape)
                    .background(palette.surfaceCardElevated)
                    .border(1.4.dp, palette.surfaceBorder, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.confirmNewGameTitle,
                    style = TextStyle(
                        fontFamily = PrismaThemes.displayFontFamily,
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.confirmNewGameBody,
                    style = TextStyle(
                        color = palette.textSecondary,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryPrismaButton(
                        text = strings.cancelLabel,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryPrismaButton(
                        text = strings.confirmNewGameAction,
                        brush = Brush.horizontalGradient(listOf(palette.accentPrimary, palette.accentSecondary)),
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlayStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(15.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.surfaceBorder, shape)
            .padding(horizontal = 8.dp, vertical = 9.dp),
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
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = palette.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

@Composable
fun PrimaryPrismaButton(
    text: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .bouncingClickable(pressedScale = 0.94f, role = Role.Button, onClick = onClick)
            .height(50.dp)
            .shadow(7.dp, shape)
            .clip(shape)
            .background(brush),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glossy top specular lip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .height(2.5.dp)
                .padding(top = 1.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.34f))
        )
        Text(
            text = text,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = Color.White,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.2.sp
            )
        )
    }
}

@Composable
fun SecondaryPrismaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .bouncingClickable(pressedScale = 0.94f, role = Role.Button, onClick = onClick)
            .height(48.dp)
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.25.dp, palette.surfaceBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = palette.textPrimary,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
