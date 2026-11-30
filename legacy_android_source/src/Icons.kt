package com.zuryat.chickens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class Ik {
    Clock, Coin, Hen, Heart, Egg, Tray, Thermo, Cloud, Fan, Hopper, Silo, Wheat, Drop,
    Eye, Play, Pause, Speed, Refresh, Close, Sliders, Truck
}

@Composable
fun GIcon(
    kind: Ik,
    sz: Dp = 20.dp,
    tint: Color = LocalContentColor.current,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(sz)) {
        scale(this.size.width / 24f, Offset.Zero) { drawIcon(kind, tint) }
    }
}

private fun DrawScope.drawIcon(kind: Ik, tint: Color) {
    val c = Offset(12f, 12f)
    val st = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val shade = Color.Black.copy(alpha = 0.3f)
    when (kind) {
        Ik.Clock -> {
            drawCircle(tint, 9f, c, style = st)
            drawLine(tint, c, Offset(12f, 6.8f), 1.8f, StrokeCap.Round)
            drawLine(tint, c, Offset(15.8f, 14.2f), 1.8f, StrokeCap.Round)
        }
        Ik.Coin -> {
            drawCircle(tint, 9.2f, c)
            drawCircle(shade, 6.3f, c, style = Stroke(1.5f))
            drawLine(shade, Offset(12f, 8.6f), Offset(12f, 15.4f), 1.8f, StrokeCap.Round)
        }
        Ik.Hen -> {
            rotate(-35f, Offset(5f, 12f)) { drawOval(tint, Offset(1f, 8.5f), Size(7f, 3.6f)) }
            drawOval(tint, Offset(3.5f, 9.5f), Size(13.5f, 9.5f))
            drawCircle(tint, 3.3f, Offset(17.3f, 8f))
            drawCircle(tint, 1.3f, Offset(16.8f, 4.6f))
            drawCircle(tint, 1.1f, Offset(18.4f, 4.9f))
            val beak = Path().apply {
                moveTo(20.2f, 7.4f); lineTo(22.8f, 8.4f); lineTo(20.2f, 9.4f); close()
            }
            drawPath(beak, tint)
            drawCircle(shade, 0.75f, Offset(18.3f, 7.6f))
            drawLine(tint, Offset(9f, 19f), Offset(9f, 21.5f), 1.5f, StrokeCap.Round)
            drawLine(tint, Offset(13f, 19f), Offset(13f, 21.5f), 1.5f, StrokeCap.Round)
        }
        Ik.Heart -> {
            val p = Path().apply {
                moveTo(12f, 20.5f)
                cubicTo(5f, 15.5f, 3f, 11.5f, 3f, 8.7f)
                cubicTo(3f, 6.2f, 5f, 4.5f, 7.2f, 4.5f)
                cubicTo(9.2f, 4.5f, 11f, 5.6f, 12f, 7.4f)
                cubicTo(13f, 5.6f, 14.8f, 4.5f, 16.8f, 4.5f)
                cubicTo(19f, 4.5f, 21f, 6.2f, 21f, 8.7f)
                cubicTo(21f, 11.5f, 19f, 15.5f, 12f, 20.5f)
                close()
            }
            drawPath(p, tint)
        }
        Ik.Egg -> {
            val p = Path().apply {
                moveTo(12f, 2.8f)
                cubicTo(16.8f, 2.8f, 19.2f, 10.2f, 19.2f, 14.2f)
                cubicTo(19.2f, 18.4f, 16f, 21.2f, 12f, 21.2f)
                cubicTo(8f, 21.2f, 4.8f, 18.4f, 4.8f, 14.2f)
                cubicTo(4.8f, 10.2f, 7.2f, 2.8f, 12f, 2.8f)
                close()
            }
            drawPath(p, tint)
            drawOval(Color.White.copy(alpha = 0.35f), Offset(8.2f, 7.2f), Size(2.6f, 4.2f))
        }
        Ik.Tray -> {
            drawRoundRect(tint, Offset(2.5f, 15f), Size(19f, 5.5f), CornerRadius(2.2f, 2.2f))
            for (x in listOf(6.8f, 12f, 17.2f)) drawOval(tint, Offset(x - 2.7f, 6.8f), Size(5.4f, 7.4f))
        }
        Ik.Thermo -> {
            drawRoundRect(tint, Offset(9.8f, 3f), Size(4.4f, 13f), CornerRadius(2.2f, 2.2f), style = st)
            drawCircle(tint, 4f, Offset(12f, 17.6f))
            drawLine(tint, Offset(12f, 17f), Offset(12f, 9f), 2f, StrokeCap.Round)
        }
        Ik.Cloud -> {
            drawCircle(tint, 4f, Offset(8f, 14.5f))
            drawCircle(tint, 5f, Offset(13f, 11.5f))
            drawCircle(tint, 3.8f, Offset(17.7f, 14.6f))
            drawRect(tint, Offset(8f, 14.5f), Size(9.7f, 4f))
        }
        Ik.Fan -> {
            drawCircle(tint.copy(alpha = 0.55f), 10f, c, style = Stroke(1.4f))
            for (k in 0..2) rotate(k * 120f, c) { drawOval(tint, Offset(10.3f, 3.6f), Size(3.4f, 8.2f)) }
            drawCircle(tint, 1.9f, c)
        }
        Ik.Hopper -> {
            val p = Path().apply {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(14f, 13f); lineTo(14f, 20f)
                lineTo(10f, 20f); lineTo(10f, 13f); close()
            }
            drawPath(p, tint)
        }
        Ik.Silo -> {
            drawRoundRect(tint, Offset(6.5f, 3f), Size(11f, 13f), CornerRadius(3f, 3f))
            val cone = Path().apply {
                moveTo(6.5f, 16f); lineTo(17.5f, 16f); lineTo(13.6f, 21.5f); lineTo(10.4f, 21.5f); close()
            }
            drawPath(cone, tint)
            drawLine(shade, Offset(6.5f, 8f), Offset(17.5f, 8f), 1.2f)
            drawLine(shade, Offset(6.5f, 12f), Offset(17.5f, 12f), 1.2f)
        }
        Ik.Wheat -> {
            drawLine(tint, Offset(12f, 21.5f), Offset(12f, 6f), 1.6f, StrokeCap.Round)
            drawOval(tint, Offset(10.6f, 2f), Size(2.8f, 5.4f))
            for (y in listOf(9.5f, 13.5f, 17.5f)) {
                rotate(35f, Offset(12f, y)) { drawOval(tint, Offset(6.5f, y - 1.7f), Size(5.5f, 3.4f)) }
                rotate(-35f, Offset(12f, y)) { drawOval(tint, Offset(12f, y - 1.7f), Size(5.5f, 3.4f)) }
            }
        }
        Ik.Drop -> {
            val p = Path().apply {
                moveTo(12f, 2.5f)
                cubicTo(12f, 2.5f, 5.5f, 10f, 5.5f, 14.5f)
                cubicTo(5.5f, 18.4f, 8.4f, 21.5f, 12f, 21.5f)
                cubicTo(15.6f, 21.5f, 18.5f, 18.4f, 18.5f, 14.5f)
                cubicTo(18.5f, 10f, 12f, 2.5f, 12f, 2.5f)
                close()
            }
            drawPath(p, tint)
            drawCircle(Color.White.copy(alpha = 0.45f), 1.5f, Offset(9.6f, 15f))
        }
        Ik.Eye -> {
            drawOval(tint, Offset(2.5f, 6.8f), Size(19f, 10.4f), style = st)
            drawCircle(tint, 3.1f, c)
        }
        Ik.Play -> {
            val p = Path().apply { moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close() }
            drawPath(p, tint)
        }
        Ik.Pause -> {
            drawRoundRect(tint, Offset(6.5f, 5f), Size(4f, 14f), CornerRadius(1.5f, 1.5f))
            drawRoundRect(tint, Offset(13.5f, 5f), Size(4f, 14f), CornerRadius(1.5f, 1.5f))
        }
        Ik.Speed -> {
            val a = Path().apply { moveTo(4f, 6f); lineTo(12f, 12f); lineTo(4f, 18f); close() }
            val b = Path().apply { moveTo(12f, 6f); lineTo(20f, 12f); lineTo(12f, 18f); close() }
            drawPath(a, tint)
            drawPath(b, tint)
        }
        Ik.Refresh -> {
            drawArc(tint, -50f, 270f, false, Offset(4.5f, 4.5f), Size(15f, 15f), style = st)
            val ang = Math.toRadians(220.0)
            val px = 12f + 7.5f * cos(ang).toFloat()
            val py = 12f + 7.5f * sin(ang).toFloat()
            val tx = -sin(ang).toFloat()
            val ty = cos(ang).toFloat()
            val nx = cos(ang).toFloat()
            val ny = sin(ang).toFloat()
            val head = Path().apply {
                moveTo(px + tx * 4f, py + ty * 4f)
                lineTo(px + nx * 3.4f, py + ny * 3.4f)
                lineTo(px - nx * 3.4f, py - ny * 3.4f)
                close()
            }
            drawPath(head, tint)
        }
        Ik.Close -> {
            drawLine(tint, Offset(6f, 6f), Offset(18f, 18f), 2.2f, StrokeCap.Round)
            drawLine(tint, Offset(18f, 6f), Offset(6f, 18f), 2.2f, StrokeCap.Round)
        }
        Ik.Sliders -> {
            for (y in listOf(6f, 12f, 18f)) drawLine(tint, Offset(4f, y), Offset(20f, y), 1.8f, StrokeCap.Round)
            drawCircle(tint, 2.4f, Offset(9f, 6f))
            drawCircle(tint, 2.4f, Offset(15f, 12f))
            drawCircle(tint, 2.4f, Offset(8f, 18f))
        }
        Ik.Truck -> {
            drawRoundRect(tint, Offset(2f, 7f), Size(11f, 9f), CornerRadius(1.5f, 1.5f))
            val cab = Path().apply {
                moveTo(13f, 10f); lineTo(17.5f, 10f); lineTo(21f, 13f); lineTo(21f, 16f); lineTo(13f, 16f); close()
            }
            drawPath(cab, tint)
            drawCircle(tint, 2.5f, Offset(7f, 17.5f))
            drawCircle(tint, 2.5f, Offset(17f, 17.5f))
            drawCircle(shade, 1f, Offset(7f, 17.5f))
            drawCircle(shade, 1f, Offset(17f, 17.5f))
        }
    }
}
