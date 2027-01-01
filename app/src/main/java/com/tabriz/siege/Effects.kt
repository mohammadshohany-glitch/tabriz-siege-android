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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** فریم‌ریت پایین، برای حس انیمیشن‌های قدیمی. */
private const val FPS = 9f
private fun frameOf(t: Float) = (t * FPS).toInt()

private val Ink0 = Color(0xFF16100E)
private val Cream = Color(0xFFF7E9CC)
private val Red = Color(0xFFB83028)
private val Mustard = Color(0xFFF0B33C)
private val Teal = Color(0xFF2E7C7A)
private val Skin = Color(0xFFE8AC76)
private val SkinShade = Color(0xFFB86C46)
private val SkinLight = Color(0xFFFAD6A8)
private val DarkRed = Color(0xFF801E1A)
private val PI_F = PI.toFloat()

/** افکت تصویری هر عملیات شب؛ زمان‌ها با صدای همان عملیات هماهنگ‌اند. */
enum class Fx(
    val seconds: Float,
    val word: String,
    val ground: Color,
    val ray: Color,
    private val jolts: FloatArray = floatArrayOf()
) {
    COURT(2.5f, "بَنگ!", Color(0xFFB83028), Color(0xFF96201C), floatArrayOf(0.9f, 1.2f, 1.45f)),
    SHOTGUN(1.8f, "بوووم!", Color(0xFFD9701E), Color(0xFFB85412), floatArrayOf(0f)),
    HEART(2.2f, "تالاپ تولوپ", Color(0xFF2E7C7A), Color(0xFF246464), floatArrayOf(0.1f, 1.25f)),
    FLAG(2.2f, "ایستادگی!", Color(0xFF4A6B8A), Color(0xFF3B5873)),
    FIST(2.2f, "مشروطه!", Color(0xFFF0B33C), Color(0xFFDE9628)),
    COIN(2.0f, "جِرینگ!", Color(0xFF5B3A6E), Color(0xFF48295A));

    /** جابه‌جایی پله‌ای صفحه (dp) در لحظه‌ی t. */
    fun shake(t: Float): Float {
        val q = frameOf(t) / FPS
        val hit = jolts.any { q >= it - 0.05f && q - it < 0.3f }
        return if (hit) (if (frameOf(t) % 2 == 0) 12f else -12f) else 0f
    }
}

@Composable
fun FxOverlay(fx: Fx, time: () -> Float) {
    val measurer = rememberTextMeasurer()
    // لمس‌ها هنگام افکت گرفته می‌شوند
    Canvas(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } }) {
        val f = frameOf(time())
        val t = f / FPS
        backdrop(fx, f)
        when (fx) {
            Fx.COURT -> {
                bullet(t, 0f, 0.30f, 0.42f, 0, f)
                bullet(t, 0.33f, 0.72f, 0.55f, 1, f)
                bullet(t, 0.55f, 0.40f, 0.74f, 2, f)
            }
            Fx.SHOTGUN -> blast(t, f)
            Fx.HEART -> heart(t)
            Fx.FLAG -> flag(t)
            Fx.FIST -> fist(t)
            Fx.COIN -> coin(t / fx.seconds, f)
        }
        grain(f)
        word(measurer, fx.word, f)
        frameBorder()
    }
}

/** واحد طراحی: عرض صفحه ۴۰۰ واحد است. */
private val DrawScope.u get() = size.width / 400f

/** پرتوهای چرخان و نقطه‌چین چاپی. */
private fun DrawScope.backdrop(fx: Fx, f: Int) {
    drawRect(fx.ground)
    val far = size.width + size.height
    repeat(16) { k ->
        val a = k * PI_F / 8 + f * 0.07f
        val b = a + PI_F / 16
        val p = Path()
        p.moveTo(center.x, center.y)
        p.lineTo(center.x + far * cos(a), center.y + far * sin(a))
        p.lineTo(center.x + far * cos(b), center.y + far * sin(b))
        p.close()
        drawPath(p, fx.ray)
    }
    val step = 18 * u
    var y = 0f
    var row = 0
    while (y < size.height) {
        var x = (row % 2) * step / 2
        val r = step * 0.3f * (y / size.height)
        while (x < size.width) {
            drawCircle(Ink0, r, Offset(x, y))
            x += step
        }
        y += step
        row++
    }
}

private fun DrawScope.grain(f: Int) {
    val rnd = kotlin.random.Random(f)
    repeat(80) {
        val at = Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height)
        drawCircle(if (rnd.nextBoolean()) Cream else Ink0, rnd.nextFloat() * 2.4f * u, at)
    }
}

private fun DrawScope.frameBorder() {
    fun box(inset: Float, width: Float, color: Color) = drawRect(
        color, Offset(inset, inset), Size(size.width - 2 * inset, size.height - 2 * inset), style = Stroke(width)
    )
    box(6 * u, 14 * u, Ink0)
    box(14 * u, 5 * u, Cream)
}

/** نوشته‌ی صدا به سبک کمیک: درشت، کج، با دور کلفت. */
private fun DrawScope.word(measurer: TextMeasurer, text: String, f: Int) {
    fun measure(px: Float) = measurer.measure(
        text, TextStyle(fontFamily = Display, fontSize = px.toSp(), textDirection = TextDirection.Rtl),
        softWrap = false, maxLines = 1
    )
    val base = 92 * u
    val fit = (320 * u / measure(base).size.width).coerceAtMost(1f)
    val pop = when (f) {
        0 -> 1.35f
        1 -> 0.85f
        else -> 1f
    }
    val layout = measure(base * fit * pop)
    val mid = Offset(center.x, (center.y - 225 * u).coerceAtLeast(90 * u))
    val at = Offset(mid.x - layout.size.width / 2f, mid.y - layout.size.height / 2f)
    val outline = Stroke(17 * u, join = StrokeJoin.Round)
    rotate(if (f % 2 == 0) -8f else -6f, mid) {
        drawText(layout, Ink0, at + Offset(7 * u, 8 * u), drawStyle = outline)
        drawText(layout, Ink0, at, drawStyle = outline)
        drawText(layout, Cream, at, drawStyle = Fill)
    }
}

private fun DrawScope.inked(path: Path, color: Color, width: Float = 5f) {
    drawPath(path, color, style = Fill)
    drawPath(path, Ink0, style = Stroke(width * u, join = StrokeJoin.Round))
}

private fun DrawScope.star(c: Offset, outer: Float, inner: Float, points: Int, color: Color, turn: Float) {
    val p = Path()
    repeat(points * 2) { i ->
        val r = if (i % 2 == 0) outer else inner
        val a = i * PI_F / points + turn
        val x = c.x + r * cos(a)
        val y = c.y + r * sin(a)
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    inked(p, color)
}

private fun DrawScope.bullet(t: Float, at: Float, fx: Float, fy: Float, seed: Int, f: Int) {
    if (t < at - 0.05f) return
    val fresh = t - at < 0.2f
    val c = Offset(size.width * fx, size.height * fy)
    star(c, (if (fresh) 85 else 58) * u, (if (fresh) 45 else 26) * u, 11, Mustard, seed + (f % 2) * 0.15f)
    if (fresh) star(c, 52 * u, 26 * u, 9, Cream, seed.toFloat())
    drawCircle(Ink0, 18 * u, c)
}

/** انفجار بزرگ شاتگان با ساچمه‌ها. */
private fun DrawScope.blast(t: Float, f: Int) {
    val wobble = (f % 2) * 0.12f
    val big = if (t < 0.25f) 1.25f else 1f
    star(center, 180 * u * big, 100 * u * big, 13, Red, wobble)
    star(center, 125 * u * big, 70 * u * big, 11, Mustard, -wobble)
    star(center, 70 * u * big, 38 * u * big, 9, Cream, wobble)
    val rnd = kotlin.random.Random(3)
    repeat(14) {
        val a = rnd.nextFloat() * 2 * PI_F
        val d = (60 + rnd.nextFloat() * 120) * u
        drawCircle(Ink0, (6 + rnd.nextFloat() * 6) * u, center + Offset(cos(a) * d, sin(a) * d))
    }
}

private fun DrawScope.heartShape(c: Offset, s: Float, color: Color) {
    val p = Path()
    repeat(40) { i ->
        val a = i * PI_F / 20
        val x = c.x + s * 16 * sin(a) * sin(a) * sin(a)
        val y = c.y - s * (13 * cos(a) - 5 * cos(2 * a) - 2 * cos(3 * a) - cos(4 * a))
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    inked(p, color)
}

/** قلب تپنده و نوار قلب با دو ضربان. */
private fun DrawScope.heart(t: Float) {
    val beating = (t >= 0.1f && t < 0.45f) || (t >= 1.05f && t < 1.4f)
    val s = 5 * u * (if (beating) 1.3f else 1f)
    val c = center - Offset(0f, 80 * u)
    heartShape(c + Offset(8 * u, 8 * u), s, Ink0)
    heartShape(c, s, Red)
    val beat = floatArrayOf(0f, 0f, .07f, -.05f, .11f, 0f, .15f, .06f, .19f, -.36f, .24f, .25f, .28f, 0f, .36f, -.09f, .42f, 0f, .5f, 0f)
    val reach = size.width * (t / 1.6f).coerceAtMost(1f)
    val line = Path()
    line.moveTo(0f, center.y + 40 * u)
    for (half in 0..1) for (i in beat.indices step 2) {
        val x = (half * 0.5f + beat[i]) * size.width
        if (x <= reach) line.lineTo(x, center.y + 40 * u + beat[i + 1] * size.width * 0.8f)
    }
    drawPath(line, Ink0, style = Stroke(15 * u, join = StrokeJoin.Round))
    drawPath(line, Cream, style = Stroke(7 * u, join = StrokeJoin.Round))
}

/** پرچم سفیدی که پله‌پله می‌چرخد و بعد موج می‌خورد. */
private fun DrawScope.flag(t: Float) {
    val turn = (t / 1.2f).coerceAtMost(1f)
    rotate(720f * (1f - (1f - turn) * (1f - turn)), center) {
        val top = center - Offset(110 * u, 160 * u)
        drawLine(Ink0, top, top + Offset(0f, 360 * u), 22 * u)
        drawLine(Mustard, top, top + Offset(0f, 360 * u), 12 * u)
        drawCircle(Mustard, 16 * u, top)
        drawCircle(Ink0, 16 * u, top, style = Stroke(5 * u))
        val edge = (0..230 step 10).map {
            top + Offset((8 + it) * u, (25 + 20 * sin(it / 34f - t * 9f) * (it / 230f)) * u)
        }
        fun cloth(shift: Offset): Path {
            val p = Path()
            p.moveTo(edge[0].x + shift.x, edge[0].y + shift.y)
            edge.forEach { p.lineTo(it.x + shift.x, it.y + shift.y) }
            edge.asReversed().forEach { p.lineTo(it.x + shift.x, it.y + 140 * u + shift.y) }
            p.close()
            return p
        }
        drawPath(cloth(Offset(10 * u, 10 * u)), Ink0)
        inked(cloth(Offset.Zero), Cream)
    }
}

/** مشت گره‌کرده به سبک پوسترهای انقلابی که از پایین بالا می‌آید. */
private fun DrawScope.fist(t: Float) {
    val k = 1.7f * u
    val p = (t / 0.55f).coerceAtMost(1f)
    val rise = 1f - (1f - p) * (1f - p) * (1f - p)
    val left = center.x - 105 * k
    val top = size.height - (size.height - center.y + 130 * k) * rise
    val paths = fistShapes.map { Triple(spline(it.points, true, left, top, k), it.color, it.edge) }
    paths.forEach { (path, _, edge) ->
        if (edge) drawPath(Path().apply { addPath(path, Offset(9 * k, 9 * k)) }, Ink0)
    }
    paths.forEach { (path, color, edge) ->
        drawPath(path, color)
        if (edge && color != SkinLight) drawPath(path, Ink0, style = Stroke(4.5f * k, join = StrokeJoin.Round))
    }
    fistLines.forEach {
        drawPath(spline(it.points, false, left, top, k), it.color, style = Stroke(3.6f * k, join = StrokeJoin.Round, cap = StrokeCap.Round))
    }
    fun hatch(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(Ink0, Offset(left + x1 * k, top + y1 * k), Offset(left + x2 * k, top + y2 * k), 2.5f * k)
    repeat(7) { hatch(134 + it * 1.5f, 274f + it * 14, 156 + it * 2f, 258f + it * 14) }
    repeat(4) { hatch(140 + it * 7f, 184f - it * 9, 150 + it * 7f, 172f - it * 9) }
}

/** منحنی نرم که از همه‌ی نقطه‌ها می‌گذرد. */
private fun spline(p: FloatArray, closed: Boolean, left: Float, top: Float, k: Float): Path {
    val n = p.size / 2
    fun at(i: Int, axis: Int) = p[(if (closed) (i + n) % n else i.coerceIn(0, n - 1)) * 2 + axis]
    fun curve(a: Float, b: Float, c: Float, d: Float, t: Float) =
        0.5f * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t)
    val path = Path()
    path.moveTo(left + at(0, 0) * k, top + at(0, 1) * k)
    for (i in 0 until if (closed) n else n - 1) for (s in 1..6) {
        val t = s / 6f
        path.lineTo(
            left + curve(at(i - 1, 0), at(i, 0), at(i + 1, 0), at(i + 2, 0), t) * k,
            top + curve(at(i - 1, 1), at(i, 1), at(i + 1, 1), at(i + 2, 1), t) * k
        )
    }
    if (closed) path.close()
    return path
}

private class Shape(val color: Color, val points: FloatArray, val edge: Boolean = false)

private val fistShapes by lazy {
    listOf(
        Shape(Red, floatArrayOf(56f, 236f, 146f, 232f, 160f, 300f, 176f, 430f, 24f, 430f, 42f, 300f), true),
        Shape(DarkRed, floatArrayOf(120f, 236f, 146f, 232f, 160f, 300f, 176f, 430f, 134f, 430f, 128f, 300f), false),
        Shape(Cream, floatArrayOf(48f, 214f, 100f, 208f, 154f, 210f, 158f, 240f, 100f, 248f, 46f, 244f), true),
        Shape(Skin, floatArrayOf(64f, 170f, 138f, 164f, 140f, 190f, 146f, 213f, 100f, 210f, 56f, 218f, 62f, 194f), true),
        Shape(Skin, floatArrayOf(42f, 96f, 60f, 66f, 108f, 56f, 160f, 66f, 176f, 100f, 170f, 146f, 146f, 186f, 104f, 196f, 66f, 188f, 46f, 156f), true),
        Shape(Skin, floatArrayOf(34f, 62f, 44f, 46f, 62f, 44f, 72f, 58f, 74f, 100f, 68f, 128f, 48f, 132f, 36f, 112f), true),
        Shape(Skin, floatArrayOf(72f, 42f, 82f, 26f, 100f, 24f, 108f, 38f, 110f, 90f, 104f, 128f, 82f, 130f, 73f, 100f), true),
        Shape(Skin, floatArrayOf(108f, 40f, 118f, 27f, 136f, 28f, 144f, 44f, 143f, 92f, 136f, 126f, 114f, 128f, 108f, 94f), true),
        Shape(Skin, floatArrayOf(143f, 54f, 154f, 44f, 170f, 50f, 176f, 70f, 172f, 108f, 162f, 128f, 146f, 124f, 142f, 92f), true),
        Shape(SkinShade, floatArrayOf(66f, 56f, 72f, 60f, 74f, 100f, 68f, 127f, 60f, 128f, 65f, 96f), false),
        Shape(SkinShade, floatArrayOf(101f, 36f, 108f, 40f, 110f, 90f, 104f, 127f, 95f, 128f, 101f, 92f), false),
        Shape(SkinShade, floatArrayOf(137f, 40f, 144f, 46f, 143f, 92f, 136f, 125f, 127f, 126f, 134f, 90f), false),
        Shape(SkinShade, floatArrayOf(166f, 56f, 175f, 72f, 172f, 106f, 162f, 127f, 155f, 124f, 164f, 100f), false),
        Shape(Skin, floatArrayOf(176f, 118f, 158f, 108f, 122f, 112f, 86f, 112f, 62f, 120f, 56f, 134f, 64f, 148f, 84f, 152f, 122f, 148f, 136f, 158f, 130f, 180f, 112f, 196f, 146f, 188f, 170f, 164f), true),
        Shape(SkinShade, floatArrayOf(72f, 143f, 92f, 146f, 124f, 140f, 146f, 152f, 142f, 172f, 128f, 188f, 150f, 176f, 162f, 156f, 168f, 128f, 158f, 144f, 140f, 138f, 112f, 138f, 84f, 140f), false),
        Shape(SkinLight, floatArrayOf(66f, 127f, 74f, 122f, 88f, 120f, 88f, 128f, 76f, 130f, 68f, 134f), true)
    )
}

private val fistLines by lazy {
    listOf(
        Shape(Ink0, floatArrayOf(40f, 84f, 54f, 80f, 68f, 84f)),
        Shape(Ink0, floatArrayOf(78f, 70f, 91f, 66f, 105f, 70f)),
        Shape(Ink0, floatArrayOf(113f, 70f, 126f, 67f, 140f, 72f)),
        Shape(Ink0, floatArrayOf(148f, 82f, 159f, 79f, 171f, 84f)),
        Shape(Ink0, floatArrayOf(104f, 120f, 108f, 132f, 104f, 142f)),
        Shape(Ink0, floatArrayOf(132f, 156f, 146f, 150f, 152f, 138f)),
        Shape(Ink0, floatArrayOf(78f, 196f, 92f, 206f, 94f, 212f)),
        Shape(Ink0, floatArrayOf(124f, 194f, 116f, 208f)),
        Shape(SkinLight, floatArrayOf(45f, 56f, 54f, 50f, 62f, 52f)),
        Shape(SkinLight, floatArrayOf(83f, 35f, 92f, 31f, 100f, 34f)),
        Shape(SkinLight, floatArrayOf(118f, 36f, 127f, 33f, 136f, 37f)),
        Shape(SkinLight, floatArrayOf(153f, 54f, 162f, 52f, 169f, 58f)),
        Shape(Ink0, floatArrayOf(68f, 262f, 76f, 300f, 70f, 340f)),
        Shape(Ink0, floatArrayOf(110f, 258f, 104f, 296f, 108f, 330f)),
        Shape(Mustard, floatArrayOf(58f, 226f, 100f, 222f, 146f, 224f))
    )
}

/** سکه‌ای که در هوا می‌چرخد و با جرقه ناپدید می‌شود. */
private fun DrawScope.coin(p: Float, f: Int) {
    val c = Offset(center.x, size.height * (0.75f - 0.45f * sin(p * PI_F * 0.6f)))
    if (p > 0.8f) {
        star(c, 110 * u * (p - 0.55f) * 2, 25 * u, 8, Cream, f * 0.3f)
        return
    }
    val r = 80 * u
    val wide = abs(cos(p * 6f * PI_F)).coerceAtLeast(0.12f)
    fun oval(k: Float, at: Offset, color: Color, edge: Boolean) {
        val s = Size(2 * r * k * wide, 2 * r * k)
        val corner = at - Offset(s.width / 2, s.height / 2)
        drawOval(color, corner, s)
        if (edge) drawOval(Ink0, corner, s, style = Stroke(5 * u))
    }
    oval(1f, c + Offset(10 * u, 10 * u), Ink0, false)
    oval(1f, c, Mustard, true)
    oval(0.72f, c, Color(0xFFE09A22), true)
    repeat(8) {
        val a = it * PI_F / 4
        drawLine(Ink0, c, c + Offset(cos(a) * r * 0.5f * wide, sin(a) * r * 0.5f), 6 * u)
    }
}
