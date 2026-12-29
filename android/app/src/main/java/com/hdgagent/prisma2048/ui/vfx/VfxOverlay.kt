package com.hdgagent.prisma2048.ui.vfx

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Ambient Living Backdrop:
 * Subtle slow-drifting luminous bokeh orbs whose color warmth & glow intensity
 * react to the highest tile on the board and intensify during Prism Fever Mode.
 */
@Composable
fun AmbientLivingBackdrop(
    highestTile: Int,
    feverActive: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val reactiveAccent by animateColorAsState(
        targetValue = palette.accentForHighestTile(highestTile),
        animationSpec = tween(durationMillis = 900),
        label = "ambientAccent"
    )
    val feverBoost by animateFloatAsState(
        targetValue = if (feverActive) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "feverBackdropBoost"
    )

    val phase = if (!reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "ambientBokeh")
        val animPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bokehPhase"
        )
        animPhase
    } else {
        0.7f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base sunlit / fjord / washi / graphite vertical wash
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.backgroundTop, palette.backgroundBottom)
            )
        )

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val baseAlpha = if (palette.isDark) 0.17f else 0.22f
        val extraAlpha = feverBoost * (if (palette.isDark) 0.12f else 0.10f)
        val orbColors = palette.ambientOrbColors

        fun drawBokehOrb(
            cx: Float,
            cy: Float,
            radius: Float,
            color: Color,
            alpha: Float
        ) {
            if (radius <= 0.5f) return
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha),
                        color.copy(alpha = alpha * 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }

        // Orb 1: Top-left warm reactive orb (shifts with highest tile)
        drawBokehOrb(
            cx = w * (0.18f + 0.08f * cos(phase)),
            cy = h * (0.14f + 0.05f * sin(phase * 1.2f)),
            radius = w * 0.62f,
            color = reactiveAccent,
            alpha = baseAlpha + extraAlpha
        )

        // Orb 2: Mid-right counter-drifting luminous orb
        drawBokehOrb(
            cx = w * (0.86f + 0.07f * sin(phase * 0.9f)),
            cy = h * (0.38f + 0.07f * cos(phase)),
            radius = w * 0.56f,
            color = orbColors.getOrElse(1) { palette.accentSecondary },
            alpha = baseAlpha * 0.85f + extraAlpha
        )

        // Orb 3: Bottom-left tranquil balance orb
        drawBokehOrb(
            cx = w * (0.22f + 0.09f * sin(phase + 1.8f)),
            cy = h * (0.84f + 0.06f * cos(phase * 0.8f)),
            radius = w * 0.60f,
            color = orbColors.getOrElse(3) { palette.accentTertiary },
            alpha = baseAlpha * 0.80f + extraAlpha * 0.9f
        )

        // Orb 4: Bottom-right golden glint
        drawBokehOrb(
            cx = w * (0.82f + 0.06f * cos(phase + 2.4f)),
            cy = h * (0.88f + 0.04f * sin(phase + 1.1f)),
            radius = w * 0.48f,
            color = orbColors.getOrElse(2) { palette.accentPrimary },
            alpha = baseAlpha * 0.75f + extraAlpha
        )

        // Fever center prism halo aura behind the game board
        if (feverBoost > 0.01f) {
            val rawIdx = ((phase / (2f * PI.toFloat())) * palette.feverSpectrum.size).toInt().coerceAtLeast(0)
            val prismColor = palette.feverSpectrum[rawIdx % palette.feverSpectrum.size]
            drawBokehOrb(
                cx = w * 0.5f,
                cy = h * 0.52f,
                radius = w * 0.72f,
                color = prismColor,
                alpha = 0.16f * feverBoost
            )
        }

        // Subtle floating translucent prism diamond motes giving the world calm living depth
        if (!reducedMotion) {
            val normPhase = (phase / (2f * PI.toFloat())).coerceIn(0f, 1f)
            val moteAlphaBase = if (palette.isDark) 0.16f else 0.14f
            val moteColors = palette.feverSpectrum
            for (i in 0 until 7) {
                val seedX = ((i * 0.37f + 0.11f) % 0.88f) + 0.06f
                val driftY = (1.12f - ((normPhase * (0.55f + (i % 3) * 0.18f) + i * 0.17f) % 1.24f))
                val swayX = sin(phase + i * 1.4f) * 0.025f
                val mx = w * (seedX + swayX)
                val my = h * driftY
                val ms = (4.5f + (i % 3) * 2.5f).dp.toPx() * (1f + feverBoost * 0.25f)
                val mc = moteColors[i % moteColors.size]
                val fade = (1f - abs(driftY - 0.5f) * 1.7f).coerceIn(0f, 1f)
                if (fade > 0.02f) {
                    val diamond = Path().apply {
                        moveTo(mx, my - ms)
                        lineTo(mx + ms * 0.65f, my)
                        lineTo(mx, my + ms)
                        lineTo(mx - ms * 0.65f, my)
                        close()
                    }
                    drawPath(diamond, mc.copy(alpha = (moteAlphaBase + feverBoost * 0.10f) * fade))
                }
            }
        }
    }
}

/**
 * Animated prismatic sweep-gradient aura hugging the game board perimeter during Fever Mode.
 * Smoothly glides rainbow colors along the stationary rounded border without rotating geometry.
 */
@Composable
fun FeverBoardFrame(
    active: Boolean,
    cornerRadius: Dp,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val alpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "feverFrameAlpha"
    )
    if (alpha <= 0.01f) return

    val phase = if (!reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "feverBorderSpin")
        val p by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "feverPhase"
        )
        p
    } else {
        0.15f
    }

    Canvas(modifier = modifier) {
        val cr = cornerRadius.toPx()
        val inset = 2.dp.toPx()
        val outerGlowStroke = 9.dp.toPx()
        val crispStroke = 3.2.dp.toPx()

        val sampledColors = sampleCyclicSpectrum(palette.feverSpectrum, phase, steps = 16)
        val brush = Brush.sweepGradient(colors = sampledColors, center = center)

        // Soft outer prismatic halo locked cleanly to the board rounded rect
        drawRoundRect(
            brush = brush,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2f, size.height - inset * 2f),
            cornerRadius = CornerRadius(cr, cr),
            alpha = alpha * 0.34f,
            style = Stroke(width = outerGlowStroke)
        )
        // Crisp luminous inner prismatic edge
        drawRoundRect(
            brush = brush,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2f, size.height - inset * 2f),
            cornerRadius = CornerRadius(cr, cr),
            alpha = alpha * 0.96f,
            style = Stroke(width = crispStroke)
        )
    }
}

private fun sampleCyclicSpectrum(
    spectrum: List<Color>,
    phase: Float,
    steps: Int
): List<Color> {
    if (spectrum.isEmpty()) return listOf(Color.White, Color.White)
    val n = spectrum.size
    return List(steps + 1) { i ->
        val t = ((i.toFloat() / steps) + phase) % 1f
        val scaled = t * n
        val idx0 = scaled.toInt().coerceIn(0, n - 1)
        val idx1 = (idx0 + 1) % n
        val frac = scaled - idx0
        lerpColor(spectrum[idx0], spectrum[idx1], frac)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * f,
        green = a.green + (b.green - a.green) * f,
        blue = a.blue + (b.blue - a.blue) * f,
        alpha = a.alpha + (b.alpha - a.alpha) * f
    )
}

/**
 * Full-screen 60/120fps non-interactive Canvas overlay rendering particles,
 * shockwaves, supernova halo, and floating score/combo popups.
 */
@Composable
fun VfxCanvasOverlay(
    engine: PrismaVfxEngine,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val density = LocalDensity.current

    // Drive frame simulation ONLY while there are active particles, shockwaves, popups, or shake
    LaunchedEffect(engine.wakeSignal) {
        if (!engine.hasActiveEffects) return@LaunchedEffect
        var lastNanos = 0L
        while (engine.hasActiveEffects) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    engine.step(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    val textFillPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val textStrokePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val subTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    val rainbowColors = remember(palette.id) {
        palette.feverSpectrum + palette.feverSpectrum.first()
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { intSize ->
                engine.viewportWidth = intSize.width.toFloat()
                engine.viewportHeight = intSize.height.toFloat()
            }
    ) {
        // Subscribe this draw pass to frameTick so only the Canvas redraws at 60/120fps
        val tick = engine.frameTick
        if (tick < 0L) return@Canvas

        // 1. Supernova radiant radial halo on 2048 victory
        val glowAlpha = engine.supernovaGlowAlpha
        val haloRadius = size.maxDimension * 0.72f
        if (glowAlpha > 0.005f && haloRadius > 0.5f) {
            val haloCenter = if (engine.boardMetrics.isValid) engine.boardMetrics.boardCenter else center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF3B0).copy(alpha = glowAlpha * 0.72f),
                        palette.accentPrimary.copy(alpha = glowAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = haloCenter,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = haloCenter
            )
        }

        // 2. Shockwave energy rings
        for (i in 0 until engine.shockwaves.size) {
            val sw = engine.shockwaves[i]
            val p = sw.progress
            val easeOut = 1f - (1f - p).pow(3f)
            val radius = sw.startRadius + (sw.maxRadius - sw.startRadius) * easeOut
            val alpha = (1f - p).pow(1.4f).coerceIn(0f, 1f)
            val stroke = (sw.strokeWidth * (1f - p * 0.65f)).coerceAtLeast(1.2f)
            val swCenter = Offset(sw.x, sw.y)

            if (sw.isRainbow) {
                drawCircle(
                    brush = Brush.sweepGradient(rainbowColors, swCenter),
                    radius = radius,
                    center = swCenter,
                    alpha = alpha * 0.92f,
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    brush = Brush.sweepGradient(rainbowColors, swCenter),
                    radius = radius,
                    center = swCenter,
                    alpha = alpha * 0.28f,
                    style = Stroke(width = stroke * 3.0f)
                )
            } else {
                drawCircle(
                    color = sw.color.copy(alpha = alpha * 0.30f),
                    radius = radius,
                    center = swCenter,
                    style = Stroke(width = stroke * 2.6f)
                )
                drawCircle(
                    color = sw.color.copy(alpha = alpha * 0.90f),
                    radius = radius,
                    center = swCenter,
                    style = Stroke(width = stroke)
                )
            }
        }

        // 3. Particles (sparks, faceted diamond shards, motes, ice shards, victory confetti)
        for (i in 0 until engine.particles.size) {
            val pt = engine.particles[i]
            val p = pt.progress
            val alpha = when {
                p < 0.12f -> (p / 0.12f).coerceIn(0f, 1f)
                else -> (1f - ((p - 0.12f) / 0.88f)).pow(1.35f).coerceIn(0f, 1f)
            }
            val scale = when (pt.shape) {
                ParticleShape.CONFETTI -> 1f
                else -> (1.15f - p * 0.65f).coerceAtLeast(0.25f)
            }
            drawVfxParticle(pt, alpha, scale)
        }

        // 4. Floating score & combo popups
        val nativeCanvas = drawContext.canvas.nativeCanvas
        for (i in 0 until engine.floatingTexts.size) {
            val ft = engine.floatingTexts[i]
            val p = ft.progress
            // Snappy pop-in overshoot then calm glide out
            val popScale = when {
                p < 0.18f -> 0.55f + (p / 0.18f) * 0.62f
                p < 0.32f -> 1.17f - ((p - 0.18f) / 0.14f) * 0.17f
                else -> 1.0f + (p - 0.32f) * 0.08f
            }
            val alpha = when {
                p < 0.12f -> (p / 0.12f)
                p > 0.62f -> 1f - ((p - 0.62f) / 0.38f)
                else -> 1f
            }.coerceIn(0f, 1f)
            val alphaInt = (alpha * 255f).toInt().coerceIn(0, 255)

            val textPx = with(density) { (ft.baseFontSp * popScale).sp.toPx() }
            textStrokePaint.textSize = textPx
            textStrokePaint.strokeWidth = textPx * 0.24f
            textStrokePaint.color = ft.strokeColor.toArgb()
            textStrokePaint.alpha = (alphaInt * 0.92f).toInt()

            textFillPaint.textSize = textPx
            textFillPaint.color = ft.fillColor.toArgb()
            textFillPaint.alpha = alphaInt

            nativeCanvas.drawText(ft.text, ft.x, ft.y, textStrokePaint)
            nativeCanvas.drawText(ft.text, ft.x, ft.y, textFillPaint)

            if (ft.subtext != null) {
                val subPx = textPx * 0.66f
                subTextPaint.textSize = subPx
                subTextPaint.color = ft.strokeColor.toArgb()
                subTextPaint.style = Paint.Style.STROKE
                subTextPaint.strokeWidth = subPx * 0.24f
                subTextPaint.alpha = (alphaInt * 0.85f).toInt()
                nativeCanvas.drawText(ft.subtext, ft.x, ft.y + subPx * 1.18f, subTextPaint)

                subTextPaint.style = Paint.Style.FILL
                subTextPaint.color = ft.fillColor.toArgb()
                subTextPaint.alpha = alphaInt
                nativeCanvas.drawText(ft.subtext, ft.x, ft.y + subPx * 1.18f, subTextPaint)
            }
        }
    }
}

private fun DrawScope.drawVfxParticle(
    pt: VfxParticle,
    alpha: Float,
    scale: Float
) {
    val s = pt.size * scale
    val pos = Offset(pt.x, pt.y)

    when (pt.shape) {
        ParticleShape.MOTE -> {
            val moteRadius = s * 1.6f
            if (moteRadius > 0.5f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            pt.color.copy(alpha = alpha),
                            pt.color.copy(alpha = alpha * 0.35f),
                            Color.Transparent
                        ),
                        center = pos,
                        radius = moteRadius
                    ),
                    radius = moteRadius,
                    center = pos
                )
            }
        }

        ParticleShape.SPARK -> {
            rotate(degrees = pt.rotation, pivot = pos) {
                val len = s * 2.1f
                drawLine(
                    color = pt.color.copy(alpha = alpha),
                    start = Offset(pos.x - len * 0.5f, pos.y),
                    end = Offset(pos.x + len * 0.5f, pos.y),
                    strokeWidth = (s * 0.42f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
            }
        }

        ParticleShape.DIAMOND -> {
            rotate(degrees = pt.rotation, pivot = pos) {
                val path = Path().apply {
                    moveTo(pos.x, pos.y - s)
                    lineTo(pos.x + s * 0.68f, pos.y)
                    lineTo(pos.x, pos.y + s)
                    lineTo(pos.x - s * 0.68f, pos.y)
                    close()
                }
                drawPath(path, pt.color.copy(alpha = alpha))
                // Bright facet highlight
                val facet = Path().apply {
                    moveTo(pos.x, pos.y - s)
                    lineTo(pos.x + s * 0.68f, pos.y)
                    lineTo(pos.x, pos.y)
                    close()
                }
                drawPath(facet, Color.White.copy(alpha = alpha * 0.45f))
            }
        }

        ParticleShape.ICE_SHARD -> {
            rotate(degrees = pt.rotation, pivot = pos) {
                val path = Path().apply {
                    moveTo(pos.x, pos.y - s * 1.3f)
                    lineTo(pos.x + s * 0.48f, pos.y + s * 0.3f)
                    lineTo(pos.x, pos.y + s * 0.9f)
                    lineTo(pos.x - s * 0.48f, pos.y + s * 0.3f)
                    close()
                }
                drawPath(path, pt.color.copy(alpha = alpha * 0.9f))
                drawPath(path, Color.White.copy(alpha = alpha * 0.65f), style = Stroke(width = 1.4f))
            }
        }

        ParticleShape.CONFETTI -> {
            // Tumbling 3D-illusion fluttering ribbon
            val flutter = abs(cos((pt.age * 9f + pt.rotation * 0.05f))).coerceAtLeast(0.22f)
            rotate(degrees = pt.rotation, pivot = pos) {
                drawRoundRect(
                    color = pt.color.copy(alpha = alpha),
                    topLeft = Offset(pos.x - s * 0.65f, pos.y - s * 0.34f * flutter),
                    size = Size(s * 1.3f, s * 0.68f * flutter),
                    cornerRadius = CornerRadius(2.5f, 2.5f)
                )
            }
        }
    }
}
