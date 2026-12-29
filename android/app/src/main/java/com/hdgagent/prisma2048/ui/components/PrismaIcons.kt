package com.hdgagent.prisma2048.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hdgagent.prisma2048.model.AchievementId
import com.hdgagent.prisma2048.model.GameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted duotone & jewel-faceted game iconography for PRISMA 2048.
 * Built with layered gradients, inner specular catch-lights, and bold silhouettes
 * so the interface communicates visually without text clutter.
 */

private fun DrawScope.drawFourPointStar(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color
) {
    if (radius <= 0.2f) return
    val p = Path().apply {
        moveTo(cx, cy - radius)
        quadraticTo(cx, cy, cx + radius, cy)
        quadraticTo(cx, cy, cx, cy + radius)
        quadraticTo(cx, cy, cx - radius, cy)
        quadraticTo(cx, cy, cx, cy - radius)
        close()
    }
    drawPath(p, color)
}

/**
 * Signature 6-facet cut crystal emblem of PRISMA 2048 with luminous inner refraction.
 */
@Composable
fun PrismLogoMark(
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val c0 = colors.getOrElse(0) { Color(0xFFFF6B4A) }
    val c1 = colors.getOrElse(1) { Color(0xFFF59E0B) }
    val c2 = colors.getOrElse(2) { Color(0xFF14B8A6) }
    val c3 = colors.getOrElse(3) { Color(0xFFF43F5E) }

    Canvas(modifier = modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Subtle warm radiant halo behind crystal
        val glowR = w * 0.56f
        if (glowR > 0.5f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = glowR
                ),
                radius = glowR,
                center = Offset(cx, cy)
            )
        }

        // Hexagonal cut gem vertices
        val top = Offset(cx, h * 0.05f)
        val topRight = Offset(w * 0.89f, h * 0.29f)
        val botRight = Offset(w * 0.89f, h * 0.71f)
        val bottom = Offset(cx, h * 0.95f)
        val botLeft = Offset(w * 0.11f, h * 0.71f)
        val topLeft = Offset(w * 0.11f, h * 0.29f)
        val crownCenter = Offset(cx, cy * 0.90f)

        // 6 sculpted facets with distinct directional lighting
        fun facet(a: Offset, b: Offset, c: Offset, brush: Brush) {
            val path = Path().apply {
                moveTo(a.x, a.y)
                lineTo(b.x, b.y)
                lineTo(c.x, c.y)
                close()
            }
            drawPath(path, brush)
        }

        facet(top, crownCenter, topLeft, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), c0), top, topLeft))
        facet(top, topRight, crownCenter, Brush.linearGradient(listOf(c1, c0), top, topRight))
        facet(topRight, botRight, crownCenter, Brush.linearGradient(listOf(c1, c2), topRight, botRight))
        facet(botRight, bottom, crownCenter, Brush.linearGradient(listOf(c2, c3), botRight, bottom))
        facet(bottom, botLeft, crownCenter, Brush.linearGradient(listOf(c3, c0), bottom, botLeft))
        facet(botLeft, topLeft, crownCenter, Brush.linearGradient(listOf(c0, c1), botLeft, topLeft))

        // Inner table polygon glint
        val table = Path().apply {
            moveTo(cx, h * 0.22f)
            lineTo(w * 0.67f, h * 0.39f)
            lineTo(cx, h * 0.67f)
            lineTo(w * 0.33f, h * 0.39f)
            close()
        }
        drawPath(
            table,
            Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.08f)),
                startY = h * 0.22f,
                endY = h * 0.67f
            )
        )

        // Crisp bevel contour & ridge catch-lights
        val outline = Path().apply {
            moveTo(top.x, top.y)
            lineTo(topRight.x, topRight.y)
            lineTo(botRight.x, botRight.y)
            lineTo(bottom.x, bottom.y)
            lineTo(botLeft.x, botLeft.y)
            lineTo(topLeft.x, topLeft.y)
            close()
        }
        drawPath(
            outline,
            color = Color.White.copy(alpha = 0.62f),
            style = Stroke(width = w * 0.045f, join = StrokeJoin.Round)
        )
        drawLine(Color.White.copy(alpha = 0.55f), top, crownCenter, strokeWidth = w * 0.035f)
        drawLine(Color.White.copy(alpha = 0.35f), topLeft, crownCenter, strokeWidth = w * 0.03f)
        drawLine(Color.White.copy(alpha = 0.42f), topRight, crownCenter, strokeWidth = w * 0.03f)

        // Crisp star glint on upper-left facet
        drawFourPointStar(w * 0.38f, h * 0.31f, w * 0.11f, Color.White.copy(alpha = 0.95f))
    }
}

/**
 * Faceted hexagonal Prism Energy crystal — the recognizable currency icon for Prism skills.
 */
@Composable
fun IconPrismGem(
    tint: Color,
    modifier: Modifier = Modifier,
    highlight: Color = Color.White
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f

        val top = Offset(cx, h * 0.06f)
        val rightTop = Offset(w * 0.86f, h * 0.34f)
        val rightBot = Offset(w * 0.78f, h * 0.74f)
        val bottom = Offset(cx, h * 0.95f)
        val leftBot = Offset(w * 0.22f, h * 0.74f)
        val leftTop = Offset(w * 0.14f, h * 0.34f)
        val core = Offset(cx, h * 0.46f)

        val body = Path().apply {
            moveTo(top.x, top.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightBot.x, rightBot.y)
            lineTo(bottom.x, bottom.y)
            lineTo(leftBot.x, leftBot.y)
            lineTo(leftTop.x, leftTop.y)
            close()
        }
        drawPath(
            body,
            Brush.linearGradient(
                colors = listOf(highlight.copy(alpha = 0.35f), tint, tint.copy(alpha = 0.78f)),
                start = top,
                end = bottom
            )
        )
        // Bright upper-left crystal facet
        val topLeftFacet = Path().apply {
            moveTo(top.x, top.y)
            lineTo(core.x, core.y)
            lineTo(leftTop.x, leftTop.y)
            close()
        }
        drawPath(topLeftFacet, highlight.copy(alpha = 0.46f))

        // Deeper lower-right shade facet
        val botRightFacet = Path().apply {
            moveTo(core.x, core.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightBot.x, rightBot.y)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(botRightFacet, Color.Black.copy(alpha = 0.16f))

        // Crisp luminous outline & glint
        drawPath(body, highlight.copy(alpha = 0.55f), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
        drawFourPointStar(w * 0.38f, h * 0.30f, w * 0.12f, highlight.copy(alpha = 0.92f))
    }
}

/**
 * Sculpted golden crown icon for Best Score (replaces text labels with instant recognition).
 */
@Composable
fun IconCrown(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val crown = Path().apply {
            moveTo(w * 0.12f, h * 0.76f)
            lineTo(w * 0.08f, h * 0.32f)
            lineTo(w * 0.34f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.66f, h * 0.52f)
            lineTo(w * 0.92f, h * 0.32f)
            lineTo(w * 0.88f, h * 0.76f)
            close()
        }
        drawPath(
            crown,
            Brush.verticalGradient(
                colors = listOf(tint, tint.copy(alpha = 0.76f)),
                startY = h * 0.18f,
                endY = h * 0.80f
            )
        )
        // Crown rim highlight & base bar
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.80f),
            size = Size(w * 0.72f, h * 0.12f),
            cornerRadius = CornerRadius(h * 0.06f)
        )
        // Center jewel glint
        drawCircle(Color.White.copy(alpha = 0.88f), radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.60f))
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.15f))
    }
}

/**
 * Tactile 2x2 glazed ceramic mini-tiles icon for Modes.
 */
@Composable
fun IconModes(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.13f
        val cell = (size.width - gap * 3f) / 2f
        val cr = CornerRadius(cell * 0.30f)

        val positions = listOf(
            Offset(gap, gap) to 1f,
            Offset(gap * 2 + cell, gap) to 0.55f,
            Offset(gap, gap * 2 + cell) to 0.55f,
            Offset(gap * 2 + cell, gap * 2 + cell) to 0.92f
        )
        for ((pos, alpha) in positions) {
            drawRoundRect(
                color = tint.copy(alpha = alpha),
                topLeft = pos,
                size = Size(cell, cell),
                cornerRadius = cr
            )
            // Specular micro-sheen
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f * alpha),
                topLeft = Offset(pos.x + cell * 0.12f, pos.y + cell * 0.10f),
                size = Size(cell * 0.76f, cell * 0.28f),
                cornerRadius = CornerRadius(cell * 0.14f)
            )
        }
    }
}

/**
 * 3 fanned jewel color swatches for the Theme Studio — full of vibrant identity.
 */
@Composable
fun IconPalette(
    tint: Color,
    modifier: Modifier = Modifier,
    accent: Color = tint,
    tertiary: Color = tint.copy(alpha = 0.55f)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cardW = w * 0.42f
        val cardH = h * 0.62f
        val cr = CornerRadius(cardW * 0.34f)
        val pivot = Offset(w * 0.50f, h * 0.78f)

        // Left fanned swatch
        rotate(degrees = -26f, pivot = pivot) {
            drawRoundRect(
                color = tertiary,
                topLeft = Offset(w * 0.29f, h * 0.18f),
                size = Size(cardW, cardH),
                cornerRadius = cr
            )
        }
        // Right fanned swatch
        rotate(degrees = 26f, pivot = pivot) {
            drawRoundRect(
                color = tint.copy(alpha = 0.78f),
                topLeft = Offset(w * 0.29f, h * 0.18f),
                size = Size(cardW, cardH),
                cornerRadius = cr
            )
        }
        // Center hero jewel swatch
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(accent, accent.copy(alpha = 0.80f)),
                startY = h * 0.12f,
                endY = h * 0.78f
            ),
            topLeft = Offset(w * 0.29f, h * 0.14f),
            size = Size(cardW, cardH),
            cornerRadius = cr
        )
        // Specular catch highlight & brass pin
        drawRoundRect(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(w * 0.33f, h * 0.18f),
            size = Size(cardW * 0.80f, cardH * 0.22f),
            cornerRadius = CornerRadius(cardW * 0.18f)
        )
        drawCircle(Color.White.copy(alpha = 0.92f), radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.64f))
    }
}

/**
 * Solid sculpted golden chalice Trophy icon with specular gleam & sparkle star.
 */
@Composable
fun IconTrophy(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Handles behind cup
        val leftHandle = Path().apply {
            moveTo(w * 0.28f, h * 0.24f)
            cubicTo(w * 0.07f, h * 0.24f, w * 0.09f, h * 0.52f, w * 0.32f, h * 0.50f)
        }
        drawPath(leftHandle, tint.copy(alpha = 0.85f), style = stroke)

        val rightHandle = Path().apply {
            moveTo(w * 0.72f, h * 0.24f)
            cubicTo(w * 0.93f, h * 0.24f, w * 0.91f, h * 0.52f, w * 0.68f, h * 0.50f)
        }
        drawPath(rightHandle, tint.copy(alpha = 0.85f), style = stroke)

        // Solid sculpted cup body
        val cup = Path().apply {
            moveTo(w * 0.24f, h * 0.15f)
            lineTo(w * 0.76f, h * 0.15f)
            lineTo(w * 0.71f, h * 0.48f)
            cubicTo(w * 0.68f, h * 0.64f, w * 0.32f, h * 0.64f, w * 0.29f, h * 0.48f)
            close()
        }
        drawPath(
            cup,
            Brush.verticalGradient(
                colors = listOf(tint, tint.copy(alpha = 0.80f)),
                startY = h * 0.15f,
                endY = h * 0.65f
            )
        )

        // Curved white metallic gleam on left side of cup
        val gleam = Path().apply {
            moveTo(w * 0.33f, h * 0.22f)
            lineTo(w * 0.41f, h * 0.22f)
            lineTo(w * 0.39f, h * 0.47f)
            lineTo(w * 0.33f, h * 0.45f)
            close()
        }
        drawPath(gleam, Color.White.copy(alpha = 0.45f))

        // Stem & sculpted pedestal
        drawRoundRect(
            color = tint.copy(alpha = 0.90f),
            topLeft = Offset(w * 0.44f, h * 0.58f),
            size = Size(w * 0.12f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.27f, h * 0.75f),
            size = Size(w * 0.46f, h * 0.13f),
            cornerRadius = CornerRadius(h * 0.06f)
        )

        // Tiny celebration glint on upper-right rim
        drawFourPointStar(w * 0.75f, h * 0.17f, w * 0.11f, Color.White.copy(alpha = 0.92f))
    }
}

/**
 * Duotone sculpted equalizer/sliders control icon for Settings (sleeker & more studio than a raw gear).
 */
@Composable
fun IconSettings(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val trackH = h * 0.105f
        val knobR = h * 0.13f

        fun sliderRow(y: Float, knobX: Float) {
            drawLine(
                color = tint.copy(alpha = 0.35f),
                start = Offset(w * 0.14f, y),
                end = Offset(w * 0.86f, y),
                strokeWidth = trackH,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.14f, y),
                end = Offset(knobX, y),
                strokeWidth = trackH,
                cap = StrokeCap.Round
            )
            drawCircle(tint, radius = knobR, center = Offset(knobX, y))
            drawCircle(Color.White.copy(alpha = 0.65f), radius = knobR * 0.42f, center = Offset(knobX, y))
        }

        sliderRow(h * 0.26f, w * 0.66f)
        sliderRow(h * 0.50f, w * 0.34f)
        sliderRow(h * 0.74f, w * 0.58f)
    }
}

/**
 * Sculpted magical time-rewind ribbon arrow with trailing chrono sparks for Undo.
 */
@Composable
fun IconUndo(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.13f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Soft glowing trail echo behind arc
        val arc = Path().apply {
            moveTo(w * 0.26f, h * 0.37f)
            lineTo(w * 0.56f, h * 0.37f)
            cubicTo(w * 0.88f, h * 0.37f, w * 0.88f, h * 0.79f, w * 0.55f, h * 0.79f)
            lineTo(w * 0.38f, h * 0.79f)
        }
        drawPath(arc, tint.copy(alpha = 0.22f), style = Stroke(width = sw * 1.7f, cap = StrokeCap.Round))
        drawPath(arc, tint, style = stroke)

        // Bold filled arrowhead pointing left
        val head = Path().apply {
            moveTo(w * 0.12f, h * 0.37f)
            lineTo(w * 0.39f, h * 0.17f)
            lineTo(w * 0.39f, h * 0.57f)
            close()
        }
        drawPath(head, tint)

        // Trailing time spark dots
        drawCircle(tint.copy(alpha = 0.65f), radius = w * 0.055f, center = Offset(w * 0.23f, h * 0.79f))
        drawCircle(tint.copy(alpha = 0.35f), radius = w * 0.038f, center = Offset(w * 0.13f, h * 0.74f))
    }
}

/**
 * Twin orbital teleport arcs around a central prism diamond for Swap power-up.
 */
@Composable
fun IconSwap(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.115f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Upper curved teleport arc -> right
        val topArc = Path().apply {
            moveTo(w * 0.18f, h * 0.42f)
            cubicTo(w * 0.26f, h * 0.14f, w * 0.66f, h * 0.14f, w * 0.78f, h * 0.34f)
        }
        drawPath(topArc, tint, style = stroke)
        val topHead = Path().apply {
            moveTo(w * 0.86f, h * 0.40f)
            lineTo(w * 0.63f, h * 0.37f)
            lineTo(w * 0.78f, h * 0.17f)
            close()
        }
        drawPath(topHead, tint)

        // Lower curved teleport arc -> left
        val botArc = Path().apply {
            moveTo(w * 0.82f, h * 0.58f)
            cubicTo(w * 0.74f, h * 0.86f, w * 0.34f, h * 0.86f, w * 0.22f, h * 0.66f)
        }
        drawPath(botArc, tint.copy(alpha = 0.82f), style = stroke)
        val botHead = Path().apply {
            moveTo(w * 0.14f, h * 0.60f)
            lineTo(w * 0.37f, h * 0.63f)
            lineTo(w * 0.22f, h * 0.83f)
            close()
        }
        drawPath(botHead, tint.copy(alpha = 0.82f))

        // Central teleport prism sparkle
        drawFourPointStar(w * 0.50f, h * 0.50f, w * 0.15f, tint)
    }
}

/**
 * Layered duotone crystalline lightning bolt with spark flecks for Zap-2s power-up.
 */
@Composable
fun IconZap(
    tint: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bolt = Path().apply {
            moveTo(w * 0.60f, h * 0.06f)
            lineTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.48f, h * 0.54f)
            lineTo(w * 0.38f, h * 0.94f)
            lineTo(w * 0.84f, h * 0.44f)
            lineTo(w * 0.54f, h * 0.44f)
            close()
        }
        if (filled) {
            drawPath(
                bolt,
                Brush.linearGradient(
                    colors = listOf(tint, tint.copy(alpha = 0.78f)),
                    start = Offset(w * 0.5f, 0f),
                    end = Offset(w * 0.5f, h)
                )
            )
            // Inner bright specular highlight slice
            val core = Path().apply {
                moveTo(w * 0.55f, h * 0.17f)
                lineTo(w * 0.32f, h * 0.49f)
                lineTo(w * 0.49f, h * 0.49f)
                close()
            }
            drawPath(core, Color.White.copy(alpha = 0.45f))
            // Crisp energy spark dots
            drawFourPointStar(w * 0.82f, h * 0.20f, w * 0.09f, tint.copy(alpha = 0.85f))
            drawCircle(tint.copy(alpha = 0.60f), radius = w * 0.042f, center = Offset(w * 0.18f, h * 0.78f))
        } else {
            drawPath(bolt, tint, style = Stroke(width = w * 0.095f, join = StrokeJoin.Round))
        }
    }
}

/**
 * Bold sculpted circular restart icon with inner center dot.
 */
@Composable
fun IconRefresh(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.125f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(w * 0.17f, h * 0.17f),
            size = Size(w * 0.66f, h * 0.66f),
            style = stroke
        )
        val head = Path().apply {
            moveTo(w * 0.83f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.11f)
            lineTo(w * 0.56f, h * 0.30f)
            close()
        }
        drawPath(head, tint)
        drawCircle(tint.copy(alpha = 0.32f), radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

/**
 * Layered duotone ember flame for Fever mode.
 */
@Composable
fun IconFlame(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(w * 0.52f, h * 0.06f)
            cubicTo(w * 0.82f, h * 0.32f, w * 0.88f, h * 0.58f, w * 0.76f, h * 0.78f)
            cubicTo(w * 0.67f, h * 0.94f, w * 0.33f, h * 0.95f, w * 0.24f, h * 0.78f)
            cubicTo(w * 0.14f, h * 0.58f, w * 0.26f, h * 0.40f, w * 0.38f, h * 0.34f)
            cubicTo(w * 0.34f, h * 0.47f, w * 0.43f, h * 0.52f, w * 0.48f, h * 0.43f)
            cubicTo(w * 0.54f, h * 0.31f, w * 0.50f, h * 0.17f, w * 0.52f, h * 0.06f)
            close()
        }
        drawPath(outer, tint)

        // Bright inner ember core
        val inner = Path().apply {
            moveTo(w * 0.52f, h * 0.45f)
            cubicTo(w * 0.66f, h * 0.58f, w * 0.66f, h * 0.78f, w * 0.50f, h * 0.84f)
            cubicTo(w * 0.36f, h * 0.78f, w * 0.38f, h * 0.60f, w * 0.52f, h * 0.45f)
            close()
        }
        drawPath(inner, Color.White.copy(alpha = 0.52f))
    }
}

/**
 * Crystalline 6-point ice star with faceted core for Frost mode.
 */
@Composable
fun IconSnowflake(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.43f
        val sw = size.minDimension * 0.095f

        // Soft crystalline hexagon core
        val corePath = Path().apply {
            val cr = r * 0.34f
            for (i in 0 until 6) {
                val a = i * (PI / 3.0)
                val px = cx + cr * cos(a).toFloat()
                val py = cy + cr * sin(a).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(corePath, tint.copy(alpha = 0.32f))

        for (i in 0 until 6) {
            val angle = i * (PI / 3.0)
            val dx = cos(angle).toFloat()
            val dy = sin(angle).toFloat()
            val end = Offset(cx + r * dx, cy + r * dy)
            drawLine(tint, Offset(cx, cy), end, strokeWidth = sw, cap = StrokeCap.Round)
            val mid = Offset(cx + r * 0.62f * dx, cy + r * 0.62f * dy)
            val a1 = angle + PI / 4.0
            val a2 = angle - PI / 4.0
            val twig = r * 0.27f
            drawLine(tint, mid, Offset(mid.x + twig * cos(a1).toFloat(), mid.y + twig * sin(a1).toFloat()), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
            drawLine(tint, mid, Offset(mid.x + twig * cos(a2).toFloat(), mid.y + twig * sin(a2).toFloat()), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
        }
        drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.14f, center = Offset(cx, cy))
    }
}

/**
 * Duotone chronograph icon with active sweep wedge for Blitz mode.
 */
@Composable
fun IconTimer(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.10f
        val center = Offset(w * 0.50f, h * 0.57f)
        val r = w * 0.35f

        // Top crown button
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.37f, h * 0.08f),
            size = Size(w * 0.26f, h * 0.10f),
            cornerRadius = CornerRadius(h * 0.05f)
        )
        // Soft filled dial face + energized quadrant wedge
        drawCircle(tint.copy(alpha = 0.16f), radius = r, center = center)
        drawArc(
            color = tint.copy(alpha = 0.36f),
            startAngle = -90f,
            sweepAngle = 110f,
            useCenter = true,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f)
        )
        drawCircle(tint, radius = r, center = center, style = Stroke(sw))
        // Crisp hands
        drawLine(tint, center, Offset(center.x, center.y - r * 0.62f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, center, Offset(center.x + r * 0.48f, center.y + r * 0.12f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.065f, center = center)
    }
}

/**
 * Sculpted Daily Challenge emblem with top banner and central star.
 */
@Composable
fun IconCalendar(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.09f

        // Soft tinted body + solid header strip
        drawRoundRect(
            color = tint.copy(alpha = 0.16f),
            topLeft = Offset(w * 0.14f, h * 0.23f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.16f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.23f),
            size = Size(w * 0.72f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.23f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.16f),
            style = Stroke(sw)
        )
        drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.30f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.30f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)

        // Central daily challenge star
        drawFourPointStar(w * 0.50f, h * 0.65f, w * 0.16f, tint)
    }
}

@Composable
fun IconSparkles(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawFourPointStar(w * 0.46f, h * 0.52f, w * 0.38f, tint)
        drawFourPointStar(w * 0.46f, h * 0.52f, w * 0.17f, Color.White.copy(alpha = 0.55f))
        drawFourPointStar(w * 0.80f, h * 0.22f, w * 0.16f, tint.copy(alpha = 0.85f))
        drawFourPointStar(w * 0.80f, h * 0.78f, w * 0.12f, tint.copy(alpha = 0.65f))
    }
}

@Composable
fun IconCheck(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.53f)
            lineTo(w * 0.42f, h * 0.75f)
            lineTo(w * 0.82f, h * 0.27f)
        }
        drawPath(p, tint, style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconClose(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.125f
        drawLine(tint, Offset(w * 0.25f, h * 0.25f), Offset(w * 0.75f, h * 0.75f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.75f, h * 0.25f), Offset(w * 0.25f, h * 0.75f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun IconLock(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.105f
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.30f, h * 0.14f),
            size = Size(w * 0.40f, h * 0.38f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.21f, h * 0.44f),
            size = Size(w * 0.58f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.21f, h * 0.44f),
            size = Size(w * 0.58f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.14f),
            style = Stroke(sw)
        )
        drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.66f))
    }
}

@Composable
fun IconGridSize(
    gridCount: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val n = gridCount.coerceIn(2, 4)
        val gap = size.width * 0.09f
        val cell = (size.width - gap * (n + 1)) / n
        val cr = CornerRadius(cell * 0.28f)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val alpha = when {
                    r == n - 1 && c == n - 1 -> 1f
                    (r + c) % 2 == 0 -> 0.82f
                    else -> 0.42f
                }
                val left = gap + c * (cell + gap)
                val top = gap + r * (cell + gap)
                drawRoundRect(
                    color = tint.copy(alpha = alpha),
                    topLeft = Offset(left, top),
                    size = Size(cell, cell),
                    cornerRadius = cr
                )
            }
        }
    }
}

@Composable
fun GameModeIcon(
    mode: GameMode,
    tint: Color,
    size: Dp = 20.dp
) {
    val mod = Modifier.size(size)
    when (mode) {
        GameMode.PRISMA -> IconPrismGem(tint = tint, modifier = mod)
        GameMode.CLASSIC -> IconGridSize(gridCount = 2, tint = tint, modifier = mod)
        GameMode.DAILY -> IconCalendar(tint = tint, modifier = mod)
        GameMode.BLITZ -> IconTimer(tint = tint, modifier = mod)
        GameMode.FROST -> IconSnowflake(tint = tint, modifier = mod)
        GameMode.MINI_3X3 -> IconGridSize(gridCount = 3, tint = tint, modifier = mod)
        GameMode.MEGA_5X5 -> IconGridSize(gridCount = 4, tint = tint, modifier = mod)
    }
}

/**
 * Duotone ceramic speaker cone with radiating acoustic wave arcs for Audio settings.
 */
@Composable
fun IconSound(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = w * 0.095f

        val cone = Path().apply {
            moveTo(w * 0.14f, h * 0.39f)
            lineTo(w * 0.32f, h * 0.39f)
            lineTo(w * 0.54f, h * 0.20f)
            lineTo(w * 0.54f, h * 0.80f)
            lineTo(w * 0.32f, h * 0.61f)
            lineTo(w * 0.14f, h * 0.61f)
            close()
        }
        drawPath(cone, tint)
        // Upper warm specular gleam on speaker cabinet
        drawRoundRect(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(w * 0.17f, h * 0.42f),
            size = Size(w * 0.13f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f)
        )

        // Inner & outer acoustic arcs
        drawArc(
            color = tint.copy(alpha = 0.88f),
            startAngle = -42f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.29f),
            size = Size(w * 0.30f, h * 0.42f),
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )
        drawArc(
            color = tint.copy(alpha = 0.52f),
            startAngle = -48f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = Offset(w * 0.48f, h * 0.16f),
            size = Size(w * 0.42f, h * 0.68f),
            style = Stroke(width = sw * 0.9f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Tactile sculpted haptic pulse icon: rounded ceramic tile with kinetic vibration waves.
 */
@Composable
fun IconHaptics(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = w * 0.09f

        // Center tactile ceramic block
        drawRoundRect(
            color = tint.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.31f, h * 0.18f),
            size = Size(w * 0.38f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.12f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.31f, h * 0.18f),
            size = Size(w * 0.38f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = Stroke(width = sw)
        )
        // Tactile inner prism dot
        drawCircle(tint, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.50f))

        // Left & right kinetic pulse brackets
        val leftWave = Path().apply {
            moveTo(w * 0.21f, h * 0.30f)
            quadraticTo(w * 0.10f, h * 0.50f, w * 0.21f, h * 0.70f)
        }
        val leftOuter = Path().apply {
            moveTo(w * 0.12f, h * 0.37f)
            quadraticTo(w * 0.04f, h * 0.50f, w * 0.12f, h * 0.63f)
        }
        val rightWave = Path().apply {
            moveTo(w * 0.79f, h * 0.30f)
            quadraticTo(w * 0.90f, h * 0.50f, w * 0.79f, h * 0.70f)
        }
        val rightOuter = Path().apply {
            moveTo(w * 0.88f, h * 0.37f)
            quadraticTo(w * 0.96f, h * 0.50f, w * 0.88f, h * 0.63f)
        }
        drawPath(leftWave, tint, style = Stroke(sw, cap = StrokeCap.Round))
        drawPath(leftOuter, tint.copy(alpha = 0.5f), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
        drawPath(rightWave, tint, style = Stroke(sw, cap = StrokeCap.Round))
        drawPath(rightOuter, tint.copy(alpha = 0.5f), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
    }
}

/**
 * Graceful botanical feather emblem representing calm / reduced motion mode.
 */
@Composable
fun IconMotion(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = w * 0.09f

        // Graceful curved feather vane
        val feather = Path().apply {
            moveTo(w * 0.82f, h * 0.14f)
            cubicTo(w * 0.44f, h * 0.14f, w * 0.22f, h * 0.38f, w * 0.24f, h * 0.72f)
            cubicTo(w * 0.56f, h * 0.76f, w * 0.84f, h * 0.50f, w * 0.82f, h * 0.14f)
            close()
        }
        drawPath(feather, tint.copy(alpha = 0.28f))
        drawPath(feather, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Sweeping quill rachis from tip to handle
        val quill = Path().apply {
            moveTo(w * 0.15f, h * 0.86f)
            quadraticTo(w * 0.46f, h * 0.52f, w * 0.74f, h * 0.22f)
        }
        drawPath(quill, tint, style = Stroke(sw, cap = StrokeCap.Round))

        // Gentle feather barb highlights
        drawLine(
            color = tint.copy(alpha = 0.65f),
            start = Offset(w * 0.42f, h * 0.56f),
            end = Offset(w * 0.62f, h * 0.52f),
            strokeWidth = sw * 0.7f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint.copy(alpha = 0.65f),
            start = Offset(w * 0.53f, h * 0.44f),
            end = Offset(w * 0.70f, h * 0.40f),
            strokeWidth = sw * 0.7f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Clean sculpted meridian globe icon for bilingual language selector.
 */
@Composable
fun IconGlobe(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = size.minDimension * 0.39f
        val sw = size.minDimension * 0.085f

        drawCircle(tint.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(sw))
        drawOval(
            color = tint,
            topLeft = Offset(cx - r * 0.48f, cy - r),
            size = Size(r * 0.96f, r * 2f),
            style = Stroke(sw * 0.85f)
        )
        drawLine(tint, Offset(cx - r * 0.94f, cy - r * 0.32f), Offset(cx + r * 0.94f, cy - r * 0.32f), strokeWidth = sw * 0.8f)
        drawLine(tint, Offset(cx - r * 0.94f, cy + r * 0.32f), Offset(cx + r * 0.94f, cy + r * 0.32f), strokeWidth = sw * 0.8f)
    }
}

/**
 * 18 unique sculpted vector emblems for every PRISMA 2048 achievement medal.
 * Designed to gleam inside enameled medallions and remain crisp even in locked silhouettes.
 */
@Composable
fun AchievementMedalIcon(
    id: AchievementId,
    tint: Color,
    modifier: Modifier = Modifier
) {
    when (id) {
        AchievementId.FIRST_SPARK -> IconSparkles(tint = tint, modifier = modifier)
        AchievementId.LEGEND_2048 -> IconCrown(tint = tint, modifier = modifier)
        AchievementId.FEVER_FIRST -> IconFlame(tint = tint, modifier = modifier)
        AchievementId.TACTICAL_SWAP -> IconSwap(tint = tint, modifier = modifier)
        AchievementId.ZAP_CLEANER -> IconZap(tint = tint, filled = true, modifier = modifier)
        AchievementId.DAILY_HERO -> IconCalendar(tint = tint, modifier = modifier)
        AchievementId.REACH_128 -> MedalSunburst(tint = tint, modifier = modifier)
        AchievementId.REACH_512 -> MedalSolarLotus(tint = tint, modifier = modifier)
        AchievementId.REACH_1024 -> MedalCrescentOrb(tint = tint, modifier = modifier)
        AchievementId.BEYOND_4096 -> MedalPrismInfinity(tint = tint, modifier = modifier)
        AchievementId.TRANSCEND_8192 -> MedalSupernova(tint = tint, modifier = modifier)
        AchievementId.COMBO_3 -> MedalTripletSteps(tint = tint, modifier = modifier)
        AchievementId.COMBO_5 -> MedalTempoWave(tint = tint, modifier = modifier)
        AchievementId.COMBO_8 -> MedalSymphony(tint = tint, modifier = modifier)
        AchievementId.FEVER_MASTER -> MedalCrownedFlame(tint = tint, modifier = modifier)
        AchievementId.TRIPLE_FUSION -> MedalTripleGems(tint = tint, modifier = modifier)
        AchievementId.BLITZ_SCORER -> MedalWingedClock(tint = tint, modifier = modifier)
        AchievementId.WORLD_EXPLORER -> MedalCompassRose(tint = tint, modifier = modifier)
    }
}

@Composable
private fun MedalSunburst(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val coreR = size.minDimension * 0.23f
        val rayIn = size.minDimension * 0.31f
        val rayOut = size.minDimension * 0.44f
        val sw = size.minDimension * 0.095f

        drawCircle(tint, radius = coreR, center = Offset(cx, cy))
        drawCircle(Color.White.copy(alpha = 0.42f), radius = coreR * 0.46f, center = Offset(cx - coreR * 0.22f, cy - coreR * 0.22f))
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            val outer = if (i % 2 == 0) rayOut else rayOut * 0.90f
            drawLine(
                color = tint,
                start = Offset(cx + rayIn * dx, cy + rayIn * dy),
                end = Offset(cx + outer * dx, cy + outer * dy),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MedalSolarLotus(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f

        // Center tall petal
        val centerPetal = Path().apply {
            moveTo(cx, h * 0.12f)
            cubicTo(w * 0.72f, h * 0.36f, w * 0.68f, h * 0.68f, cx, h * 0.84f)
            cubicTo(w * 0.32f, h * 0.68f, w * 0.28f, h * 0.36f, cx, h * 0.12f)
            close()
        }
        // Side petals
        val leftPetal = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            cubicTo(w * 0.36f, h * 0.42f, w * 0.46f, h * 0.66f, cx, h * 0.84f)
            cubicTo(w * 0.24f, h * 0.82f, w * 0.12f, h * 0.60f, w * 0.14f, h * 0.38f)
            close()
        }
        val rightPetal = Path().apply {
            moveTo(w * 0.86f, h * 0.38f)
            cubicTo(w * 0.64f, h * 0.42f, w * 0.54f, h * 0.66f, cx, h * 0.84f)
            cubicTo(w * 0.76f, h * 0.82f, w * 0.88f, h * 0.60f, w * 0.86f, h * 0.38f)
            close()
        }
        drawPath(leftPetal, tint.copy(alpha = 0.72f))
        drawPath(rightPetal, tint.copy(alpha = 0.72f))
        drawPath(centerPetal, tint)
        drawFourPointStar(cx, h * 0.50f, w * 0.13f, Color.White.copy(alpha = 0.75f))
    }
}

@Composable
private fun MedalCrescentOrb(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = size.minDimension * 0.09f

        // Sculpted crescent moon
        val crescent = Path().apply {
            moveTo(w * 0.58f, h * 0.16f)
            cubicTo(w * 0.22f, h * 0.18f, w * 0.14f, h * 0.56f, w * 0.34f, h * 0.76f)
            cubicTo(w * 0.50f, h * 0.90f, w * 0.76f, h * 0.84f, w * 0.84f, h * 0.64f)
            cubicTo(w * 0.62f, h * 0.72f, w * 0.40f, h * 0.56f, w * 0.46f, h * 0.32f)
            cubicTo(w * 0.49f, h * 0.24f, w * 0.53f, h * 0.19f, w * 0.58f, h * 0.16f)
            close()
        }
        drawPath(crescent, tint)
        drawFourPointStar(w * 0.72f, h * 0.31f, w * 0.17f, tint)
        drawCircle(tint.copy(alpha = 0.65f), radius = sw * 0.55f, center = Offset(w * 0.84f, h * 0.48f))
    }
}

@Composable
private fun MedalPrismInfinity(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = size.minDimension * 0.105f

        val loop = Path().apply {
            moveTo(w * 0.50f, h * 0.50f)
            cubicTo(w * 0.34f, h * 0.24f, w * 0.10f, h * 0.28f, w * 0.12f, h * 0.50f)
            cubicTo(w * 0.10f, h * 0.72f, w * 0.34f, h * 0.76f, w * 0.50f, h * 0.50f)
            cubicTo(w * 0.66f, h * 0.24f, w * 0.90f, h * 0.28f, w * 0.88f, h * 0.50f)
            cubicTo(w * 0.90f, h * 0.72f, w * 0.66f, h * 0.76f, w * 0.50f, h * 0.50f)
        }
        drawPath(loop, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawFourPointStar(w * 0.50f, h * 0.50f, w * 0.16f, tint)
        drawCircle(Color.White.copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.50f))
    }
}

@Composable
private fun MedalSupernova(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val sw = size.minDimension * 0.07f

        // Orbital rings
        rotate(degrees = 28f, pivot = Offset(cx, cy)) {
            drawOval(
                color = tint.copy(alpha = 0.58f),
                topLeft = Offset(w * 0.10f, h * 0.32f),
                size = Size(w * 0.80f, h * 0.36f),
                style = Stroke(sw)
            )
        }
        rotate(degrees = -28f, pivot = Offset(cx, cy)) {
            drawOval(
                color = tint.copy(alpha = 0.58f),
                topLeft = Offset(w * 0.10f, h * 0.32f),
                size = Size(w * 0.80f, h * 0.36f),
                style = Stroke(sw)
            )
        }
        // Central 4-point supernova burst
        drawFourPointStar(cx, cy, size.minDimension * 0.38f, tint)
        drawCircle(Color.White.copy(alpha = 0.80f), radius = size.minDimension * 0.10f, center = Offset(cx, cy))
    }
}

@Composable
private fun MedalTripletSteps(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val barW = w * 0.19f
        val cr = CornerRadius(barW * 0.45f)

        drawRoundRect(tint.copy(alpha = 0.58f), Offset(w * 0.14f, h * 0.56f), Size(barW, h * 0.28f), cr)
        drawRoundRect(tint.copy(alpha = 0.80f), Offset(w * 0.405f, h * 0.38f), Size(barW, h * 0.46f), cr)
        drawRoundRect(tint, Offset(w * 0.67f, h * 0.18f), Size(barW, h * 0.66f), cr)
        drawFourPointStar(w * 0.24f, h * 0.26f, w * 0.12f, tint)
    }
}

@Composable
private fun MedalTempoWave(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = size.minDimension * 0.11f

        val wave = Path().apply {
            moveTo(w * 0.12f, h * 0.68f)
            lineTo(w * 0.36f, h * 0.44f)
            lineTo(w * 0.56f, h * 0.58f)
            lineTo(w * 0.84f, h * 0.24f)
        }
        drawPath(wave, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val tip = Path().apply {
            moveTo(w * 0.88f, h * 0.18f)
            lineTo(w * 0.67f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.39f)
            close()
        }
        drawPath(tip, tint)
        drawCircle(tint.copy(alpha = 0.72f), radius = w * 0.08f, center = Offset(w * 0.36f, h * 0.44f))
        drawCircle(tint.copy(alpha = 0.72f), radius = w * 0.08f, center = Offset(w * 0.56f, h * 0.58f))
    }
}

@Composable
private fun MedalSymphony(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = size.minDimension * 0.10f

        // Twin beamed musical eighth notes + spark
        val beam = Path().apply {
            moveTo(w * 0.36f, h * 0.66f)
            lineTo(w * 0.36f, h * 0.26f)
            lineTo(w * 0.76f, h * 0.18f)
            lineTo(w * 0.76f, h * 0.58f)
        }
        drawPath(beam, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawOval(tint, Offset(w * 0.18f, h * 0.59f), Size(w * 0.23f, h * 0.18f))
        drawOval(tint, Offset(w * 0.58f, h * 0.51f), Size(w * 0.23f, h * 0.18f))
        drawFourPointStar(w * 0.24f, h * 0.26f, w * 0.11f, tint.copy(alpha = 0.85f))
    }
}

@Composable
private fun MedalCrownedFlame(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Mini royal crown perched above flame
        val crown = Path().apply {
            moveTo(w * 0.30f, h * 0.28f)
            lineTo(w * 0.26f, h * 0.12f)
            lineTo(w * 0.42f, h * 0.20f)
            lineTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.58f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.12f)
            lineTo(w * 0.70f, h * 0.28f)
            close()
        }
        drawPath(crown, tint)

        // Blazing lower flame
        val flame = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.78f, h * 0.48f, w * 0.84f, h * 0.72f, w * 0.70f, h * 0.86f)
            cubicTo(w * 0.58f, h * 0.94f, w * 0.42f, h * 0.94f, w * 0.30f, h * 0.86f)
            cubicTo(w * 0.16f, h * 0.72f, w * 0.24f, h * 0.48f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(flame, tint)
        val core = Path().apply {
            moveTo(w * 0.50f, h * 0.54f)
            cubicTo(w * 0.62f, h * 0.64f, w * 0.62f, h * 0.80f, w * 0.50f, h * 0.84f)
            cubicTo(w * 0.38f, h * 0.80f, w * 0.38f, h * 0.64f, w * 0.50f, h * 0.54f)
            close()
        }
        drawPath(core, Color.White.copy(alpha = 0.55f))
    }
}

@Composable
private fun MedalTripleGems(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        fun drawMiniDiamond(cx: Float, cy: Float, rx: Float, ry: Float, color: Color) {
            val p = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            drawPath(p, color)
        }

        drawMiniDiamond(w * 0.30f, h * 0.64f, w * 0.19f, h * 0.22f, tint.copy(alpha = 0.72f))
        drawMiniDiamond(w * 0.70f, h * 0.64f, w * 0.19f, h * 0.22f, tint.copy(alpha = 0.72f))
        drawMiniDiamond(w * 0.50f, h * 0.34f, w * 0.22f, h * 0.25f, tint)
        drawCircle(Color.White.copy(alpha = 0.62f), radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.32f))
    }
}

@Composable
private fun MedalWingedClock(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val sw = size.minDimension * 0.095f
        val center = Offset(w * 0.58f, h * 0.54f)
        val r = size.minDimension * 0.30f

        // Speed motion streaks on left
        drawLine(tint.copy(alpha = 0.85f), Offset(w * 0.08f, h * 0.38f), Offset(w * 0.24f, h * 0.38f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.05f, h * 0.54f), Offset(w * 0.21f, h * 0.54f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.12f, h * 0.70f), Offset(w * 0.25f, h * 0.70f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)

        // Chronograph face
        drawRoundRect(tint, Offset(w * 0.48f, h * 0.12f), Size(w * 0.20f, h * 0.09f), CornerRadius(h * 0.04f))
        drawCircle(tint.copy(alpha = 0.20f), radius = r, center = center)
        drawCircle(tint, radius = r, center = center, style = Stroke(sw))
        drawLine(tint, center, Offset(center.x, center.y - r * 0.58f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawLine(tint, center, Offset(center.x + r * 0.48f, center.y + r * 0.15f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
    }
}

@Composable
private fun MedalCompassRose(tint: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = size.minDimension * 0.40f
        val sw = size.minDimension * 0.085f

        drawCircle(tint.copy(alpha = 0.18f), radius = r, center = Offset(cx, cy))
        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(sw))

        // Tilted compass needle
        val north = Path().apply {
            moveTo(cx + r * 0.54f, cy - r * 0.54f)
            lineTo(cx + r * 0.18f, cy + r * 0.18f)
            lineTo(cx - r * 0.18f, cy - r * 0.18f)
            close()
        }
        val south = Path().apply {
            moveTo(cx - r * 0.54f, cy + r * 0.54f)
            lineTo(cx - r * 0.18f, cy - r * 0.18f)
            lineTo(cx + r * 0.18f, cy + r * 0.18f)
            close()
        }
        drawPath(north, tint)
        drawPath(south, tint.copy(alpha = 0.48f))
        drawCircle(Color.White.copy(alpha = 0.9f), radius = r * 0.14f, center = Offset(cx, cy))
    }
}

