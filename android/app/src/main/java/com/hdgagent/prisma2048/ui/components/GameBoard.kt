package com.hdgagent.prisma2048.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.model.Tile
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import com.hdgagent.prisma2048.ui.theme.PrismaPalette
import com.hdgagent.prisma2048.ui.theme.TileVisualStyle
import com.hdgagent.prisma2048.ui.theme.TileWatermarkPattern
import com.hdgagent.prisma2048.ui.vfx.BoardMetrics
import com.hdgagent.prisma2048.ui.vfx.FeverBoardFrame
import com.hdgagent.prisma2048.ui.vfx.PrismaVfxEngine
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Tactile ceramic/glass PRISMA 2048 Game Board.
 * Handles smooth interpolated tile motion, elastic merge/spawn physics,
 * responsive swipe gestures with live anticipation nudge, Swap Mode tile picking,
 * and pixel-accurate coordinate reporting to [PrismaVfxEngine].
 */
@Composable
fun PrismaGameBoard(
    gridSize: Int,
    tiles: List<Tile>,
    feverActive: Boolean,
    swapModeActive: Boolean,
    selectedSwapTileId: Long?,
    reducedMotion: Boolean,
    vfxEngine: PrismaVfxEngine,
    overlayOriginInRoot: Offset,
    onSwipe: (Direction) -> Unit,
    onTileTapped: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val density = LocalDensity.current

    val boardCorner = 24.dp
    val boardPadding = when (gridSize) {
        3 -> 13.dp
        5 -> 9.dp
        else -> 11.dp
    }
    val cellGap = when (gridSize) {
        3 -> 12.dp
        5 -> 7.dp
        else -> 9.dp
    }
    val tileCorner = when (gridSize) {
        3 -> 18.dp
        5 -> 11.dp
        else -> 14.dp
    }

    // Live drag-nudge anticipation while finger moves prior to committing swipe
    var targetNudgeX by remember { mutableFloatStateOf(0f) }
    var targetNudgeY by remember { mutableFloatStateOf(0f) }
    val animNudgeX by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else targetNudgeX,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "nudgeX"
    )
    val animNudgeY by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else targetNudgeY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "nudgeY"
    )

    // Shared infinite shimmer phase for prismatic >= 2048 tiles & swap ring
    val shimmerPhase = if (!reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "boardShimmer")
        val p by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "tileShimmerPhase"
        )
        p
    } else {
        0.35f
    }

    val swapPulse = if (swapModeActive && !reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "swapPulse")
        val p by infiniteTransition.animateFloat(
            initialValue = 0.6f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "swapRingPulse"
        )
        p
    } else {
        1f
    }

    val swipeThresholdPx = with(density) { 26.dp.toPx() }
    val maxNudgePx = with(density) { 6.dp.toPx() }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                translationX = vfxEngine.shakeOffsetX + animNudgeX
                translationY = vfxEngine.shakeOffsetY + animNudgeY
            }
    ) {
        val boardShape = RoundedCornerShape(boardCorner)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (palette.isDark) 18.dp else 14.dp,
                    shape = boardShape,
                    ambientColor = if (feverActive) palette.accentPrimary else Color.Black.copy(alpha = 0.28f),
                    spotColor = if (feverActive) palette.accentSecondary else Color.Black.copy(alpha = 0.24f)
                )
                .clip(boardShape)
                .background(palette.boardSurface)
                .border(
                    width = if (palette.highContrastWatermarks) 2.5.dp else 1.5.dp,
                    color = if (swapModeActive) palette.accentTertiary else palette.boardBorder,
                    shape = boardShape
                )
                .onGloballyPositioned { coords ->
                    val boardPos = coords.positionInRoot()
                    val relOrigin = Offset(
                        x = boardPos.x - overlayOriginInRoot.x,
                        y = boardPos.y - overlayOriginInRoot.y
                    )
                    vfxEngine.boardMetrics = BoardMetrics(
                        originInOverlay = relOrigin,
                        boardSizePx = coords.size.width.toFloat(),
                        gridSize = gridSize,
                        paddingPx = with(density) { boardPadding.toPx() },
                        gapPx = with(density) { cellGap.toPx() }
                    )
                }
                .pointerInput(gridSize, swapModeActive) {
                    if (swapModeActive) return@pointerInput
                    var accumX = 0f
                    var accumY = 0f
                    var triggered = false

                    detectDragGestures(
                        onDragStart = {
                            accumX = 0f
                            accumY = 0f
                            triggered = false
                        },
                        onDragEnd = {
                            targetNudgeX = 0f
                            targetNudgeY = 0f
                        },
                        onDragCancel = {
                            targetNudgeX = 0f
                            targetNudgeY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (triggered) return@detectDragGestures
                            accumX += dragAmount.x
                            accumY += dragAmount.y

                            val dist = hypot(accumX, accumY)
                            if (dist < swipeThresholdPx) {
                                // Subtle elastic anticipation lean in drag direction
                                val ratio = (dist / swipeThresholdPx).coerceIn(0f, 1f)
                                if (abs(accumX) > abs(accumY)) {
                                    targetNudgeX = (if (accumX > 0) 1f else -1f) * maxNudgePx * ratio
                                    targetNudgeY = 0f
                                } else {
                                    targetNudgeX = 0f
                                    targetNudgeY = (if (accumY > 0) 1f else -1f) * maxNudgePx * ratio
                                }
                            } else {
                                triggered = true
                                targetNudgeX = 0f
                                targetNudgeY = 0f
                                val direction = if (abs(accumX) > abs(accumY)) {
                                    if (accumX > 0f) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (accumY > 0f) Direction.DOWN else Direction.UP
                                }
                                onSwipe(direction)
                            }
                        }
                    )
                }
        ) {
            val boardSizePx = with(density) { maxWidth.toPx() }
            val paddingPx = with(density) { boardPadding.toPx() }
            val gapPx = with(density) { cellGap.toPx() }
            val cellSizePx = ((boardSizePx - paddingPx * 2f - gapPx * (gridSize - 1)) / gridSize).coerceAtLeast(1f)
            val cellSizeDp = with(density) { cellSizePx.toDp() }
            val tileCornerPx = with(density) { tileCorner.toPx() }

            // 1. Recessed tactile empty cell sockets
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cr = CornerRadius(tileCornerPx, tileCornerPx)
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val x = paddingPx + c * (cellSizePx + gapPx)
                        val y = paddingPx + r * (cellSizePx + gapPx)
                        // Subtle recessed inner socket
                        drawRoundRect(
                            color = palette.emptyCellColor,
                            topLeft = Offset(x, y),
                            size = Size(cellSizePx, cellSizePx),
                            cornerRadius = cr
                        )
                        drawRoundRect(
                            color = palette.emptyCellBorder.copy(alpha = 0.65f),
                            topLeft = Offset(x + 0.5f, y + 0.5f),
                            size = Size(cellSizePx - 1f, cellSizePx - 1f),
                            cornerRadius = cr,
                            style = Stroke(width = 1.2f)
                        )
                    }
                }
            }

            // 2. Animated live tiles positioned cleanly in pixel coordinates
            for (tile in tiles) {
                key(tile.id) {
                    AnimatedBoardTile(
                        tile = tile,
                        cellSizePx = cellSizePx,
                        cellSizeDp = cellSizeDp,
                        paddingPx = paddingPx,
                        gapPx = gapPx,
                        cornerRadius = tileCorner,
                        palette = palette,
                        shimmerPhase = shimmerPhase,
                        swapModeActive = swapModeActive,
                        isSelectedForSwap = swapModeActive && selectedSwapTileId == tile.id,
                        swapPulse = swapPulse,
                        reducedMotion = reducedMotion,
                        onTap = { onTileTapped(tile.id) }
                    )
                }
            }
        }

        // 3. Animated Prismatic Fever aura frame hugging board outer edge
        FeverBoardFrame(
            active = feverActive,
            cornerRadius = boardCorner,
            reducedMotion = reducedMotion,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun AnimatedBoardTile(
    tile: Tile,
    cellSizePx: Float,
    cellSizeDp: Dp,
    paddingPx: Float,
    gapPx: Float,
    cornerRadius: Dp,
    palette: PrismaPalette,
    shimmerPhase: Float,
    swapModeActive: Boolean,
    isSelectedForSwap: Boolean,
    swapPulse: Float,
    reducedMotion: Boolean,
    onTap: () -> Unit
) {
    val rowAnim = remember { Animatable(tile.prevRow.toFloat()) }
    val colAnim = remember { Animatable(tile.prevCol.toFloat()) }
    val scaleAnim = remember {
        Animatable(
            when {
                reducedMotion -> 1f
                tile.isNew -> 0.25f
                tile.mergedFromIds != null -> 0.84f
                else -> 1f
            }
        )
    }
    val flashAnim = remember {
        Animatable(if (!reducedMotion && tile.mergedFromIds != null) 0.72f else 0f)
    }

    // Smooth slide interpolation from (prevRow, prevCol) -> (row, col)
    LaunchedEffect(tile.row, tile.col, reducedMotion) {
        if (reducedMotion) {
            rowAnim.snapTo(tile.row.toFloat())
            colAnim.snapTo(tile.col.toFloat())
        } else {
            val slideSpec = tween<Float>(durationMillis = 115, easing = FastOutSlowInEasing)
            launch { rowAnim.animateTo(tile.row.toFloat(), animationSpec = slideSpec) }
            launch { colAnim.animateTo(tile.col.toFloat(), animationSpec = slideSpec) }
        }
    }

    // Spawn & Merge elastic spring pop + merge specular flash
    LaunchedEffect(tile.id, tile.mergedFromIds, tile.isNew, reducedMotion) {
        if (reducedMotion) {
            scaleAnim.snapTo(1f)
            flashAnim.snapTo(0f)
            return@LaunchedEffect
        }
        when {
            tile.mergedFromIds != null -> {
                launch {
                    scaleAnim.snapTo(0.88f)
                    kotlinx.coroutines.delay(45L)
                    scaleAnim.animateTo(1.18f, animationSpec = tween(85, easing = FastOutSlowInEasing))
                    scaleAnim.animateTo(0.96f, animationSpec = tween(65, easing = FastOutSlowInEasing))
                    scaleAnim.animateTo(
                        1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
                    )
                }
                launch {
                    kotlinx.coroutines.delay(40L)
                    flashAnim.snapTo(0.75f)
                    flashAnim.animateTo(0f, animationSpec = tween(250, easing = FastOutSlowInEasing))
                }
            }
            tile.isNew -> {
                scaleAnim.snapTo(0.25f)
                scaleAnim.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            else -> {
                if (scaleAnim.value != 1f) scaleAnim.snapTo(1f)
            }
        }
    }

    val xPx = paddingPx + colAnim.value * (cellSizePx + gapPx)
    val yPx = paddingPx + rowAnim.value * (cellSizePx + gapPx)
    val tileZ = when {
        isSelectedForSwap -> 4f
        tile.mergedFromIds != null -> 2f
        else -> 1f
    }

    val style = palette.styleForValue(tile.value)
    val tileShape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .zIndex(tileZ)
            .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
            .size(cellSizeDp)
            .graphicsLayer {
                val s = scaleAnim.value * if (isSelectedForSwap) 1.06f else 1f
                scaleX = s
                scaleY = s
            }
            .then(
                if (swapModeActive && !tile.isFrozen) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onTap
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        TileSurfaceContent(
            value = tile.value,
            style = style,
            palette = palette,
            cellSizeDp = cellSizeDp,
            cornerRadius = cornerRadius,
            tileShape = tileShape,
            isFrozen = tile.isFrozen,
            shimmerPhase = shimmerPhase,
            mergeFlashAlpha = flashAnim.value,
            isSwapTargetCandidate = swapModeActive && !tile.isFrozen,
            isSelectedForSwap = isSelectedForSwap,
            swapPulse = swapPulse
        )
    }
}

@Composable
private fun TileSurfaceContent(
    value: Int,
    style: TileVisualStyle,
    palette: PrismaPalette,
    cellSizeDp: Dp,
    cornerRadius: Dp,
    tileShape: RoundedCornerShape,
    isFrozen: Boolean,
    shimmerPhase: Float,
    mergeFlashAlpha: Float,
    isSwapTargetCandidate: Boolean,
    isSelectedForSwap: Boolean,
    swapPulse: Float
) {
    val elevation = when {
        value >= 2048 -> 10.dp
        value >= 128 -> 7.dp
        else -> 4.dp
    }
    val glowShadowColor = style.glowColor ?: Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.18f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = elevation,
                shape = tileShape,
                ambientColor = glowShadowColor,
                spotColor = glowShadowColor
            )
            .clip(tileShape),
        contentAlignment = Alignment.Center
    ) {
        // Glazed ceramic / glass surface + specular highlight + optional high-contrast watermark + frost crystal
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())

            // Base vertical/diagonal luminous gradient
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(style.topColor, style.bottomColor),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.35f, size.height)
                ),
                cornerRadius = cr
            )

            // Iridescent animated prismatic sweep on 2048+ tiles
            if (style.isPrismatic) {
                val shift = (shimmerPhase * 2.4f - 0.7f) * size.width
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.feverSpectrum[0].copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.45f),
                            palette.feverSpectrum[2].copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        start = Offset(shift - size.width * 0.4f, 0f),
                        end = Offset(shift + size.width * 0.6f, size.height)
                    ),
                    cornerRadius = cr
                )
            }

            // Inner top-edge specular ceramic/glass sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.34f),
                        Color.White.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.46f
                ),
                cornerRadius = cr
            )

            // Subtle bottom depth rim
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (palette.isDark) 0.22f else 0.08f)
                    ),
                    startY = size.height * 0.65f,
                    endY = size.height
                ),
                cornerRadius = cr
            )

            // High-Contrast geometric vector watermark for colorblind accessibility
            if (palette.highContrastWatermarks && style.watermark != TileWatermarkPattern.NONE) {
                drawTileWatermark(
                    pattern = style.watermark,
                    color = style.textColor.copy(alpha = 0.14f)
                )
            }

            // Luminous inner halo glow for high-value tiles >= 128
            if (style.glowColor != null) {
                drawRoundRect(
                    color = style.glowColor.copy(alpha = 0.35f),
                    topLeft = Offset(1.5f, 1.5f),
                    size = Size(size.width - 3f, size.height - 3f),
                    cornerRadius = cr,
                    style = Stroke(width = 3f)
                )
            }

            // Crisp border bevel
            if (style.borderColor != Color.Transparent) {
                val borderW = if (palette.highContrastWatermarks) 2.6.dp.toPx() else 1.2.dp.toPx()
                drawRoundRect(
                    color = style.borderColor.copy(alpha = if (palette.highContrastWatermarks) 0.92f else 0.55f),
                    topLeft = Offset(borderW / 2f, borderW / 2f),
                    size = Size(size.width - borderW, size.height - borderW),
                    cornerRadius = cr,
                    style = Stroke(width = borderW)
                )
            }

            // Frozen tile crystalline frost sheet + faceted ice glints
            if (isFrozen) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.frostTint.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.24f),
                            palette.frostTint.copy(alpha = 0.52f)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = cr
                )
                // Diagonal frost crystal facets
                drawLine(
                    color = Color.White.copy(alpha = 0.52f),
                    start = Offset(size.width * 0.12f, size.height * 0.24f),
                    end = Offset(size.width * 0.34f, size.height * 0.08f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.42f),
                    start = Offset(size.width * 0.68f, size.height * 0.90f),
                    end = Offset(size.width * 0.92f, size.height * 0.72f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = palette.frostBorder.copy(alpha = 0.92f),
                    topLeft = Offset(2f, 2f),
                    size = Size(size.width - 4f, size.height - 4f),
                    cornerRadius = cr,
                    style = Stroke(width = 3.2f)
                )
            }

            // Merge specular flash burst
            if (mergeFlashAlpha > 0.01f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = mergeFlashAlpha * 0.55f),
                    cornerRadius = cr
                )
            }

            // Swap mode selection / candidate indicator
            if (isSelectedForSwap) {
                drawRoundRect(
                    color = palette.accentTertiary.copy(alpha = swapPulse),
                    topLeft = Offset(2.5f, 2.5f),
                    size = Size(size.width - 5f, size.height - 5f),
                    cornerRadius = cr,
                    style = Stroke(width = 4.dp.toPx())
                )
            } else if (isSwapTargetCandidate) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f * swapPulse),
                    topLeft = Offset(2f, 2f),
                    size = Size(size.width - 4f, size.height - 4f),
                    cornerRadius = cr,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Dynamic auto-scaling crisp tabular numeral
        val label = value.toString()
        val fontSizeSp = computeTileFontSizeSp(cellSizeDp.value, label.length)
        Text(
            text = label,
            style = TextStyle(
                color = style.textColor,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
                letterSpacing = if (label.length >= 4) (-0.6).sp else (-0.2).sp,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            softWrap = false
        )

        // Frozen snowflake badge in top-right corner
        if (isFrozen) {
            IconSnowflake(
                tint = Color.White.copy(alpha = 0.95f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size((cellSizeDp.value * 0.22f).coerceIn(12f, 18f).dp)
            )
        }
    }
}

private fun computeTileFontSizeSp(cellDp: Float, digitCount: Int): Float {
    val factor = when (digitCount) {
        1 -> 0.48f
        2 -> 0.43f
        3 -> 0.35f
        4 -> 0.28f
        else -> 0.23f
    }
    return (cellDp * factor).coerceIn(13f, 44f)
}

/**
 * Draws crisp subtle geometric vector watermarks inside High-Contrast tiles
 * so every value is visually distinct by shape & pattern in addition to color & numeral.
 */
private fun DrawScope.drawTileWatermark(
    pattern: TileWatermarkPattern,
    color: Color
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val sw = (w * 0.032f).coerceAtLeast(1.8f)

    when (pattern) {
        TileWatermarkPattern.NONE -> Unit

        TileWatermarkPattern.DOTS -> {
            val r = w * 0.055f
            val offsets = listOf(
                Offset(w * 0.20f, h * 0.20f),
                Offset(w * 0.80f, h * 0.20f),
                Offset(w * 0.20f, h * 0.80f),
                Offset(w * 0.80f, h * 0.80f)
            )
            offsets.forEach { drawCircle(color, r, it) }
        }

        TileWatermarkPattern.DIAGONAL_STRIPES -> {
            for (i in -1..2) {
                val startX = i * w * 0.38f
                drawLine(color, Offset(startX, 0f), Offset(startX + w * 0.5f, h), strokeWidth = sw)
            }
        }

        TileWatermarkPattern.CHEVRON -> {
            val p1 = Path().apply {
                moveTo(w * 0.14f, h * 0.28f)
                lineTo(cx, h * 0.14f)
                lineTo(w * 0.86f, h * 0.28f)
            }
            val p2 = Path().apply {
                moveTo(w * 0.14f, h * 0.86f)
                lineTo(cx, h * 0.72f)
                lineTo(w * 0.86f, h * 0.86f)
            }
            drawPath(p1, color, style = Stroke(sw, cap = StrokeCap.Round))
            drawPath(p2, color, style = Stroke(sw, cap = StrokeCap.Round))
        }

        TileWatermarkPattern.DIAMOND -> {
            val path = Path().apply {
                moveTo(cx, h * 0.10f)
                lineTo(w * 0.90f, cy)
                lineTo(cx, h * 0.90f)
                lineTo(w * 0.10f, cy)
                close()
            }
            drawPath(path, color, style = Stroke(sw))
        }

        TileWatermarkPattern.CROSSHATCH -> {
            drawLine(color, Offset(w * 0.15f, h * 0.15f), Offset(w * 0.85f, h * 0.85f), strokeWidth = sw)
            drawLine(color, Offset(w * 0.85f, h * 0.15f), Offset(w * 0.15f, h * 0.85f), strokeWidth = sw)
        }

        TileWatermarkPattern.CONCENTRIC_RINGS -> {
            drawCircle(color, radius = w * 0.38f, center = Offset(cx, cy), style = Stroke(sw))
            drawCircle(color, radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(sw))
        }

        TileWatermarkPattern.HEXAGON -> {
            val r = w * 0.40f
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0) - PI / 6.0
                    val px = cx + r * cos(a).toFloat()
                    val py = cy + r * sin(a).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hex, color, style = Stroke(sw))
        }

        TileWatermarkPattern.STARBURST -> {
            val rOuter = w * 0.44f
            val rInner = w * 0.26f
            for (i in 0 until 8) {
                val a = i * (PI / 4.0)
                drawLine(
                    color = color,
                    start = Offset(cx + rInner * cos(a).toFloat(), cy + rInner * sin(a).toFloat()),
                    end = Offset(cx + rOuter * cos(a).toFloat(), cy + rOuter * sin(a).toFloat()),
                    strokeWidth = sw,
                    cap = StrokeCap.Round
                )
            }
        }

        TileWatermarkPattern.WAVES -> {
            val topWave = Path().apply {
                moveTo(w * 0.10f, h * 0.22f)
                quadraticTo(w * 0.30f, h * 0.10f, cx, h * 0.22f)
                quadraticTo(w * 0.70f, h * 0.34f, w * 0.90f, h * 0.22f)
            }
            val botWave = Path().apply {
                moveTo(w * 0.10f, h * 0.78f)
                quadraticTo(w * 0.30f, h * 0.66f, cx, h * 0.78f)
                quadraticTo(w * 0.70f, h * 0.90f, w * 0.90f, h * 0.78f)
            }
            drawPath(topWave, color, style = Stroke(sw, cap = StrokeCap.Round))
            drawPath(botWave, color, style = Stroke(sw, cap = StrokeCap.Round))
        }

        TileWatermarkPattern.PRISM_CROWN -> {
            val crown = Path().apply {
                moveTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.28f, h * 0.14f)
                lineTo(cx, h * 0.24f)
                lineTo(w * 0.72f, h * 0.14f)
                lineTo(w * 0.84f, h * 0.28f)
            }
            drawPath(crown, color, style = Stroke(sw * 1.1f, cap = StrokeCap.Round))
            drawCircle(color, radius = w * 0.42f, center = Offset(cx, cy), style = Stroke(sw))
        }
    }
}

/**
 * Compact standalone mini-tile swatch used in Theme Studio previews, Stats Highest Tile card,
 * and Game Over summary.
 */
@Composable
fun MiniTilePreview(
    value: Int,
    palette: PrismaPalette,
    size: Dp = 44.dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val style = palette.styleForValue(value)
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(style.topColor, style.bottomColor)),
                cornerRadius = cr
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.5f
                ),
                cornerRadius = cr
            )
            if (palette.highContrastWatermarks && style.watermark != TileWatermarkPattern.NONE) {
                drawTileWatermark(style.watermark, style.textColor.copy(alpha = 0.18f))
            }
            if (style.borderColor != Color.Transparent) {
                drawRoundRect(
                    color = style.borderColor.copy(alpha = 0.75f),
                    cornerRadius = cr,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
        val label = value.toString()
        Text(
            text = label,
            style = TextStyle(
                color = style.textColor,
                fontSize = computeTileFontSizeSp(size.value, label.length).sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}
