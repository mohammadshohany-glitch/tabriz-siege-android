package com.tabriz.siege

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class Scene(val top: Color, val bottom: Color, val orb: Color) {
    DAWN(Color(0xFF7A231D), Color(0xFFE2782F), Color(0xFFF7E9CC)),
    DAY(Color(0xFFB83028), Color(0xFFF0B33C), Color(0xFFF7E9CC)),
    VOTE(Color(0xFF16100E), Color(0xFFB83028), Color(0xFFF0B33C)),
    NIGHT(Color(0xFF0B1216), Color(0xFF1F5E66), Color(0xFFF7E9CC))
}

/** سربرگ هر مرحله: آسمان تبریز و سایه‌ی ارگ علیشاه. */
@Composable
fun Banner(scene: Scene, title: String, subtitle: String? = null) {
    val pulse by rememberInfiniteTransition(label = "sky").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "pulse"
    )
    val shape = CutCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Box(
        Modifier.fillMaxWidth().padding(bottom = 8.dp).height(116.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(scene.top, scene.bottom)))
            .border(3.dp, Parchment, shape)
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val orb = Offset(w * 0.14f, h * 0.28f)
            drawCircle(scene.orb.copy(alpha = 0.12f + 0.12f * pulse), 24.dp.toPx() + 6.dp.toPx() * pulse, orb)
            drawCircle(scene.orb, 14.dp.toPx(), orb)
            if (scene == Scene.NIGHT) {
                drawCircle(scene.top, 12.dp.toPx(), orb + Offset(6.dp.toPx(), -4.dp.toPx()))
                for (i in 0 until 22) {
                    val star = Offset(w * ((i * 37 % 101) / 101f), h * 0.6f * ((i * 53 % 97) / 97f))
                    drawCircle(Color.White.copy(alpha = if (i % 2 == 0) pulse else 1f - pulse), 1.3.dp.toPx(), star)
                }
            }
            val wall = Color(0xFF120B08)
            drawRect(wall, Offset(0f, h * 0.86f), Size(w, h * 0.14f))
            var x = 0f
            while (x < w) {
                drawRect(wall, Offset(x, h * 0.81f), Size(7.dp.toPx(), h * 0.06f))
                x += 14.dp.toPx()
            }
            // برج‌های ارگ
            for ((at, tall) in listOf(0.72f to 0.42f, 0.80f to 0.55f, 0.90f to 0.34f)) {
                val tw = w * 0.07f
                drawRoundRect(wall, Offset(w * at, h * (1f - tall)), Size(tw, h * tall), CornerRadius(tw / 3))
            }
        }
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title, color = Parchment, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineMedium.copy(shadow = Shadow(Ink, Offset(5f, 5f), 1f))
            )
            if (subtitle != null) Text(
                subtitle, color = Parchment, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                style = MaterialTheme.typography.bodySmall.copy(shadow = Shadow(Ink, Offset(2f, 2f), 3f))
            )
        }
    }
}

/** پیشرفت مراحل شب. */
@Composable
fun StepDots(game: Game) {
    val steps = NightStep.entries.filter { Engine.isStepAvailable(game, it) }
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        steps.forEach {
            val color = when {
                it == game.step -> Gold
                it.ordinal < game.step.ordinal -> Turquoise
                else -> Color(0x55FFFFFF)
            }
            Box(Modifier.size(if (it == game.step) 12.dp else 8.dp).clip(CircleShape).background(color))
        }
    }
}
