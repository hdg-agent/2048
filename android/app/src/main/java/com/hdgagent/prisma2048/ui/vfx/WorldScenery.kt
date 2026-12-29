package com.hdgagent.prisma2048.ui.vfx

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import com.hdgagent.prisma2048.model.ThemeId
import com.hdgagent.prisma2048.ui.theme.PrismaPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Handcrafted living vector scenic worlds for PRISMA 2048.
 * Renders cleanly both as a calm full-screen illustrated backdrop behind the game board
 * and as a vivid miniature scenic postcard (`isMiniature = true`) inside the Theme Studio.
 */
@Composable
fun WorldSceneryCanvas(
    palette: PrismaPalette,
    phase: Float,
    feverBoost: Float = 0f,
    reducedMotion: Boolean = false,
    isMiniature: Boolean = false,
    modifier: Modifier = Modifier
) {
    val effectivePhase = if (reducedMotion) 0.65f else phase
    val clampedFever = feverBoost.coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        clipRect(0f, 0f, w, h) {
            when (palette.id) {
                ThemeId.CORAL_SUN -> drawCoralSunWorld(
                    palette = palette,
                    w = w,
                    h = h,
                    phase = effectivePhase,
                    feverBoost = clampedFever,
                    reducedMotion = reducedMotion,
                    isMiniature = isMiniature
                )

                ThemeId.AURORA_GLASS -> drawAuroraGlassWorld(
                    palette = palette,
                    w = w,
                    h = h,
                    phase = effectivePhase,
                    feverBoost = clampedFever,
                    reducedMotion = reducedMotion,
                    isMiniature = isMiniature
                )

                ThemeId.KYOTO_SAKURA -> drawKyotoSakuraWorld(
                    palette = palette,
                    w = w,
                    h = h,
                    phase = effectivePhase,
                    feverBoost = clampedFever,
                    reducedMotion = reducedMotion,
                    isMiniature = isMiniature
                )

                ThemeId.NEON_ARCADE -> drawNeonArcadeWorld(
                    palette = palette,
                    w = w,
                    h = h,
                    phase = effectivePhase,
                    feverBoost = clampedFever,
                    reducedMotion = reducedMotion,
                    isMiniature = isMiniature
                )

                ThemeId.HIGH_CONTRAST -> drawHighContrastBauhausWorld(
                    palette = palette,
                    w = w,
                    h = h,
                    phase = effectivePhase,
                    feverBoost = clampedFever,
                    isMiniature = isMiniature
                )
            }
        }
    }
}

private fun DrawScope.safeRadialGlow(
    center: Offset,
    radius: Float,
    colors: List<Color>
) {
    if (radius <= 0.5f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = colors,
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

// ---------------------------------------------------------------------------
// WORLD 1: CORAL SUN — Sunlit Mediterranean Plaster, Golden Rays & Terracotta Arches
// ---------------------------------------------------------------------------
private fun DrawScope.drawCoralSunWorld(
    palette: PrismaPalette,
    w: Float,
    h: Float,
    phase: Float,
    feverBoost: Float,
    reducedMotion: Boolean,
    isMiniature: Boolean
) {
    val minDim = min(w, h)
    val moodStrength = if (isMiniature) 1f else 0.78f

    // 1. Warm Mediterranean plaster sky wash
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFDF6ED),
                palette.backgroundTop,
                Color(0xFFF9DEC3).copy(alpha = if (isMiniature) 0.92f else 0.68f),
                palette.backgroundBottom
            )
        )
    )

    // 2. Glowing Mediterranean sun disc + slow-rotating golden sunbeams
    val sunX = w * (if (isMiniature) 0.78f else 0.76f)
    val sunY = h * (if (isMiniature) 0.28f else 0.145f)
    val sunRadius = if (isMiniature) minDim * 0.20f else w * 0.105f

    // Ambient sunlit halo
    safeRadialGlow(
        center = Offset(sunX, sunY),
        radius = sunRadius * (3.6f + feverBoost * 0.7f),
        colors = listOf(
            Color(0xFFFFCF7D).copy(alpha = (0.44f + feverBoost * 0.16f) * moodStrength),
            Color(0xFFFF9666).copy(alpha = (0.18f + feverBoost * 0.08f) * moodStrength),
            Color.Transparent
        )
    )

    // Rotating subtle golden-apricot sunbeams
    val beamCount = 12
    val beamSpinDeg = (phase * 180f / PI.toFloat()) * 0.22f
    val beamLen = if (isMiniature) minDim * 0.72f else w * 0.56f
    rotate(degrees = beamSpinDeg, pivot = Offset(sunX, sunY)) {
        for (i in 0 until beamCount) {
            val angle = i * (2f * PI.toFloat() / beamCount)
            val spread = 0.095f
            val rInner = sunRadius * 1.16f
            val rayPath = Path().apply {
                moveTo(sunX + cos(angle - spread * 0.45f) * rInner, sunY + sin(angle - spread * 0.45f) * rInner)
                lineTo(sunX + cos(angle - spread) * beamLen, sunY + sin(angle - spread) * beamLen)
                lineTo(sunX + cos(angle + spread) * beamLen, sunY + sin(angle + spread) * beamLen)
                lineTo(sunX + cos(angle + spread * 0.45f) * rInner, sunY + sin(angle + spread * 0.45f) * rInner)
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFBE64).copy(alpha = (0.16f + feverBoost * 0.10f) * moodStrength),
                        Color.Transparent
                    ),
                    center = Offset(sunX, sunY),
                    radius = beamLen.coerceAtLeast(1f)
                )
            )
        }
    }

    // Sculpted coral-gold sun disc
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFE08A), Color(0xFFFF9859), Color(0xFFEB5A3C)),
            start = Offset(sunX - sunRadius, sunY - sunRadius),
            end = Offset(sunX + sunRadius, sunY + sunRadius)
        ),
        radius = sunRadius,
        center = Offset(sunX, sunY),
        alpha = if (isMiniature) 0.96f else 0.84f
    )
    // Inner cream specular crescent on sun
    drawCircle(
        color = Color(0xFFFFF7DC).copy(alpha = 0.42f * moodStrength),
        radius = sunRadius * 0.62f,
        center = Offset(sunX - sunRadius * 0.16f, sunY - sunRadius * 0.16f)
    )

    // 3. Drifting paper-cut Mediterranean clouds
    val normDrift = (phase / (2f * PI.toFloat()))
    fun drawPaperCloud(baseX: Float, cy: Float, cw: Float, speed: Float, alpha: Float) {
        val travel = if (reducedMotion) 0f else normDrift * w * speed
        val cx = ((baseX * w + travel) % (w + cw * 1.6f)) - cw * 0.8f
        val ch = cw * 0.34f
        val cloudPath = Path().apply {
            moveTo(cx - cw * 0.48f, cy + ch * 0.45f)
            lineTo(cx + cw * 0.48f, cy + ch * 0.45f)
            cubicTo(
                cx + cw * 0.52f, cy + ch * 0.05f,
                cx + cw * 0.34f, cy - ch * 0.18f,
                cx + cw * 0.20f, cy - ch * 0.06f
            )
            cubicTo(
                cx + cw * 0.14f, cy - ch * 0.62f,
                cx - cw * 0.18f, cy - ch * 0.64f,
                cx - cw * 0.22f, cy - ch * 0.10f
            )
            cubicTo(
                cx - cw * 0.38f, cy - ch * 0.22f,
                cx - cw * 0.52f, cy + ch * 0.06f,
                cx - cw * 0.48f, cy + ch * 0.45f
            )
            close()
        }
        // Soft apricot shadow lip
        drawPath(
            path = cloudPath,
            color = Color(0xFFF2BC94).copy(alpha = alpha * 0.35f)
        )
        drawPath(
            path = cloudPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFCF7).copy(alpha = alpha),
                    Color(0xFFFCE9D6).copy(alpha = alpha * 0.88f)
                ),
                startY = cy - ch,
                endY = cy + ch * 0.5f
            )
        )
    }

    drawPaperCloud(
        baseX = 0.22f,
        cy = h * (if (isMiniature) 0.28f else 0.13f),
        cw = w * (if (isMiniature) 0.26f else 0.32f),
        speed = 0.35f,
        alpha = if (isMiniature) 0.86f else 0.68f
    )
    drawPaperCloud(
        baseX = 0.62f,
        cy = h * (if (isMiniature) 0.42f else 0.22f),
        cw = w * (if (isMiniature) 0.20f else 0.24f),
        speed = 0.22f,
        alpha = if (isMiniature) 0.72f else 0.54f
    )
    if (!isMiniature) {
        drawPaperCloud(
            baseX = 0.86f,
            cy = h * 0.19f,
            cw = w * 0.22f,
            speed = 0.28f,
            alpha = 0.48f
        )
    }

    // 4. Layered sunlit terracotta hills & coastal desert ridges
    val horizonY = h * (if (isMiniature) 0.56f else 0.76f)

    // Back warm ochre dune
    val backHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, horizonY + h * 0.04f)
        cubicTo(
            w * 0.26f, horizonY - h * (if (isMiniature) 0.08f else 0.035f),
            w * 0.55f, horizonY + h * (if (isMiniature) 0.10f else 0.045f),
            w, horizonY - h * (if (isMiniature) 0.04f else 0.015f)
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = backHill,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF3BA8C).copy(alpha = if (isMiniature) 0.82f else 0.48f),
                Color(0xFFE79D72).copy(alpha = if (isMiniature) 0.88f else 0.52f)
            ),
            startY = horizonY - h * 0.08f,
            endY = h
        )
    )

    // Minimalist sunlit Mediterranean arched colonnade silhouette perched on right midground ridge
    val archBaseY = horizonY + h * (if (isMiniature) 0.12f else 0.055f)
    val villaW = w * (if (isMiniature) 0.26f else 0.24f)
    val villaH = if (isMiniature) h * 0.22f else h * 0.068f
    val villaLeft = w * 0.65f
    val villaColor = Color(0xFFD97252).copy(alpha = if (isMiniature) 0.85f else 0.52f)
    val archCutColor = Color(0xFFFBE4CC).copy(alpha = if (isMiniature) 0.90f else 0.62f)

    // Villa roof & wall silhouette
    drawRoundRect(
        color = villaColor,
        topLeft = Offset(villaLeft, archBaseY - villaH),
        size = Size(villaW, villaH + h * 0.05f),
        cornerRadius = CornerRadius(villaW * 0.06f, villaW * 0.06f)
    )
    // Gentle Mediterranean cupola dome on left side of villa
    val domeR = villaW * 0.20f
    drawCircle(
        color = villaColor,
        radius = domeR,
        center = Offset(villaLeft + villaW * 0.26f, archBaseY - villaH)
    )
    // Two crisp glowing Mediterranean arches
    val archW = villaW * 0.21f
    val archH = villaH * 0.56f
    for (idx in 0 until 2) {
        val ax = villaLeft + villaW * (0.20f + idx * 0.38f)
        val ay = archBaseY - archH * 0.92f
        val archPath = Path().apply {
            moveTo(ax, archBaseY + h * 0.02f)
            lineTo(ax, ay + archW * 0.5f)
            arcTo(
                rect = Rect(ax, ay, ax + archW, ay + archW),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(ax + archW, archBaseY + h * 0.02f)
            close()
        }
        drawPath(archPath, archCutColor)
    }
    // Slender cypress silhouettes beside the villa
    val cypressColor = Color(0xFF9E5A49).copy(alpha = if (isMiniature) 0.72f else 0.42f)
    for (c in 0 until 2) {
        val cx = villaLeft - villaW * (0.14f + c * 0.14f)
        val ch = villaH * (0.95f - c * 0.22f)
        val cw = villaW * 0.075f
        val cypress = Path().apply {
            moveTo(cx, archBaseY - ch)
            cubicTo(cx + cw, archBaseY - ch * 0.55f, cx + cw * 0.9f, archBaseY - ch * 0.1f, cx + cw * 0.25f, archBaseY + h * 0.02f)
            lineTo(cx - cw * 0.25f, archBaseY + h * 0.02f)
            cubicTo(cx - cw * 0.9f, archBaseY - ch * 0.1f, cx - cw, archBaseY - ch * 0.55f, cx, archBaseY - ch)
            close()
        }
        drawPath(cypress, cypressColor)
    }

    // Mid terracotta coastal hill
    val midHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, horizonY + h * (if (isMiniature) 0.08f else 0.045f))
        cubicTo(
            w * 0.30f, horizonY + h * (if (isMiniature) 0.20f else 0.085f),
            w * 0.62f, horizonY + h * (if (isMiniature) 0.04f else 0.03f),
            w, horizonY + h * (if (isMiniature) 0.16f else 0.08f)
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = midHill,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE5825E).copy(alpha = if (isMiniature) 0.88f else 0.44f),
                Color(0xFFCD5D43).copy(alpha = if (isMiniature) 0.94f else 0.52f)
            ),
            startY = horizonY,
            endY = h
        )
    )

    // Foreground warm sienna dune curve
    val frontHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * (if (isMiniature) 0.78f else 0.90f))
        cubicTo(
            w * 0.32f, h * (if (isMiniature) 0.68f else 0.86f),
            w * 0.68f, h * (if (isMiniature) 0.90f else 0.94f),
            w, h * (if (isMiniature) 0.80f else 0.895f)
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = frontHill,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFC95A42).copy(alpha = if (isMiniature) 0.90f else 0.36f),
                Color(0xFFAA4233).copy(alpha = if (isMiniature) 0.95f else 0.44f)
            ),
            startY = h * 0.72f,
            endY = h
        )
    )
}

// ---------------------------------------------------------------------------
// WORLD 2: AURORA GLASS — Nordic Twilight Fjord, Starfield & Dancing Northern Lights
// ---------------------------------------------------------------------------
private fun DrawScope.drawAuroraGlassWorld(
    palette: PrismaPalette,
    w: Float,
    h: Float,
    phase: Float,
    feverBoost: Float,
    reducedMotion: Boolean,
    isMiniature: Boolean
) {
    val minDim = min(w, h)

    // 1. Deep Nordic polar twilight sky
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF04101A),
                palette.backgroundTop,
                palette.backgroundBottom,
                Color(0xFF123449)
            )
        )
    )

    // 2. Twinkling geometric starfield in upper twilight sky
    val starCount = if (isMiniature) 18 else 32
    val skyLimitY = if (isMiniature) 0.62f else 0.48f
    for (i in 0 until starCount) {
        val sx = ((i * 0.371f + 0.09f) % 0.94f + 0.03f) * w
        val sy = ((i * 0.293f + 0.05f) % skyLimitY + 0.02f) * h
        val twinkle = if (reducedMotion) 0.72f else (0.38f + 0.62f * (0.5f + 0.5f * sin(phase * 2.1f + i * 1.9f)))
        val starR = (if (isMiniature) 1.1f else 1.5f) * (0.7f + (i % 3) * 0.45f)
        if (i % 6 == 0) {
            // Crisp 4-point Nordic diamond star
            val sp = starR * 2.4f
            val starPath = Path().apply {
                moveTo(sx, sy - sp)
                quadraticTo(sx, sy, sx + sp, sy)
                quadraticTo(sx, sy, sx, sy + sp)
                quadraticTo(sx, sy, sx - sp, sy)
                quadraticTo(sx, sy, sx, sy - sp)
                close()
            }
            drawPath(starPath, Color(0xFFE0F7FF).copy(alpha = twinkle * 0.85f))
        } else {
            drawCircle(
                color = Color(0xFFCFF2FF).copy(alpha = twinkle * 0.68f),
                radius = starR,
                center = Offset(sx, sy)
            )
        }
    }

    // 3. Flowing sinuous translucent ribbons of Northern Lights (emerald / cyan / polar gold)
    val auroraTopY = h * (if (isMiniature) 0.03f else 0.02f)
    val auroraHeight = h * (if (isMiniature) 0.52f else 0.34f)
    val segments = 24

    fun drawAuroraCurtain(
        baseYFrac: Float,
        ampFrac: Float,
        freq: Float,
        phaseShift: Float,
        curtainRise: Float,
        bottomColor: Color,
        midColor: Color,
        alphaScale: Float
    ) {
        val baseY = h * baseYFrac
        val amp = h * ampFrac
        val ribbon = Path()
        val ridgePoints = ArrayList<Offset>(segments + 1)

        for (s in 0..segments) {
            val t = s.toFloat() / segments
            val x = t * w
            val wave = sin(t * freq * PI.toFloat() + phase + phaseShift) * amp +
                cos(t * freq * 0.62f * PI.toFloat() - phase * 0.7f + phaseShift) * (amp * 0.45f)
            val y = baseY + wave
            ridgePoints.add(Offset(x, y))
        }

        // Bottom glowing sinuous ridge -> rises up into vertical twilight veil
        ribbon.moveTo(ridgePoints.first().x, ridgePoints.first().y)
        for (s in 1..segments) {
            val prev = ridgePoints[s - 1]
            val cur = ridgePoints[s]
            val mx = (prev.x + cur.x) * 0.5f
            val my = (prev.y + cur.y) * 0.5f
            ribbon.quadraticTo(prev.x, prev.y, mx, my)
        }
        ribbon.lineTo(ridgePoints.last().x, ridgePoints.last().y)

        // Upper fading edge of aurora curtain
        for (s in segments downTo 0) {
            val pt = ridgePoints[s]
            val t = s.toFloat() / segments
            val localRise = curtainRise * (0.72f + 0.28f * sin(t * PI.toFloat() + phase * 0.5f))
            ribbon.lineTo(pt.x, (pt.y - localRise).coerceAtLeast(auroraTopY - h * 0.05f))
        }
        ribbon.close()

        val boostedAlpha = (alphaScale + feverBoost * 0.16f).coerceIn(0f, 0.92f)
        drawPath(
            path = ribbon,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    midColor.copy(alpha = boostedAlpha * 0.42f),
                    bottomColor.copy(alpha = boostedAlpha * 0.88f),
                    Color.Transparent
                ),
                startY = (baseY - curtainRise).coerceAtLeast(0f),
                endY = baseY + amp * 1.45f
            )
        )

        // Crisp luminous lower rim filament
        val ridgePath = Path().apply {
            moveTo(ridgePoints.first().x, ridgePoints.first().y)
            for (s in 1..segments) {
                lineTo(ridgePoints[s].x, ridgePoints[s].y)
            }
        }
        drawPath(
            path = ridgePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    bottomColor.copy(alpha = boostedAlpha * 0.72f),
                    midColor.copy(alpha = boostedAlpha * 0.82f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = if (isMiniature) 2.2f else 3.2f, cap = StrokeCap.Round)
        )
    }

    // Back polar sky-cyan veil
    drawAuroraCurtain(
        baseYFrac = if (isMiniature) 0.42f else 0.25f,
        ampFrac = if (isMiniature) 0.065f else 0.032f,
        freq = 1.8f,
        phaseShift = 0.2f,
        curtainRise = auroraHeight * 0.92f,
        bottomColor = Color(0xFF38BDF8),
        midColor = Color(0xFF2DD4BF),
        alphaScale = if (isMiniature) 0.56f else 0.40f
    )
    // Main sinuous emerald Northern Lights ribbon
    drawAuroraCurtain(
        baseYFrac = if (isMiniature) 0.34f else 0.19f,
        ampFrac = if (isMiniature) 0.075f else 0.036f,
        freq = 2.2f,
        phaseShift = 1.7f,
        curtainRise = auroraHeight * 0.80f,
        bottomColor = Color(0xFF34D399),
        midColor = Color(0xFF2DD4BF),
        alphaScale = if (isMiniature) 0.70f else 0.50f
    )
    // Shimmering polar-gold upper ribbon accent (glows even richer in Fever!)
    drawAuroraCurtain(
        baseYFrac = if (isMiniature) 0.26f else 0.145f,
        ampFrac = if (isMiniature) 0.055f else 0.025f,
        freq = 2.5f,
        phaseShift = 3.4f,
        curtainRise = auroraHeight * 0.58f,
        bottomColor = Color(0xFFFBBF24),
        midColor = Color(0xFF34D399),
        alphaScale = if (isMiniature) 0.38f else 0.28f
    )

    // 4. Crisp snow-capped Nordic alpine peaks along lower horizon
    val fjordY = h * (if (isMiniature) 0.78f else 0.905f)
    val peakBaseH = h * (if (isMiniature) 0.28f else 0.135f)

    // Distant twilight range
    val distantPeaks = Path().apply {
        moveTo(0f, fjordY)
        lineTo(w * 0.12f, fjordY - peakBaseH * 0.72f)
        lineTo(w * 0.28f, fjordY - peakBaseH * 0.42f)
        lineTo(w * 0.46f, fjordY - peakBaseH * 0.86f)
        lineTo(w * 0.64f, fjordY - peakBaseH * 0.45f)
        lineTo(w * 0.82f, fjordY - peakBaseH * 0.92f)
        lineTo(w, fjordY - peakBaseH * 0.52f)
        lineTo(w, fjordY)
        close()
    }
    drawPath(distantPeaks, Color(0xFF0E2C40).copy(alpha = if (isMiniature) 0.92f else 0.72f))

    // Foreground faceted alpine peaks with icy-white snow caps
    data class AlpinePeak(val cx: Float, val halfW: Float, val peakH: Float)
    val peaks = listOf(
        AlpinePeak(w * 0.18f, w * 0.25f, peakBaseH * 0.96f),
        AlpinePeak(w * 0.54f, w * 0.28f, peakBaseH * 0.78f),
        AlpinePeak(w * 0.86f, w * 0.24f, peakBaseH * 1.05f)
    )
    for (pk in peaks) {
        val apex = Offset(pk.cx, fjordY - pk.peakH)
        val leftBase = Offset(pk.cx - pk.halfW, fjordY)
        val rightBase = Offset(pk.cx + pk.halfW, fjordY)

        // Shaded mountain body
        val body = Path().apply {
            moveTo(leftBase.x, leftBase.y)
            lineTo(apex.x, apex.y)
            lineTo(rightBase.x, rightBase.y)
            close()
        }
        drawPath(body, Color(0xFF091D2C).copy(alpha = if (isMiniature) 0.96f else 0.80f))

        // Lit aurora-kissed left ridge facet
        val litSide = Path().apply {
            moveTo(leftBase.x, leftBase.y)
            lineTo(apex.x, apex.y)
            lineTo(pk.cx - pk.halfW * 0.08f, fjordY)
            close()
        }
        drawPath(litSide, Color(0xFF153B52).copy(alpha = if (isMiniature) 0.82f else 0.62f))

        // Crisp snow cap facet on peak summit
        val snowRatio = 0.34f
        val snowLeft = Offset(apex.x - pk.halfW * snowRatio, apex.y + pk.peakH * snowRatio)
        val snowRight = Offset(apex.x + pk.halfW * snowRatio * 0.92f, apex.y + pk.peakH * snowRatio * 0.92f)
        val snowCap = Path().apply {
            moveTo(apex.x, apex.y)
            lineTo(snowLeft.x, snowLeft.y)
            lineTo(apex.x - pk.halfW * 0.06f, apex.y + pk.peakH * (snowRatio * 0.78f))
            lineTo(apex.x + pk.halfW * 0.05f, apex.y + pk.peakH * (snowRatio * 1.06f))
            lineTo(snowRight.x, snowRight.y)
            close()
        }
        drawPath(
            path = snowCap,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFEAFBFF).copy(alpha = if (isMiniature) 0.92f else 0.70f),
                    Color(0xFF7DD3FC).copy(alpha = if (isMiniature) 0.56f else 0.40f)
                ),
                startY = apex.y,
                endY = apex.y + pk.peakH * snowRatio * 1.1f
            )
        )
    }

    // 5. Calm Nordic fjord water + mirrored aurora shimmer ripples along bottom
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A2436),
                Color(0xFF071926)
            ),
            startY = fjordY,
            endY = h
        ),
        topLeft = Offset(0f, fjordY),
        size = Size(w, (h - fjordY).coerceAtLeast(1f))
    )
    // Crisp horizon water seam
    drawLine(
        color = Color(0xFF5EEAD4).copy(alpha = 0.28f + feverBoost * 0.16f),
        start = Offset(0f, fjordY),
        end = Offset(w, fjordY),
        strokeWidth = 1.4f
    )
    // Horizontal shimmering aurora reflections on fjord surface
    val rippleCount = if (isMiniature) 5 else 6
    val waterH = (h - fjordY).coerceAtLeast(1f)
    for (r in 0 until rippleCount) {
        val frac = (r + 0.5f) / rippleCount
        val ry = fjordY + waterH * frac
        val sway = sin(phase * 1.4f + r * 1.3f) * w * 0.04f
        val rw = w * (0.48f - frac * 0.18f)
        val rx = w * (0.30f + (r % 2) * 0.26f) + sway
        val rColor = if (r % 2 == 0) Color(0xFF34D399) else Color(0xFF38BDF8)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, rColor.copy(alpha = 0.26f + feverBoost * 0.14f), Color.Transparent),
                startX = rx - rw * 0.5f,
                endX = rx + rw * 0.5f
            ),
            start = Offset(rx - rw * 0.5f, ry),
            end = Offset(rx + rw * 0.5f, ry),
            strokeWidth = (minDim * 0.012f).coerceIn(1.5f, 3.2f),
            cap = StrokeCap.Round
        )
    }
}

// ---------------------------------------------------------------------------
// WORLD 3: KYOTO SAKURA — Warm Washi Paper, Ink-Wash Mountains, Vermilion Torii & Petals
// ---------------------------------------------------------------------------
private fun DrawScope.drawKyotoSakuraWorld(
    palette: PrismaPalette,
    w: Float,
    h: Float,
    phase: Float,
    feverBoost: Float,
    reducedMotion: Boolean,
    isMiniature: Boolean
) {
    val minDim = min(w, h)

    // 1. Warm creamy artisanal Japanese washi paper wash
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFDF8F4),
                palette.backgroundTop,
                palette.backgroundBottom,
                Color(0xFFEDE0D7)
            )
        )
    )

    // Subtle organic horizontal washi paper fiber grain lines
    val fiberColor = Color(0xFFD6C2B8).copy(alpha = if (isMiniature) 0.16f else 0.14f)
    val fiberCount = if (isMiniature) 7 else 14
    for (i in 0 until fiberCount) {
        val fy = ((i + 0.4f) / fiberCount) * h
        val fx = ((i * 0.29f) % 0.6f) * w
        val flen = w * (0.25f + (i % 3) * 0.15f)
        drawLine(
            color = fiberColor,
            start = Offset(fx, fy),
            end = Offset(fx + flen, fy + (if (i % 2 == 0) 2f else -2f)),
            strokeWidth = 1f
        )
    }

    // 2. Soft rising vermilion-crimson sun disc
    val sunX = w * (if (isMiniature) 0.26f else 0.24f)
    val sunY = h * (if (isMiniature) 0.34f else 0.16f)
    val sunR = if (isMiniature) minDim * 0.22f else w * 0.12f

    safeRadialGlow(
        center = Offset(sunX, sunY),
        radius = sunR * (2.6f + feverBoost * 0.5f),
        colors = listOf(
            Color(0xFFF48EA4).copy(alpha = if (isMiniature) 0.32f else 0.22f),
            Color(0xFFF7C1CC).copy(alpha = 0.08f),
            Color.Transparent
        )
    )
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE25368).copy(alpha = if (isMiniature) 0.86f else 0.62f),
                Color(0xFFC93D4E).copy(alpha = if (isMiniature) 0.72f else 0.48f)
            ),
            startY = sunY - sunR,
            endY = sunY + sunR
        ),
        radius = sunR,
        center = Offset(sunX, sunY)
    )

    // 3. Layered sumi ink-wash misty mountains along bottom
    val mtnBaseY = h * (if (isMiniature) 0.60f else 0.78f)

    // Distant ink-wash mist range
    val farMtn = Path().apply {
        moveTo(0f, h)
        lineTo(0f, mtnBaseY + h * 0.04f)
        cubicTo(
            w * 0.22f, mtnBaseY - h * (if (isMiniature) 0.14f else 0.06f),
            w * 0.46f, mtnBaseY + h * (if (isMiniature) 0.08f else 0.03f),
            w * 0.72f, mtnBaseY - h * (if (isMiniature) 0.10f else 0.045f)
        )
        cubicTo(
            w * 0.86f, mtnBaseY - h * (if (isMiniature) 0.05f else 0.02f),
            w * 0.94f, mtnBaseY + h * 0.02f,
            w, mtnBaseY
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = farMtn,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFC8B8C0).copy(alpha = if (isMiniature) 0.66f else 0.40f),
                Color(0xFFF3E9E2).copy(alpha = 0.08f)
            ),
            startY = mtnBaseY - h * 0.14f,
            endY = h
        )
    )

    // Mid misty sage-sumi ridge
    val midMtn = Path().apply {
        moveTo(0f, h)
        lineTo(0f, mtnBaseY + h * (if (isMiniature) 0.14f else 0.065f))
        cubicTo(
            w * 0.30f, mtnBaseY + h * (if (isMiniature) 0.02f else 0.015f),
            w * 0.58f, mtnBaseY + h * (if (isMiniature) 0.16f else 0.08f),
            w, mtnBaseY + h * (if (isMiniature) 0.04f else 0.025f)
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = midMtn,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF9F8E98).copy(alpha = if (isMiniature) 0.60f else 0.34f),
                Color(0xFF7B6B76).copy(alpha = if (isMiniature) 0.72f else 0.40f)
            ),
            startY = mtnBaseY,
            endY = h
        )
    )

    // 4. Delicate vermilion Kyoto Torii gate perched cleanly on right hilltop
    val toriiBaseY = mtnBaseY + h * (if (isMiniature) 0.16f else 0.082f)
    val toriiCx = w * 0.76f
    val toriiH = if (isMiniature) minDim * 0.34f else w * 0.155f
    val toriiW = toriiH * 1.18f
    val toriiVermilion = Color(0xFFC93A2B).copy(alpha = if (isMiniature) 0.90f else 0.66f)
    val toriiCapInk = Color(0xFF3A2429).copy(alpha = if (isMiniature) 0.78f else 0.52f)
    val pillarW = (toriiW * 0.095f).coerceAtLeast(2.2f)

    // Left & right slightly inward-canted pillars
    drawLine(
        color = toriiVermilion,
        start = Offset(toriiCx - toriiW * 0.27f, toriiBaseY + toriiH * 0.2f),
        end = Offset(toriiCx - toriiW * 0.24f, toriiBaseY - toriiH * 0.86f),
        strokeWidth = pillarW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = toriiVermilion,
        start = Offset(toriiCx + toriiW * 0.27f, toriiBaseY + toriiH * 0.2f),
        end = Offset(toriiCx + toriiW * 0.24f, toriiBaseY - toriiH * 0.86f),
        strokeWidth = pillarW,
        cap = StrokeCap.Round
    )
    // Lower tie beam (nuki)
    drawLine(
        color = toriiVermilion,
        start = Offset(toriiCx - toriiW * 0.40f, toriiBaseY - toriiH * 0.64f),
        end = Offset(toriiCx + toriiW * 0.40f, toriiBaseY - toriiH * 0.64f),
        strokeWidth = pillarW * 0.82f,
        cap = StrokeCap.Round
    )
    // Center tablet strut (gakuzuka)
    drawLine(
        color = toriiVermilion,
        start = Offset(toriiCx, toriiBaseY - toriiH * 0.64f),
        end = Offset(toriiCx, toriiBaseY - toriiH * 0.86f),
        strokeWidth = pillarW * 0.72f
    )
    // Curved upturned upper lintel (kasagi)
    val kasagi = Path().apply {
        val topY = toriiBaseY - toriiH * 0.86f
        moveTo(toriiCx - toriiW * 0.52f, topY - toriiH * 0.08f)
        quadraticTo(toriiCx, topY + toriiH * 0.04f, toriiCx + toriiW * 0.52f, topY - toriiH * 0.08f)
    }
    drawPath(kasagi, toriiVermilion, style = Stroke(width = pillarW * 1.15f, cap = StrokeCap.Round))
    // Crisp dark ink top cap along kasagi ridge
    val kasagiCap = Path().apply {
        val topY = toriiBaseY - toriiH * 0.91f
        moveTo(toriiCx - toriiW * 0.53f, topY - toriiH * 0.08f)
        quadraticTo(toriiCx, topY + toriiH * 0.04f, toriiCx + toriiW * 0.53f, topY - toriiH * 0.08f)
    }
    drawPath(kasagiCap, toriiCapInk, style = Stroke(width = pillarW * 0.45f, cap = StrokeCap.Round))

    // Foreground soft sumi-blush hill slope
    val foreSlope = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * (if (isMiniature) 0.78f else 0.91f))
        cubicTo(
            w * 0.34f, h * (if (isMiniature) 0.92f else 0.95f),
            w * 0.66f, h * (if (isMiniature) 0.72f else 0.875f),
            w, h * (if (isMiniature) 0.82f else 0.91f)
        )
        lineTo(w, h)
        close()
    }
    drawPath(
        path = foreSlope,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF6B5965).copy(alpha = if (isMiniature) 0.74f else 0.34f),
                Color(0xFF493A44).copy(alpha = if (isMiniature) 0.86f else 0.44f)
            ),
            startY = h * 0.72f,
            endY = h
        )
    )

    // 5. Gracefully tumbling curved cherry-blossom (sakura) petals drifting diagonally
    val petalCount = if (isMiniature) 8 else 14
    val normPhase = phase / (2f * PI.toFloat())
    val petalPalette = listOf(
        Color(0xFFF7A8BA),
        Color(0xFFFCCCD7),
        Color(0xFFEE869F),
        Color(0xFFFFE5EC)
    )
    for (i in 0 until petalCount) {
        val speed = 0.55f + (i % 4) * 0.18f
        val progress = if (reducedMotion) {
            (i * 0.13f + 0.15f) % 1f
        } else {
            (normPhase * speed + i * 0.19f) % 1f
        }
        val px = (((i * 0.27f) + progress * 0.65f + sin(phase + i * 1.3f) * 0.045f) % 1.12f - 0.06f) * w
        val py = (progress * 1.14f - 0.07f) * h
        val pSize = (if (isMiniature) minDim * 0.052f else w * 0.022f) * (0.72f + (i % 3) * 0.22f)
        val rotDeg = (if (reducedMotion) i * 38f else (phase * 180f / PI.toFloat()) * (0.9f + (i % 3) * 0.4f) + i * 52f)
        val flutter = (0.55f + 0.45f * abs(cos(phase * 1.6f + i * 1.1f)))
        val petalColor = petalPalette[i % petalPalette.size]
        val petalAlpha = (if (isMiniature) 0.88f else 0.72f) * (0.85f + feverBoost * 0.15f)

        rotate(degrees = rotDeg, pivot = Offset(px, py)) {
            val petal = Path().apply {
                val pw = pSize * 0.72f * flutter
                val ph = pSize
                // Heart-notched Japanese sakura petal silhouette
                moveTo(px, py + ph * 0.85f)
                cubicTo(px - pw * 1.15f, py + ph * 0.25f, px - pw * 1.05f, py - ph * 0.65f, px - pw * 0.25f, py - ph * 0.82f)
                lineTo(px, py - ph * 0.52f)
                lineTo(px + pw * 0.25f, py - ph * 0.82f)
                cubicTo(px + pw * 1.05f, py - ph * 0.65f, px + pw * 1.15f, py + ph * 0.25f, px, py + ph * 0.85f)
                close()
            }
            drawPath(petal, petalColor.copy(alpha = petalAlpha))
        }
    }
}

// ---------------------------------------------------------------------------
// WORLD 4: NEON ARCADE — Crisp Midnight Charcoal, Retro-Sliced Sun & Electric Cyan Ridges
// ---------------------------------------------------------------------------
private fun DrawScope.drawNeonArcadeWorld(
    palette: PrismaPalette,
    w: Float,
    h: Float,
    phase: Float,
    feverBoost: Float,
    reducedMotion: Boolean,
    isMiniature: Boolean
) {
    val minDim = min(w, h)

    // 1. Crisp midnight charcoal-graphite sky (ZERO muddy purple!)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF080C12),
                palette.backgroundTop,
                palette.backgroundBottom,
                Color(0xFF101822)
            )
        )
    )

    val horizonY = h * (if (isMiniature) 0.66f else 0.83f)

    // 2. Electric cyan & citrus star-sparks in upper midnight sky
    val sparkCount = if (isMiniature) 14 else 24
    val skyCap = if (isMiniature) 0.54f else 0.42f
    for (i in 0 until sparkCount) {
        val driftY = if (reducedMotion) 0f else sin(phase + i * 1.1f) * h * 0.012f
        val sx = ((i * 0.41f + 0.07f) % 0.92f + 0.04f) * w
        val sy = ((i * 0.23f + 0.05f) % skyCap + 0.03f) * h + driftY
        val pulse = if (reducedMotion) 0.8f else (0.45f + 0.55f * (0.5f + 0.5f * sin(phase * 2.6f + i * 2.1f)))
        val color = when (i % 3) {
            0 -> Color(0xFF00E5FF)
            1 -> Color(0xFFA3E635)
            else -> Color(0xFFFFD60A)
        }
        val r = (if (isMiniature) 1.4f else 2.0f) * (0.8f + (i % 2) * 0.6f)
        if (i % 4 == 0) {
            // Crisp diamond pixel-spark
            val d = Path().apply {
                moveTo(sx, sy - r * 2.1f)
                lineTo(sx + r * 1.5f, sy)
                lineTo(sx, sy + r * 2.1f)
                lineTo(sx - r * 1.5f, sy)
                close()
            }
            drawPath(d, color.copy(alpha = pulse * (0.78f + feverBoost * 0.20f)))
        } else {
            drawCircle(color.copy(alpha = pulse * 0.68f), radius = r, center = Offset(sx, sy))
        }
    }

    // 3. Iconic retro-sliced coral-gold sun resting above the obsidian mountain ridges
    val sunX = w * 0.50f
    val sunR = if (isMiniature) minDim * 0.28f else w * 0.16f
    val sunY = if (isMiniature) horizonY - sunR * 0.45f else h * 0.165f

    // Horizon warm coral/gold bloom
    safeRadialGlow(
        center = Offset(sunX, sunY),
        radius = sunR * (2.6f + feverBoost * 0.6f),
        colors = listOf(
            Color(0xFFFF5E5B).copy(alpha = (0.30f + feverBoost * 0.15f)),
            Color(0xFFFFD60A).copy(alpha = 0.10f),
            Color.Transparent
        )
    )

    // Full sun disc with laser-gold to hot-coral gradient
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFE64D),
                Color(0xFFFF9500),
                Color(0xFFFF4D6D)
            ),
            startY = sunY - sunR,
            endY = sunY + sunR
        ),
        radius = sunR,
        center = Offset(sunX, sunY),
        alpha = if (isMiniature) 0.96f else 0.80f
    )

    // Crisp horizontal synthwave scanline cutouts across the lower half of the sun
    val sliceColor = Color(0xFF0E141D)
    val sliceFracs = floatArrayOf(0.06f, 0.24f, 0.42f, 0.60f, 0.78f)
    for (idx in sliceFracs.indices) {
        val sliceY = sunY + sunR * sliceFracs[idx]
        val sliceH = sunR * (0.042f + idx * 0.022f)
        drawRect(
            color = sliceColor,
            topLeft = Offset(sunX - sunR * 1.05f, sliceY),
            size = Size(sunR * 2.1f, sliceH)
        )
    }

    // 4. Subtle horizon electric glow seam
    safeRadialGlow(
        center = Offset(w * 0.5f, horizonY),
        radius = w * 0.68f,
        colors = listOf(
            Color(0xFF00E5FF).copy(alpha = 0.16f + feverBoost * 0.12f),
            Color(0xFFA3E635).copy(alpha = 0.06f),
            Color.Transparent
        )
    )

    // 5. Geometric obsidian mountain ridges with electric cyan/citrus rim highlights
    val ridgeH = h * (if (isMiniature) 0.24f else 0.115f)
    val ridgePoints = listOf(
        Offset(0f, horizonY),
        Offset(w * 0.11f, horizonY - ridgeH * 0.82f),
        Offset(w * 0.23f, horizonY - ridgeH * 0.34f),
        Offset(w * 0.36f, horizonY - ridgeH * 0.66f),
        Offset(w * 0.48f, horizonY - ridgeH * 0.18f),
        Offset(w * 0.61f, horizonY - ridgeH * 0.52f),
        Offset(w * 0.75f, horizonY - ridgeH * 0.96f),
        Offset(w * 0.89f, horizonY - ridgeH * 0.44f),
        Offset(w, horizonY - ridgeH * 0.62f),
        Offset(w, horizonY)
    )
    val ridgeFill = Path().apply {
        moveTo(ridgePoints.first().x, ridgePoints.first().y)
        for (i in 1 until ridgePoints.size) {
            lineTo(ridgePoints[i].x, ridgePoints[i].y)
        }
        close()
    }
    drawPath(ridgeFill, Color(0xFF0B1018))

    // Glowing cyan/lime faceted rim trace along mountain crest
    val ridgeEdge = Path().apply {
        moveTo(ridgePoints[0].x, ridgePoints[0].y)
        for (i in 1 until ridgePoints.size - 1) {
            lineTo(ridgePoints[i].x, ridgePoints[i].y)
        }
    }
    drawPath(
        path = ridgeEdge,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF00E5FF).copy(alpha = 0.76f),
                Color(0xFFA3E635).copy(alpha = 0.70f),
                Color(0xFFFF4D6D).copy(alpha = 0.74f),
                Color(0xFF00E5FF).copy(alpha = 0.78f)
            )
        ),
        style = Stroke(
            width = if (isMiniature) 1.8f else 2.2f,
            join = StrokeJoin.Miter
        )
    )

    // 6. Clean architectural perspective grid below horizon
    drawRect(
        color = Color(0xFF0B111A),
        topLeft = Offset(0f, horizonY),
        size = Size(w, (h - horizonY).coerceAtLeast(1f))
    )
    val gridAlpha = (if (isMiniature) 0.34f else 0.24f) + feverBoost * 0.14f
    // Horizon baseline
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF00E5FF), Color(0xFFA3E635), Color(0xFF00E5FF))
        ),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 1.6f,
        alpha = gridAlpha * 1.5f
    )
    // Perspective vanishing rays
    val rayCols = 8
    for (c in 0..rayCols) {
        val bottomX = (c.toFloat() / rayCols) * w * 1.6f - w * 0.3f
        val topX = w * 0.5f + (bottomX - w * 0.5f) * 0.32f
        drawLine(
            color = Color(0xFF00E5FF).copy(alpha = gridAlpha * 0.65f),
            start = Offset(topX, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = 1.1f
        )
    }
    // Animated horizontal depth scanlines gliding toward viewer
    val gridRows = if (isMiniature) 4 else 5
    val gridShift = if (reducedMotion) 0f else (phase / (2f * PI.toFloat()))
    val floorH = (h - horizonY).coerceAtLeast(1f)
    for (r in 0 until gridRows) {
        val linearT = ((r.toFloat() / gridRows) + gridShift) % 1f
        val perspT = linearT * linearT // Perspective acceleration
        val gy = horizonY + floorH * perspT
        drawLine(
            color = (if (r % 2 == 0) Color(0xFF00E5FF) else Color(0xFFA3E635)).copy(alpha = gridAlpha * (0.35f + perspT * 0.65f)),
            start = Offset(0f, gy),
            end = Offset(w, gy),
            strokeWidth = 1.0f + perspT * 0.8f
        )
    }
}

// ---------------------------------------------------------------------------
// WORLD 5: HIGH CONTRAST — Bold Swiss Bauhaus Kinetic Studio Composition
// ---------------------------------------------------------------------------
private fun DrawScope.drawHighContrastBauhausWorld(
    palette: PrismaPalette,
    w: Float,
    h: Float,
    phase: Float,
    feverBoost: Float,
    isMiniature: Boolean
) {
    val minDim = min(w, h)
    val ink = Color(0xFF0B0E11)
    val blue = Color(0xFF0072B2)
    val sky = Color(0xFF56B4E9)
    val gold = Color(0xFFE69F00)
    val emerald = Color(0xFF009E73)
    val vermilion = Color(0xFFD55E00)

    // 1. Clean archival warm gallery paper ground
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.backgroundTop, palette.backgroundBottom)
        )
    )

    val subtleAlpha = if (isMiniature) 0.92f else 0.24f
    val lineAlpha = if (isMiniature) 0.85f else 0.18f
    val drift = sin(phase) * (minDim * (if (isMiniature) 0.025f else 0.014f))
    val strokeW = if (isMiniature) 2.2f else 2.0f

    // 2. Clean Swiss modular grid hairlines (framing the outer edges, leaving board center pure!)
    val margin = minDim * 0.06f
    drawLine(
        color = ink.copy(alpha = lineAlpha * 0.65f),
        start = Offset(margin, 0f),
        end = Offset(margin, h),
        strokeWidth = 1.2f
    )
    drawLine(
        color = ink.copy(alpha = lineAlpha * 0.65f),
        start = Offset(w - margin, 0f),
        end = Offset(w - margin, h),
        strokeWidth = 1.2f
    )

    // 3. Top-right sweeping Bauhaus quarter-circle arcs (sky blue + amber gold)
    val topArcR = if (isMiniature) minDim * 0.52f else w * 0.34f
    drawArc(
        color = sky.copy(alpha = subtleAlpha * (0.85f + feverBoost * 0.15f)),
        startAngle = 90f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(w - topArcR, -topArcR + drift),
        size = Size(topArcR * 2f, topArcR * 2f)
    )
    val innerTopR = topArcR * 0.54f
    drawArc(
        color = gold.copy(alpha = subtleAlpha),
        startAngle = 90f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(w - innerTopR, -innerTopR + drift),
        size = Size(innerTopR * 2f, innerTopR * 2f)
    )
    // Crisp graphic keyline arc
    drawArc(
        color = ink.copy(alpha = lineAlpha),
        startAngle = 90f,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(w - topArcR * 1.12f, -topArcR * 1.12f + drift),
        size = Size(topArcR * 2.24f, topArcR * 2.24f),
        style = Stroke(width = strokeW)
    )

    // 4. Top-left Bauhaus primary dot + horizontal architectural bar
    val barY = h * (if (isMiniature) 0.24f else 0.08f)
    drawLine(
        color = vermilion.copy(alpha = subtleAlpha * 0.95f),
        start = Offset(margin, barY),
        end = Offset(w * (if (isMiniature) 0.34f else 0.26f) + drift * 0.5f, barY),
        strokeWidth = if (isMiniature) 7f else 6f,
        cap = StrokeCap.Butt
    )
    drawCircle(
        color = blue.copy(alpha = subtleAlpha),
        radius = minDim * (if (isMiniature) 0.075f else 0.036f),
        center = Offset(margin + minDim * 0.10f, barY + minDim * (if (isMiniature) 0.14f else 0.065f))
    )

    // 5. Bottom Bauhaus kinetic sculptural base: emerald semicircle + cobalt quarter-circle + vermilion bar
    val botSemiR = if (isMiniature) minDim * 0.42f else w * 0.28f
    drawArc(
        color = emerald.copy(alpha = subtleAlpha * 0.92f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.08f - drift * 0.6f, h - botSemiR),
        size = Size(botSemiR * 2f, botSemiR * 2f)
    )
    // Intersecting geometric outline circle
    drawCircle(
        color = ink.copy(alpha = lineAlpha),
        radius = botSemiR * 0.68f,
        center = Offset(w * 0.52f + drift * 0.5f, h - botSemiR * 0.25f),
        style = Stroke(width = strokeW)
    )
    // Bottom-right vermilion quarter-circle
    val botRightR = if (isMiniature) minDim * 0.38f else w * 0.24f
    drawArc(
        color = vermilion.copy(alpha = subtleAlpha * 0.92f),
        startAngle = 180f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(w - botRightR, h - botRightR),
        size = Size(botRightR * 2f, botRightR * 2f)
    )
    // Bauhaus diagonal graphic slash & registration '+' mark
    val regX = w * 0.84f
    val regY = h * (if (isMiniature) 0.58f else 0.86f)
    val regS = minDim * (if (isMiniature) 0.045f else 0.024f)
    drawLine(ink.copy(alpha = lineAlpha * 1.1f), Offset(regX - regS, regY), Offset(regX + regS, regY), strokeWidth = strokeW)
    drawLine(ink.copy(alpha = lineAlpha * 1.1f), Offset(regX, regY - regS), Offset(regX, regY + regS), strokeWidth = strokeW)
}
