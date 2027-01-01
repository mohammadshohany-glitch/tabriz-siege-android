package com.tabriz.siege

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** صفحه‌ی معرفی‌نامه. */
@Composable
fun HomeScreen(hasGame: Boolean, onContinue: () -> Unit, onNew: () -> Unit, onGuide: () -> Unit, onSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.poster), contentDescription = "محاصره‌ی تبریز",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).graphicsLayer {
                rotationY = Tilt.value.x * 6f
                rotationX = -Tilt.value.y * 4f
            }
        )
        Panel {
            Text(
                "تبریز، ۱۲۸۷ خورشیدی", color = Gold, style = MaterialTheme.typography.titleLarge,
                textDecoration = TextDecoration.Underline
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "مجلس به توپ بسته شده و استبداد برگشته است. تنها تبریز هنوز ایستاده؛ شهری در محاصره که هر روز " +
                    "نانش کمتر می‌شود. مشروطه‌خواهان باید عوامل دربار را که میانشان پنهان شده‌اند پیدا کنند، " +
                    "پیش از آنکه نان تمام شود یا شهر از درون سقوط کند.",
                lineHeight = 26.sp
            )
            Text("خائن میان شماست.", color = Crimson, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
        }
        if (hasGame) GoldButton("ادامه‌ی بازی", onClick = onContinue)
        if (hasGame) GhostButton("بازی جدید", Modifier.fillMaxWidth(), onClick = onNew)
        else GoldButton("بازی جدید", onClick = onNew)
        GhostButton("راهنما و کارت‌ها", Modifier.fillMaxWidth(), onClick = onGuide)
        GhostButton("تنظیمات", Modifier.fillMaxWidth(), onClick = onSettings)
    }
}

@Composable
private fun Stepper(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        GhostButton("−", enabled = value > min) { onChange(value - 1) }
        Text("$value", Modifier.width(44.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Black, fontSize = 20.sp)
        GhostButton("+", enabled = value < max) { onChange(value + 1) }
    }
}

@Composable
fun SetupScreen(settings: Settings, hasRunningGame: Boolean, onChange: (Settings) -> Unit, onStart: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var confirmStart by rememberSaveable { mutableStateOf(false) }

    val count = settings.names.size
    val mir = settings.includeMirHashem
    val maxCourt = Engine.maxCourt(count, mir)
    val court = settings.courtCount.coerceIn(Engine.minCourt(mir), maxCourt)
    val ready = count >= Engine.MIN_PLAYERS

    fun add() {
        val n = name.trim()
        if (n.isNotEmpty() && n !in settings.names) {
            onChange(settings.copy(names = settings.names + n))
            name = ""
        }
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Heading("اهالی تبریز", "تنظیمات و نام‌ها برای دفعه‌ی بعد می‌ماند") }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it }, singleLine = true,
                        label = { Text("نام بازیکن") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { add() }),
                        isError = name.trim() in settings.names,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    GhostButton("افزودن", enabled = name.isNotBlank() && name.trim() !in settings.names) { add() }
                }
            }
            itemsIndexed(settings.names) { i, n ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(n)
                        Spacer(Modifier.width(10.dp))
                        Text(n, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onChange(settings.copy(names = settings.names.filterIndexed { j, _ -> j != i })) }) {
                            Icon(Icons.Default.Close, "حذف $n", tint = Crimson)
                        }
                    }
                }
            }
            item {
                Panel {
                    Text("$count بازیکن  •  دربار $court  •  مشروطه ${maxOf(0, count - court)}", color = Gold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Stepper("تعداد درباری‌ها", court, Engine.minCourt(mir), maxCourt) { onChange(settings.copy(courtCount = it)) }
                    Stepper("نان شهر در شروع بازی", settings.bread, 1, Engine.MAX_BREAD) { onChange(settings.copy(bread = it)) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("حضور میرهاشم", Modifier.weight(1f))
                        Switch(mir, onCheckedChange = {
                            onChange(settings.copy(includeMirHashem = it, courtCount = if (it) maxOf(3, court) else court))
                        })
                    }
                    if (ready) {
                        val pool = Engine.rolePool(count, court, mir).groupingBy { it }.eachCount()
                        Text(
                            "نقش‌ها: " + pool.entries.joinToString("، ") { (r, c) -> if (c > 1) "${r.title} ×$c" else r.title },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            item {
                TextButton(onClick = { confirmReset = true }) { Text("بازگشت به پیش‌فرض (پاک کردن نام‌ها و تنظیمات)", color = Crimson) }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton(
            if (ready) "پخش نقش‌ها" else "دست‌کم ${Engine.MIN_PLAYERS} بازیکن لازم است",
            enabled = ready
        ) { if (hasRunningGame) confirmStart = true else onStart() }
    }

    if (confirmReset) Confirm("همه‌ی نام‌ها و تنظیمات به حالت اول برگردند؟", { confirmReset = false }) { onChange(Settings()) }
    if (confirmStart) Confirm("بازی نیمه‌کاره پاک می‌شود. بازی جدید شروع شود؟", { confirmStart = false }, onStart)
}

@Composable
fun Confirm(text: String, onDismiss: () -> Unit, onYes: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = { TextButton(onClick = { onDismiss(); onYes() }) { Text("بله") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("نه") } }
    )
}

private val rules = listOf(
    "هدف" to "مشروطه‌خواهان: بیرون راندن همه‌ی درباری‌ها.\nدربار: تمام شدن نان شهر، یا این‌که هم تعداد و هم وزن رأیشان از مشروطه‌خواهان کمتر نباشد (رأی دوبرابرِ وارث، شهر را در بازی نگه می‌دارد).",
    "آغاز بازی" to "هر بازیکن کارتش را مخفیانه می‌بیند. روز معارفه چالش و رأی‌گیری ندارد و در شب معارفه درباری‌ها هم را می‌شناسند.",
    "روز" to "راوی خبر صبح را می‌خواند. هر کس یک دقیقه صحبت و یک چالش ۳۰ ثانیه‌ای دارد. سپس رأی‌گیری: هر کس دست‌کم نصف آرا را بگیرد یک دقیقه دفاع می‌کند و بعد رأی‌گیری دوباره انجام می‌شود. در تساوی، اگر یکی داوطلبانه بیرون نرود شهر یک نان از دست می‌دهد. نوبت صحبت هر کس در هر روز فقط یک بار است. نقش کسی که از بازی خارج می‌شود اعلام نمی‌شود.",
    "شب" to "دربار یکی از سه کار را انتخاب می‌کند: قتل، خرابکاری (حداکثر دو بار و فقط با زنده بودن رحیم‌خان) یا حس ششم (حدس درست نقش، هدف را حذف می‌کند). سپس نقش‌های شهر به ترتیب بیدار می‌شوند.",
    "استعلام خبرچین" to "نتیجه‌ی مثبت صبح اعلام می‌شود: «فلانی دیشب در بازار با کیسه‌ی آرد دیده شد».\nمثبت: رحیم‌خان، جاسوس، میرهاشم، باسکرویل و ثقةالاسلام.\nمنفی: عین‌الدوله، ستارخان، باقرخان، حکیم و مجاهد.",
    "دفاع و رأی دوم" to "اگر یک نفر به دفاع برود، برای اخراجش دست‌کم نصف آرا لازم است. اگر دو نفر یا بیشتر باشند، هر کس رأی بیشتری بگیرد خارج می‌شود، حتی با یک رأی.",
    "برکت نان" to "با خروج ثقةالاسلام یا رحیم‌خان، هر کدام یک نان به شهر اضافه می‌شود.",
    "دو سردار" to "اگر ستارخان و باقرخان هر دو از بازی خارج شوند، یک نان از شهر کم می‌شود."
)

@Composable
fun GuideScreen(onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab, containerColor = Lapis, contentColor = Gold) {
            listOf("قوانین", "کارت‌ها و تاریخ").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontWeight = FontWeight.Bold) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (tab == 0) {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rules) { (title, body) ->
                    Panel {
                        Text(title, color = Gold, style = MaterialTheme.typography.titleLarge, textDecoration = TextDecoration.Underline)
                        Text(body, lineHeight = 25.sp)
                    }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(Role.entries) { role ->
                    Panel(accent = teamColor(role.team)) {
                        CardArt(role, Modifier.fillMaxWidth(0.75f).align(Alignment.CenterHorizontally))
                        Heading(role.title, role.team.title)
                        Text(role.abilitySummary, color = teamColor(role.team), fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        Text("برگی از تاریخ", color = Gold, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                        Text(role.history, lineHeight = 25.sp, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton("بازگشت", onClick = onBack)
    }
}

/** چند ثانیه‌ی اول: لوگو و نام سازنده. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(900))
        delay(2300)
        onDone()
    }
    Column(
        Modifier.fillMaxSize().background(Night).padding(24.dp).graphicsLayer { this.alpha = alpha.value },
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.app_icon), contentDescription = "لوگو",
            modifier = Modifier.fillMaxWidth(0.75f).aspectRatio(1f)
                .clip(CutCornerShape(24.dp)).border(3.dp, Parchment, CutCornerShape(24.dp))
        )
        Spacer(Modifier.height(20.dp))
        Text("محاصره‌ی تبریز", color = Parchment, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(36.dp))
        Text("Creator: Shohani", color = Gold, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
