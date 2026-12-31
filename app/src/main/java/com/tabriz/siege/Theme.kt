package com.tabriz.siege

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import kotlin.math.sin
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
        ),        // رنگ پیش‌فرض متن؛ بدون این، متن‌ها سیاه می‌شدند
        content = { CompositionLocalProvider(LocalContentColor provides Parchment, content = content) }
    )
}

/** زمینه‌ی پوستری تبریز برای روز و شب. */
@Composable
fun TileBackground(night: Boolean, content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Night)) {
        Image(
            painter = painterResource(if (night) R.drawable.bg_night else R.drawable.bg_day),
            contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
        )
        Lighting(night)
        content()
    }
}

/** نور صحنه: چراغ لرزان در شب، آفتاب مایل در روز، و تاریکی لبه‌ها. */
@Composable
private fun Lighting(night: Boolean) {
    val flicker by rememberInfiniteTransition(label = "lamp").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1700), RepeatMode.Reverse), label = "flicker"
    )
    Canvas(Modifier.fillMaxSize()) {
        val lamp = Offset(size.width * 0.5f, size.height * 0.08f)
        if (night) {
            val glow = 0.16f + 0.05f * sin(flicker * 17f) + 0.04f * flicker
            drawRect(Brush.radialGradient(listOf(Color(0xFFFFA63D).copy(alpha = glow), Color.Transparent), lamp, size.width * 0.95f))
        } else {
            drawRect(
                Brush.linearGradient(
                    0f to Color(0x40FFE9B0), 0.35f to Color.Transparent,
                    0.5f to Color(0x14FFE9B0), 0.65f to Color.Transparent,
                    start = Offset.Zero, end = Offset(size.width, size.height * 0.8f)
                )
            )
        }
        drawRect(
            Brush.radialGradient(
                0.55f to Color.Transparent, 1f to Color(0xB0000000),
                center = center, radius = size.height * 0.68f
            )
        )
    }
}

private val frameShape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)

/** سایه‌ی سخت چاپی پشت هر قطعه. */
private fun Modifier.hardShadow(shape: Shape, depth: Dp) = drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(depth.toPx(), depth.toPx()) { drawOutline(outline, Color(0x99000000)) }
}

private fun lit(color: Color) = Brush.verticalGradient(
    listOf(lerp(color, Color.White, 0.1f), color, lerp(color, Color.Black, 0.2f))
)

/** لبه‌ی برجسته: روشن از بالا-چپ، تاریک در پایین-راست. */
private fun bevel(accent: Color) = Brush.linearGradient(
    listOf(lerp(accent, Color.White, 0.55f), accent, lerp(accent, Color.Black, 0.5f))
)

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    color: Color = PanelColor,
    accent: Color = Gold,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .hardShadow(frameShape, 4.dp)
            .clip(frameShape)
            .background(lit(color))
            .border(2.dp, bevel(accent), frameShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun GoldButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    // دکمه‌ی سخت و برجسته که هنگام لمس فرو می‌رود
    val sink by animateDpAsState(if (pressed || !enabled) 4.dp else 0.dp, label = "sink")
    val face = if (enabled) Blood else Lapis
    Box(modifier.fillMaxWidth().padding(bottom = 2.dp)) {
        Box(Modifier.matchParentSize().padding(top = 5.dp).clip(frameShape).background(Color(0xFF3A0D0A)))
        Box(
            Modifier
                .padding(top = sink, bottom = 5.dp - sink)
                .fillMaxWidth()
                .clip(frameShape)
                .background(lit(face))
                .drawBehind {
                    // بازتاب نور روی نیمه‌ی بالا
                    drawRect(Color.White.copy(alpha = if (enabled) 0.11f else 0.03f), size = Size(size.width, size.height * 0.42f))
                }
                .border(2.dp, bevel(if (enabled) Parchment else Color(0xFF6A5A4A)), frameShape)
                .clickable(touch, indication = null, enabled = enabled, onClick = onClick)
                .heightIn(min = 54.dp)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text, textAlign = TextAlign.Center,
                color = if (enabled) Parchment else Parchment.copy(alpha = 0.55f),
                style = MaterialTheme.typography.titleLarge.copy(shadow = Shadow(Ink, Offset(3f, 3f), 1f))
            )
        }
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, enabled = enabled, shape = frameShape,
        border = BorderStroke(1.5.dp, bevel(if (enabled) Gold else Color(0xFF6A5A4A))),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PanelColor, contentColor = Parchment,
            disabledContainerColor = PanelColor, disabledContentColor = Parchment.copy(alpha = 0.4f)
        ),
        modifier = modifier.heightIn(min = 46.dp)
    ) { Text(text) }
}

@Composable
fun Heading(text: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text, style = MaterialTheme.typography.headlineSmall, textDecoration = TextDecoration.Underline,
            color = Gold, textAlign = TextAlign.Center
        )
        if (subtitle != null) {
            Text(
                subtitle, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center,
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
    val shape = CutCornerShape(6.dp)
    Image(
        painter = painterResource(roleDrawableRes(role)),
        contentDescription = role.title,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .aspectRatio(0.75f)
            .hardShadow(shape, 5.dp)
            .clip(shape)
            .drawWithContent {
                drawContent()
                // برق ملایم روی کارت
                drawRect(
                    Brush.linearGradient(
                        0.2f to Color.Transparent, 0.38f to Color(0x2EFFFFFF), 0.55f to Color.Transparent,
                        start = Offset.Zero, end = Offset(size.width, size.height)
                    )
                )
            }
            .border(2.dp, bevel(Gold), shape)
    )
}

@Composable
fun Avatar(name: String, color: Color = Gold) {
    Box(
        Modifier
            .size(42.dp)
            .hardShadow(CircleShape, 3.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(lerp(color, Color.White, 0.45f), color, lerp(color, Color.Black, 0.45f)))
            )
            .border(1.5.dp, bevel(color), CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(name.take(1), color = Ink, fontWeight = FontWeight.Black, fontSize = 18.sp) }
}
