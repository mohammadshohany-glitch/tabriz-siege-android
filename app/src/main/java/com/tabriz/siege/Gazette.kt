package com.tabriz.siege

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFDECFAA)
private val Print = Color(0xFF221C16)
private val PrintRed = Color(0xFF96201A)

fun fa(n: Int) = n.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

/** خبرنامه‌ی انجمن؛ فقط در پایان بازی. */
@Composable
fun Gazette(game: Game) {
    val city = game.winner == Team.CONSTITUTIONALISTS
    Column(
        Modifier.fillMaxWidth().background(Paper).border(1.dp, Print).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Line("آزادی  •  مساوات  •  برادری", 12, bold = true)
        Rule()
        Big("انجمن", 72, Print)
        Rule()
        Line("روزنامه‌ی ملی تبریز  •  شماره‌ی آخر  •  ۱۲۸۷ خورشیدی", 12)
        Rule()
        Big(if (city) "محاصره‌ی تبریز" else "دربار، تبریز را", 36, Print)
        Big(if (city) "شکسته شد!" else "تصرف کرد!", 46, PrintRed)
        Line(game.endReason.ifEmpty { game.winnerMessage }, 15, bold = true)
        Rule()
        Big("کارنامه‌ی محاصره", 24, Print)
        val bread = maxOf(0, game.bread + game.held)
        Stat("روزهای مقاومت", fa(game.day))
        Stat("نانِ باقی‌مانده", if (bread == 0) "هیچ" else fa(bread))
        Stat("جان‌باختگان شب", fa(game.fallen.count { it.startsWith("n|") }))
        Stat("خروج در روز", fa(game.fallen.count { !it.startsWith("n|") }))
        Stat("خرابکاری در انبار", "${fa(game.sabotageCount)} از ۲")
        Stat("نجات به دست حکیم", fa(game.hakimSaves))
        Rule()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Big("ایستادگان", 20, Print)
                game.players.filter { it.alive }.forEach { Line("${it.name} — ${it.role.title}", 13, bold = true) }
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Big("رفتگان", 20, Print)
                game.fallen.forEach {
                    val f = it.split("|")
                    if (f.size == 4) {
                        val how = when (f[0]) { "n" -> "شب"; "v" -> "رأی، روز"; "d" -> "داوطلب، روز"; else -> "اخراج، روز" }
                        Line("${f[1]} — ${f[2]} ($how ${fa(f[3].toIntOrNull() ?: 0)})", 12)
                    }
                }
            }
        }
        Rule()
        Big(if (city) "«تبریز بیدار است.»" else "«تاریخ فراموش نخواهد کرد.»", 22, Print)
    }
}

@Composable
private fun Line(text: String, size: Int, bold: Boolean = false) = Text(
    text, color = Print, fontSize = size.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
    textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 2.dp)
)

@Composable
private fun Big(text: String, size: Int, color: Color) = Text(
    text, color = color, textAlign = TextAlign.Center,
    style = MaterialTheme.typography.headlineMedium.copy(fontSize = size.sp, lineHeight = (size * 1.35f).sp)
)

@Composable
private fun Rule(gap: Dp = 6.dp) {
    Spacer(Modifier.height(gap))
    Box(Modifier.fillMaxWidth().height(3.dp).background(Print))
    Spacer(Modifier.height(2.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(Print))
    Spacer(Modifier.height(gap))
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Print, fontSize = 15.sp)
        Canvas(Modifier.weight(1f).height(4.dp).padding(horizontal = 10.dp)) {
            drawLine(
                Print, Offset(0f, size.height), Offset(size.width, size.height), 3.dp.toPx(), StrokeCap.Round,
                PathEffect.dashPathEffect(floatArrayOf(1f, 8.dp.toPx()))
            )
        }
        Text(value, color = Print, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}
