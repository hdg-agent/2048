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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hdgagent.prisma2048.model.GameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom jewel-crafted geometric vector icons for PRISMA 2048.
 * Zero dependency on material-icons-extended and visually cohesive across all 5 themes.
 */

@Composable
fun PrismLogoMark(
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val c0 = colors.getOrElse(0) { Color(0xFFFF6B4A) }
    val c1 = colors.getOrElse(1) { Color(0xFFF59E0B) }
    val c2 = colors.getOrElse(2) { Color(0xFF14B8A6) }

    Canvas(modifier = modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        val top = Offset(cx, h * 0.06f)
        val right = Offset(w * 0.94f, cy)
        val bottom = Offset(cx, h * 0.94f)
        val left = Offset(w * 0.06f, cy)
        val center = Offset(cx, cy * 0.92f)

        // Top-left facet
        val tlPath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(center.x, center.y)
            lineTo(left.x, left.y)
            close()
        }
        drawPath(tlPath, Brush.linearGradient(listOf(c0, c1), top, left))

        // Top-right facet
        val trPath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(right.x, right.y)
            lineTo(center.x, center.y)
            close()
        }
        drawPath(trPath, Brush.linearGradient(listOf(c1, c2), top, right))

        // Bottom-left facet
        val blPath = Path().apply {
            moveTo(left.x, left.y)
            lineTo(center.x, center.y)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(blPath, Brush.linearGradient(listOf(c0.copy(alpha = 0.85f), c2), left, bottom))

        // Bottom-right facet
        val brPath = Path().apply {
            moveTo(right.x, right.y)
            lineTo(bottom.x, bottom.y)
            lineTo(center.x, center.y)
            close()
        }
        drawPath(brPath, Brush.linearGradient(listOf(c2, c1.copy(alpha = 0.9f)), right, bottom))

        // Crisp specular ridge lines
        val outline = Path().apply {
            moveTo(top.x, top.y)
            lineTo(right.x, right.y)
            lineTo(bottom.x, bottom.y)
            lineTo(left.x, left.y)
            close()
        }
        drawPath(
            outline,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round)
        )
        drawLine(Color.White.copy(alpha = 0.45f), top, center, strokeWidth = w * 0.045f)
        drawLine(Color.White.copy(alpha = 0.3f), left, center, strokeWidth = w * 0.04f)
        drawLine(Color.White.copy(alpha = 0.35f), right, center, strokeWidth = w * 0.04f)
    }
}

@Composable
fun IconModes(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.14f
        val cell = (size.width - gap * 3f) / 2f
        val cr = CornerRadius(cell * 0.28f)
        val stroke = Stroke(width = size.width * 0.095f)
        drawRoundRect(tint, Offset(gap, gap), Size(cell, cell), cr)
        drawRoundRect(tint.copy(alpha = 0.85f), Offset(gap * 2 + cell, gap), Size(cell, cell), cr, style = stroke)
        drawRoundRect(tint.copy(alpha = 0.85f), Offset(gap, gap * 2 + cell), Size(cell, cell), cr, style = stroke)
        drawRoundRect(tint, Offset(gap * 2 + cell, gap * 2 + cell), Size(cell, cell), cr)
    }
}

@Composable
fun IconPalette(
    tint: Color,
    modifier: Modifier = Modifier,
    accent: Color = tint
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.42f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = tint,
            radius = r,
            center = c,
            style = Stroke(width = size.minDimension * 0.095f)
        )
        val dotR = size.minDimension * 0.095f
        drawCircle(accent, dotR, Offset(c.x - r * 0.42f, c.y - r * 0.25f))
        drawCircle(tint, dotR, Offset(c.x + r * 0.08f, c.y - r * 0.45f))
        drawCircle(tint.copy(alpha = 0.7f), dotR, Offset(c.x + r * 0.46f, c.y - r * 0.05f))
        drawCircle(accent.copy(alpha = 0.8f), dotR * 1.15f, Offset(c.x - r * 0.12f, c.y + r * 0.38f))
    }
}

@Composable
fun IconTrophy(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.095f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Cup body
        val cup = Path().apply {
            moveTo(w * 0.28f, h * 0.16f)
            lineTo(w * 0.72f, h * 0.16f)
            lineTo(w * 0.67f, h * 0.48f)
            quadraticTo(w * 0.5f, h * 0.68f, w * 0.33f, h * 0.48f)
            close()
        }
        drawPath(cup, tint, style = stroke)

        // Left handle
        val leftHandle = Path().apply {
            moveTo(w * 0.28f, h * 0.22f)
            quadraticTo(w * 0.08f, h * 0.24f, w * 0.16f, h * 0.42f)
            quadraticTo(w * 0.22f, h * 0.49f, w * 0.32f, h * 0.46f)
        }
        drawPath(leftHandle, tint, style = stroke)

        // Right handle
        val rightHandle = Path().apply {
            moveTo(w * 0.72f, h * 0.22f)
            quadraticTo(w * 0.92f, h * 0.24f, w * 0.84f, h * 0.42f)
            quadraticTo(w * 0.78f, h * 0.49f, w * 0.68f, h * 0.46f)
        }
        drawPath(rightHandle, tint, style = stroke)

        // Stem & pedestal
        drawLine(tint, Offset(w * 0.5f, h * 0.58f), Offset(w * 0.5f, h * 0.79f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.83f), Offset(w * 0.70f, h * 0.83f), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)
    }
}

@Composable
fun IconSettings(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val sw = size.minDimension * 0.095f
        val outerR = size.minDimension * 0.34f
        val teethR = size.minDimension * 0.44f
        drawCircle(tint, radius = size.minDimension * 0.15f, center = Offset(cx, cy), style = Stroke(sw))
        drawCircle(tint, radius = outerR, center = Offset(cx, cy), style = Stroke(sw))
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val start = Offset(cx + (outerR * 0.92f) * cos(angle).toFloat(), cy + (outerR * 0.92f) * sin(angle).toFloat())
            val end = Offset(cx + teethR * cos(angle).toFloat(), cy + teethR * sin(angle).toFloat())
            drawLine(tint, start, end, strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun IconUndo(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.105f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val arc = Path().apply {
            moveTo(w * 0.24f, h * 0.36f)
            lineTo(w * 0.56f, h * 0.36f)
            cubicTo(w * 0.86f, h * 0.36f, w * 0.86f, h * 0.78f, w * 0.54f, h * 0.78f)
            lineTo(w * 0.32f, h * 0.78f)
        }
        drawPath(arc, tint, style = stroke)
        val arrow = Path().apply {
            moveTo(w * 0.38f, h * 0.20f)
            lineTo(w * 0.20f, h * 0.36f)
            lineTo(w * 0.38f, h * 0.52f)
        }
        drawPath(arrow, tint, style = stroke)
    }
}

@Composable
fun IconSwap(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.10f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Top arrow -> right
        drawLine(tint, Offset(w * 0.18f, h * 0.34f), Offset(w * 0.80f, h * 0.34f), strokeWidth = sw, cap = StrokeCap.Round)
        val topHead = Path().apply {
            moveTo(w * 0.64f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.34f)
            lineTo(w * 0.64f, h * 0.50f)
        }
        drawPath(topHead, tint, style = stroke)
        // Bottom arrow -> left
        drawLine(tint, Offset(w * 0.82f, h * 0.68f), Offset(w * 0.20f, h * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
        val botHead = Path().apply {
            moveTo(w * 0.36f, h * 0.52f)
            lineTo(w * 0.18f, h * 0.68f)
            lineTo(w * 0.36f, h * 0.84f)
        }
        drawPath(botHead, tint, style = stroke)
    }
}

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
            moveTo(w * 0.58f, h * 0.08f)
            lineTo(w * 0.20f, h * 0.54f)
            lineTo(w * 0.48f, h * 0.54f)
            lineTo(w * 0.40f, h * 0.92f)
            lineTo(w * 0.82f, h * 0.44f)
            lineTo(w * 0.54f, h * 0.44f)
            close()
        }
        if (filled) {
            drawPath(bolt, tint)
        } else {
            drawPath(bolt, tint, style = Stroke(width = w * 0.09f, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun IconRefresh(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.105f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            style = stroke
        )
        val head = Path().apply {
            moveTo(w * 0.68f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.34f)
            lineTo(w * 0.56f, h * 0.34f)
        }
        drawPath(head, tint, style = stroke)
    }
}

@Composable
fun IconFlame(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val flame = Path().apply {
            moveTo(w * 0.52f, h * 0.08f)
            cubicTo(w * 0.78f, h * 0.32f, w * 0.86f, h * 0.56f, w * 0.76f, h * 0.76f)
            cubicTo(w * 0.68f, h * 0.92f, w * 0.32f, h * 0.94f, w * 0.24f, h * 0.76f)
            cubicTo(w * 0.16f, h * 0.58f, w * 0.28f, h * 0.42f, w * 0.38f, h * 0.36f)
            cubicTo(w * 0.35f, h * 0.48f, w * 0.44f, h * 0.52f, w * 0.48f, h * 0.44f)
            cubicTo(w * 0.54f, h * 0.32f, w * 0.50f, h * 0.18f, w * 0.52f, h * 0.08f)
            close()
        }
        drawPath(flame, tint)
    }
}

@Composable
fun IconSnowflake(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f
        val sw = size.minDimension * 0.095f
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0)
            val dx = cos(angle).toFloat()
            val dy = sin(angle).toFloat()
            val end = Offset(cx + r * dx, cy + r * dy)
            drawLine(tint, Offset(cx, cy), end, strokeWidth = sw, cap = StrokeCap.Round)
            // Small side crystal twigs
            val mid = Offset(cx + r * 0.62f * dx, cy + r * 0.62f * dy)
            val a1 = angle + PI / 4.0
            val a2 = angle - PI / 4.0
            val twig = r * 0.26f
            drawLine(tint, mid, Offset(mid.x + twig * cos(a1).toFloat(), mid.y + twig * sin(a1).toFloat()), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
            drawLine(tint, mid, Offset(mid.x + twig * cos(a2).toFloat(), mid.y + twig * sin(a2).toFloat()), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun IconTimer(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.10f
        drawLine(tint, Offset(w * 0.38f, h * 0.12f), Offset(w * 0.62f, h * 0.12f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.56f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.5f, h * 0.36f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.66f, h * 0.56f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
    }
}

@Composable
fun IconCalendar(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.095f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.15f, h * 0.24f),
            size = Size(w * 0.70f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.14f),
            style = Stroke(sw)
        )
        drawLine(tint, Offset(w * 0.15f, h * 0.44f), Offset(w * 0.85f, h * 0.44f), strokeWidth = sw * 0.9f)
        drawLine(tint, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.14f), Offset(w * 0.66f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.64f))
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
        fun drawStar(cx: Float, cy: Float, r: Float) {
            val p = Path().apply {
                moveTo(cx, cy - r)
                quadraticTo(cx, cy, cx + r, cy)
                quadraticTo(cx, cy, cx, cy + r)
                quadraticTo(cx, cy, cx - r, cy)
                quadraticTo(cx, cy, cx, cy - r)
                close()
            }
            drawPath(p, tint)
        }
        drawStar(w * 0.46f, h * 0.50f, w * 0.36f)
        drawStar(w * 0.80f, h * 0.22f, w * 0.15f)
        drawStar(w * 0.80f, h * 0.78f, w * 0.12f)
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
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(p, tint, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
        val sw = w * 0.11f
        drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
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
        val sw = w * 0.10f
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.31f, h * 0.15f),
            size = Size(w * 0.38f, h * 0.36f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.22f, h * 0.44f),
            size = Size(w * 0.56f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = Stroke(sw)
        )
        drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.65f))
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
        val cr = CornerRadius(cell * 0.26f)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val alpha = if ((r + c) % 2 == 0) 1f else 0.55f
                drawRoundRect(
                    color = tint.copy(alpha = alpha),
                    topLeft = Offset(gap + c * (cell + gap), gap + r * (cell + gap)),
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
        GameMode.PRISMA -> IconSparkles(tint = tint, modifier = mod)
        GameMode.CLASSIC -> IconGridSize(gridCount = 2, tint = tint, modifier = mod)
        GameMode.DAILY -> IconCalendar(tint = tint, modifier = mod)
        GameMode.BLITZ -> IconTimer(tint = tint, modifier = mod)
        GameMode.FROST -> IconSnowflake(tint = tint, modifier = mod)
        GameMode.MINI_3X3 -> IconGridSize(gridCount = 3, tint = tint, modifier = mod)
        GameMode.MEGA_5X5 -> IconGridSize(gridCount = 4, tint = tint, modifier = mod)
    }
}
