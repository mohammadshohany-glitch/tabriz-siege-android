package com.tabriz.siege

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Map0 = Color(0xFFECDBB4)
private val Line0 = Color(0xFF261A12)
private val Lost = Color(0xFF786856)
private val Alive = Color(0xFFDEC084)
private val Cream0 = Color(0xFFF7E9CC)

/** یک نان سنگک؛ نانِ ازدست‌رفته فقط خط دورش می‌ماند. */
private fun DrawScope.sangak(center: Offset, h: Float, gone: Boolean) {
    val k = h / 172f
    val pts = floatArrayOf(-46f, -78f, -8f, -86f, 34f, -72f, 50f, -36f, 46f, 6f, 58f, 44f, 34f, 76f, -4f, 86f, -40f, 70f, -52f, 32f, -44f, -6f, -58f, -44f)
    val path = Path()
    for (i in pts.indices step 2) {
        val x = center.x + pts[i] * k
        val y = center.y + pts[i + 1] * k
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (gone) {
        drawPath(path, Cream0.copy(alpha = 0.35f), style = Stroke(5f * k))
        return
    }
    drawPath(path, Color(0xFFE2B268))
    for (gy in -2..2) for (gx in -1..1) {
        val at = center + Offset((gx * 28f + if (gy % 2 != 0) 9f else 0f) * k, gy * 27f * k)
        drawCircle(Color(0xFF965824), 7f * k, at)
    }
    drawPath(path, Line0, style = Stroke(6f * k))
}

/** ردیف نان‌های سنگک؛ از [total] تا، [bread] تا مانده است. */
@Composable
fun BreadRow(bread: Int, total: Int, modifier: Modifier = Modifier) {
    val slots = maxOf(bread, total).coerceIn(1, 10)
    Canvas(modifier.width((slots * 15).dp).height(22.dp)) {
        val step = size.width / slots
        for (i in 0 until slots) sangak(Offset(size.width - step * (i + 0.5f), size.height / 2), size.height, i >= bread)
    }
}

private fun DrawScope.label(m: TextMeasurer, text: String, at: Offset, px: Float, color: Color) {
    val layout = m.measure(
        text, TextStyle(fontFamily = Display, fontSize = px.toSp(), textDirection = TextDirection.Rtl),
        softWrap = false, maxLines = 1
    )
    drawText(layout, color, at - Offset(layout.size.width / 2f, layout.size.height / 2f))
}

/** نقشه‌ی محاصره: با هر نانِ ازدست‌رفته یک محله تاریک و حلقه تنگ‌تر می‌شود. */
@Composable
fun SiegeMap(bread: Int, startBread: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val lost = if (bread <= 0) 5 else (startBread - bread).coerceIn(0, 4)
    Canvas(modifier.fillMaxWidth().aspectRatio(0.72f)) {
        // طرح روی شبکه‌ی ۷۲۰ در ۱۰۰۰
        val u = size.width / 720f
        fun at(x: Float, y: Float) = Offset(x * u, y * u)
        drawRect(Map0)
        val river = Path()
        river.moveTo(40 * u, 170 * u)
        for ((x, y) in listOf(190f to 250f, 300f to 230f, 430f to 310f, 560f to 290f, 690f to 370f)) river.lineTo(x * u, y * u)
        drawPath(river, Color(0xFF78A0A5), style = Stroke(18 * u))
        label(measurer, "مهران‌رود", at(110f, 165f), 24 * u, Color(0xFF1E686E))

        // به ترتیب تاریک‌شدن
        val hoods = listOf(
            Triple("دوه‌چی", 560f, 360f), Triple("بازار", 155f, 450f), Triple("خیابان", 400f, 630f),
            Triple("امیرخیز", 340f, 230f), Triple("ارک علیشاه", 360f, 430f)
        )
        hoods.forEachIndexed { i, (name, x, y) ->
            val dark = i < lost
            val p = Path()
            for (k in 0 until 10) {
                val a = k * PI.toFloat() / 5
                val px = (x + (92 + 12 * sin(k * 2.3f + x)) * cos(a)) * u
                val py = (y + (70 + 9 * cos(k * 1.7f + y)) * sin(a)) * u
                if (k == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close()
            drawPath(p, if (dark) Lost else Alive)
            drawPath(p, Line0, style = Stroke(4 * u))
            for (k in -2..2) {
                drawRect(Line0, at(x + k * 26 - 9, y - 22), Size(18 * u, 16 * u))
                drawCircle(Line0, 9 * u, at(x + k * 26, y - 22))
            }
            label(measurer, name, at(x, y + 30), 36 * u, if (dark) Cream0 else Line0)
        }
        // اردوی محاصره‌کنندگان
        val tight = 1f - 0.05f * lost
        for (i in 0 until 30) {
            val a = i * 2 * PI.toFloat() / 30
            val x = 360 + 315 * tight * cos(a)
            val y = 440 + 400 * tight * sin(a)
            val tent = Path()
            tent.moveTo((x - 18) * u, (y + 14) * u); tent.lineTo(x * u, (y - 18) * u); tent.lineTo((x + 18) * u, (y + 14) * u); tent.close()
            drawPath(tent, Color(0xFF96241C))
            drawPath(tent, Line0, style = Stroke(2 * u))
            drawLine(Line0, at(x, y - 18), at(x, y - 38), 3 * u)
            drawRect(Color(0xFF96241C), at(x, y - 38), Size(16 * u, 10 * u))
        }
        label(measurer, "با هر نان ازدست‌رفته، یک محله تاریک می‌شود", at(360f, 950f), 30 * u, Line0)
    }
}

/** پرده‌ی نقالی میان روز و شب؛ پرده بسته شروع می‌شود و کنار می‌رود. */
@Composable
fun Curtain(night: Boolean, onDone: () -> Unit) {
    val measurer = rememberTextMeasurer()
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        t.animateTo(1f, tween(2000, easing = LinearEasing))
        onDone()
    }
    Canvas(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        val p = t.value
        val open = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f).let { it * it }
        val sky = if (night) Color(0xFF141014) else Color(0xFFE2A04C)
        val u = size.width / 720f
        val veil = 1f - open
        drawRect(sky.copy(alpha = veil))
        drawCircle((if (night) Cream0 else Color(0xFFFFF1C4)).copy(alpha = veil), 60 * u, Offset(size.width / 2, size.height * 0.22f))
        if (night) drawCircle(sky.copy(alpha = veil), 60 * u, Offset(size.width / 2 + 34 * u, size.height * 0.22f - 18 * u))
        val half = size.width / 2
        for (side in 0..1) for (i in 4 downTo 0) {
            val w = (i + 1) * half / 5 * 0.62f
            fun x(v: Float) = if (side == 0) v - open * half else size.width - v + open * half
            val path = Path()
            path.moveTo(x(0f), 0f)
            path.lineTo(x(w), 0f)
            path.lineTo(x(w * 0.85f), size.height * 0.45f)
            path.lineTo(x(w * 0.4f), size.height * 0.62f)
            path.lineTo(x(w * 0.75f), size.height)
            path.lineTo(x(0f), size.height)
            path.close()
            drawPath(path, if (i % 2 == 0) Color(0xFF801C18) else Color(0xFFA42A20))
        }
        var x = 0f
        while (x < size.width) {
            drawCircle(Color(0xFFA42A20).copy(alpha = veil), 45 * u, Offset(x + 45 * u, 0f))
            x += 90 * u
        }
        drawRect(Color(0xFFD69E34).copy(alpha = veil), size = Size(size.width, 14 * u))
        if (veil > 0.2f) {
            label(measurer, if (night) "شب بر تبریز" else "سپیده بر تبریز", Offset(half, size.height * 0.42f), 90 * u, Cream0.copy(alpha = veil))
            label(measurer, "پرده می‌افتد…", Offset(half, size.height * 0.52f), 54 * u, Color(0xFFD69E34).copy(alpha = veil))
        }
    }
}
