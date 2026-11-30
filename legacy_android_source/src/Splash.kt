package com.zuryat.chickens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.sin

private val Shade = Color(0xFFE4E0F3)
private val Shade2 = Color(0xFFD3CDE8)
private val CombRed = Color(0xFFFF5A6E)
private val BeakOrange = Color(0xFFFFA62B)
private val EyeDark = Color(0xFF2A2542)

@Composable
fun Splash() {
    val a = remember { Animatable(0f) }
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) { a.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) { p.animateTo(1f, tween(4800, easing = LinearEasing)) }
    val inf = rememberInfiniteTransition(label = "chick")
    val t by inf.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "t"
    )
    Box(Modifier.fillMaxSize().background(Purple), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = a.value
                scaleX = 0.85f + 0.15f * a.value
                scaleY = 0.85f + 0.15f * a.value
            }
        ) {
            Canvas(Modifier.width(290.dp).aspectRatio(300f / 200f)) {
                val sc = size.width / 300f
                scale(sc, Offset.Zero) { drawScene(t) }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "ZURYAT\nCHICKEN'S",
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 3.sp,
                    lineHeight = 52.sp,
                    textAlign = TextAlign.Center
                )
            )
        }
        LinearProgressIndicator(
            progress = { p.value },
            color = Egg,
            trackColor = PurpleLight,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(bottom = 48.dp).width(160.dp)
        )
    }
}

private fun DrawScope.sparkle(cx: Float, cy: Float, r: Float, alpha: Float) {
    if (alpha <= 0.02f) return
    val rr = r * alpha
    val star = Path().apply {
        moveTo(cx, cy - rr)
        cubicTo(cx, cy, cx, cy, cx + rr, cy)
        cubicTo(cx, cy, cx, cy, cx, cy + rr)
        cubicTo(cx, cy, cx, cy, cx - rr, cy)
        cubicTo(cx, cy, cx, cy, cx, cy - rr)
        close()
    }
    drawPath(star, Egg.copy(alpha = alpha))
}

// 300 x 200 wirtual meýdança: çepde ak towuk, sagda ak ýumurtga
private fun DrawScope.drawScene(t: Float) {
    val tau = (2.0 * Math.PI).toFloat()
    fun s(k: Float, ph: Float = 0f): Float = sin(tau * (t * k + ph))

    val pk = (t * 2f) % 1f
    val peck = if (pk < 0.32f) sin(Math.PI.toFloat() * pk / 0.32f) else 0f
    val bob = 1.4f * s(4f)
    val breathe = 1f + 0.012f * s(2f)
    val wing = 4f * s(2f)
    val eggAng = 5f * s(2f, 0.1f)
    val bl = t % 1f
    val eyeH = if (bl > 0.88f && bl < 0.96f) 0.15f else 1f

    // kölegeler
    drawOval(Color(0x33000000), Offset(38f, 171f), Size(160f, 12f))
    drawOval(Color(0x33000000), Offset(220f, 176f), Size(50f, 9f))

    // aýaklar
    for (lx in listOf(92f, 122f)) {
        drawLine(BeakOrange, Offset(lx, 156f), Offset(lx, 176f), 4f, StrokeCap.Round)
        drawLine(BeakOrange, Offset(lx, 176f), Offset(lx + 9f, 177f), 3.4f, StrokeCap.Round)
        drawLine(BeakOrange, Offset(lx, 176f), Offset(lx - 8f, 177f), 3.4f, StrokeCap.Round)
    }

    translate(0f, bob) {
        // guýruk
        for (ang in listOf(-38f, -14f, 10f)) {
            rotate(ang, Offset(62f, 116f)) {
                drawOval(Shade, Offset(18f, 108f), Size(48f, 16f))
                drawOval(Color.White, Offset(20f, 109f), Size(44f, 13f))
            }
        }
        // bedeni
        scale(breathe, Offset(105f, 125f)) {
            drawOval(Shade, Offset(48f, 92f), Size(118f, 76f))
            drawOval(Color.White, Offset(48f, 88f), Size(118f, 74f))
        }
        // ganat
        rotate(wing, Offset(80f, 108f)) {
            drawOval(Shade, Offset(76f, 102f), Size(58f, 36f))
            drawOval(Color(0xFFF1EEFA), Offset(79f, 103f), Size(52f, 31f))
            drawLine(Shade2, Offset(92f, 116f), Offset(112f, 120f), 1.6f, StrokeCap.Round)
            drawLine(Shade2, Offset(92f, 124f), Offset(110f, 128f), 1.6f, StrokeCap.Round)
        }
        // kelle
        val hx = 152f + 9f * peck
        val hy = 78f + 18f * peck
        drawLine(Color.White, Offset(138f, 112f), Offset(hx, hy), 34f, StrokeCap.Round)
        drawCircle(Color.White, 24f, Offset(hx, hy))
        // tarak
        drawCircle(CombRed, 7f, Offset(hx - 8f, hy - 23f))
        drawCircle(CombRed, 8.5f, Offset(hx + 1f, hy - 27f))
        drawCircle(CombRed, 6.5f, Offset(hx + 11f, hy - 22f))
        // dumak
        val beak = Path().apply {
            moveTo(hx + 20f, hy - 5f)
            lineTo(hx + 39f, hy + 2f)
            lineTo(hx + 20f, hy + 8f)
            close()
        }
        drawPath(beak, BeakOrange)
        drawCircle(CombRed, 5.5f, Offset(hx + 14f, hy + 16f))
        // reňk
        drawCircle(Color(0x66FF8FAB), 5f, Offset(hx + 1f, hy + 9f))
        // göz
        val ex = hx + 9f
        val ey = hy - 5f
        drawOval(EyeDark, Offset(ex - 3.4f, ey - 3.4f * eyeH), Size(6.8f, 6.8f * eyeH))
        if (eyeH > 0.5f) drawCircle(Color.White, 1.2f, Offset(ex + 1f, ey - 1.2f))
    }

    // ýumurtga
    rotate(eggAng, Offset(245f, 182f)) {
        val cx = 245f
        val cy = 152f
        val rx = 23f
        val ry = 30f
        val egg = Path().apply {
            moveTo(cx, cy - ry)
            cubicTo(cx + rx * 1.15f, cy - ry, cx + rx * 1.05f, cy + ry * 0.95f, cx, cy + ry)
            cubicTo(cx - rx * 1.05f, cy + ry * 0.95f, cx - rx * 1.15f, cy - ry, cx, cy - ry)
            close()
        }
        drawPath(egg, Shade)
        translate(-2.5f, -3f) { drawPath(egg, Color.White) }
        drawCircle(Color(0xFFEDE9F8), 3f, Offset(cx + 8f, cy + 8f))
        drawCircle(Color(0xFFEDE9F8), 2.2f, Offset(cx - 6f, cy + 16f))
        drawCircle(Color(0xFFEDE9F8), 1.8f, Offset(cx + 4f, cy - 8f))
    }

    // yşyldaýan ýyldyzlar
    sparkle(214f, 112f, 8f, max(0f, s(2f, 0f)))
    sparkle(279f, 128f, 6f, max(0f, s(2f, 0.33f)))
    sparkle(262f, 98f, 5f, max(0f, s(2f, 0.66f)))
}
