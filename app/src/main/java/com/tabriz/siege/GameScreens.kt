package com.tabriz.siege

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun GameScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit, onNewGame: () -> Unit) {
    var wasRunning by remember { mutableStateOf(game.phase != GamePhase.GAME_OVER) }
    LaunchedEffect(game.phase) {
        if (game.phase == GamePhase.GAME_OVER && wasRunning) sounds.play(Sfx.VICTORY)
        wasRunning = game.phase != GamePhase.GAME_OVER
    }
    // هنگام محو شدن، صفحه‌ی قبلی همان وضعیت قبلی خودش را نشان می‌دهد
    AnimatedContent(
        targetState = game,
        contentKey = { it.phase },
        transitionSpec = { (fadeIn(tween(450)) + slideInVertically { it / 12 }) togetherWith fadeOut(tween(200)) },
        label = "phase"
    ) { shown ->
        when (shown.phase) {
            GamePhase.ROLE_REVEAL -> RevealScreen(shown, sounds, onGame)
            GamePhase.INTRO_DAY, GamePhase.DAY -> DayScreen(shown, sounds, onGame)
            GamePhase.VOTING -> VotingScreen(shown, sounds, onGame)
            GamePhase.DEFENSE -> DefenseScreen(shown, sounds, onGame)
            GamePhase.TIE -> TieScreen(shown, sounds, onGame)
            GamePhase.INTRO_NIGHT -> IntroNightScreen(shown, sounds, onGame)
            GamePhase.NIGHT -> NightScreen(shown, sounds, onGame)
            GamePhase.GAME_OVER -> GameOverScreen(shown, onNewGame)
        }
    }
}

@Composable
private fun RevealScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    var openId by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize()) {
        Banner(Scene.DAWN, "پخش نقش‌ها", "گوشی را به هر نفر بدهید تا روی نام خودش بزند")
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(game.players, key = { it.id }) { p ->
                Panel(accent = if (p.seenCard) Turquoise else Gold, onClick = { openId = p.id }) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(p.name, if (p.seenCard) Turquoise else Gold)
                        Text(p.name, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (p.seenCard) "دیده شد ✓" else "ندیده", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton("شروع روز معارفه") {
            sounds.play(Sfx.TAP)
            onGame(game.copy(phase = GamePhase.INTRO_DAY))
        }
    }
    game.players.find { it.id == openId }?.let { p ->
        CardDialog(p, sounds, onCancel = { openId = null }) {
            openId = null
            onGame(game.copy(players = game.players.map { if (it.id == p.id) it.copy(seenCard = true) else it }))
        }
    }
}

/** کارت برگردان: اول پشت کارت، بعد از لمس روی کارت. */
@Composable
private fun CardDialog(p: Player, sounds: SoundBox, onCancel: () -> Unit, onClose: () -> Unit) {
    var flipped by remember { mutableStateOf(false) }
    val angle by animateFloatAsState(if (flipped) 180f else 0f, tween(500), label = "flip")
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth(0.9f).clip(CutCornerShape(16.dp)).background(Night).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Heading(p.name, if (flipped) p.role.team.title else "فقط خودت صفحه را ببین")
            Box(
                Modifier.weight(1f, fill = false).aspectRatio(0.75f)
                    .graphicsLayer { rotationY = angle; cameraDistance = 14f * density }
                    .clickable(enabled = !flipped) { flipped = true; sounds.play(Sfx.FLIP) },
                contentAlignment = Alignment.Center
            ) {
                if (angle <= 90f) {
                    Panel(Modifier.fillMaxSize()) {
                        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                            Text("۞", fontSize = 96.sp, color = Gold)
                            Text("برای دیدن نقش لمس کن", textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    CardArt(p.role, Modifier.fillMaxSize().graphicsLayer { rotationY = 180f })
                }
            }
            Spacer(Modifier.height(10.dp))
            if (flipped) Text(p.role.abilitySummary, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            if (flipped) GoldButton("دیدم، پنهان کن", onClick = onClose)
            else GhostButton("انصراف", Modifier.fillMaxWidth(), onClick = onCancel)
        }
    }
}

@Composable
private fun DayScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    val intro = game.phase == GamePhase.INTRO_DAY
    val attempt = rememberFlagGuard(game, onGame)
    var showRoles by rememberSaveable { mutableStateOf(false) }
    var expelId by rememberSaveable { mutableStateOf<Int?>(null) }
    var speakerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var total by rememberSaveable { mutableIntStateOf(60) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(speakerId, seconds) {
        if (speakerId != null && seconds > 0) {
            if (seconds <= 3) sounds.play(Sfx.TICK)
            delay(1000)
            seconds -= 1
            if (seconds == 0) speakerId = null
        }
    }

    fun speak(id: Int, duration: Int) {
        speakerId = id
        total = duration
        seconds = duration
    }

    Column(Modifier.fillMaxSize()) {
        Banner(Scene.DAY, if (intro) "روز معارفه" else "روز ${game.day}", if (intro) "بدون چالش و رأی‌گیری" else "گفت‌وگو، چالش و رأی")
        game.players.find { it.id == speakerId }?.let { p ->
            Panel(accent = if (seconds <= 3) Crimson else Turquoise) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { seconds.toFloat() / total },
                            color = if (seconds <= 3) Crimson else Turquoise, strokeWidth = 6.dp,
                            modifier = Modifier.size(62.dp)
                        )
                        Text("$seconds", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(p.name, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    GhostButton("اتمام") { speakerId = null }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (intro) item { NarratorLine(Narration.INTRO_DAY) }
            if (!intro && !game.votedToday) item {
                Panel(color = Parchment, accent = Blood) {
                    Text("خبرنامه (راوی بخواند)", color = Blood, fontWeight = FontWeight.Black)
                    Text(Narration.MORNING, color = Ink, fontWeight = FontWeight.Bold)
                    game.report.forEach { Text("• $it", color = Ink) }
                    Text(Narration.DAY, color = Ink, fontStyle = FontStyle.Italic)
                }
            }
            if (!intro && game.voteText.isNotEmpty()) item {
                Panel(accent = Turquoise) { Text(game.voteText) }
            }
            item {
                TextButton(onClick = { showRoles = !showRoles }) {
                    Text(if (showRoles) "پنهان کردن نقش‌ها" else "نمایش نقش‌ها (فقط راوی)")
                }
            }
            items(game.players.filter { it.alive }, key = { it.id }) { p ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, if (showRoles) teamColor(p.role.team) else Gold)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold)
                            val tags = listOfNotNull(
                                if (showRoles) p.role.title else null,
                                if (Engine.isHeir(game, p) && !game.willHidden) "رأی دو برابر" else null,
                                if (!intro && game.mutedId == p.id) "بدون حق رأی" else null
                            )
                            if (tags.isNotEmpty()) Text(tags.joinToString(" • "), style = MaterialTheme.typography.labelMedium, color = Gold)
                        }
                        TextButton(onClick = { expelId = p.id }) { Text("اخراج", color = Crimson) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GhostButton(if (p.spoke) "صحبت کرد ✓" else "۱ دقیقه", enabled = !p.spoke && speakerId == null) {
                            speak(p.id, 60)
                            onGame(game.copy(players = game.players.map { if (it.id == p.id) it.copy(spoke = true) else it }))
                        }
                        if (!intro) GhostButton("چالش ۳۰ث", enabled = !p.challenged && speakerId == null) {
                            speak(p.id, 30)
                            onGame(game.copy(players = game.players.map { if (it.id == p.id) it.copy(challenged = true) else it }))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (intro) {
            GoldButton("شروع شب معارفه") { sounds.play(Sfx.NIGHT); onGame(Engine.startIntroNight(game)) }
        } else if (!game.votedToday) {
            GoldButton("رأی‌گیری") { sounds.play(Sfx.GAVEL); onGame(Engine.startVoting(game)) }
        } else {
            GoldButton("شروع شب") { sounds.play(Sfx.NIGHT); onGame(Engine.startNight(game)) }
        }
    }

    game.players.find { it.id == expelId }?.let { p ->
        Confirm("${p.name} از بازی خارج شود؟", { expelId = null }) {
            sounds.play(Sfx.GAVEL)
            attempt { Engine.expel(it, p.id) }
        }
    }
    LaunchedEffect(game.phase) { if (game.phase == GamePhase.DAY && game.votedToday) speakerId = null }
}

@Composable
private fun VotingScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    val attempt = rememberFlagGuard(game, onGame)
    val need = Engine.threshold(game)
    val revote = Engine.isRevote(game)
    Column(Modifier.fillMaxSize()) {
        Banner(
            Scene.VOTE, if (revote) "رأی‌گیری نهایی" else "رأی‌گیری روز ${game.day}",
            if (revote && Engine.candidates(game).size >= 2) "بیشترین رأی خارج می‌شود"
            else "حد نصاب: $need از ${Engine.totalWeight(game)} رأی"
        )
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { NarratorLine(if (revote) Narration.REVOTE else Narration.VOTE) }
            items(Engine.candidates(game), key = { it.id }) { p ->
                val votes = game.votes[p.id] ?: 0
                val over = if (revote && Engine.candidates(game).size >= 2)
                    votes > 0 && votes == game.votes.values.maxOrNull()
                else need > 0 && votes >= need
                val fill by animateFloatAsState(
                    if (need > 0) (votes.toFloat() / need).coerceAtMost(1f) else 0f, label = "votes"
                )
                Panel(
                    color = if (over) AlarmColor else PanelColor,
                    accent = if (over) Crimson else Gold
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, if (over) Crimson else Gold)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, maxLines = 1)
                            if (game.mutedId == p.id) Text("امروز رأی نمی‌دهد", color = Gold, style = MaterialTheme.typography.labelSmall)
                            if (Engine.isHeir(game, p)) Text("رأیش دو برابر است", color = Turquoise, style = MaterialTheme.typography.labelSmall)
                        }
                        GhostButton("−", enabled = votes > 0) { onGame(Engine.changeVote(game, p.id, -1)) }
                        Text("$votes", Modifier.width(36.dp), textAlign = TextAlign.Center, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        GhostButton("+") { sounds.play(Sfx.TAP); onGame(Engine.changeVote(game, p.id, 1)) }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { fill }, color = if (over) Crimson else Turquoise,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton(if (revote) "ثبت رأی نهایی" else "ثبت رأی اول") {
            sounds.play(Sfx.GAVEL)
            attempt { Engine.finishVoting(it) }
        }
    }
}

@Composable
private fun DefenseScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    var speakerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable(game.day) { mutableStateOf("") }

    fun finish() {
        speakerId?.let { done = "$done,$it," }
        speakerId = null
    }

    LaunchedEffect(speakerId, seconds) {
        if (speakerId != null) {
            if (seconds > 0) {
                if (seconds <= 3) sounds.play(Sfx.TICK)
                delay(1000)
                seconds -= 1
            } else {
                sounds.play(Sfx.GAVEL)
                finish()
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Banner(Scene.VOTE, "دفاعیه", "هر متهم یک دقیقه فرصت دفاع دارد")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { NarratorLine(Narration.DEFENSE) }
            items(game.players.filter { it.id in game.defendants }, key = { it.id }) { p ->
                val speaking = speakerId == p.id
                val defended = ",${p.id}," in done
                val color = when {
                    speaking && seconds <= 10 -> Crimson
                    speaking || defended -> Turquoise
                    else -> Gold
                }
                Panel(accent = color) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (speaking) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { seconds / 60f }, color = color, strokeWidth = 10.dp,
                                    modifier = Modifier.size(130.dp)
                                )
                                Text("$seconds", fontSize = 40.sp, fontWeight = FontWeight.Black)
                            }
                        } else {
                            Avatar(p.name, color)
                        }
                        Text(p.name, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Spacer(Modifier.height(6.dp))
                        if (speaking) GhostButton("پایان دفاع") { finish() }
                        else GhostButton(if (defended) "دفاعش تمام شد ✓" else "شروع دفاع ۱ دقیقه‌ای", enabled = !defended && speakerId == null) {
                            seconds = 60
                            speakerId = p.id
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton("رأی‌گیری مجدد") {
            sounds.play(Sfx.GAVEL)
            onGame(Engine.startRevote(game))
        }
    }
}

@Composable
private fun IntroNightScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Banner(Scene.NIGHT, "شب معارفه", "درباری‌ها بیدار می‌شوند و یکدیگر را می‌شناسند (بدون عملیات)")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { NarratorLine(Narration.INTRO_NIGHT) }
            items(game.players.filter { it.role.team == Team.COURT }) { p ->
                Panel(accent = Crimson) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CardArt(p.role, Modifier.width(72.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(p.role.title, color = Crimson)
                        }
                    }
                }
            }
        }
        GoldButton("طلوع صبح 🐓") { sounds.rooster(); onGame(Engine.endIntroNight(game)) }
    }
}

@Composable
private fun TieScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    var volunteerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var noOne by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Banner(Scene.VOTE, "رأی‌ها مساوی شد", "یک داوطلب، یا یک نان از شهر")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { NarratorLine(Narration.TIE) }
            items(game.players.filter { it.id in game.defendants }, key = { it.id }) { p ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name)
                        Spacer(Modifier.width(10.dp))
                        Text(p.name, Modifier.weight(1f), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        GhostButton("داوطلب خروج") { volunteerId = p.id }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton("کسی داوطلب نیست (−۱ نان)") { noOne = true }
    }
    game.players.find { it.id == volunteerId }?.let { p ->
        Confirm("${p.name} داوطلبانه از بازی بیرون می‌رود؟", { volunteerId = null }) {
            sounds.play(Sfx.GAVEL)
            onGame(Engine.resolveTie(game, p.id))
        }
    }
    if (noOne) Confirm("کسی داوطلب نیست و یک نان از شهر کم می‌شود؟", { noOne = false }) {
        sounds.play(Sfx.GAVEL)
        onGame(Engine.resolveTie(game, null))
    }
}

/**
 * اجرای اتفاقی که ممکن است ستارخان را بیرون ببرد: اگر پرچم سفید دارد، اول از راوی پرسیده می‌شود.
 */
@Composable
private fun rememberFlagGuard(
    game: Game,
    onGame: (Game?) -> Unit,
    onDone: (Game, Game) -> Unit = { _, _ -> }
): ((Game) -> Game) -> Unit {
    var pending by remember { mutableStateOf<((Game) -> Game)?>(null) }
    fun commit(result: Game) {
        onDone(game, result)
        onGame(result)
    }
    pending?.let { action ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("ستارخان در خطر است") },
            text = { Text("${Engine.sattar(game)?.name} هنوز پرچم سفید دارد. کشته شود، یا هویتش فاش شود و بماند؟") },
            confirmButton = {
                TextButton(onClick = { pending = null; commit(action(Engine.useWhiteFlag(game))) }) { Text("پرچم سفید") }
            },
            dismissButton = {
                TextButton(onClick = { pending = null; commit(action(game)) }) { Text("قتل", color = Crimson) }
            }
        )
    }
    return { action ->
        val result = action(game)
        if (Engine.flagCanSave(game, result)) pending = action else commit(result)
    }
}

@Composable
private fun NarratorLine(text: String) {
    Panel(color = Parchment, accent = Blood) {
        Text("راوی می‌گوید:", color = Blood, fontWeight = FontWeight.Black)
        Text(text, color = Ink, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Medium, lineHeight = 26.sp)
    }
}

private fun stepEffect(game: Game): Fx? = when (game.step) {
    NightStep.COURT_AND_MIR -> if (game.night.courtAction != CourtAction.NONE) Fx.COURT else null
    NightStep.SATTAR -> Fx.FLAG
    NightStep.BASKERVILLE -> Fx.FIST
    NightStep.HAKIM -> Fx.HEART
    NightStep.SEQAT -> Fx.COIN
    NightStep.BAQER -> Fx.SHOTGUN
    else -> null
}

private fun playStepSound(game: Game, sounds: SoundBox) {
    when (game.step) {
        NightStep.COURT_AND_MIR -> {
            val acted = game.night.courtAction != CourtAction.NONE
            if (acted) sounds.play(Sfx.COURT)
            if (game.players.any { it.role == Role.MIR_HASHEM }) {
                sounds.playLater(Sfx.MIR, if (acted) 3600L else 0L)
            }
        }
        NightStep.SATTAR -> sounds.play(Sfx.SATTAR)
        NightStep.BASKERVILLE -> sounds.play(Sfx.BASKERVILLE)
        NightStep.HAKIM -> sounds.play(Sfx.HAKIM)
        NightStep.SEQAT -> sounds.play(Sfx.SEQAT)
        NightStep.INFORMANT -> sounds.play(Sfx.INFORMANT)
        NightStep.BAQER -> sounds.play(Sfx.BAQER)
        NightStep.RESOLVE -> Unit
    }
}

private fun LazyGridScope.wide(content: @Composable () -> Unit) =
    item(span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.pick(
    players: List<Player>,
    selected: Int?,
    enabled: (Player) -> Boolean = { true },
    onPick: (Int?) -> Unit
) {
    items(players) { p ->
        val on = selected == p.id
        Panel(
            color = if (on) Gold else PanelColor,
            onClick = if (enabled(p)) ({ onPick(if (on) null else p.id) }) else null
        ) {
            Text(
                p.name + (if (enabled(p)) "" else " ✕") + "\n(" + p.role.title + ")",
                Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, maxLines = 2,
                color = when {
                    on -> Ink
                    enabled(p) -> Parchment
                    else -> Parchment.copy(alpha = 0.35f)
                }
            )
        }
    }
}

@Composable
private fun Toggle(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Panel(accent = if (checked) Turquoise else Gold, onClick = { onChange(!checked) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f))
            Switch(checked, onCheckedChange = onChange)
        }
    }
}

private val stepRole = mapOf(
    NightStep.SATTAR to Role.SATTAR_KHAN, NightStep.BASKERVILLE to Role.BASKERVILLE,
    NightStep.HAKIM to Role.HAKIM, NightStep.SEQAT to Role.SEQAT_OL_ISLAM,
    NightStep.INFORMANT to Role.BAZAAR_INFORMANT, NightStep.BAQER to Role.BAQER_KHAN
)

@Composable
private fun NightScreen(game: Game, sounds: SoundBox, onGame: (Game?) -> Unit) {
    val n = game.night
    val alive = game.players.filter { it.alive }
    val attempt = rememberFlagGuard(game, onGame) { before, next ->
        sounds.rooster()
        if (next.players.count { it.alive } < before.players.count { it.alive }) sounds.play(Sfx.DEATH)
    }
    var secretId by rememberSaveable { mutableStateOf<Int?>(null) }
    var fx by remember { mutableStateOf<Fx?>(null) }
    val clock = remember { Animatable(0f) }
    val latest by rememberUpdatedState(game)
    /** پس از افکت: نمایش نتیجه‌ی محرمانه یا رفتن به مرحله‌ی بعد. */
    fun finishStep() {
        val g = latest
        val secret = if (!Engine.canAct(g, g.step)) null else when (g.step) {
            NightStep.BAQER -> g.night.baqerTarget
            NightStep.INFORMANT -> g.night.informantTarget
            else -> null
        }
        if (secret != null) secretId = secret else onGame(Engine.nextStep(g))
    }

    fun advance() {
        playStepSound(game, sounds)
        val effect = stepEffect(game)
        if (effect == null) finishStep() else fx = effect
    }

    LaunchedEffect(fx) {
        val effect = fx ?: return@LaunchedEffect
        clock.snapTo(0f)
        clock.animateTo(effect.seconds, tween((effect.seconds * 1000).toInt(), easing = LinearEasing))
        fx = null
        finishStep()
    }

    fun set(night: NightChoice) = onGame(game.copy(night = night))
    val ready = when {
        game.step != NightStep.COURT_AND_MIR -> true
        n.courtAction == CourtAction.KILL -> n.courtTarget != null
        n.courtAction == CourtAction.SIXTH_SENSE -> n.courtTarget != null && n.guessedRole != null
        else -> true
    }

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().graphicsLayer { translationX = (fx?.shake(clock.value) ?: 0f) * density }) {
        Banner(Scene.NIGHT, game.step.title, "شبِ پس از روز ${game.day}")
        StepDots(game)
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            wide { NarratorLine(Narration.night(game.step, game.players.any { it.role == Role.MIR_HASHEM })) }
            val active = Engine.canAct(game, game.step)
            stepRole[game.step]?.let { role ->
                if (active) alive.find { it.role == role }?.let { holder ->
                    wide { Text("${holder.name} — ${role.title}", color = Gold, fontWeight = FontWeight.Black) }
                }
                wide {
                    Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
                        CardArt(role, Modifier.width(96.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(role.abilitySummary, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (game.step == NightStep.COURT_AND_MIR) wide {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                    alive.filter { it.role.team == Team.COURT }.forEach { p ->
                        Column(Modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            CardArt(p.role, Modifier.fillMaxWidth())
                            Text(p.name, fontWeight = FontWeight.Black, maxLines = 1)
                            Text(p.role.title, color = Crimson, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            if (!active && game.step != NightStep.RESOLVE) wide {
                Panel {
                    Text(
                        "این نقش بیرون رفته یا توانش تمام شده. جمله را بخوان، کمی صبر کن و «مرحله‌ی بعد» را بزن.",
                        color = Gold, textAlign = TextAlign.Center
                    )
                }
            }
            if (active || game.step == NightStep.RESOLVE) when (game.step) {
                NightStep.COURT_AND_MIR -> {
                    wide {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                CourtAction.KILL to "قتل", CourtAction.SABOTAGE to "خرابکاری",
                                CourtAction.SIXTH_SENSE to "حس ششم", CourtAction.NONE to "هیچ"
                            ).forEach { (a, label) ->
                                FilterChip(
                                    selected = n.courtAction == a,
                                    enabled = a != CourtAction.SABOTAGE || Engine.canSabotage(game),
                                    onClick = { set(n.copy(courtAction = a)) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    if (n.courtAction == CourtAction.SABOTAGE) wide {
                        Column {
                            SabotageType.entries.forEach { st ->
                                FilterChip(
                                    selected = n.sabotageType == st,
                                    onClick = { set(n.copy(sabotageType = st)) },
                                    label = { Text(st.title) }
                                )
                            }
                        }
                    }
                    if (n.courtAction == CourtAction.KILL || n.courtAction == CourtAction.SIXTH_SENSE) {
                        wide { Text("هدف دربار", color = Crimson, fontWeight = FontWeight.Bold) }
                        pick(alive, n.courtTarget) { set(n.copy(courtTarget = it)) }
                    }
                    if (n.courtAction == CourtAction.SIXTH_SENSE) {
                        wide { Text("حدس نقش", color = Crimson, fontWeight = FontWeight.Bold) }
                        items(Role.entries.filter { it.team == Team.CONSTITUTIONALISTS }) { r ->
                            FilterChip(
                                selected = n.guessedRole == r,
                                onClick = { set(n.copy(guessedRole = r)) },
                                label = { Text(r.title) }
                            )
                        }
                    }
                    if (alive.any { it.role == Role.MIR_HASHEM } && !game.mirUsed) {
                        wide { Text("میرهاشم: محرومیت از رأی فردا (اختیاری)", color = Gold, fontWeight = FontWeight.Bold) }
                        pick(alive.filter { it.role != Role.MIR_HASHEM }, n.mirTarget) { set(n.copy(mirTarget = it)) }
                    }
                }
                NightStep.SATTAR -> wide {
                    Toggle("خنثی‌سازی خرابکاری (یک‌بارمصرف)", n.sattarAct) { set(n.copy(sattarAct = it)) }
                }
                NightStep.BASKERVILLE -> {
                    if (!game.sacrificeUsed) wide {
                        Toggle("فداکاری برای خنثی‌سازی خرابکاری", n.baskervilleSacrifice) { set(n.copy(baskervilleSacrifice = it)) }
                    }
                    wide { Text("وارث وصیت", color = Gold, fontWeight = FontWeight.Bold) }
                    pick(alive.filter { it.role != Role.BASKERVILLE }, game.heirId) { onGame(game.copy(heirId = it)) }
                }
                NightStep.HAKIM -> {
                    wide { Text("درمان امشب", color = Gold, fontWeight = FontWeight.Bold) }
                    pick(alive, n.hakimTarget, enabled = { Engine.canHeal(game, it) }) { set(n.copy(hakimTarget = it)) }
                }
                NightStep.SEQAT -> wide {
                    Toggle("توقف قتل دربار با پرداخت ۱ نان", n.seqatAct) { set(n.copy(seqatAct = it)) }
                }
                NightStep.INFORMANT -> {
                    wide { Text("استعلام", color = Gold, fontWeight = FontWeight.Bold) }
                    pick(alive.filter { it.role != Role.BAZAAR_INFORMANT }, n.informantTarget) { set(n.copy(informantTarget = it)) }
                }
                NightStep.BAQER -> {
                    if (!game.baqerShieldUsed) wide {
                        Toggle("سپر شخصی باقرخان", n.baqerShield) { set(n.copy(baqerShield = it)) }
                    }
                    if (!game.baqerShotUsed) {
                        wide { Text("شلیک (اختیاری)", color = Crimson, fontWeight = FontWeight.Bold) }
                        pick(alive.filter { it.role != Role.BAQER_KHAN }, n.baqerTarget) { set(n.copy(baqerTarget = it)) }
                    }
                }
                NightStep.RESOLVE -> wide {
                    Panel { Text("همه‌ی مراحل ثبت شد. صبح تبریز نزدیک است…", textAlign = TextAlign.Center) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GhostButton("قبلی", enabled = Engine.previousStep(game).step != game.step) { onGame(Engine.previousStep(game)) }
            if (game.step == NightStep.RESOLVE) {
                GoldButton("طلوع صبح 🐓", Modifier.weight(1f)) {
                    attempt {
                        Engine.resolveNight(it)
                    }
                }
            } else {
                GoldButton("مرحله‌ی بعد", Modifier.weight(1f), enabled = ready && fx == null) { advance() }
            }
        }
    }
    fx?.let { effect -> FxOverlay(effect) { clock.value } }
    }
    game.players.find { it.id == secretId }?.let { p ->
        val informant = game.step == NightStep.INFORMANT
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (informant) "فقط به خبرچین نشان بده" else "فقط به باقرخان نشان بده") },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(p.name, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    if (informant) {
                        Text(
                            if (Engine.isRumor(p.role)) "بله، شایعه‌ها درباره‌اش راست است." else "نه، چیزی درباره‌اش شنیده نمی‌شود.",
                            color = if (Engine.isRumor(p.role)) Crimson else Turquoise, fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        CardArt(p.role, Modifier.fillMaxWidth(0.8f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    secretId = null
                    onGame(Engine.nextStep(game))
                }) { Text("دید؛ ادامه") }
            }
        )
    }
    // اطمینان از اینکه مرحله‌ی ذخیره‌شده هنوز معتبر است
    LaunchedEffect(game.step) { if (!Engine.isStepAvailable(game, game.step)) onGame(Engine.nextStep(game)) }
}

@Composable
private fun GameOverScreen(game: Game, onNewGame: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            val team = game.winner ?: Team.COURT
            Panel(accent = teamColor(team)) {
                Banner(if (team == Team.COURT) Scene.NIGHT else Scene.DAWN, "پیروزی ${team.title}", game.winnerMessage)
            }
        }
        items(game.players) { p ->
            Panel(accent = teamColor(p.role.team)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardArt(p.role, Modifier.width(56.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(p.name, fontWeight = FontWeight.Bold)
                        Text(p.role.title + if (p.alive) "" else " (خارج‌شده)", color = teamColor(p.role.team))
                    }
                }
            }
        }
        if (game.history.isNotEmpty()) item {
            Panel(color = Parchment, accent = Blood) {
                Text("تاریخ‌نامه‌ی محاصره", color = Blood, style = MaterialTheme.typography.titleLarge)
                game.history.forEach { Text("• $it", color = Ink, modifier = Modifier.padding(vertical = 3.dp)) }
            }
        }
        item { GoldButton("بازی جدید", onClick = onNewGame) }
    }
}
