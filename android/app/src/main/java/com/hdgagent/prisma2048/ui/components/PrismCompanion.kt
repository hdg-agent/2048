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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import com.hdgagent.prisma2048.model.Direction
import com.hdgagent.prisma2048.ui.theme.LocalPrismaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Emotional states for Lumi, PRISMA 2048's floating hexagonal crystal spirit companion.
 */
enum class CompanionMood {
    IDLE,
    HAPPY,
    EXCITED,
    FEVER,
    WORRIED,
    VICTORY,
    GAME_OVER
}

/**
 * "Lumi" — PRISMA 2048's adorable floating hexagonal prism spirit companion!
 * Reacts live to every swipe direction, merge excitement, Prism Fever starbursts,
 * tight-board worry, 2048 victory crown, and playful taps with a celebratory 360° twirl.
 */
@Composable
fun PrismCompanion(
    mood: CompanionMood,
    lookDirection: Direction? = null,
    feverActive: Boolean = false,
    reducedMotion: Boolean = false,
    tapBurstKey: Int = 0,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalPrismaPalette.current
    val effectiveMood = if (feverActive && mood != CompanionMood.VICTORY && mood != CompanionMood.GAME_OVER) {
        CompanionMood.FEVER
    } else {
        mood
    }
    val hasRadiantHalo = feverActive || effectiveMood == CompanionMood.FEVER || effectiveMood == CompanionMood.VICTORY

    // Continuous living motion: float bob + halo spin + worried sweat drop cycle
    val bobPhase: Float
    val haloDeg: Float
    val sweatPhase: Float
    if (!reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "lumiLife")
        val bob by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "lumiBob"
        )
        val spin by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "lumiHaloSpin"
        )
        val sweat by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "lumiSweat"
        )
        bobPhase = bob
        haloDeg = spin
        sweatPhase = sweat
    } else {
        bobPhase = 0f
        haloDeg = 18f
        sweatPhase = 0.35f
    }

    // Periodic natural blink in IDLE
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(effectiveMood, reducedMotion) {
        if (effectiveMood != CompanionMood.IDLE || reducedMotion) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(2750L)
            isBlinking = true
            delay(135L)
            isBlinking = false
        }
    }

    // Expressive pupil glance toward swipe direction
    val targetGlanceX = when (lookDirection) {
        Direction.LEFT -> -1f
        Direction.RIGHT -> 1f
        else -> 0f
    }
    val targetGlanceY = when (lookDirection) {
        Direction.UP -> -1f
        Direction.DOWN -> 1f
        else -> 0f
    }
    val glanceX by animateFloatAsState(
        targetValue = if (reducedMotion) targetGlanceX * 0.6f else targetGlanceX,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "lumiGlanceX"
    )
    val glanceY by animateFloatAsState(
        targetValue = if (reducedMotion) targetGlanceY * 0.6f else targetGlanceY,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "lumiGlanceY"
    )

    // Mood reaction bounce & tap celebratory 360° twirl/squash-hop
    var localTapCount by remember { mutableIntStateOf(0) }
    val twirlRotation = remember { Animatable(0f) }
    val hopOffsetNorm = remember { Animatable(0f) }
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }

    // Trigger playful twirl on tap or external tapBurstKey bump
    LaunchedEffect(tapBurstKey, localTapCount) {
        if (tapBurstKey == 0 && localTapCount == 0) return@LaunchedEffect
        if (reducedMotion) {
            squashX.snapTo(1.12f)
            squashY.snapTo(1.12f)
            launch { squashX.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)) }
            launch { squashY.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)) }
        } else {
            // Cute anticipation squash -> celebratory hop + 360° spin -> elastic landing
            launch {
                squashX.animateTo(1.22f, tween(65, easing = FastOutSlowInEasing))
                squashX.animateTo(0.86f, tween(90, easing = FastOutSlowInEasing))
                squashX.animateTo(1.10f, tween(85, easing = FastOutSlowInEasing))
                squashX.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
            }
            launch {
                squashY.animateTo(0.80f, tween(65, easing = FastOutSlowInEasing))
                squashY.animateTo(1.18f, tween(90, easing = FastOutSlowInEasing))
                squashY.animateTo(0.92f, tween(85, easing = FastOutSlowInEasing))
                squashY.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
            }
            launch {
                hopOffsetNorm.animateTo(-0.16f, tween(135, easing = FastOutSlowInEasing))
                hopOffsetNorm.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow))
            }
            launch {
                twirlRotation.snapTo(0f)
                twirlRotation.animateTo(
                    360f,
                    animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
                )
                twirlRotation.snapTo(0f)
            }
        }
    }

    // Gentle mood bounce on HAPPY / EXCITED / FEVER / VICTORY transitions
    LaunchedEffect(effectiveMood) {
        if (reducedMotion) return@LaunchedEffect
        when (effectiveMood) {
            CompanionMood.HAPPY -> {
                launch {
                    hopOffsetNorm.animateTo(-0.08f, tween(95, easing = FastOutSlowInEasing))
                    hopOffsetNorm.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    squashX.animateTo(1.10f, tween(85))
                    squashX.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    squashY.animateTo(0.92f, tween(85))
                    squashY.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                }
            }
            CompanionMood.EXCITED, CompanionMood.FEVER, CompanionMood.VICTORY -> {
                launch {
                    hopOffsetNorm.animateTo(-0.13f, tween(105, easing = FastOutSlowInEasing))
                    hopOffsetNorm.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    squashX.animateTo(0.90f, tween(90))
                    squashX.animateTo(1.12f, tween(95))
                    squashX.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
                }
                launch {
                    squashY.animateTo(1.14f, tween(90))
                    squashY.animateTo(0.90f, tween(95))
                    squashY.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
                }
            }
            else -> Unit
        }
    }

    val spectrum = palette.feverSpectrum
    val cTop = spectrum.getOrElse(0) { palette.accentPrimary }
    val cMid = spectrum.getOrElse(1) { palette.accentSecondary }
    val cBot = spectrum.getOrElse(2) { palette.accentTertiary }
    val cRim = spectrum.getOrElse(3) { palette.accentPrimary }

    val interactionSource = remember { MutableInteractionSource() }
    val tapModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                localTapCount++
                onTap.invoke()
            }
        )
    } else {
        Modifier
    }

    val drowsyTiltDeg = if (effectiveMood == CompanionMood.GAME_OVER) -9f else 0f

    Box(modifier = modifier.then(tapModifier)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = squashX.value
                    scaleY = squashY.value
                    rotationZ = twirlRotation.value + drowsyTiltDeg
                }
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val minDim = min(w, h)
            val cx = w * 0.5f

            val bobAmp = if (reducedMotion) 0f else when (effectiveMood) {
                CompanionMood.EXCITED, CompanionMood.FEVER -> minDim * 0.055f
                CompanionMood.GAME_OVER -> minDim * 0.018f
                else -> minDim * 0.042f
            }
            val bobY = sin(bobPhase) * bobAmp + hopOffsetNorm.value * minDim
            val bodyCy = h * 0.49f + bobY

            // Hexagonal crystal dimensions
            val rx = minDim * 0.36f
            val ry = minDim * 0.41f

            // 1. Subtle floating ground shadow ellipse (shrinks softly as Lumi floats higher)
            val liftFactor = (1f - (bobY / (minDim * 0.16f)).coerceIn(-0.45f, 0.45f)) * 0.5f + 0.5f
            val shadowW = rx * (1.28f - (liftFactor - 0.5f) * 0.28f)
            val shadowH = minDim * 0.075f
            drawOval(
                color = if (palette.isDark) {
                    cMid.copy(alpha = 0.24f)
                } else {
                    Color(0xFF2C1E16).copy(alpha = 0.16f)
                },
                topLeft = Offset(cx - shadowW * 0.5f, h * 0.90f - shadowH * 0.5f),
                size = Size(shadowW, shadowH)
            )

            // 2. Radiant rotating aura halo behind Lumi in FEVER or VICTORY
            if (hasRadiantHalo) {
                val auraR = minDim * 0.56f
                if (auraR > 0.5f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFE57F).copy(alpha = 0.44f),
                                cTop.copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(cx, bodyCy),
                            radius = auraR
                        ),
                        radius = auraR,
                        center = Offset(cx, bodyCy)
                    )
                }
                // Rotating 8-ray golden-prism starburst halo
                rotate(degrees = haloDeg, pivot = Offset(cx, bodyCy)) {
                    for (i in 0 until 8) {
                        val angle = i * (PI / 4.0)
                        val r0 = minDim * 0.34f
                        val r1 = minDim * (if (i % 2 == 0) 0.51f else 0.45f)
                        val rayColor = if (i % 2 == 0) Color(0xFFFFDF6B) else cMid
                        drawLine(
                            color = rayColor.copy(alpha = 0.62f),
                            start = Offset(cx + cos(angle).toFloat() * r0, bodyCy + sin(angle).toFloat() * r0),
                            end = Offset(cx + cos(angle).toFloat() * r1, bodyCy + sin(angle).toFloat() * r1),
                            strokeWidth = (minDim * 0.032f).coerceAtLeast(1.5f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            } else {
                // Soft gentle ambient crystal aura
                val glowR = minDim * 0.48f
                if (glowR > 0.5f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cMid.copy(alpha = if (palette.isDark) 0.28f else 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(cx, bodyCy),
                            radius = glowR
                        ),
                        radius = glowR,
                        center = Offset(cx, bodyCy)
                    )
                }
            }

            // 3. Sculpted Faceted Hexagonal Prism Crystal Body
            val vTop = Offset(cx, bodyCy - ry)
            val vTopR = Offset(cx + rx, bodyCy - ry * 0.46f)
            val vBotR = Offset(cx + rx, bodyCy + ry * 0.46f)
            val vBot = Offset(cx, bodyCy + ry)
            val vBotL = Offset(cx - rx, bodyCy + ry * 0.46f)
            val vTopL = Offset(cx - rx, bodyCy - ry * 0.46f)

            // Inner front jewel "table" hexagon where Lumi's adorable face shines
            val tScale = 0.72f
            val tTop = Offset(cx, bodyCy - ry * tScale)
            val tTopR = Offset(cx + rx * tScale, bodyCy - ry * 0.46f * tScale)
            val tBotR = Offset(cx + rx * tScale, bodyCy + ry * 0.46f * tScale)
            val tBot = Offset(cx, bodyCy + ry * tScale)
            val tBotL = Offset(cx - rx * tScale, bodyCy + ry * 0.46f * tScale)
            val tTopL = Offset(cx - rx * tScale, bodyCy - ry * 0.46f * tScale)

            val outerHex = Path().apply {
                moveTo(vTop.x, vTop.y)
                lineTo(vTopR.x, vTopR.y)
                lineTo(vBotR.x, vBotR.y)
                lineTo(vBot.x, vBot.y)
                lineTo(vBotL.x, vBotL.y)
                lineTo(vTopL.x, vTopL.y)
                close()
            }

            // Base luminous prismatic fill
            val baseBrush = Brush.linearGradient(
                colors = if (hasRadiantHalo) {
                    listOf(Color(0xFFFFF7CC), cMid, cTop, cBot)
                } else {
                    listOf(cTop, cMid, cBot)
                },
                start = Offset(cx - rx, bodyCy - ry),
                end = Offset(cx + rx, bodyCy + ry)
            )
            drawPath(outerHex, brush = baseBrush)

            // Sculpted bevel facets around the perimeter (true cut-gem depth!)
            fun drawFacet(p1: Offset, p2: Offset, p3: Offset, p4: Offset, color: Color) {
                val f = Path().apply {
                    moveTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    lineTo(p4.x, p4.y)
                    close()
                }
                drawPath(f, color)
            }

            // Upper-left bright catch-light crown facet
            drawFacet(vTop, vTopL, tTopL, tTop, Color.White.copy(alpha = 0.42f))
            // Upper-right sunlit shoulder facet
            drawFacet(vTop, vTopR, tTopR, tTop, Color.White.copy(alpha = 0.24f))
            // Left bevel side facet
            drawFacet(vTopL, vBotL, tBotL, tTopL, Color.White.copy(alpha = 0.14f))
            // Right deeper jewel facet
            drawFacet(vTopR, vBotR, tBotR, tTopR, cRim.copy(alpha = 0.26f))
            // Lower-left shaded facet
            drawFacet(vBotL, vBot, tBot, tBotL, Color.Black.copy(alpha = 0.16f))
            // Lower-right deep gem shadow facet
            drawFacet(vBotR, vBot, tBot, tBotR, Color.Black.copy(alpha = 0.24f))

            // Glowing frosted-crystal front table face (softly lightened so Lumi's face pops!)
            val tableHex = Path().apply {
                moveTo(tTop.x, tTop.y)
                lineTo(tTopR.x, tTopR.y)
                lineTo(tBotR.x, tBotR.y)
                lineTo(tBot.x, tBot.y)
                lineTo(tBotL.x, tBotL.y)
                lineTo(tTopL.x, tTopL.y)
                close()
            }
            drawPath(
                path = tableHex,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.64f),
                        Color.White.copy(alpha = 0.44f),
                        cMid.copy(alpha = 0.18f)
                    ),
                    startY = tTop.y,
                    endY = tBot.y
                )
            )

            // Crisp white specular highlight pill along top-left gem bevel
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx - rx * 0.52f, bodyCy - ry * 0.60f),
                end = Offset(cx - rx * 0.14f, bodyCy - ry * 0.82f),
                strokeWidth = (minDim * 0.042f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )

            // Subtle jewel facet outline
            drawPath(
                path = outerHex,
                color = Color.White.copy(alpha = if (palette.isDark) 0.72f else 0.84f),
                style = Stroke(
                    width = (minDim * 0.032f).coerceIn(1.2f, 2.8f),
                    join = StrokeJoin.Round
                )
            )

            // 4. Expressive Animated Face on Lumi's Front Table!
            drawLumiFace(
                mood = effectiveMood,
                cx = cx,
                cy = bodyCy,
                rx = rx,
                ry = ry,
                minDim = minDim,
                glanceX = glanceX,
                glanceY = glanceY,
                isBlinking = isBlinking,
                sweatPhase = sweatPhase
            )

            // 5. Tiny sculpted golden crown perched jauntily on Lumi's head in VICTORY!
            if (effectiveMood == CompanionMood.VICTORY) {
                drawVictoryCrown(
                    cx = cx,
                    apexY = vTop.y,
                    minDim = minDim
                )
            }
        }
    }
}

private fun DrawScope.drawLumiFace(
    mood: CompanionMood,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    minDim: Float,
    glanceX: Float,
    glanceY: Float,
    isBlinking: Boolean,
    sweatPhase: Float
) {
    val ink = Color(0xFF1E1726)
    val cheekPink = Color(0xFFFF6B8A)
    val shiftX = glanceX * rx * 0.11f
    val shiftY = glanceY * ry * 0.09f

    val eyeSep = rx * 0.36f
    val eyeY = cy - ry * 0.04f + shiftY
    val leftEyeX = cx - eyeSep + shiftX
    val rightEyeX = cx + eyeSep + shiftX
    val eyeR = (minDim * 0.064f).coerceAtLeast(2.2f)
    val strokeW = (minDim * 0.042f).coerceAtLeast(1.7f)

    // Rosy cheeks
    val cheekAlpha = when (mood) {
        CompanionMood.HAPPY, CompanionMood.EXCITED, CompanionMood.FEVER, CompanionMood.VICTORY -> 0.56f
        CompanionMood.WORRIED -> 0.25f
        CompanionMood.GAME_OVER -> 0.22f
        CompanionMood.IDLE -> 0.38f
    }
    val cheekR = minDim * 0.062f
    drawOval(
        color = cheekPink.copy(alpha = cheekAlpha),
        topLeft = Offset(leftEyeX - cheekR * 1.15f, eyeY + eyeR * 0.95f),
        size = Size(cheekR * 1.55f, cheekR * 0.95f)
    )
    drawOval(
        color = cheekPink.copy(alpha = cheekAlpha),
        topLeft = Offset(rightEyeX - cheekR * 0.40f, eyeY + eyeR * 0.95f),
        size = Size(cheekR * 1.55f, cheekR * 0.95f)
    )

    // Eyes by emotional mood
    when (mood) {
        CompanionMood.IDLE -> {
            if (isBlinking) {
                // Cute soft closed blink curves
                for (ex in listOf(leftEyeX, rightEyeX)) {
                    val blink = Path().apply {
                        moveTo(ex - eyeR * 0.95f, eyeY)
                        quadraticTo(ex, eyeY + eyeR * 0.55f, ex + eyeR * 0.95f, eyeY)
                    }
                    drawPath(blink, ink, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                }
            } else {
                // Glossy adorable eyes with glancing sparkle highlight
                val pupilX = glanceX * eyeR * 0.26f
                val pupilY = glanceY * eyeR * 0.22f
                for (ex in listOf(leftEyeX, rightEyeX)) {
                    drawOval(
                        color = ink,
                        topLeft = Offset(ex - eyeR * 0.88f, eyeY - eyeR * 1.05f),
                        size = Size(eyeR * 1.76f, eyeR * 2.10f)
                    )
                    // Specular white catchlight dot
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.38f,
                        center = Offset(ex - eyeR * 0.26f + pupilX, eyeY - eyeR * 0.36f + pupilY)
                    )
                }
            }
            // Sweet tiny smile
            val mouthY = eyeY + eyeR * 1.45f
            val smile = Path().apply {
                moveTo(cx + shiftX - eyeR * 0.72f, mouthY)
                quadraticTo(cx + shiftX, mouthY + eyeR * 0.72f, cx + shiftX + eyeR * 0.72f, mouthY)
            }
            drawPath(smile, ink, style = Stroke(width = strokeW * 0.88f, cap = StrokeCap.Round))
        }

        CompanionMood.HAPPY, CompanionMood.VICTORY -> {
            // Joyful curved crescent smiling eyes ^ ^
            for (ex in listOf(leftEyeX, rightEyeX)) {
                val arc = Path().apply {
                    moveTo(ex - eyeR * 1.05f, eyeY + eyeR * 0.32f)
                    quadraticTo(ex, eyeY - eyeR * 1.05f, ex + eyeR * 1.05f, eyeY + eyeR * 0.32f)
                }
                drawPath(arc, ink, style = Stroke(width = strokeW * 1.05f, cap = StrokeCap.Round))
            }
            // Cheerful open rosy grin
            val mouthY = eyeY + eyeR * 1.15f
            val grin = Path().apply {
                moveTo(cx + shiftX - eyeR * 1.0f, mouthY)
                quadraticTo(cx + shiftX, mouthY + eyeR * 1.55f, cx + shiftX + eyeR * 1.0f, mouthY)
                close()
            }
            drawPath(grin, ink)
            // Tiny pink tongue glint
            drawOval(
                color = Color(0xFFFF758F),
                topLeft = Offset(cx + shiftX - eyeR * 0.45f, mouthY + eyeR * 0.42f),
                size = Size(eyeR * 0.90f, eyeR * 0.50f)
            )
        }

        CompanionMood.EXCITED -> {
            // Wide beaming sparkly anime-gem eyes
            val bigR = eyeR * 1.16f
            for (ex in listOf(leftEyeX, rightEyeX)) {
                drawCircle(ink, radius = bigR, center = Offset(ex, eyeY))
                drawCircle(Color.White, radius = bigR * 0.42f, center = Offset(ex - bigR * 0.28f, eyeY - bigR * 0.30f))
                drawCircle(Color(0xFFFFE57F), radius = bigR * 0.22f, center = Offset(ex + bigR * 0.30f, eyeY + bigR * 0.30f))
            }
            val mouthY = eyeY + eyeR * 1.25f
            val grin = Path().apply {
                moveTo(cx + shiftX - eyeR * 1.10f, mouthY)
                quadraticTo(cx + shiftX, mouthY + eyeR * 1.70f, cx + shiftX + eyeR * 1.10f, mouthY)
                close()
            }
            drawPath(grin, ink)
            drawOval(
                color = Color(0xFFFF758F),
                topLeft = Offset(cx + shiftX - eyeR * 0.50f, mouthY + eyeR * 0.50f),
                size = Size(eyeR * 1.0f, eyeR * 0.52f)
            )
        }

        CompanionMood.FEVER -> {
            // Radiant glowing golden 4-point star eyes ★ ★
            val starR = eyeR * 1.48f
            for (ex in listOf(leftEyeX, rightEyeX)) {
                val star = Path().apply {
                    val inner = starR * 0.34f
                    moveTo(ex, eyeY - starR)
                    lineTo(ex + inner, eyeY - inner)
                    lineTo(ex + starR, eyeY)
                    lineTo(ex + inner, eyeY + inner)
                    lineTo(ex, eyeY + starR)
                    lineTo(ex - inner, eyeY + inner)
                    lineTo(ex - starR, eyeY)
                    lineTo(ex - inner, eyeY - inner)
                    close()
                }
                drawPath(star, Color(0xFFFFD84D))
                drawPath(star, Color(0xFFB45309), style = Stroke(width = strokeW * 0.45f, join = StrokeJoin.Round))
                drawCircle(Color.White, radius = starR * 0.24f, center = Offset(ex, eyeY))
            }
            // Ecstatic wide grin
            val mouthY = eyeY + eyeR * 1.32f
            val grin = Path().apply {
                moveTo(cx + shiftX - eyeR * 1.15f, mouthY)
                quadraticTo(cx + shiftX, mouthY + eyeR * 1.75f, cx + shiftX + eyeR * 1.15f, mouthY)
                close()
            }
            drawPath(grin, ink)
            drawOval(
                color = Color(0xFFFF6B8A),
                topLeft = Offset(cx + shiftX - eyeR * 0.52f, mouthY + eyeR * 0.52f),
                size = Size(eyeR * 1.04f, eyeR * 0.55f)
            )
        }

        CompanionMood.WORRIED -> {
            // Wide nervous eyes + tilted worried eyebrows
            for (ex in listOf(leftEyeX, rightEyeX)) {
                drawCircle(Color.White.copy(alpha = 0.92f), radius = eyeR * 1.15f, center = Offset(ex, eyeY))
                drawCircle(ink, radius = eyeR * 0.68f, center = Offset(ex + glanceX * eyeR * 0.2f, eyeY + eyeR * 0.1f))
                drawCircle(Color.White, radius = eyeR * 0.26f, center = Offset(ex - eyeR * 0.22f, eyeY - eyeR * 0.22f))
            }
            // Worried arched brows
            drawLine(
                color = ink,
                start = Offset(leftEyeX - eyeR * 0.95f, eyeY - eyeR * 1.25f),
                end = Offset(leftEyeX + eyeR * 0.65f, eyeY - eyeR * 1.65f),
                strokeWidth = strokeW * 0.72f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = ink,
                start = Offset(rightEyeX - eyeR * 0.65f, eyeY - eyeR * 1.65f),
                end = Offset(rightEyeX + eyeR * 0.95f, eyeY - eyeR * 1.25f),
                strokeWidth = strokeW * 0.72f,
                cap = StrokeCap.Round
            )
            // Cute wobbly nervous mouth
            val my = eyeY + eyeR * 1.65f
            val wobble = Path().apply {
                moveTo(cx + shiftX - eyeR * 0.85f, my + eyeR * 0.18f)
                quadraticTo(cx + shiftX - eyeR * 0.35f, my - eyeR * 0.35f, cx + shiftX, my + eyeR * 0.12f)
                quadraticTo(cx + shiftX + eyeR * 0.35f, my + eyeR * 0.52f, cx + shiftX + eyeR * 0.85f, my - eyeR * 0.05f)
            }
            drawPath(wobble, ink, style = Stroke(width = strokeW * 0.82f, cap = StrokeCap.Round))

            // Animated translucent sky-blue sweat-drop beside Lumi's right temple
            val dropX = cx + rx * 0.62f
            val dropY = cy - ry * 0.38f + sweatPhase * ry * 0.24f
            val dropAlpha = (1f - sweatPhase * 0.55f).coerceIn(0.25f, 0.95f)
            val dropR = minDim * 0.058f
            val dropPath = Path().apply {
                moveTo(dropX, dropY - dropR * 1.45f)
                cubicTo(dropX + dropR * 0.95f, dropY + dropR * 0.2f, dropX + dropR * 0.9f, dropY + dropR * 1.1f, dropX, dropY + dropR * 1.1f)
                cubicTo(dropX - dropR * 0.9f, dropY + dropR * 1.1f, dropX - dropR * 0.95f, dropY + dropR * 0.2f, dropX, dropY - dropR * 1.45f)
                close()
            }
            drawPath(dropPath, Color(0xFF38BDF8).copy(alpha = dropAlpha))
            drawCircle(Color.White.copy(alpha = dropAlpha * 0.85f), radius = dropR * 0.26f, center = Offset(dropX - dropR * 0.22f, dropY + dropR * 0.25f))
        }

        CompanionMood.GAME_OVER -> {
            // Adorable dizzy swirl eyes @ @
            val spiralStroke = Stroke(width = strokeW * 0.72f, cap = StrokeCap.Round)
            for (ex in listOf(leftEyeX, rightEyeX)) {
                val swirl = Path()
                val turns = 1.9f
                val steps = 20
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    val theta = t * turns * 2f * PI.toFloat()
                    val r = t * eyeR * 1.12f
                    val px = ex + cos(theta) * r
                    val py = eyeY + sin(theta) * r
                    if (s == 0) swirl.moveTo(px, py) else swirl.lineTo(px, py)
                }
                drawPath(swirl, ink, style = spiralStroke)
            }
            // Tiny drowsy 'o' mouth
            drawCircle(
                color = ink,
                radius = eyeR * 0.44f,
                center = Offset(cx + shiftX, eyeY + eyeR * 1.62f),
                style = Stroke(width = strokeW * 0.75f)
            )
        }
    }
}

private fun DrawScope.drawVictoryCrown(
    cx: Float,
    apexY: Float,
    minDim: Float
) {
    val crownW = minDim * 0.34f
    val crownH = minDim * 0.20f
    val baseY = apexY + minDim * 0.045f
    val crown = Path().apply {
        moveTo(cx - crownW * 0.46f, baseY)
        lineTo(cx - crownW * 0.56f, baseY - crownH * 0.82f)
        lineTo(cx - crownW * 0.18f, baseY - crownH * 0.42f)
        lineTo(cx, baseY - crownH * 1.12f)
        lineTo(cx + crownW * 0.18f, baseY - crownH * 0.42f)
        lineTo(cx + crownW * 0.56f, baseY - crownH * 0.82f)
        lineTo(cx + crownW * 0.46f, baseY)
        close()
    }
    drawPath(
        path = crown,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF099), Color(0xFFFFC107), Color(0xFFE08E00)),
            startY = baseY - crownH * 1.12f,
            endY = baseY
        )
    )
    drawPath(
        path = crown,
        color = Color(0xFF92400E),
        style = Stroke(width = (minDim * 0.022f).coerceAtLeast(1.1f), join = StrokeJoin.Round)
    )
    // Tiny jeweled dots on the crown tips
    val gemR = (minDim * 0.026f).coerceAtLeast(1.4f)
    drawCircle(Color(0xFFFF4D6D), radius = gemR, center = Offset(cx, baseY - crownH * 0.34f))
    drawCircle(Color(0xFF2DD4BF), radius = gemR * 0.78f, center = Offset(cx - crownW * 0.26f, baseY - crownH * 0.24f))
    drawCircle(Color(0xFF2DD4BF), radius = gemR * 0.78f, center = Offset(cx + crownW * 0.26f, baseY - crownH * 0.24f))
}
