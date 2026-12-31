package com.tabriz.siege

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** افکت تصویری هر عملیات شب؛ زمان‌ها با صدای همان عملیات هماهنگ‌اند. */
enum class Fx(val seconds: Float, private val jolts: FloatArray = floatArrayOf()) {
    COURT(2.2f, floatArrayOf(0f, 0.3f, 0.55f)),
    SHOTGUN(1.7f, floatArrayOf(0f)),
    HEART(2.2f, floatArrayOf(0.15f, 1.1f)),
    FLAG(2.2f),
    FIST(2.2f),
    COIN(2.0f);

    /** جابه‌جایی افقی صفحه (dp) در لحظه‌ی t. */
    fun shake(t: Float): Float {
        var last = -1f
        for (j in jolts) if (t >= j) last = j
        val k = if (last < 0f) 0f else 1f - (t - last) / 0.3f
        return if (k > 0f) sin(t * 90f) * 14f * k else 0f
    }
}

private val bullets = listOf(
    Triple(0f, 0.30f, 0.28f), Triple(0.3f, 0.72f, 0.46f), Triple(0.55f, 0.40f, 0.68f)
)
private val Outline = Color(0xFF120D0B)
private val Cream = Color(0xFFF7E9CC)
private val Skin = Color(0xFFE2AA78)

@Composable
fun FxOverlay(fx: Fx, time: () -> Float) {
    // لمس‌ها هنگام افکت گرفته می‌شوند
    Canvas(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        val t = time()
        val fade = ((fx.seconds - t) / 0.4f).coerceIn(0f, 1f)
        when (fx) {
            Fx.COURT -> bullets.forEachIndexed { i, (at, x, y) -> bullet(t, at, x, y, i, fade, Color(0xFFD32F1E)) }
            Fx.SHOTGUN -> bullet(t, 0f, 0.5f, 0.45f, 7, fade, Color(0xFFF0B33C))
            Fx.HEART -> heart(t, fade)
            Fx.FLAG -> flag(t, fade)
            Fx.FIST -> fist(t, fade)
            Fx.COIN -> coin(t / fx.seconds)
        }
    }
}

private fun DrawScope.bullet(t: Float, at: Float, fx: Float, fy: Float, seed: Int, fade: Float, flashColor: Color) {
    if (t < at) return
    val flash = (1f - (t - at) / 0.2f).coerceIn(0f, 1f)
    if (flash > 0f) drawRect(flashColor, alpha = 0.55f * flash)
    val c = Offset(size.width * fx, size.height * fy)
    val r = 18.dp.toPx()
    val rnd = kotlin.random.Random(seed + 5)
    repeat(11) { k ->
        val a = k * 0.571f + rnd.nextFloat() * 0.3f
        val len = r * (2f + rnd.nextFloat() * 3f)
        drawLine(Cream, c, c + Offset(cos(a) * len, sin(a) * len), strokeWidth = 2.dp.toPx(), alpha = fade)
    }
    drawCircle(Color(0xFFE08A1E), r * 1.3f, c, alpha = fade)
    drawCircle(Outline, r, c, alpha = fade)
    if (flash > 0f) drawCircle(Color.White, r * 3f * flash, c, alpha = flash)
}

/** نوار قلب با دو ضربان. */
private fun DrawScope.heart(t: Float, fade: Float) {
    drawRect(Outline, alpha = 0.7f * fade)
    val beat = floatArrayOf(0f, 0f, .07f, -.05f, .11f, 0f, .15f, .06f, .19f, -.36f, .24f, .25f, .28f, 0f, .36f, -.09f, .42f, 0f, .5f, 0f)
    val p = Path()
    val mid = size.height / 2
    val reach = size.width * (t / 1.6f).coerceAtMost(1f)
    for (half in 0..1) for (i in beat.indices step 2) {
        val x = (half * 0.5f + beat[i]) * size.width
        val y = mid + beat[i + 1] * size.width * 0.8f
        if (half == 0 && i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    drawContext.canvas.save()
    drawContext.canvas.clipRect(0f, 0f, reach, size.height)
    drawPath(p, Color(0xFF5CC2BC), alpha = fade, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawContext.canvas.restore()
}

/** پرچم سفیدی که می‌چرخد و موج می‌خورد. */
private fun DrawScope.flag(t: Float, fade: Float) {
    drawRect(Outline, alpha = 0.7f * fade)
    val u = size.width / 400f
    val c = Offset(size.width / 2, size.height / 2)
    val turn = (t / 1.5f).coerceAtMost(1f)
    rotate(720f * (1f - (1f - turn) * (1f - turn)), c) {
        translate(c.x - 110 * u, c.y - 190 * u) {
            drawLine(Color(0xFFF0B33C), Offset(0f, 0f), Offset(0f, 370 * u), strokeWidth = 12 * u, alpha = fade)
            drawCircle(Color(0xFFF0B33C), 12 * u, Offset.Zero, alpha = fade)
            val cloth = Path()
            val edge = (0..210 step 10).map { Offset((6 + it) * u, (30 + 16 * sin(it / 34f - t * 9f) * (it / 210f)) * u) }
            cloth.moveTo(edge[0].x, edge[0].y)
            edge.forEach { cloth.lineTo(it.x, it.y) }
            edge.asReversed().forEach { cloth.lineTo(it.x, it.y + 130 * u) }
            cloth.close()
            drawPath(cloth, Cream, alpha = fade)
            drawPath(cloth, Outline, alpha = fade, style = Stroke(5 * u))
        }
    }
}

/** مشت گره‌کرده که از پایین بالا می‌آید. */
private fun DrawScope.fist(t: Float, fade: Float) {
    drawRect(Color(0xFF5A130F), alpha = 0.75f * fade)
    val u = size.width / 170f
    val p = (t / 0.55f).coerceAtMost(1f)
    val rise = 1f - (1f - p) * (1f - p) * (1f - p)
    val left = size.width / 2 - 50 * u
    val top = size.height - (size.height / 2 + 75 * u) * rise
    fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
        val at = Offset(left + x * u, top + y * u)
        val s = Size(w * u, h * u)
        val corner = CornerRadius(r * u)
        drawRoundRect(color, at, s, corner, alpha = fade)
        drawRoundRect(Outline, at, s, corner, style = Stroke(2 * u), alpha = fade)
    }
    box(27f, 88f, 46f, size.height / u, 6f, Skin)
    box(22f, 112f, 56f, size.height / u, 6f, Color(0xFFB83028))
    box(12f, 30f, 76f, 66f, 18f, Skin)
    repeat(4) { box(13f + it * 19f, 8f, 18f, 44f, 9f, Skin) }
    box(10f, 56f, 58f, 22f, 11f, Skin)
}

/** سکه‌ای که در هوا می‌چرخد و ناپدید می‌شود. */
private fun DrawScope.coin(p: Float) {
    val alpha = ((1f - p) / 0.35f).coerceIn(0f, 1f)
    val r = size.width * 0.17f
    val c = Offset(size.width / 2, size.height * (0.75f - 0.45f * sin(p * PI.toFloat() * 0.6f)))
    val wide = abs(cos(p * 6f * PI.toFloat())).coerceAtLeast(0.08f)
    val dark = Color(0xFF966414)
    fun oval(k: Float, color: Color, style: Stroke? = null) {
        val s = Size(2 * r * k * wide, 2 * r * k)
        val at = Offset(c.x - s.width / 2, c.y - s.height / 2)
        if (style == null) drawOval(color, at, s, alpha) else drawOval(color, at, s, alpha, style)
    }
    oval(1f, Color(0xFFF0B33C))
    oval(1f, Outline, Stroke(3.dp.toPx()))
    oval(0.75f, dark, Stroke(3.dp.toPx()))
    repeat(8) {
        val a = it * PI.toFloat() / 4
        drawLine(dark, c, c + Offset(cos(a) * r * 0.5f * wide, sin(a) * r * 0.5f), strokeWidth = 3.dp.toPx(), alpha = alpha)
    }
}
