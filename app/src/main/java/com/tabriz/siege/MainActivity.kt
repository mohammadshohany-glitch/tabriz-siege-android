package com.tabriz.siege

import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class Team(val title: String) {
    TABRIZ("تبریز (مجاهدان)"),
    COURT("دربار")
}

enum class Role(val title: String, val team: Team, val imageFile: String) {
    AYN_AL_DAWLA("عین‌الدوله", Team.COURT, "Ayn-al-Dawla.jpg"),
    RAHIM_KHAN("رحیم‌خان", Team.COURT, "Rahim-Khaan.jpg"),
    SPY("جاسوس", Team.COURT, "The-Spy.jpg"),
    MIR_HASHEM("میرهاشم", Team.COURT, "Mir-Hashem.jpg"),
    SATTAR_KHAN("ستارخان", Team.TABRIZ, "Sattar-Khan.jpg"),
    BAQER_KHAN("باقرخان", Team.TABRIZ, "Baqer-Khan.jpg"),
    HAKIM("حکیم", Team.TABRIZ, "The-Hakim.jpg"),
    BAZAAR_INFORMANT("خبرچین بازار", Team.TABRIZ, "Bazaar-Informant.jpg"),
    BASKERVILLE("باسکرویل", Team.TABRIZ, "Baskerville.jpg"),
    SEQAT_OL_ISLAM("ثقةالاسلام تبریزی", Team.TABRIZ, "Seqat-ol-Islam.jpg"),
    MOJAHED("مجاهد عادی", Team.TABRIZ, "The-Mojahed.jpg")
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

enum class GamePhase {
    SETUP, ROLE_REVEAL, INTRO_DAY, INTRO_NIGHT, DAY, NIGHT, GAME_OVER
}

enum class CourtAction { NONE, KILL, SABOTAGE, SIXTH_SENSE }
enum class SabotageType(val title: String) {
    BURN("آتش زدن انبار آذوقه"),
    HOARD("احتکار و تصاحب نان شهر")
}

enum class NightStep(val title: String) {
    COURT_AND_MIR("۱. تیم دربار و میرهاشم"),
    SATTAR("۲. ستارخان"),
    BASKERVILLE("۳. باسکرویل"),
    HAKIM("۴. حکیم"),
    SEQAT("۵. ثقةالاسلام تبریزی"),
    INFORMANT("۶. خبرچین بازار"),
    BAQER("۷. باقرخان"),
    RESOLVE("پایان شب و جمع‌بندی")
}

data class Player(
    val id: Int,
    val name: String,
    val role: Role,
    val alive: Boolean = true,
    val hasUsedChallengeThisRound: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = darkColorScheme(
                        primary = Color(0xFFD4AF37),
                        background = Color(0xFF1A1614),
                        surface = Color(0xFF2B2420)
                    )
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        TabrizSiegeApp()
                    }
                }
            }
        }
    }
}

@Composable
fun TabrizSiegeApp() {
    val context = LocalContext.current

    // تنظیمات اولیه
    var phase by remember { mutableStateOf(GamePhase.SETUP) }
    var tabrizCount by remember { mutableStateOf(7) }
    var courtCount by remember { mutableStateOf(3) }
    var includeMirHashem by remember { mutableStateOf(false) }
    var playerNameInput by remember { mutableStateOf("") }
    var players by remember { mutableStateOf(listOf<Player>()) }
    var cardPlayer by remember { mutableStateOf<Player?>(null) }

    // وضعیت بازی
    var bread by remember { mutableStateOf(3) }
    var sabotageCount by remember { mutableStateOf(0) }
    var dayNumber by remember { mutableStateOf(0) }
    var bothLeadersPenaltyApplied by remember { mutableStateOf(false) }
    var winnerMessage by remember { mutableStateOf("") }
    var nightReport by remember { mutableStateOf(listOf<String>()) }

    // توانایی‌های یک‌بارمصرف
    var aynAlDawlaImmuneUsed by remember { mutableStateOf(false) }
    var mirHashemUsed by remember { mutableStateOf(false) }
    var mirHashemTargetId by remember { mutableStateOf<Int?>(null) }
    var sattarWhiteFlagUsed by remember { mutableStateOf(false) }
    var sattarSabotageUsed by remember { mutableStateOf(false) }
    var sattarProtectedTonight by remember { mutableStateOf(false) }
    var baskervilleWillTargetId by remember { mutableStateOf<Int?>(null) }
    var baskervilleWillActive by remember { mutableStateOf(false) }
    var baskervilleWillAnnounced by remember { mutableStateOf(false) }
    var baskervilleSacrificedUsed by remember { mutableStateOf(false) }
    var hakimLastTargetId by remember { mutableStateOf<Int?>(null) }
    var hakimSelfUsed by remember { mutableStateOf(false) }
    var seqatUsed by remember { mutableStateOf(false) }
    var baqerShootUsed by remember { mutableStateOf(false) }
    var baqerShieldUsed by remember { mutableStateOf(false) }

    // وضعیت شب جاری
    var nightStep by remember { mutableStateOf(NightStep.COURT_AND_MIR) }
    var courtAction by remember { mutableStateOf(CourtAction.NONE) }
    var sabotageType by remember { mutableStateOf(SabotageType.BURN) }
    var courtTargetId by remember { mutableStateOf<Int?>(null) }
    var sixthSenseGuessedRole by remember { mutableStateOf<Role?>(null) }
    var mirTargetTonight by remember { mutableStateOf<Int?>(null) }
    var sattarActTonight by remember { mutableStateOf(false) }
    var baskervilleSacrificeTonight by remember { mutableStateOf(false) }
    var hakimTargetTonight by remember { mutableStateOf<Int?>(null) }
    var seqatActTonight by remember { mutableStateOf(false) }
    var informantTargetTonight by remember { mutableStateOf<Int?>(null) }
    var baqerShootTargetTonight by remember { mutableStateOf<Int?>(null) }
    var baqerShieldTonight by remember { mutableStateOf(false) }

    // تایمر و صدا
    var activeSpeakerId by remember { mutableStateOf<Int?>(null) }
    var timerSeconds by remember { mutableStateOf(0) }
    var isDefenseMode by remember { mutableStateOf(false) }
    var nightMusicUri by remember { mutableStateOf<Uri?>(null) }
    var musicPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_ALARM, 100) }

    DisposableEffect(Unit) {
        onDispose {
            musicPlayer?.release()
            toneGenerator.release()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            nightMusicUri = uri
        }
    }

    // اجرای تایمر و صدای تیک‌تاک ۳ ثانیه آخر
    LaunchedEffect(activeSpeakerId, timerSeconds) {
        if (activeSpeakerId != null && timerSeconds > 0) {
            if (timerSeconds <= 3) {
                toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            }
            delay(1000)
            timerSeconds -= 1
            if (timerSeconds == 0) {
                activeSpeakerId = null
            }
        }
    }

    fun startNightMusic() {
        musicPlayer?.release()
        nightMusicUri?.let { uri ->
            try {
                musicPlayer = MediaPlayer.create(context, uri)?.apply {
                    isLooping = true
                    start()
                }
            } catch (_: Exception) {}
        }
    }

    fun stopNightMusicAndPlayRooster() {
        musicPlayer?.stop()
        musicPlayer?.release()
        musicPlayer = null
        try {
            val resId = context.resources.getIdentifier("rooster_crow", "raw", context.packageName)
            if (resId != 0) {
                val rooster = MediaPlayer.create(context, resId)
                rooster?.setOnCompletionListener { it.release() }
                rooster?.start()
            } else {
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
            }
        } catch (_: Exception) {}
    }

    fun checkVictory(): Boolean {
        if (bread <= 0) {
            winnerMessage = "ذخیره نان شهر به صفر رسید! تیم دربار پیروز شد."
            phase = GamePhase.GAME_OVER
            return true
        }
        val aliveCourt = players.count { it.alive && it.role.team == Team.COURT }
        val aliveTabriz = players.count { it.alive && it.role.team == Team.TABRIZ }
        if (aliveCourt == 0) {
            winnerMessage = "تمام عوامل دربار حذف شدند! تیم تبریز پیروز شد."
            phase = GamePhase.GAME_OVER
            return true
        }
        if (aliveCourt >= aliveTabriz) {
            winnerMessage = "دربار به برتری عددی رسید! تیم دربار پیروز شد."
            phase = GamePhase.GAME_OVER
            return true
        }
        return false
    }

    fun checkBothLeadersPenalty(logs: MutableList<String>) {
        if (!bothLeadersPenaltyApplied) {
            val sattarDead = players.any { it.role == Role.SATTAR_KHAN && !it.alive }
            val baqerDead = players.any { it.role == Role.BAQER_KHAN && !it.alive }
            if (sattarDead && baqerDead) {
                bread = (bread - 1).coerceAtLeast(0)
                bothLeadersPenaltyApplied = true
                logs.add("با خروج هم‌زمان ستارخان و باقرخان، یک واحد از نان شهر کم شد.")
            }
        }
    }

    fun resolveNight() {
        val logs = mutableListOf<String>()
        val deadIds = mutableSetOf<Int>()
        val rahimAlive = players.any { it.role == Role.RAHIM_KHAN && it.alive }

        when (courtAction) {
            CourtAction.SABOTAGE -> {
                if (!rahimAlive) {
                    logs.add("رحیم‌خان خارج شده بود؛ خرابکاری انجام نشد.")
                } else if (sabotageCount >= 2) {
                    logs.add("سقف خرابکاری‌ها پر شده بود؛ نانی کم نشد.")
                } else if (sattarActTonight && baskervilleSacrificeTonight) {
                    sattarSabotageUsed = true
                    baskervilleSacrificedUsed = true
                    logs.add("خرابکاری (${sabotageType.title}) خنثی شد. باسکرویل خود را فدا کرد و ستارخان پرچم سفید را از دست داد.")
                    players.find { it.role == Role.BASKERVILLE }?.let { deadIds.add(it.id) }
                } else if (sattarActTonight) {
                    sattarSabotageUsed = true
                    logs.add("خرابکاری دربار (${sabotageType.title}) توسط مقاومت خنثی شد.")
                } else if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE }?.let { deadIds.add(it.id) }
                    logs.add("خرابکاری (${sabotageType.title}) با فداکاری باسکرویل خنثی شد.")
                } else {
                    sabotageCount += 1
                    bread = (bread - 1).coerceAtLeast(0)
                    logs.add("خرابکاری (${sabotageType.title}) موفق بود! یک واحد نان کم شد.")
                }
            }
            CourtAction.KILL -> {
                val target = players.find { it.id == courtTargetId }
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE }?.let { deadIds.add(it.id) }
                }
                if (sattarActTonight) sattarSabotageUsed = true
                if (target != null) {
                    val savedBySattarWhiteFlag = (target.role == Role.SATTAR_KHAN && sattarProtectedTonight)
                    val savedByBaqerShield = (target.role == Role.BAQER_KHAN && baqerShieldTonight)
                    val savedByHakim = (target.id == hakimTargetTonight)
                    val savedBySeqat = (seqatActTonight && !seqatUsed && bread > 0)

                    if (savedBySeqat) {
                        seqatUsed = true
                        bread = (bread - 1).coerceAtLeast(0)
                        logs.add("قتل شبانه با پرداخت یک واحد نان متوقف شد.")
                    } else if (savedBySattarWhiteFlag || savedByBaqerShield || savedByHakim) {
                        logs.add("حملهٔ شبانه دربار ناموفق بود و کسی کشته نشد.")
                    } else {
                        deadIds.add(target.id)
                        logs.add("${target.name} در شب گذشته کشته شد.")
                    }
                }
            }
            CourtAction.SIXTH_SENSE -> {
                val target = players.find { it.id == courtTargetId }
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE }?.let { deadIds.add(it.id) }
                }
                if (sattarActTonight) sattarSabotageUsed = true
                if (target != null && target.role == sixthSenseGuessedRole) {
                    deadIds.add(target.id)
                    logs.add("حس ششم دربار درست بود! ${target.name} کشته شد.")
                } else {
                    logs.add("حس ششم دربار خطا رفت و ${target?.name ?: "هدف"} زنده ماند.")
                }
            }
            CourtAction.NONE -> {
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE }?.let { deadIds.add(it.id) }
                }
                logs.add("دربار امشب اقدامی انجام نداد.")
            }
        }

        if (mirTargetTonight != null && !mirHashemUsed) {
            mirHashemUsed = true
            mirHashemTargetId = mirTargetTonight
        }

        if (baqerShootTargetTonight != null && !baqerShootUsed) {
            baqerShootUsed = true
            val shotTarget = players.find { it.id == baqerShootTargetTonight }
            if (shotTarget != null) {
                if (shotTarget.role == Role.AYN_AL_DAWLA && !aynAlDawlaImmuneUsed) {
                    aynAlDawlaImmuneUsed = true
                    logs.add("شلیک باقرخان به هدف خورد اما هدف مصونیت داشت و زنده ماند.")
                } else {
                    deadIds.add(shotTarget.id)
                    if (shotTarget.role.team == Team.TABRIZ) {
                        bread = (bread - 1).coerceAtLeast(0)
                        logs.add("${shotTarget.name} بر اثر شلیک باقرخان خارج شد (جریمه: ۱ نان کم شد).")
                    } else {
                        logs.add("${shotTarget.name} بر اثر شلیک باقرخان از بازی خارج شد.")
                    }
                }
            }
        }

        if (baqerShieldTonight) baqerShieldUsed = true
        hakimLastTargetId = hakimTargetTonight
        if (hakimTargetTonight == players.find { it.role == Role.HAKIM }?.id) {
            hakimSelfUsed = true
        }

        informantTargetTonight?.let { id ->
            val p = players.find { it.id == id }
            if (p != null) {
                val isPositive = (p.role.team == Team.COURT && p.role != Role.AYN_AL_DAWLA) ||
                    p.role == Role.BASKERVILLE || p.role == Role.SEQAT_OL_ISLAM
                if (isPositive) {
                    logs.add("شایعه در بازار: «دیشب زمزمه‌ای در بازار پیچیده که ${p.name} را در حال جابه‌جایی کیسه‌ای از آرد دیده‌اند.»")
                }
            }
        }

        players = players.map { if (it.id in deadIds) it.copy(alive = false) else it }

        val baskervilleDead = players.any { it.role == Role.BASKERVILLE && !it.alive }
        if (baskervilleDead && !baskervilleWillAnnounced) {
            baskervilleWillActive = true
            baskervilleWillAnnounced = true
            val heir = players.find { it.id == baskervilleWillTargetId }?.name ?: "نامشخص"
            logs.add("ای اهل تبریز! آگاه باشید که باسکرویل از دنیا رفته و به وصیت او، از این به بعد رأی $heir دو برابر محاسبه می‌شود!")
        }

        checkBothLeadersPenalty(logs)
        sattarProtectedTonight = false
        nightReport = logs
        stopNightMusicAndPlayRooster()

        if (!checkVictory()) {
            dayNumber += 1
            phase = GamePhase.DAY
            players = players.map { it.copy(hasUsedChallengeThisRound = false) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "محاصره‌ی تبریز",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "نان شهر: $bread | خرابکاری: $sabotageCount/2",
                fontSize = 14.sp,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (nightMusicUri == null) "انتخاب فایل موسیقی شب" else "موسیقی شب انتخاب شد ✓")
        }
        Spacer(modifier = Modifier.height(10.dp))

        when (phase) {
            GamePhase.SETUP -> {
                Text("تنظیم تعداد بازیکنان و نام‌ها", fontWeight = FontWeight.Bold, color = Color.White)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تیم تبریز: $tabrizCount", color = Color.White)
                    Row {
                        Button(onClick = { if (tabrizCount > 3) tabrizCount-- }) { Text("-") }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(onClick = { tabrizCount++ }) { Text("+") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تیم دربار: $courtCount", color = Color.White)
                    Row {
                        Button(onClick = { if (courtCount > 1) courtCount-- }) { Text("-") }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(onClick = { courtCount++ }) { Text("+") }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = includeMirHashem, onCheckedChange = { includeMirHashem = it })
                    Text("حضور میرهاشم در تیم دربار", color = Color.White)
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = playerNameInput,
                        onValueChange = { playerNameInput = it },
                        label = { Text("نام واقعی بازیکن") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (playerNameInput.isNotBlank()) {
                            players = players + Player(
                                id = (players.maxOfOrNull { it.id } ?: 0) + 1,
                                name = playerNameInput.trim(),
                                role = Role.MOJAHED
                            )
                            playerNameInput = ""
                        }
                    }) { Text("افزودن") }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("تعداد اضافه‌شده: ${players.size} / ${tabrizCount + courtCount}", color = Color.LightGray)

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(players) { p ->
                        Text("• ${p.name}", color = Color.White, modifier = Modifier.padding(4.dp))
                    }
                }

                Button(
                    onClick = {
                        val courtPool = mutableListOf(Role.AYN_AL_DAWLA, Role.RAHIM_KHAN)
                        if (includeMirHashem) courtPool.add(Role.MIR_HASHEM)
                        while (courtPool.size < courtCount) courtPool.add(Role.SPY)

                        val tabrizPool = mutableListOf(
                            Role.SATTAR_KHAN, Role.BAQER_KHAN, Role.HAKIM,
                            Role.BAZAAR_INFORMANT, Role.BASKERVILLE, Role.SEQAT_OL_ISLAM
                        )
                        while (tabrizPool.size < tabrizCount) tabrizPool.add(Role.MOJAHED)

                        val finalRoles = (courtPool.take(courtCount) + tabrizPool.take(tabrizCount)).shuffled()
                        players = players.mapIndexed { idx, p -> p.copy(role = finalRoles[idx]) }
                        phase = GamePhase.ROLE_REVEAL
                    },
                    enabled = players.size == tabrizCount + courtCount,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تقسیم تصادفی نقش‌ها")
                }
            }

            GamePhase.ROLE_REVEAL -> {
                Text("برای دیدن کارت نقش روی نام هر بازیکن کلیک کنید:", color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(players) { p ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { cardPlayer = p },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = p.name,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(14.dp),
                                color = Color.White
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        dayNumber = 0
                        phase = GamePhase.INTRO_DAY
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("شروع روز معارفه")
                }
            }

            GamePhase.INTRO_DAY, GamePhase.DAY -> {
                val isIntro = (phase == GamePhase.INTRO_DAY)
                Text(
                    text = if (isIntro) "روز معارفه (بدون چالش)" else "روز $dayNumber",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (!isIntro && nightReport.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3E2C23))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("وقایع شب گذشته (برای قرائت راوی):", fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                            nightReport.forEach { line ->
                                Text("• $line", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }

                if (activeSpeakerId != null) {
                    val speakerName = players.find { it.id == activeSpeakerId }?.name ?: ""
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (timerSeconds <= 3) Color(0xFF8B1E1E) else Color(0xFF2B4C3B)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$speakerName: $timerSeconds ثانیه", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            Button(onClick = { activeSpeakerId = null; timerSeconds = 0 }) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Text("اتمام")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(players.filter { it.alive }) { p ->
                        val isHeir = baskervilleWillActive && baskervilleWillTargetId == p.id
                        val isMutedVote = !isIntro && mirHashemTargetId == p.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${p.name} (${p.role.title})" +
                                            (if (isHeir) " [رأی ×۲]" else "") +
                                            (if (isMutedVote) " [بدون رأی]" else ""),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = {
                                        players = players.map {
                                            if (it.id == p.id) it.copy(alive = false) else it
                                        }
                                        val kickLogs = mutableListOf<String>()
                                        if (p.role.team == Team.COURT) {
                                            bread += 1
                                            kickLogs.add("${p.name} (دربار) اخراج شد و یک نان به شهر اضافه شد.")
                                        }
                                        if (p.role == Role.BASKERVILLE && !baskervilleWillAnnounced) {
                                            baskervilleWillActive = true
                                            baskervilleWillAnnounced = true
                                            val heir = players.find { it.id == baskervilleWillTargetId }?.name ?: "نامشخص"
                                            kickLogs.add("با خروج باسکرویل، به وصیت او رأی $heir دو برابر محاسبه می‌شود!")
                                        }
                                        checkBothLeadersPenalty(kickLogs)
                                        nightReport = kickLogs
                                        checkVictory()
                                    }) {
                                        Icon(Icons.Default.PersonRemove, contentDescription = "کیک", tint = Color(0xFFE57373))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(onClick = {
                                        isDefenseMode = false
                                        activeSpeakerId = p.id
                                        timerSeconds = 60
                                    }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Text("۱ دقیقه")
                                    }
                                    if (!isIntro && !isDefenseMode && !p.hasUsedChallengeThisRound) {
                                        OutlinedButton(onClick = {
                                            activeSpeakerId = p.id
                                            timerSeconds = 30
                                            players = players.map {
                                                if (it.id == p.id) it.copy(hasUsedChallengeThisRound = true) else it
                                            }
                                        }) { Text("چالش ۳۰ث") }
                                    }
                                    if (!isIntro && p.role == Role.SATTAR_KHAN && !sattarWhiteFlagUsed && !sattarSabotageUsed) {
                                        OutlinedButton(onClick = {
                                            sattarWhiteFlagUsed = true
                                            sattarProtectedTonight = true
                                        }) { Text("پرچم سفید") }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        activeSpeakerId = null
                        timerSeconds = 0
                        mirHashemTargetId = null
                        if (isIntro) {
                            phase = GamePhase.INTRO_NIGHT
                            startNightMusic()
                        } else {
                            nightStep = NightStep.COURT_AND_MIR
                            courtAction = CourtAction.NONE
                            courtTargetId = null
                            sixthSenseGuessedRole = null
                            mirTargetTonight = null
                            sattarActTonight = false
                            baskervilleSacrificeTonight = false
                            hakimTargetTonight = null
                            seqatActTonight = false
                            informantTargetTonight = null
                            baqerShootTargetTonight = null
                            baqerShieldTonight = false
                            phase = GamePhase.NIGHT
                            startNightMusic()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isIntro) "شروع شب معارفه" else "شروع شب")
                }
            }

            GamePhase.INTRO_NIGHT -> {
                Text("شب معارفه", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Text("اعضای تیم دربار بیدار می‌شوند و یکدیگر را می‌شناسند (بدون عملیات).", color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                players.filter { it.role.team == Team.COURT }.forEach {
                    Text("• ${it.name} — ${it.role.title}", color = Color(0xFFFFB74D), fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        stopNightMusicAndPlayRooster()
                        dayNumber = 1
                        nightReport = listOf("صبح اولین روز پس از معارفه آغاز شد.")
                        phase = GamePhase.DAY
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("پایان شب معارفه و طلوع صبح (صدای خروس)")
                }
            }

            GamePhase.NIGHT -> {
                Text(nightStep.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                val alivePlayers = players.filter { it.alive }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    when (nightStep) {
                        NightStep.COURT_AND_MIR -> {
                            item {
                                Text("انتخاب تیم دربار:", color = Color.White, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = courtAction == CourtAction.KILL,
                                        onClick = { courtAction = CourtAction.KILL },
                                        label = { Text("قتل") }
                                    )
                                    FilterChip(
                                        selected = courtAction == CourtAction.SABOTAGE,
                                        onClick = { courtAction = CourtAction.SABOTAGE },
                                        enabled = players.any { it.role == Role.RAHIM_KHAN && it.alive } && sabotageCount < 2,
                                        label = { Text("خرابکاری") }
                                    )
                                    FilterChip(
                                        selected = courtAction == CourtAction.SIXTH_SENSE,
                                        onClick = { courtAction = CourtAction.SIXTH_SENSE },
                                        label = { Text("حس ششم") }
                                    )
                                }
                            }
                            if (courtAction == CourtAction.SABOTAGE) {
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SabotageType.entries.forEach { st ->
                                            FilterChip(
                                                selected = sabotageType == st,
                                                onClick = { sabotageType = st },
                                                label = { Text(st.title) }
                                            )
                                        }
                                    }
                                }
                            }
                            if (courtAction == CourtAction.KILL || courtAction == CourtAction.SIXTH_SENSE) {
                                item { Text("هدف دربار:", color = Color.LightGray) }
                                items(alivePlayers) { p ->
                                    FilterChip(
                                        selected = courtTargetId == p.id,
                                        onClick = { courtTargetId = p.id },
                                        label = { Text(p.name) }
                                    )
                                }
                            }
                            if (courtAction == CourtAction.SIXTH_SENSE) {
                                item { Text("حدس نقش برای حس ششم:", color = Color.LightGray) }
                                items(Role.entries.filter { it.team == Team.TABRIZ }) { r ->
                                    FilterChip(
                                        selected = sixthSenseGuessedRole == r,
                                        onClick = { sixthSenseGuessedRole = r },
                                        label = { Text(r.title) }
                                    )
                                }
                            }
                            if (players.any { it.role == Role.MIR_HASHEM && it.alive } && !mirHashemUsed) {
                                item {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("میرهاشم (محرومیت از رأی فردا - پس از کار دربار):", color = Color(0xFFFFB74D))
                                }
                                items(alivePlayers) { p ->
                                    FilterChip(
                                        selected = mirTargetTonight == p.id,
                                        onClick = { mirTargetTonight = if (mirTargetTonight == p.id) null else p.id },
                                        label = { Text(p.name) }
                                    )
                                }
                            }
                        }

                        NightStep.SATTAR -> {
                            item {
                                val canUse = players.any { it.role == Role.SATTAR_KHAN && it.alive } &&
                                    !sattarWhiteFlagUsed && !sattarSabotageUsed
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = sattarActTonight,
                                        onCheckedChange = { if (canUse) sattarActTonight = it }
                                    )
                                    Text("فعال‌سازی خنثی‌سازی خرابکاری (پرچم سفید می‌سوزد)", color = Color.White)
                                }
                            }
                        }

                        NightStep.BASKERVILLE -> {
                            item { Text("انتخاب هدف وصیت باسکرویل:", color = Color.White) }
                            items(alivePlayers) { p ->
                                FilterChip(
                                    selected = baskervilleWillTargetId == p.id,
                                    onClick = { baskervilleWillTargetId = p.id },
                                    label = { Text(p.name) }
                                )
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = baskervilleSacrificeTonight,
                                        onCheckedChange = { if (!baskervilleSacrificedUsed) baskervilleSacrificeTonight = it }
                                    )
                                    Text("فداکاری برای خنثی‌سازی خرابکاری", color = Color.White)
                                }
                            }
                        }

                        NightStep.HAKIM -> {
                            item { Text("انتخاب حکیم برای درمان:", color = Color.White) }
                            items(alivePlayers) { p ->
                                val isSelf = (p.role == Role.HAKIM)
                                val allowed = (p.id != hakimLastTargetId) && (!isSelf || !hakimSelfUsed)
                                FilterChip(
                                    selected = hakimTargetTonight == p.id,
                                    onClick = { if (allowed) hakimTargetTonight = p.id },
                                    enabled = allowed,
                                    label = { Text(p.name + if (!allowed) " (غیرمجاز)" else "") }
                                )
                            }
                        }

                        NightStep.SEQAT -> {
                            item {
                                val canUse = players.any { it.role == Role.SEQAT_OL_ISLAM && it.alive } && !seqatUsed && bread > 0
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = seqatActTonight,
                                        onCheckedChange = { if (canUse) seqatActTonight = it }
                                    )
                                    Text("توقف قتل دربار با پرداخت ۱ نان", color = Color.White)
                                }
                            }
                        }

                        NightStep.INFORMANT -> {
                            item { Text("استعلام خبرچین بازار:", color = Color.White) }
                            items(alivePlayers) { p ->
                                FilterChip(
                                    selected = informantTargetTonight == p.id,
                                    onClick = { informantTargetTonight = p.id },
                                    label = { Text(p.name) }
                                )
                            }
                        }

                        NightStep.BAQER -> {
                            if (!baqerShootUsed) {
                                item { Text("شلیک باقرخان (اختیاری):", color = Color.White) }
                                items(alivePlayers) { p ->
                                    FilterChip(
                                        selected = baqerShootTargetTonight == p.id,
                                        onClick = { baqerShootTargetTonight = if (baqerShootTargetTonight == p.id) null else p.id },
                                        label = { Text(p.name) }
                                    )
                                }
                            }
                            if (!baqerShieldUsed) {
                                item {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = baqerShieldTonight, onCheckedChange = { baqerShieldTonight = it })
                                        Text("فعال‌سازی سپر شخصی باقرخان", color = Color.White)
                                    }
                                }
                            }
                        }

                        NightStep.RESOLVE -> {
                            item {
                                Text("تمام مراحل شب ثبت شد. برای پایان شب و پخش صدای خروس دکمه زیر را بزنید.", color = Color.White)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val nextIdx = nightStep.ordinal + 1
                        if (nextIdx < NightStep.entries.size) {
                            nightStep = NightStep.entries[nextIdx]
                        } else {
                            resolveNight()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (nightStep == NightStep.RESOLVE) "پایان شب و طلوع صبح" else "مرحله بعد")
                }
            }

            GamePhase.GAME_OVER -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("پایان بازی", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(winnerMessage, fontSize = 18.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(onClick = {
                        players = emptyList()
                        bread = 3
                        sabotageCount = 0
                        bothLeadersPenaltyApplied = false
                        phase = GamePhase.SETUP
                    }) { Text("شروع بازی جدید") }
                }
            }
        }
    }

    cardPlayer?.let { p ->
        AlertDialog(
            onDismissRequest = { cardPlayer = null },
            title = { Text("کارت نقش ${p.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = roleDrawableRes(p.role)),
                        contentDescription = p.role.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("نقش: ${p.role.title}", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("جناح: ${p.role.team.title}", fontSize = 15.sp)
                }
            },
            confirmButton = {
                Button(onClick = { cardPlayer = null }) { Text("بستن") }
            }
        )
    }
}
