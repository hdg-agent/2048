package com.hdgagent.prisma2048.ui.vfx

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.hdgagent.prisma2048.model.MergeEvent
import com.hdgagent.prisma2048.model.MoveEffect
import com.hdgagent.prisma2048.model.PowerUpType
import com.hdgagent.prisma2048.ui.i18n.PrismaStrings
import com.hdgagent.prisma2048.ui.theme.PrismaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ParticleShape {
    SPARK,
    DIAMOND,
    MOTE,
    CONFETTI,
    ICE_SHARD,
    STAR_SPARK
}

data class VfxParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var rotation: Float,
    var vRotation: Float,
    var age: Float,
    val maxAge: Float,
    val color: Color,
    val shape: ParticleShape,
    val gravity: Float,
    val drag: Float
) {
    val progress: Float get() = (age / maxAge).coerceIn(0f, 1f)
    val isAlive: Boolean get() = age < maxAge
}

data class VfxShockwave(
    val x: Float,
    val y: Float,
    val startRadius: Float,
    val maxRadius: Float,
    val strokeWidth: Float,
    val color: Color,
    val secondaryColor: Color,
    val isRainbow: Boolean,
    var age: Float,
    val maxAge: Float
) {
    val progress: Float get() = (age / maxAge).coerceIn(0f, 1f)
    val isAlive: Boolean get() = age < maxAge
}

data class VfxFloatingText(
    var x: Float,
    var y: Float,
    val vy: Float,
    val text: String,
    val subtext: String?,
    val fillColor: Color,
    val strokeColor: Color,
    val baseFontSp: Float,
    val isBigBanner: Boolean,
    var age: Float,
    val maxAge: Float
) {
    val progress: Float get() = (age / maxAge).coerceIn(0f, 1f)
    val isAlive: Boolean get() = age < maxAge
}

data class BoardMetrics(
    val originInOverlay: Offset = Offset.Zero,
    val boardSizePx: Float = 0f,
    val gridSize: Int = 4,
    val paddingPx: Float = 0f,
    val gapPx: Float = 0f
) {
    val isValid: Boolean get() = boardSizePx > 0f && gridSize > 0

    val cellSizePx: Float
        get() {
            if (!isValid) return 0f
            val inner = boardSizePx - paddingPx * 2f - gapPx * (gridSize - 1)
            return max(0f, inner / gridSize)
        }

    fun cellCenter(row: Int, col: Int): Offset {
        val cell = cellSizePx
        val cx = originInOverlay.x + paddingPx + col * (cell + gapPx) + cell * 0.5f
        val cy = originInOverlay.y + paddingPx + row * (cell + gapPx) + cell * 0.5f
        return Offset(cx, cy)
    }

    val boardCenter: Offset
        get() = Offset(
            originInOverlay.x + boardSizePx * 0.5f,
            originInOverlay.y + boardSizePx * 0.5f
        )
}

/**
 * 60/120fps Canvas VFX simulation state holder.
 * Updates live particles, shockwaves, floating callouts, and damped micro screen-shake
 * driven by [androidx.compose.runtime.withFrameNanos] only while effects are active.
 */
@Stable
class PrismaVfxEngine {
    val particles = ArrayList<VfxParticle>(256)
    val shockwaves = ArrayList<VfxShockwave>(24)
    val floatingTexts = ArrayList<VfxFloatingText>(24)

    var boardMetrics: BoardMetrics = BoardMetrics()
    var viewportWidth: Float = 0f
    var viewportHeight: Float = 0f

    // Damped spring screen-shake output (read by GameBoard graphicsLayer)
    var shakeOffsetX by mutableFloatStateOf(0f)
        private set
    var shakeOffsetY by mutableFloatStateOf(0f)
        private set

    // Bumped only when new VFX spawn, waking the frame loop from idle
    var wakeSignal by mutableIntStateOf(0)
        private set

    // Bumped every simulated frame so only the VFX Canvas redraws
    var frameTick by mutableLongStateOf(0L)
        private set

    // Subtle flash halo for 2048 supernova
    var supernovaGlowAlpha by mutableFloatStateOf(0f)
        private set

    private var shakeAmplitude = 0f
    private var shakeTime = 0f
    private var shakeFreqX = 48f
    private var shakeFreqY = 57f
    private val rng = Random(System.nanoTime())

    val hasActiveEffects: Boolean
        get() = particles.isNotEmpty() ||
            shockwaves.isNotEmpty() ||
            floatingTexts.isNotEmpty() ||
            shakeAmplitude > 0.25f ||
            supernovaGlowAlpha > 0.005f

    fun triggerMoveEffect(
        effect: MoveEffect,
        palette: PrismaPalette,
        strings: PrismaStrings,
        reducedMotion: Boolean
    ) {
        val metrics = boardMetrics
        if (!metrics.isValid) return

        val strokeForText = if (palette.isDark) Color(0xFF061018) else Color(0xFFFFFFFF)

        // 1. Merge bursts, shockwaves, and per-merge point popups
        var maxMergeValue = 0
        for (merge in effect.merges) {
            if (merge.value > maxMergeValue) maxMergeValue = merge.value
            spawnMergeBurst(merge, metrics, palette, strokeForText, reducedMotion)
        }

        // 2. Zapped tiles shatter burst (Zap 2s power-up)
        if (effect.zappedPositions.isNotEmpty()) {
            for ((row, col) in effect.zappedPositions) {
                val center = metrics.cellCenter(row, col)
                spawnElectricBurst(center, metrics.cellSizePx, palette, reducedMotion)
            }
            val topCenter = Offset(metrics.boardCenter.x, metrics.originInOverlay.y + metrics.boardSizePx * 0.25f)
            spawnFloatingText(
                x = topCenter.x,
                y = topCenter.y,
                text = strings.zappedCallout,
                subtext = null,
                fillColor = palette.energyColor,
                strokeColor = strokeForText,
                fontSp = 22f,
                isBigBanner = true,
                maxAge = 1.05f
            )
            if (!reducedMotion) {
                addScreenShake(12f)
            }
        }

        // 3. Multi-merge / Combo / Fever hero callouts
        val bannerX = metrics.boardCenter.x
        val bannerY = metrics.originInOverlay.y + metrics.boardSizePx * 0.22f

        if (effect.triggeredFever) {
            spawnShockwave(
                center = metrics.boardCenter,
                startRadius = metrics.boardSizePx * 0.12f,
                maxRadius = metrics.boardSizePx * 0.72f,
                strokeWidth = 10f,
                color = palette.feverSpectrum.first(),
                secondaryColor = palette.feverSpectrum.last(),
                isRainbow = true,
                maxAge = 0.75f
            )
            spawnFloatingText(
                x = bannerX,
                y = bannerY,
                text = strings.feverTriggeredCallout,
                subtext = "×2",
                fillColor = palette.accentSecondary,
                strokeColor = strokeForText,
                fontSp = 26f,
                isBigBanner = true,
                maxAge = 1.25f
            )
            if (!reducedMotion) {
                addScreenShake(14f)
            }
        } else if (effect.multiMergeCount >= 2) {
            val fusionLabel = when {
                effect.multiMergeCount >= 4 -> strings.megaFusionCallout
                effect.multiMergeCount == 3 -> strings.tripleFusionCallout
                else -> strings.doubleFusionCallout
            }
            spawnFloatingText(
                x = bannerX,
                y = bannerY,
                text = fusionLabel,
                subtext = if (effect.comboCount >= 2) "${strings.comboPrefix} ×${effect.comboCount}" else null,
                fillColor = palette.accentPrimary,
                strokeColor = strokeForText,
                fontSp = 22f,
                isBigBanner = true,
                maxAge = 1.05f
            )
        } else if (effect.comboCount >= 2) {
            spawnFloatingText(
                x = bannerX,
                y = bannerY + 12f,
                text = "${strings.comboPrefix} ×${effect.comboCount}!",
                subtext = null,
                fillColor = palette.accentSecondary,
                strokeColor = strokeForText,
                fontSp = 19f,
                isBigBanner = true,
                maxAge = 0.90f
            )
        }

        // 4. Frost thaw burst
        if (effect.thawedCount > 0) {
            val thawCenter = metrics.boardCenter
            spawnIceThawBurst(thawCenter, metrics.cellSizePx, palette, reducedMotion)
            spawnFloatingText(
                x = bannerX,
                y = metrics.originInOverlay.y + metrics.boardSizePx * 0.78f,
                text = "${strings.thawedCallout} +${effect.thawedCount}",
                subtext = null,
                fillColor = palette.frostTint,
                strokeColor = strokeForText,
                fontSp = 18f,
                isBigBanner = false,
                maxAge = 0.95f
            )
        }

        // 5. Swap gentle shimmer ring
        if (effect.powerUpUsed == PowerUpType.SWAP) {
            spawnShockwave(
                center = metrics.boardCenter,
                startRadius = metrics.boardSizePx * 0.08f,
                maxRadius = metrics.boardSizePx * 0.45f,
                strokeWidth = 6f,
                color = palette.accentTertiary,
                secondaryColor = palette.accentPrimary,
                isRainbow = false,
                maxAge = 0.50f
            )
        }

        // 6. Micro screen-shake on big merges (>= 256)
        if (!reducedMotion && maxMergeValue >= 256) {
            val intensity = when {
                maxMergeValue >= 2048 -> 18f
                maxMergeValue >= 1024 -> 14f
                maxMergeValue >= 512 -> 10f
                else -> 7f
            }
            addScreenShake(intensity)
        }

        // 6b. Subtle luminous crest glow for milestone merges (512 & 1024)
        if (!reducedMotion && maxMergeValue in setOf(512, 1024)) {
            val targetGlow = if (maxMergeValue >= 1024) 0.28f else 0.16f
            supernovaGlowAlpha = max(supernovaGlowAlpha, targetGlow)
        }

        // 7. 2048 Victory Supernova!
        if (effect.reached2048Now) {
            triggerSupernovaCelebration(palette, reducedMotion)
        }

        wakeSignal++
    }

    /**
     * Spawns a playful burst of tiny rainbow 4-point star sparks & motes around Lumi
     * when tapped in the header or overlays.
     */
    fun triggerCompanionSparkle(
        origin: Offset,
        palette: PrismaPalette,
        reducedMotion: Boolean
    ) {
        val colors = palette.feverSpectrum + listOf(Color(0xFFFFE57F), Color.White)
        val count = if (reducedMotion) 7 else 20

        spawnShockwave(
            center = origin,
            startRadius = 10f,
            maxRadius = if (reducedMotion) 48f else 78f,
            strokeWidth = 4.2f,
            color = palette.accentSecondary,
            secondaryColor = palette.accentPrimary,
            isRainbow = true,
            maxAge = 0.46f
        )

        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + (rng.nextFloat() - 0.5f) * 0.35f
            val speed = (if (reducedMotion) 75f else 125f) + rng.nextFloat() * 145f
            val shape = when {
                i % 3 == 0 -> ParticleShape.STAR_SPARK
                i % 3 == 1 -> ParticleShape.MOTE
                else -> ParticleShape.DIAMOND
            }
            addParticle(
                VfxParticle(
                    x = origin.x + cos(angle) * 8f,
                    y = origin.y + sin(angle) * 8f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 35f,
                    size = when (shape) {
                        ParticleShape.STAR_SPARK -> 6.5f + rng.nextFloat() * 5.5f
                        ParticleShape.MOTE -> 4.2f + rng.nextFloat() * 4.5f
                        else -> 5f + rng.nextFloat() * 4.5f
                    },
                    rotation = rng.nextFloat() * 360f,
                    vRotation = (rng.nextFloat() - 0.5f) * 280f,
                    age = 0f,
                    maxAge = 0.48f + rng.nextFloat() * 0.32f,
                    color = colors[i % colors.size],
                    shape = shape,
                    gravity = 110f,
                    drag = 0.92f
                )
            )
        }
        wakeSignal++
    }

    fun triggerSupernovaCelebration(
        palette: PrismaPalette,
        reducedMotion: Boolean
    ) {
        val w = if (viewportWidth > 0f) viewportWidth else (boardMetrics.boardSizePx * 1.2f).coerceAtLeast(600f)
        val h = if (viewportHeight > 0f) viewportHeight else (boardMetrics.boardSizePx * 2f).coerceAtLeast(1000f)
        val center = if (boardMetrics.isValid) boardMetrics.boardCenter else Offset(w * 0.5f, h * 0.48f)

        supernovaGlowAlpha = if (reducedMotion) 0.25f else 0.70f

        // Expanding triple rainbow supernova rings
        spawnShockwave(
            center = center,
            startRadius = 24f,
            maxRadius = max(w, h) * 0.65f,
            strokeWidth = 14f,
            color = palette.feverSpectrum.first(),
            secondaryColor = palette.feverSpectrum.last(),
            isRainbow = true,
            maxAge = 1.05f
        )
        spawnShockwave(
            center = center,
            startRadius = 10f,
            maxRadius = max(w, h) * 0.48f,
            strokeWidth = 9f,
            color = Color(0xFFFFE066),
            secondaryColor = palette.accentPrimary,
            isRainbow = true,
            maxAge = 0.85f
        )

        val confettiCount = if (reducedMotion) 24 else 95
        val colors = palette.feverSpectrum + listOf(Color(0xFFFFE57F), Color.White)
        for (i in 0 until confettiCount) {
            val fromTop = i % 3 == 0
            val sx = if (fromTop) rng.nextFloat() * w else center.x + (rng.nextFloat() - 0.5f) * 60f
            val sy = if (fromTop) -20f - rng.nextFloat() * 140f else center.y + (rng.nextFloat() - 0.5f) * 60f
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = if (fromTop) 120f + rng.nextFloat() * 240f else 320f + rng.nextFloat() * 640f
            val vx = if (fromTop) (rng.nextFloat() - 0.5f) * 260f else cos(angle) * speed
            val vy = if (fromTop) speed * 0.7f else sin(angle) * speed - 260f
            val shape = when {
                i % 5 == 0 -> ParticleShape.STAR_SPARK
                i % 4 == 0 -> ParticleShape.DIAMOND
                else -> ParticleShape.CONFETTI
            }
            addParticle(
                VfxParticle(
                    x = sx,
                    y = sy,
                    vx = vx,
                    vy = vy,
                    size = 9f + rng.nextFloat() * 10f,
                    rotation = rng.nextFloat() * 360f,
                    vRotation = (rng.nextFloat() - 0.5f) * 520f,
                    age = 0f,
                    maxAge = 1.6f + rng.nextFloat() * 1.3f,
                    color = colors[i % colors.size],
                    shape = shape,
                    gravity = 460f + rng.nextFloat() * 220f,
                    drag = 0.985f
                )
            )
        }
        if (!reducedMotion) {
            addScreenShake(16f)
        }
        wakeSignal++
    }

    private fun spawnMergeBurst(
        merge: MergeEvent,
        metrics: BoardMetrics,
        palette: PrismaPalette,
        strokeColor: Color,
        reducedMotion: Boolean
    ) {
        val center = metrics.cellCenter(merge.row, merge.col)
        val tileStyle = palette.styleForValue(merge.value)
        val tier = (ln(merge.value.coerceAtLeast(2).toDouble()) / ln(2.0)).toInt()

        // Particle count scales lushly with tile value & Fever mode (10 to 45)
        val rawCount = (10 + tier * 3 + if (merge.isFever) 8 else 0).coerceIn(10, 45)
        val count = if (reducedMotion) (rawCount / 4).coerceAtLeast(4) else rawCount
        val cellRadius = metrics.cellSizePx * 0.45f

        val burstColors = if (merge.isFever || merge.value >= 1024) {
            palette.feverSpectrum + listOf(tileStyle.topColor, Color.White)
        } else {
            listOf(tileStyle.topColor, tileStyle.bottomColor, tileStyle.glowColor ?: palette.accentSecondary, Color.White)
        }

        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + (rng.nextFloat() - 0.5f) * 0.45f
            val speed = (150f + tier * 36f) * (0.55f + rng.nextFloat() * 0.95f)
            val shape = when {
                i % 5 == 0 -> ParticleShape.DIAMOND
                i % 3 == 0 -> ParticleShape.MOTE
                else -> ParticleShape.SPARK
            }
            addParticle(
                VfxParticle(
                    x = center.x + cos(angle) * cellRadius * 0.25f,
                    y = center.y + sin(angle) * cellRadius * 0.25f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 45f,
                    size = when (shape) {
                        ParticleShape.DIAMOND -> 6f + rng.nextFloat() * 7f + (tier * 0.35f)
                        ParticleShape.MOTE -> 4.5f + rng.nextFloat() * 5.5f
                        else -> 5f + rng.nextFloat() * 7f
                    },
                    rotation = angle * (180f / PI.toFloat()),
                    vRotation = (rng.nextFloat() - 0.5f) * 340f,
                    age = 0f,
                    maxAge = 0.42f + rng.nextFloat() * 0.38f + (tier * 0.018f),
                    color = burstColors[i % burstColors.size],
                    shape = shape,
                    gravity = 240f,
                    drag = 0.93f
                )
            )
        }

        // Milestone Crest Pulse for forging iconic heirloom tiles (128, 256, 512, 1024)
        if (merge.value == 128 || merge.value == 256 || merge.value == 512 || merge.value == 1024) {
            spawnMilestoneCrestPulse(
                center = center,
                cellRadius = cellRadius,
                value = merge.value,
                tileGlow = tileStyle.glowColor ?: tileStyle.topColor,
                palette = palette,
                reducedMotion = reducedMotion
            )
        }

        // Shockwave rings for >= 32 (double ring >= 256, rainbow prism ring >= 1024 or Fever!)
        if (merge.value >= 32 || merge.isFever) {
            val isRainbow = merge.value >= 1024 || merge.isFever
            val ringMax = cellRadius * (2.3f + min(tier - 4, 6) * 0.32f)
            spawnShockwave(
                center = center,
                startRadius = cellRadius * 0.45f,
                maxRadius = ringMax,
                strokeWidth = if (merge.value >= 256) 7.5f else 5f,
                color = tileStyle.glowColor ?: tileStyle.topColor,
                secondaryColor = palette.accentSecondary,
                isRainbow = isRainbow,
                maxAge = if (merge.value >= 256) 0.56f else 0.42f
            )
            if (merge.value >= 256 && !reducedMotion) {
                spawnShockwave(
                    center = center,
                    startRadius = cellRadius * 0.15f,
                    maxRadius = ringMax * 1.32f,
                    strokeWidth = 4f,
                    color = Color.White,
                    secondaryColor = tileStyle.topColor,
                    isRainbow = isRainbow,
                    maxAge = 0.68f
                )
            }
        }

        // Crisp bouncy floating +points popup
        val popupColor = when {
            merge.isFever -> palette.accentSecondary
            merge.value >= 128 -> tileStyle.glowColor ?: tileStyle.topColor
            merge.value >= 8 -> tileStyle.topColor
            else -> palette.textPrimary
        }
        spawnFloatingText(
            x = center.x + (rng.nextFloat() - 0.5f) * 14f,
            y = center.y - cellRadius * 0.25f,
            text = "+${merge.pointsEarned}",
            subtext = if (merge.isFever) "×2" else null,
            fillColor = popupColor,
            strokeColor = strokeColor,
            fontSp = if (merge.value >= 128) 20f else 16f,
            isBigBanner = false,
            maxAge = 0.78f
        )
    }

    private fun spawnMilestoneCrestPulse(
        center: Offset,
        cellRadius: Float,
        value: Int,
        tileGlow: Color,
        palette: PrismaPalette,
        reducedMotion: Boolean
    ) {
        val starCount = when (value) {
            1024 -> if (reducedMotion) 6 else 16
            512 -> if (reducedMotion) 5 else 12
            256 -> if (reducedMotion) 4 else 10
            else -> if (reducedMotion) 4 else 8
        }
        val crestColors = if (value >= 512) {
            palette.feverSpectrum + listOf(Color(0xFFFFE57F), Color.White)
        } else {
            listOf(Color(0xFFFFE57F), tileGlow, Color.White, palette.accentSecondary)
        }
        val baseSpeed = when (value) {
            1024 -> 340f
            512 -> 285f
            256 -> 235f
            else -> 190f
        }

        // Crisp symmetrical celestial star-ring radiating from the milestone tile
        for (i in 0 until starCount) {
            val angle = (i.toFloat() / starCount) * (2f * PI.toFloat())
            val speed = baseSpeed * (if (i % 2 == 0) 1.0f else 0.74f)
            addParticle(
                VfxParticle(
                    x = center.x + cos(angle) * cellRadius * 0.35f,
                    y = center.y + sin(angle) * cellRadius * 0.35f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = (if (value >= 512) 9.5f else 7.8f) + (if (i % 2 == 0) 2.2f else 0f),
                    rotation = angle * (180f / PI.toFloat()),
                    vRotation = if (i % 2 == 0) 180f else -180f,
                    age = 0f,
                    maxAge = 0.62f + (if (value >= 512) 0.22f else 0.10f),
                    color = crestColors[i % crestColors.size],
                    shape = ParticleShape.STAR_SPARK,
                    gravity = 45f,
                    drag = 0.91f
                )
            )
        }

        // Radiant milestone crest halo ring
        spawnShockwave(
            center = center,
            startRadius = cellRadius * 0.52f,
            maxRadius = cellRadius * (if (value >= 512) 3.6f else 2.85f),
            strokeWidth = if (value >= 512) 8.5f else 6.0f,
            color = Color(0xFFFFE066),
            secondaryColor = tileGlow,
            isRainbow = value >= 512,
            maxAge = if (value >= 512) 0.74f else 0.56f
        )
    }

    private fun spawnElectricBurst(
        center: Offset,
        cellSizePx: Float,
        palette: PrismaPalette,
        reducedMotion: Boolean
    ) {
        val count = if (reducedMotion) 6 else 18
        val colors = listOf(palette.energyColor, palette.accentSecondary, Color.White)
        for (i in 0 until count) {
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = 180f + rng.nextFloat() * 340f
            addParticle(
                VfxParticle(
                    x = center.x,
                    y = center.y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = 5f + rng.nextFloat() * 6f,
                    rotation = angle * (180f / PI.toFloat()),
                    vRotation = (rng.nextFloat() - 0.5f) * 420f,
                    age = 0f,
                    maxAge = 0.36f + rng.nextFloat() * 0.26f,
                    color = colors[i % colors.size],
                    shape = if (i % 2 == 0) ParticleShape.SPARK else ParticleShape.DIAMOND,
                    gravity = 120f,
                    drag = 0.91f
                )
            )
        }
        spawnShockwave(
            center = center,
            startRadius = cellSizePx * 0.15f,
            maxRadius = cellSizePx * 1.15f,
            strokeWidth = 5f,
            color = palette.energyColor,
            secondaryColor = Color.White,
            isRainbow = false,
            maxAge = 0.38f
        )
    }

    private fun spawnIceThawBurst(
        center: Offset,
        cellSizePx: Float,
        palette: PrismaPalette,
        reducedMotion: Boolean
    ) {
        val count = if (reducedMotion) 6 else 22
        val colors = listOf(palette.frostTint, palette.frostBorder, Color.White)
        for (i in 0 until count) {
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = 140f + rng.nextFloat() * 280f
            addParticle(
                VfxParticle(
                    x = center.x + (rng.nextFloat() - 0.5f) * cellSizePx,
                    y = center.y + (rng.nextFloat() - 0.5f) * cellSizePx,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 80f,
                    size = 6f + rng.nextFloat() * 6f,
                    rotation = rng.nextFloat() * 360f,
                    vRotation = (rng.nextFloat() - 0.5f) * 380f,
                    age = 0f,
                    maxAge = 0.55f + rng.nextFloat() * 0.3f,
                    color = colors[i % colors.size],
                    shape = ParticleShape.ICE_SHARD,
                    gravity = 380f,
                    drag = 0.95f
                )
            )
        }
    }

    private fun spawnShockwave(
        center: Offset,
        startRadius: Float,
        maxRadius: Float,
        strokeWidth: Float,
        color: Color,
        secondaryColor: Color,
        isRainbow: Boolean,
        maxAge: Float
    ) {
        if (shockwaves.size >= 20) shockwaves.removeAt(0)
        shockwaves.add(
            VfxShockwave(
                x = center.x,
                y = center.y,
                startRadius = startRadius,
                maxRadius = maxRadius,
                strokeWidth = strokeWidth,
                color = color,
                secondaryColor = secondaryColor,
                isRainbow = isRainbow,
                age = 0f,
                maxAge = maxAge
            )
        )
    }

    private fun spawnFloatingText(
        x: Float,
        y: Float,
        text: String,
        subtext: String?,
        fillColor: Color,
        strokeColor: Color,
        fontSp: Float,
        isBigBanner: Boolean,
        maxAge: Float
    ) {
        if (floatingTexts.size >= 18) floatingTexts.removeAt(0)
        floatingTexts.add(
            VfxFloatingText(
                x = x,
                y = y,
                vy = if (isBigBanner) -85f else -115f,
                text = text,
                subtext = subtext,
                fillColor = fillColor,
                strokeColor = strokeColor,
                baseFontSp = fontSp,
                isBigBanner = isBigBanner,
                age = 0f,
                maxAge = maxAge
            )
        )
    }

    private fun addParticle(p: VfxParticle) {
        if (particles.size >= 240) {
            particles.removeAt(0)
        }
        particles.add(p)
    }

    private fun addScreenShake(amplitudePx: Float) {
        shakeAmplitude = max(shakeAmplitude, amplitudePx).coerceAtMost(22f)
        shakeTime = 0f
    }

    fun step(dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0.001f, 0.05f)
        val dragScale = dt * 60f

        // Particles
        var i = particles.size - 1
        while (i >= 0) {
            val p = particles[i]
            p.age += dt
            if (!p.isAlive) {
                particles.removeAt(i)
            } else {
                val frameDrag = Math.pow(p.drag.toDouble(), dragScale.toDouble()).toFloat()
                p.vx *= frameDrag
                p.vy = p.vy * frameDrag + p.gravity * dt
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.rotation += p.vRotation * dt
            }
            i--
        }

        // Shockwaves
        var s = shockwaves.size - 1
        while (s >= 0) {
            val sw = shockwaves[s]
            sw.age += dt
            if (!sw.isAlive) shockwaves.removeAt(s)
            s--
        }

        // Floating texts
        var f = floatingTexts.size - 1
        while (f >= 0) {
            val ft = floatingTexts[f]
            ft.age += dt
            if (!ft.isAlive) {
                floatingTexts.removeAt(f)
            } else {
                val easeDrag = (1f - ft.progress * 0.72f).coerceAtLeast(0.15f)
                ft.y += ft.vy * easeDrag * dt
            }
            f--
        }

        // Damped spring screen-shake
        if (shakeAmplitude > 0.25f) {
            shakeTime += dt
            val damping = exp((-14.0 * shakeTime)).toFloat()
            val curAmp = shakeAmplitude * damping
            if (curAmp <= 0.25f) {
                shakeAmplitude = 0f
                shakeOffsetX = 0f
                shakeOffsetY = 0f
            } else {
                shakeOffsetX = sin(shakeTime * shakeFreqX) * curAmp
                shakeOffsetY = cos(shakeTime * shakeFreqY) * curAmp * 0.75f
            }
        } else if (shakeOffsetX != 0f || shakeOffsetY != 0f) {
            shakeOffsetX = 0f
            shakeOffsetY = 0f
        }

        // Supernova radiant glow decay
        if (supernovaGlowAlpha > 0.005f) {
            supernovaGlowAlpha = (supernovaGlowAlpha - dt * 0.55f).coerceAtLeast(0f)
        }

        frameTick++
    }

    fun clear() {
        particles.clear()
        shockwaves.clear()
        floatingTexts.clear()
        shakeAmplitude = 0f
        shakeOffsetX = 0f
        shakeOffsetY = 0f
        supernovaGlowAlpha = 0f
        frameTick++
    }
}
