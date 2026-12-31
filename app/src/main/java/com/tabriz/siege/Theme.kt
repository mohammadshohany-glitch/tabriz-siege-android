package com.tabriz.siege

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// پالت pulp: کرم، مشکی، قرمز خون، خردلی و سبزآبی
val Gold = Color(0xFFF0B33C)
val Turquoise = Color(0xFF5CC2BC)
val Crimson = Color(0xFFF0645A)
val Blood = Color(0xFFB83028)
val Parchment = Color(0xFFF7E9CC)
val Lapis = Color(0xFF241A16)
val Night = Color(0xFF120D0B)
val Ink = Color(0xFF16100E)
val PanelColor = Color(0xF01E1512)
val AlarmColor = Color(0xF0571914)

/** فونت پوستری برای تیترها. */
val Display = FontFamily(Font(R.font.lalezar, FontWeight.Normal))

private val Vazir = FontFamily(
    Font(R.font.vazir_regular, FontWeight.Normal),
    Font(R.font.vazir_medium, FontWeight.Medium),
    Font(R.font.vazir_bold, FontWeight.Bold),
    Font(R.font.vazir_black, FontWeight.Black)
)

@Composable
fun SiegeTheme(content: @Composable () -> Unit) {
    val base = Typography()
    fun TextStyle.v() = copy(fontFamily = Vazir)
    fun TextStyle.d() = copy(fontFamily = Display)
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold, onPrimary = Ink, secondary = Turquoise, onSecondary = Ink,
            secondaryContainer = Gold, onSecondaryContainer = Ink,
            background = Night, onBackground = Parchment, surface = Lapis, onSurface = Parchment,
            surfaceVariant = Color(0xFF33241E), onSurfaceVariant = Parchment,
            outline = Color(0x99F0B33C), error = Crimson
        ),
        typography = Typography(
            headlineLarge = base.headlineLarge.d(), headlineMedium = base.headlineMedium.d(),
            headlineSmall = base.headlineSmall.d(), titleLarge = base.titleLarge.d(),
            titleMedium = base.titleMedium.v(), titleSmall = base.titleSmall.v(),
            bodyLarge = base.bodyLarge.v(), bodyMedium = base.bodyMedium.v(), bodySmall = base.bodySmall.v(),
            labelLarge = base.labelLarge.v(), labelMedium = base.labelMedium.v(), labelSmall = base.labelSmall.v()
        ),
        content = content
    )
}

/** زمینه‌ی لاجوردی با نقش ستاره‌ی هشت‌پر کاشی تبریز. */
@Composable
fun TileBackground(night: Boolean, content: @Composable BoxScope.() -> Unit) {
    val colors = if (night) listOf(Color(0xFF02030A), Night, Color(0xFF0B1030))
    else listOf(Color(0xFF1B2A5C), Color(0xFF111A3D), Night)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors))) {
        Canvas(Modifier.fillMaxSize()) {
            val cell = 72.dp.toPx()
            val star = Path()
            for (i in 0 until 16) {
                val a = i * PI / 8
                val r = if (i % 2 == 0) cell * 0.42f else cell * 0.30f
                val x = (r * cos(a)).toFloat()
                val y = (r * sin(a)).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            var y = 0f
            while (y < size.height + cell) {
                var x = 0f
                while (x < size.width + cell) {
                    val p = Path().apply { addPath(star, Offset(x, y)) }
                    drawPath(p, Gold.copy(alpha = if (night) 0.04f else 0.07f), style = Stroke(1.dp.toPx()))
                    x += cell
                }
                y += cell
            }
        }
        content()
    }
}

private val frameShape = CutCornerShape(12.dp)

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    color: Color = Color(0xE6151F45),
    accent: Color = Gold,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(frameShape)
            .background(color)
            .border(1.dp, accent.copy(alpha = 0.65f), frameShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun GoldButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled, shape = frameShape,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) { Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, enabled = enabled, shape = frameShape,
        border = BorderStroke(1.dp, Gold.copy(alpha = if (enabled) 0.8f else 0.3f)),
        modifier = modifier.heightIn(min = 46.dp)
    ) { Text(text) }
}

@Composable
fun Heading(text: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black,
            color = Gold, textAlign = TextAlign.Center
        )
        if (subtitle != null) {
            Text(
                subtitle, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun roleDrawableRes(role: Role): Int = when (role) {
    Role.AYN_AL_DAWLA -> R.drawable.ayn_al_dawla
    Role.RAHIM_KHAN -> R.drawable.rahim_khaan
    Role.SPY -> R.drawable.the_spy
    Role.MIR_HASHEM -> R.drawable.mir_hashem
    Role.SATTAR_KHAN -> R.drawable.sattar_khan
    Role.BAQER_KHAN -> R.drawable.baqer_khan
    Role.HAKIM -> R.drawable.the_hakim
    Role.BAZAAR_INFORMANT -> R.drawable.bazaar_informant
    Role.BASKERVILLE -> R.drawable.baskerville
    Role.SEQAT_OL_ISLAM -> R.drawable.seqat_ol_islam
    Role.MOJAHED -> R.drawable.the_mojahed
}

fun teamColor(team: Team) = if (team == Team.COURT) Crimson else Turquoise

@Composable
fun CardArt(role: Role, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(roleDrawableRes(role)),
        contentDescription = role.title,
        contentScale = ContentScale.Fit,
        modifier = modifier.aspectRatio(0.75f).clip(CutCornerShape(6.dp))
    )
}

@Composable
fun Avatar(name: String, color: Color = Gold) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)).border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(name.take(1), color = color, fontWeight = FontWeight.Black, fontSize = 18.sp) }
}
