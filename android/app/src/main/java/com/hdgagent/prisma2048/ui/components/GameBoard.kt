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
import androidx.compose.ui.graphics.Shadow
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
import com.hdgagent.prisma2048.ui.theme.PrismaThemes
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
 * Handles smooth interpolated tile motion, elastic merge/spawn & directional squash-and-stretch physics,
 * rubbery blocked-move wall recoil, responsive swipe gestures with live anticipation nudge,
 * Swap Mode tile picking, and pixel-accurate coordinate reporting to [PrismaVfxEngine].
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
    modifier: Modifier = Modifier,
    blockedMoveEvent: Pair<Long, Direction>? = null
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

    // Charming snappy rubbery wall-bump recoil (+/- 7dp) when a swipe is blocked
    val bumpOffsetX = remember { Animatable(0f) }
    val bumpOffsetY = remember { Animatable(0f) }
    val bumpAmplitudePx = with(density) { 7.dp.toPx() }
    LaunchedEffect(blockedMoveEvent?.first, reducedMotion) {
        if (blockedMoveEvent == null || reducedMotion) {
            bumpOffsetX.snapTo(0f)
            bumpOffsetY.snapTo(0f)
            return@LaunchedEffect
        }
        val (dx, dy) = when (blockedMoveEvent.second) {
            Direction.LEFT -> -bumpAmplitudePx to 0f
            Direction.RIGHT -> bumpAmplitudePx to 0f
            Direction.UP -> 0f to -bumpAmplitudePx
            Direction.DOWN -> 0f to bumpAmplitudePx
        }
        launch {
            bumpOffsetX.animateTo(dx, animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing))
            bumpOffsetX.animateTo(
                0f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessHigh)
            )
        }
        launch {
            bumpOffsetY.animateTo(dy, animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing))
            bumpOffsetY.animateTo(
                0f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessHigh)
            )
        }
    }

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
                translationX = vfxEngine.shakeOffsetX + animNudgeX + bumpOffsetX.value
                translationY = vfxEngine.shakeOffsetY + animNudgeY + bumpOffsetY.value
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

            // 1. Carved sculptural board interior & recessed tactile empty cell sockets
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                val boardCr = CornerRadius(boardCorner.toPx(), boardCorner.toPx())
                // Subtle top-to-bottom sculptural depth wash on board tray
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (palette.isDark) 0.16f else 0.05f),
                            Color.Transparent,
                            Color.White.copy(alpha = if (palette.isDark) 0.04f else 0.10f)
                        )
                    ),
                    cornerRadius = boardCr
                )

                val cr = CornerRadius(tileCornerPx, tileCornerPx)
                val insetLip = 2.dp.toPx()
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val x = paddingPx + c * (cellSizePx + gapPx)
                        val y = paddingPx + r * (cellSizePx + gapPx)
                        // Recessed empty well
                        drawRoundRect(
                            color = palette.emptyCellColor,
                            topLeft = Offset(x, y),
                            size = Size(cellSizePx, cellSizePx),
                            cornerRadius = cr
                        )
                        // Soft top inner groove shadow inside each well
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (palette.isDark) 0.24f else 0.09f),
                                    Color.Transparent
                                ),
                                startY = y,
                                endY = y + cellSizePx * 0.26f
                            ),
                            topLeft = Offset(x, y),
                            size = Size(cellSizePx, cellSizePx),
                            cornerRadius = cr
                        )
                        // Subtle bottom catch-light rim inside well
                        drawRoundRect(
                            color = palette.emptyCellBorder.copy(alpha = 0.55f),
                            topLeft = Offset(x + 0.5f, y + 0.5f),
                            size = Size(cellSizePx - 1f, cellSizePx - 1f),
                            cornerRadius = cr,
                            style = Stroke(width = 1.1f)
                        )
                    }
                }

                // Delicate carved corner jewel accents on the board bezel
                val dotR = insetLip * 0.72f
                val cornerInset = paddingPx * 0.45f
                val accentDot = if (feverActive) palette.accentSecondary else palette.boardBorder
                listOf(
                    Offset(cornerInset, cornerInset),
                    Offset(size.width - cornerInset, cornerInset),
                    Offset(cornerInset, size.height - cornerInset),
                    Offset(size.width - cornerInset, size.height - cornerInset)
                ).forEach { pt ->
                    drawCircle(accentDot.copy(alpha = 0.55f), radius = dotR, center = pt)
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
    val stretchX = remember { Animatable(1f) }
    val stretchY = remember { Animatable(1f) }
    val flashAnim = remember {
        Animatable(if (!reducedMotion && tile.mergedFromIds != null) 0.72f else 0f)
    }

    // Smooth slide interpolation + directional squash-and-stretch impulse from (prevRow, prevCol) -> (row, col)
    LaunchedEffect(tile.row, tile.col, reducedMotion) {
        if (reducedMotion) {
            rowAnim.snapTo(tile.row.toFloat())
            colAnim.snapTo(tile.col.toFloat())
            stretchX.snapTo(1f)
            stretchY.snapTo(1f)
        } else {
            val dRow = abs(tile.row - tile.prevRow)
            val dCol = abs(tile.col - tile.prevCol)
            val slideSpec = tween<Float>(durationMillis = 115, easing = FastOutSlowInEasing)
            launch { rowAnim.animateTo(tile.row.toFloat(), animationSpec = slideSpec) }
            launch { colAnim.animateTo(tile.col.toFloat(), animationSpec = slideSpec) }

            if (dCol > 0 || dRow > 0) {
                val horizontal = dCol >= dRow
                val impulse = if (maxOf(dRow, dCol) >= 2) 0.115f else 0.085f
                launch {
                    stretchX.animateTo(
                        if (horizontal) 1f + impulse else 1f - impulse * 0.72f,
                        animationSpec = tween(durationMillis = 56, easing = FastOutSlowInEasing)
                    )
                    stretchX.animateTo(
                        if (horizontal) 1f - impulse * 0.52f else 1f + impulse * 0.55f,
                        animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing)
                    )
                    stretchX.animateTo(
                        1f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium)
                    )
                }
                launch {
                    stretchY.animateTo(
                        if (horizontal) 1f - impulse * 0.72f else 1f + impulse,
                        animationSpec = tween(durationMillis = 56, easing = FastOutSlowInEasing)
                    )
                    stretchY.animateTo(
                        if (horizontal) 1f + impulse * 0.55f else 1f - impulse * 0.52f,
                        animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing)
                    )
                    stretchY.animateTo(
                        1f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium)
                    )
                }
            }
        }
    }

    // Spawn & Merge elastic spring pop + juicy squash-bloom + merge specular flash
    LaunchedEffect(tile.id, tile.mergedFromIds, tile.isNew, reducedMotion) {
        if (reducedMotion) {
            scaleAnim.snapTo(1f)
            stretchX.snapTo(1f)
            stretchY.snapTo(1f)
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
                    stretchX.animateTo(1.11f, animationSpec = tween(70, easing = FastOutSlowInEasing))
                    stretchX.animateTo(0.95f, animationSpec = tween(65, easing = FastOutSlowInEasing))
                    stretchX.animateTo(1f, animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    kotlinx.coroutines.delay(40L)
                    stretchY.animateTo(0.91f, animationSpec = tween(70, easing = FastOutSlowInEasing))
                    stretchY.animateTo(1.07f, animationSpec = tween(65, easing = FastOutSlowInEasing))
                    stretchY.animateTo(1f, animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium))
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
                scaleX = s * stretchX.value
                scaleY = s * stretchY.value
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
        // Sculpted 3D glazed ceramic / cut gemstone tile model with heirloom artisan tier emblems
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val crPx = cornerRadius.toPx()
            val cr = CornerRadius(crPx, crPx)
            val baseLipPx = (h * 0.062f).coerceIn(2.2.dp.toPx(), 4.2.dp.toPx())
            val faceH = (h - baseLipPx).coerceAtLeast(1f)
            val faceCr = CornerRadius((crPx * 0.94f).coerceAtLeast(2f), (crPx * 0.94f).coerceAtLeast(2f))

            // 1. Physical 3D ceramic underside base edge
            drawRoundRect(
                color = style.bottomColor,
                cornerRadius = cr
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = if (palette.isDark) 0.34f else 0.20f),
                cornerRadius = cr
            )

            // 2. Sculpted glazed upper tile face
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(style.topColor, style.bottomColor),
                    start = Offset(w * 0.12f, 0f),
                    end = Offset(w * 0.85f, faceH)
                ),
                topLeft = Offset.Zero,
                size = Size(w, faceH),
                cornerRadius = faceCr
            )

            // 3. Collectible heirloom ceramic/gemstone artisan tier emblems (2 -> 2048+)
            if (!palette.highContrastWatermarks) {
                drawArtisanTierEmblem(
                    value = value,
                    w = w,
                    faceH = faceH,
                    textColor = style.textColor,
                    isDark = palette.isDark,
                    shimmerPhase = shimmerPhase
                )
            }

            // 4. Iridescent animated prismatic sweep on 2048+ tiles
            if (style.isPrismatic) {
                val shift = (shimmerPhase * 2.4f - 0.7f) * w
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.feverSpectrum[0].copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.50f),
                            palette.feverSpectrum[2].copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        start = Offset(shift - w * 0.4f, 0f),
                        end = Offset(shift + w * 0.6f, faceH)
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, faceH),
                    cornerRadius = faceCr
                )
            }

            // 5. Curved top-edge glass specular cushion + crisp 1px top light catch rim
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.38f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = faceH * 0.44f
                ),
                topLeft = Offset(1.dp.toPx(), 0.8.dp.toPx()),
                size = Size((w - 2.dp.toPx()).coerceAtLeast(1f), faceH * 0.44f),
                cornerRadius = faceCr
            )
            // Crisp top inner bevel rim line
            drawLine(
                color = Color.White.copy(alpha = if (palette.isDark) 0.32f else 0.55f),
                start = Offset(crPx * 0.85f, 1.dp.toPx()),
                end = Offset(w - crPx * 0.85f, 1.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 6. High-Contrast geometric vector watermark for colorblind accessibility
            if (palette.highContrastWatermarks && style.watermark != TileWatermarkPattern.NONE) {
                drawTileWatermark(
                    pattern = style.watermark,
                    color = style.textColor.copy(alpha = 0.14f)
                )
            }

            // 7. Luminous inner halo glow for high-value tiles >= 128
            if (style.glowColor != null) {
                drawRoundRect(
                    color = style.glowColor.copy(alpha = 0.38f),
                    topLeft = Offset(1.5f, 1.5f),
                    size = Size((w - 3f).coerceAtLeast(1f), (faceH - 3f).coerceAtLeast(1f)),
                    cornerRadius = faceCr,
                    style = Stroke(width = 3f)
                )
            }

            // 8. Crisp border bevel
            if (style.borderColor != Color.Transparent) {
                val borderW = if (palette.highContrastWatermarks) 2.6.dp.toPx() else 1.2.dp.toPx()
                drawRoundRect(
                    color = style.borderColor.copy(alpha = if (palette.highContrastWatermarks) 0.92f else 0.55f),
                    topLeft = Offset(borderW / 2f, borderW / 2f),
                    size = Size((w - borderW).coerceAtLeast(1f), (h - borderW).coerceAtLeast(1f)),
                    cornerRadius = cr,
                    style = Stroke(width = borderW)
                )
            }

            // 9. Frozen tile crystalline frost sheet + faceted ice glints
            if (isFrozen) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.frostTint.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.24f),
                            palette.frostTint.copy(alpha = 0.52f)
                        ),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    ),
                    cornerRadius = cr
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.52f),
                    start = Offset(w * 0.12f, h * 0.24f),
                    end = Offset(w * 0.34f, h * 0.08f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.42f),
                    start = Offset(w * 0.68f, h * 0.90f),
                    end = Offset(w * 0.92f, h * 0.72f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = palette.frostBorder.copy(alpha = 0.92f),
                    topLeft = Offset(2f, 2f),
                    size = Size((w - 4f).coerceAtLeast(1f), (h - 4f).coerceAtLeast(1f)),
                    cornerRadius = cr,
                    style = Stroke(width = 3.2f)
                )
            }

            // 10. Merge specular flash burst
            if (mergeFlashAlpha > 0.01f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = mergeFlashAlpha * 0.55f),
                    cornerRadius = cr
                )
            }

            // 11. Swap mode selection / candidate indicator
            if (isSelectedForSwap) {
                drawRoundRect(
                    color = palette.accentTertiary.copy(alpha = swapPulse),
                    topLeft = Offset(2.5f, 2.5f),
                    size = Size((w - 5f).coerceAtLeast(1f), (h - 5f).coerceAtLeast(1f)),
                    cornerRadius = cr,
                    style = Stroke(width = 4.dp.toPx())
                )
            } else if (isSwapTargetCandidate) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f * swapPulse),
                    topLeft = Offset(2f, 2f),
                    size = Size((w - 4f).coerceAtLeast(1f), (h - 4f).coerceAtLeast(1f)),
                    cornerRadius = cr,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Dynamic auto-scaling crisp tabular numeral in boutique Fredoka display typeface
        val label = value.toString()
        val fontSizeSp = computeTileFontSizeSp(cellSizeDp.value, label.length)
        val numeralShadow = if (value >= 8) {
            Shadow(
                color = Color.Black.copy(alpha = 0.24f),
                offset = Offset(0f, 2.2f),
                blurRadius = 4f
            )
        } else {
            null
        }
        Text(
            text = label,
            modifier = Modifier.padding(bottom = 2.dp),
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = style.textColor,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
                letterSpacing = if (label.length >= 4) (-0.5).sp else (-0.1).sp,
                textAlign = TextAlign.Center,
                shadow = numeralShadow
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

/**
 * Distinct subtle artisan tier emblems behind each tile numeral (2 -> 2048+),
 * giving every value tier an heirloom ceramic / cut-gemstone identity while keeping
 * numerals 100% crisp and effortlessly legible.
 */
private fun DrawScope.drawArtisanTierEmblem(
    value: Int,
    w: Float,
    faceH: Float,
    textColor: Color,
    isDark: Boolean,
    shimmerPhase: Float
) {
    val cx = w * 0.5f
    val cy = faceH * 0.5f
    val sw = (w * 0.022f).coerceAtLeast(1.3f)

    fun drawStarGlint(sx: Float, sy: Float, r: Float, color: Color) {
        val p = Path().apply {
            moveTo(sx, sy - r)
            quadraticTo(sx, sy, sx + r, sy)
            quadraticTo(sx, sy, sx, sy + r)
            quadraticTo(sx, sy, sx - r, sy)
            quadraticTo(sx, sy, sx, sy - r)
            close()
        }
        drawPath(p, color)
    }

    when {
        // 2: Dewdrop ceramic pip
        value <= 2 -> {
            val dx = w * 0.165f
            val dy = faceH * 0.175f
            val dr = (w * 0.044f).coerceAtLeast(2.0f)
            val dewdrop = Path().apply {
                moveTo(dx, dy - dr * 1.25f)
                cubicTo(dx + dr * 0.95f, dy + dr * 0.15f, dx + dr * 0.9f, dy + dr * 0.95f, dx, dy + dr * 0.95f)
                cubicTo(dx - dr * 0.9f, dy + dr * 0.95f, dx - dr * 0.95f, dy + dr * 0.15f, dx, dy - dr * 1.25f)
                close()
            }
            drawPath(dewdrop, textColor.copy(alpha = 0.14f))
        }

        // 4: Twin symmetrical porcelain petals
        value <= 4 -> {
            val pr = (w * 0.075f).coerceAtLeast(3.0f)
            val petalColor = textColor.copy(alpha = 0.14f)
            // Upper-left botanical petal
            val p1 = Path().apply {
                moveTo(w * 0.11f, faceH * 0.11f)
                quadraticTo(w * 0.11f + pr * 1.15f, faceH * 0.11f + pr * 0.15f, w * 0.11f + pr, faceH * 0.11f + pr)
                quadraticTo(w * 0.11f + pr * 0.15f, faceH * 0.11f + pr * 1.15f, w * 0.11f, faceH * 0.11f)
                close()
            }
            // Lower-right mirrored petal
            val p2 = Path().apply {
                moveTo(w * 0.89f, faceH * 0.89f)
                quadraticTo(w * 0.89f - pr * 1.15f, faceH * 0.89f - pr * 0.15f, w * 0.89f - pr, faceH * 0.89f - pr)
                quadraticTo(w * 0.89f - pr * 0.15f, faceH * 0.89f - pr * 1.15f, w * 0.89f, faceH * 0.89f)
                close()
            }
            drawPath(p1, petalColor)
            drawPath(p2, petalColor)
        }

        // 8: Crescent slice + soft diagonal glaze beam
        value <= 8 -> {
            val slice = Path().apply {
                moveTo(w * 0.08f, 0f)
                lineTo(w * 0.48f, 0f)
                lineTo(0f, faceH * 0.50f)
                lineTo(0f, faceH * 0.12f)
                close()
            }
            drawPath(slice, Color.White.copy(alpha = if (isDark) 0.11f else 0.16f))
            // Graceful crescent arc hugging bottom-right
            val cresR = w * 0.14f
            val cresCx = w * 0.78f
            val cresCy = faceH * 0.78f
            val crescent = Path().apply {
                moveTo(cresCx + cresR * 0.15f, cresCy - cresR * 0.85f)
                cubicTo(cresCx + cresR * 0.95f, cresCy - cresR * 0.2f, cresCx + cresR * 0.75f, cresCy + cresR * 0.85f, cresCx - cresR * 0.45f, cresCy + cresR * 0.82f)
                cubicTo(cresCx + cresR * 0.25f, cresCy + cresR * 0.55f, cresCx + cresR * 0.42f, cresCy - cresR * 0.25f, cresCx + cresR * 0.15f, cresCy - cresR * 0.85f)
                close()
            }
            drawPath(crescent, Color.White.copy(alpha = 0.20f))
        }

        // 16: Flare compass rose behind numeral
        value <= 16 -> {
            val rOuter = w * 0.40f
            val rInner = w * 0.11f
            val compass = Path().apply {
                moveTo(cx, cy - rOuter)
                lineTo(cx + rInner, cy - rInner)
                lineTo(cx + rOuter, cy)
                lineTo(cx + rInner, cy + rInner)
                lineTo(cx, cy + rOuter)
                lineTo(cx - rInner, cy + rInner)
                lineTo(cx - rOuter, cy)
                lineTo(cx - rInner, cy - rInner)
                close()
            }
            drawPath(compass, Color.White.copy(alpha = 0.14f))
            drawCircle(Color.White.copy(alpha = 0.16f), radius = w * 0.26f, center = Offset(cx, cy), style = Stroke(width = sw * 0.8f))
        }

        // 32: Cut ruby gemstone bevel facets + corner diamond
        value <= 32 -> {
            val facetColor = Color.White.copy(alpha = 0.17f)
            val topRightFacet = Path().apply {
                moveTo(w * 0.64f, faceH * 0.08f)
                lineTo(w * 0.91f, faceH * 0.08f)
                lineTo(w * 0.91f, faceH * 0.35f)
                close()
            }
            val botLeftFacet = Path().apply {
                moveTo(w * 0.09f, faceH * 0.66f)
                lineTo(w * 0.09f, faceH * 0.92f)
                lineTo(w * 0.36f, faceH * 0.92f)
                close()
            }
            drawPath(topRightFacet, facetColor)
            drawPath(botLeftFacet, facetColor.copy(alpha = 0.14f))
            // Subtle cut-gem diamond frame
            val diamond = Path().apply {
                moveTo(cx, faceH * 0.10f)
                lineTo(w * 0.90f, cy)
                lineTo(cx, faceH * 0.90f)
                lineTo(w * 0.10f, cy)
                close()
            }
            drawPath(diamond, Color.White.copy(alpha = 0.16f), style = Stroke(width = sw * 0.9f))
        }

        // 64: Stylized lotus flame trefoil emblem
        value <= 64 -> {
            val flameColor = Color.White.copy(alpha = 0.16f)
            // Central lotus flame petal
            val centerFlame = Path().apply {
                moveTo(cx, faceH * 0.12f)
                cubicTo(cx + w * 0.20f, faceH * 0.38f, cx + w * 0.18f, faceH * 0.72f, cx, faceH * 0.86f)
                cubicTo(cx - w * 0.18f, faceH * 0.72f, cx - w * 0.20f, faceH * 0.38f, cx, faceH * 0.12f)
                close()
            }
            drawPath(centerFlame, flameColor)
            // Left & right cradling lotus petals
            val leftPetal = Path().apply {
                moveTo(cx - w * 0.04f, faceH * 0.82f)
                cubicTo(cx - w * 0.36f, faceH * 0.72f, cx - w * 0.38f, faceH * 0.38f, cx - w * 0.22f, faceH * 0.28f)
                cubicTo(cx - w * 0.16f, faceH * 0.50f, cx - w * 0.12f, faceH * 0.68f, cx - w * 0.04f, faceH * 0.82f)
                close()
            }
            val rightPetal = Path().apply {
                moveTo(cx + w * 0.04f, faceH * 0.82f)
                cubicTo(cx + w * 0.36f, faceH * 0.72f, cx + w * 0.38f, faceH * 0.38f, cx + w * 0.22f, faceH * 0.28f)
                cubicTo(cx + w * 0.16f, faceH * 0.50f, cx + w * 0.12f, faceH * 0.68f, cx + w * 0.04f, faceH * 0.82f)
                close()
            }
            drawPath(leftPetal, flameColor.copy(alpha = 0.13f))
            drawPath(rightPetal, flameColor.copy(alpha = 0.13f))
        }

        // 128: Golden sun-rays radiating softly from solar core
        value <= 128 -> {
            val coreR = w * 0.56f
            if (coreR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(cx, faceH * 0.44f),
                        radius = coreR
                    ),
                    radius = coreR,
                    center = Offset(cx, faceH * 0.44f)
                )
            }
            val rIn = w * 0.29f
            val rOut = w * 0.43f
            val rayColor = Color.White.copy(alpha = 0.24f)
            for (i in 0 until 12) {
                val a = i * (PI / 6.0)
                val len = if (i % 2 == 0) rOut else (rIn + (rOut - rIn) * 0.62f)
                drawLine(
                    color = rayColor,
                    start = Offset(cx + cos(a).toFloat() * rIn, cy + sin(a).toFloat() * rIn),
                    end = Offset(cx + cos(a).toFloat() * len, cy + sin(a).toFloat() * len),
                    strokeWidth = sw,
                    cap = StrokeCap.Round
                )
            }
        }

        // 256: Twin orbital eclipse rings + luminous moon pip
        value <= 256 -> {
            val coreR = w * 0.58f
            if (coreR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(cx, faceH * 0.42f),
                        radius = coreR
                    ),
                    radius = coreR,
                    center = Offset(cx, faceH * 0.42f)
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = w * 0.39f,
                center = Offset(cx, cy),
                style = Stroke(width = sw)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = w * 0.32f,
                center = Offset(cx + w * 0.045f, cy - faceH * 0.035f),
                style = Stroke(width = sw * 0.85f)
            )
            // Orbital moon jewel resting on the upper-right eclipse ring
            drawCircle(
                color = Color.White.copy(alpha = 0.42f),
                radius = (w * 0.045f).coerceAtLeast(2.2f),
                center = Offset(cx + w * 0.275f, cy - faceH * 0.275f)
            )
        }

        // 512: Precision cut-gemstone star octagon
        value <= 512 -> {
            val coreR = w * 0.62f
            if (coreR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(cx, faceH * 0.44f),
                        radius = coreR
                    ),
                    radius = coreR,
                    center = Offset(cx, faceH * 0.44f)
                )
            }
            val rOuter = w * 0.43f
            val rMid = w * 0.32f
            val starOct = Path().apply {
                for (i in 0 until 16) {
                    val a = i * (PI / 8.0)
                    val r = if (i % 2 == 0) rOuter else rMid
                    val px = cx + r * cos(a).toFloat()
                    val py = cy + r * sin(a).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(starOct, Color.White.copy(alpha = 0.22f), style = Stroke(width = sw))
        }

        // 1024: Celestial double halo punctuated by 4 cardinal diamond stars
        value <= 1024 -> {
            val coreR = w * 0.64f
            if (coreR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(cx, faceH * 0.45f),
                        radius = coreR
                    ),
                    radius = coreR,
                    center = Offset(cx, faceH * 0.45f)
                )
            }
            val haloR = w * 0.40f
            drawCircle(Color.White.copy(alpha = 0.26f), radius = haloR, center = Offset(cx, cy), style = Stroke(width = sw))
            drawCircle(Color.White.copy(alpha = 0.14f), radius = haloR * 0.80f, center = Offset(cx, cy), style = Stroke(width = sw * 0.7f))
            // Four cardinal celestial star points at N, E, S, W
            val ptR = w * 0.068f
            val cardinalColor = Color.White.copy(alpha = 0.42f)
            drawStarGlint(cx, cy - haloR, ptR, cardinalColor)
            drawStarGlint(cx + haloR, cy, ptR, cardinalColor)
            drawStarGlint(cx, cy + haloR, ptR, cardinalColor)
            drawStarGlint(cx - haloR, cy, ptR, cardinalColor)
        }

        // 2048+: Crowned living iridescent prism with sculpted royal crown crest & twinkling star glints
        else -> {
            val coreR = w * 0.68f
            if (coreR > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(cx, faceH * 0.42f),
                        radius = coreR
                    ),
                    radius = coreR,
                    center = Offset(cx, faceH * 0.42f)
                )
            }
            // Sculpted royal prism crown crest along upper margin
            val crownW = w * 0.38f
            val crownTop = faceH * 0.10f
            val crownBase = faceH * 0.24f
            val crown = Path().apply {
                moveTo(cx - crownW * 0.44f, crownBase)
                lineTo(cx - crownW * 0.52f, crownTop + (crownBase - crownTop) * 0.24f)
                lineTo(cx - crownW * 0.18f, crownBase - (crownBase - crownTop) * 0.36f)
                lineTo(cx, crownTop)
                lineTo(cx + crownW * 0.18f, crownBase - (crownBase - crownTop) * 0.36f)
                lineTo(cx + crownW * 0.52f, crownTop + (crownBase - crownTop) * 0.24f)
                lineTo(cx + crownW * 0.44f, crownBase)
                close()
            }
            drawPath(crown, Color.White.copy(alpha = 0.34f))
            // Crisp hexagonal prism aura framing the center
            val hexR = w * 0.41f
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0) - PI / 6.0
                    val px = cx + hexR * cos(a).toFloat()
                    val py = cy + hexR * sin(a).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hex, Color.White.copy(alpha = 0.24f), style = Stroke(width = sw))
            // Dual twinkling star glints
            val twinkleA = 0.55f + 0.45f * sin(shimmerPhase * 2f * PI.toFloat())
            val twinkleB = 0.55f + 0.45f * cos(shimmerPhase * 2f * PI.toFloat())
            drawStarGlint(w * 0.81f, faceH * 0.20f, w * 0.095f, Color.White.copy(alpha = twinkleA * 0.90f))
            drawStarGlint(w * 0.19f, faceH * 0.80f, w * 0.075f, Color.White.copy(alpha = twinkleB * 0.78f))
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
            val w = this.size.width
            val h = this.size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val crPx = cornerRadius.toPx()
            val cr = CornerRadius(crPx, crPx)
            val lipPx = (h * 0.08f).coerceIn(1.5.dp.toPx(), 3.dp.toPx())
            val faceH = (h - lipPx).coerceAtLeast(1f)
            val faceCr = CornerRadius((crPx * 0.92f).coerceAtLeast(2f), (crPx * 0.92f).coerceAtLeast(2f))

            drawRoundRect(color = style.bottomColor, cornerRadius = cr)
            drawRoundRect(color = Color.Black.copy(alpha = if (palette.isDark) 0.34f else 0.20f), cornerRadius = cr)
            drawRoundRect(
                brush = Brush.linearGradient(listOf(style.topColor, style.bottomColor), Offset(0f, 0f), Offset(w, faceH)),
                topLeft = Offset.Zero,
                size = Size(w, faceH),
                cornerRadius = faceCr
            )
            if (!palette.highContrastWatermarks && value >= 128) {
                drawArtisanTierEmblem(
                    value = value,
                    w = w,
                    faceH = faceH,
                    textColor = style.textColor,
                    isDark = palette.isDark,
                    shimmerPhase = 0.25f
                )
            }
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                    startY = 0f,
                    endY = faceH * 0.48f
                ),
                topLeft = Offset.Zero,
                size = Size(w, faceH * 0.48f),
                cornerRadius = faceCr
            )
            if (palette.highContrastWatermarks && style.watermark != TileWatermarkPattern.NONE) {
                drawTileWatermark(style.watermark, style.textColor.copy(alpha = 0.18f))
            }
            if (style.borderColor != Color.Transparent) {
                drawRoundRect(
                    color = style.borderColor.copy(alpha = 0.72f),
                    cornerRadius = cr,
                    style = Stroke(width = 1.3.dp.toPx())
                )
            }
        }
        val label = value.toString()
        Text(
            text = label,
            modifier = Modifier.padding(bottom = 1.5.dp),
            style = TextStyle(
                fontFamily = PrismaThemes.displayFontFamily,
                color = style.textColor,
                fontSize = computeTileFontSizeSp(size.value, label.length).sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
                shadow = if (value >= 8) Shadow(Color.Black.copy(alpha = 0.22f), Offset(0f, 1.5f), 3f) else null
            ),
            maxLines = 1
        )
    }
}
