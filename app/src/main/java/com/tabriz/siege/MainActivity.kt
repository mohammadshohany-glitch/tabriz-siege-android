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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    CONSTITUTIONALISTS("مشروطه‌خواهان"),
    COURT("دربار")
}

enum class Role(val title: String, val team: Team, val history: String, val abilitySummary: String) {
    AYN_AL_DAWLA(
        "عین‌الدوله",
        Team.COURT,
        "عبدالمجید میرزا عین‌الدوله، شاهزاده قاجار و صدراعظم مستبد، از سرسخت‌ترین مخالفان مشروطه بود. او پس از به توپ بستن مجلس، از سوی محمدعلی‌شاه مأمور سرکوب تبریز شد و فرماندهی محاصره‌ی طولانی و گرسنگی دادن به مردم شهر را بر عهده گرفت.\n\nبا وجود محاصره‌ی چندماهه و فشار اقتصادی بر مردم تبریز، مقاومت مشروطه‌خواهان و فشار نیروهای آزادی‌خواه باعث شد او در نهایت نتواند شهر را به‌طور کامل به زانو درآورد و سرنوشت سیاسی‌اش با شکست استبداد صغیر گره خورد.",
        "رهبر تیم دربار؛ در برابر اولین شلیک باقرخان مصون است."
    ),
    RAHIM_KHAN(
        "رحیم‌خان",
        Team.COURT,
        "رحیم‌خان چلبیانلو از سران ایل قره‌داغ و فرمانده‌ی سواران ضد مشروطه در آذربایجان بود. او در جریان محاصره‌ی تبریز بارها مسیرهای تدارکاتی و راه‌های رسیدن آذوقه به شهر را ناامن کرد و به غارت و فشار بر روستاهای اطراف پرداخت.\n\nحضور او یکی از عوامل اصلی تشدید قحطی و کمبود نان در تبریز بود. با سقوط محمدعلی‌شاه و پیروزی مشروطه‌خواهان، قدرت او در منطقه در هم شکست و از صحنه‌ی سیاسی حذف شد.",
        "تا زمانی که زنده باشد، دربار می‌تواند حداکثر دو بار عملیات خرابکاری نان انجام دهد."
    ),
    SPY(
        "جاسوس",
        Team.COURT,
        "در جریان محاصره‌ی ۱۱ ماهه‌ی تبریز، علاوه بر درگیری‌های مسلحانه در سنگرها، جنگ اطلاعاتی و نفوذ نیز جریان داشت. عوامل دربار می‌کوشیدند از وضعیت انبارهای آذوقه، روحیه‌ی مدافعان و محل استقرار رهبران مقاومت خبر بگیرند.\n\nاین اطلاعات گاهی برای ایجاد تفرقه میان محله‌های تبریز یا تضعیف مقاومت درونی شهر به کار می‌رفت و هوشیاری مشروطه‌خواهان برای شناسایی نفوذی‌ها اهمیت حیاتی داشت.",
        "عضو تیم دربار؛ در تصمیم‌گیری شبانه‌ی دربار مشارکت دارد."
    ),
    MIR_HASHEM(
        "میرهاشم",
        Team.COURT,
        "میرهاشم دوه‌چی از روحانیون و رهبران محله‌ی دوه‌چی تبریز بود که در آغاز از مشروطه سخن می‌گفت، اما پس از اختلاف با انجمن تبریز و پیوند با دربار، به صف مخالفان مشروطه پیوست و محله‌ی دوه‌چی را به پایگاه ضد مشروطه تبدیل کرد.\n\nاو در ایجاد شکاف داخلی در تبریز و همراهی با محاصره‌کنندگان نقش مهمی داشت و فعالیت‌هایش نبردهای خیابانی سنگینی را در شهر رقم زد.",
        "یک بار در طول بازی می‌تواند یک بازیکن را در شب هدف بگیرد تا روز بعد حق رأی نداشته باشد."
    ),
    SATTAR_KHAN(
        "ستارخان",
        Team.CONSTITUTIONALISTS,
        "ستارخان، ملقب به سردار ملی، یکی از برجسته‌ترین رهبران مقاومت مسلحانه در تبریز بود. پس از آنکه بسیاری از محله‌ها در برابر فشار نیروهای دولتی پرچم سفید تسلیم بالا بردند، او در محله‌ی امیرخیز ایستادگی کرد و پرچم‌های سفید را پایین آورد.\n\nشجاعت و سازماندهی او روحیه را به مردم بازگرداند و باعث شد تبریز در طول محاصره‌ی سخت مقاومت کند تا راه برای پیروزی نهایی مشروطه‌خواهان و فتح تهران هموار شود.",
        "دارای پرچم سفید (حفاظت شخصی یک‌بارمصرف) و توانایی یک‌بارمصرف خنثی‌سازی خرابکاری دربار."
    ),
    BAQER_KHAN(
        "باقرخان",
        Team.CONSTITUTIONALISTS,
        "باقرخان، ملقب به سالار ملی، از رهبران اصلی مشروطه‌خواهان در محله‌ی خیابان تبریز بود. او همراه با ستارخان، دفاع از سنگرهای شهر را هدایت می‌کرد و در برابر حملات نیروهای دولتی و محاصره‌کنندگان ایستادگی نشان داد.\n\nهمراهی و همدلی ستارخان و باقرخان ستون فقرات مقاومت تبریز بود و تا امروز نام آن دو به‌عنوان نماد پایداری در تاریخ مشروطه‌ی ایران کنار هم یاد می‌شود.",
        "یک‌بارمصرف: شلیک شبانه و یک سپر دفاعی شخصی."
    ),
    HAKIM(
        "حکیم",
        Team.CONSTITUTIONALISTS,
        "در ماه‌های سخت محاصره‌ی تبریز، کمبود دارو، قحطی و مجروح شدن مدافعان در درگیری‌های خیابانی جان بسیاری را تهدید می‌کرد. پزشکان و حکیمان دلسوز در خانه‌ها و درمانگاه‌های موقت، با حداقل امکانات به مداوای مجروحان و بیماران می‌پرداختند.\n\nکار بی‌سروصدای آن‌ها در حفظ جان مردم و جنگجویان، نقش مهمی در تداوم مقاومت تبریز در برابر محاصره داشت.",
        "هر شب یک نفر را درمان و از قتل دربار محافظت می‌کند (دو شب پیاپی یک نفر و بیش از یک بار خودش مجاز نیست)."
    ),
    BAZAAR_INFORMANT(
        "خبرچین بازار",
        Team.CONSTITUTIONALISTS,
        "بازار تبریز در دوران مشروطه قلب تپنده‌ی اقتصاد، خبررسانی و همبستگی مردم بود. بازاریان و کسبه نه‌تنها هزینه‌ی مقاومت را تأمین می‌کردند، بلکه نخستین کسانی بودند که از جابه‌جایی غیرعادی آرد، احتکار یا رفت‌وآمد افراد مشکوک باخبر می‌شدند.\n\nشایعات و اخبار دقیقِ برخاسته از بازار، بارها به مشروطه‌خواهان کمک کرد تا نقض عهدها و خرابکاری‌ها را زودتر تشخیص دهند.",
        "هر شب وضعیت یک بازیکن را استعلام می‌کند و در صورت مثبت بودن، شایعه‌ای در صبح منتشر می‌شود."
    ),
    BASKERVILLE(
        "باسکرویل",
        Team.CONSTITUTIONALISTS,
        "هوارد باسکرویل معلم جوان آمریکایی بود که در مدرسه‌ی مموریال تبریز تدریس می‌کرد. او با دیدن مقاومت و رنج مردم در جریان محاصره، تصمیم گرفت بی‌طرفی را کنار بگذارد و به صف مشروطه‌خواهان بپیوندد.\n\nاو در آموزش نیروهای جوان نقش داشت و در نبرد برای شکستن حلقه‌ی محاصره جان خود را از دست داد. نام او در تاریخ ایران به‌عنوان دوستدار آزادی و همراهِ صادق مردم تبریز ماندگار شد.",
        "می‌تواند یک‌بار برای خنثی‌سازی خرابکاری فداکاری کند؛ با مرگش رأی وارث وصیت او دو برابر می‌شود."
    ),
    SEQAT_OL_ISLAM(
        "ثقةالاسلام تبریزی",
        Team.CONSTITUTIONALISTS,
        "میرزا علی‌آقا تبریزی، معروف به ثقةالاسلام تبریزی، از عالمان روشنفکر، خوش‌نام و مشروطه‌خواه تبریز بود. او با وجود احترام فراوان در میان مردم، همواره برای آرام کردن التهاب‌ها، جلوگیری از خون‌ریزی بی‌مورد و حفظ وحدت میان محله‌های شهر می‌کوشید.\n\nنقش میانجی‌گرانه و اخلاق‌محور او در بحران‌های تبریز جایگاهی ویژه داشت و سرانجام نیز در مسیر ایستادگی برای استقلال شهر به دست نیروهای بیگانه به شهادت رسید.",
        "یک بار در بازی می‌تواند با پرداخت ۱ واحد نان، قتل شبانه‌ی دربار را متوقف کند."
    ),
    MOJAHED(
        "مجاهد عادی",
        Team.CONSTITUTIONALISTS,
        "ستون اصلی مقاومت تبریز، مردم عادی، پیشه‌وران و جوانان فداکاری بودند که نام بسیاری از آنان در کتاب‌های تاریخ ثبت نشده است. آن‌ها با نان کم و سلاح‌های ساده، ماه‌ها در سنگرها بیدار ماندند تا شهر سقوط نکند.\n\nفداکاری جمعی و استقامت این مجاهدان بی‌نام بود که به رهبران مقاومت امکان داد در برابر محاصره‌ی طولانی ایستادگی کنند و سرنوشت مشروطه را رقم بزنند.",
        "عضو تیم مشروطه‌خواهان؛ در بحث روزانه و رأی‌گیری نقش کلیدی دارد."
    )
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
    SETUP, GUIDE, ROLE_REVEAL, INTRO_DAY, INTRO_NIGHT, DAY, VOTING, NIGHT, GAME_OVER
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
                        secondary = Color(0xFFB8860B),
                        background = Color(0xFF14100E),
                        surface = Color(0xFF261E1A)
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

    var phase by remember { mutableStateOf(GamePhase.SETUP) }
    var previousPhaseBeforeGuide by remember { mutableStateOf(GamePhase.SETUP) }
    var tabrizCount by remember { mutableStateOf(7) }
    var courtCount by remember { mutableStateOf(3) }
    var includeMirHashem by remember { mutableStateOf(false) }
    var playerNameInput by remember { mutableStateOf("") }
    var players by remember { mutableStateOf(listOf<Player>()) }
    var cardPlayer by remember { mutableStateOf<Player?>(null) }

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

    // رأی‌گیری
    var voteCounts by remember { mutableStateOf(mapOf<Int, Int>()) }
    var voteResultText by remember { mutableStateOf("") }
    var votingCompletedToday by remember { mutableStateOf(false) }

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
        val aliveConst = players.count { it.alive && it.role.team == Team.CONSTITUTIONALISTS }
        if (aliveCourt == 0) {
            winnerMessage = "تمام عوامل دربار حذف شدند! تیم مشروطه‌خواهان پیروز شد."
            phase = GamePhase.GAME_OVER
            return true
        }
        if (aliveCourt >= aliveConst) {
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

    // فقط مراحل بازیکنانی که هنوز زنده‌اند در شب نمایش داده می‌شود
    fun isStepAvailable(step: NightStep): Boolean = when (step) {
        NightStep.COURT_AND_MIR -> players.any { it.alive && it.role.team == Team.COURT }
        NightStep.SATTAR -> players.any { it.alive && it.role == Role.SATTAR_KHAN } && !sattarWhiteFlagUsed && !sattarSabotageUsed
        NightStep.BASKERVILLE -> players.any { it.alive && it.role == Role.BASKERVILLE }
        NightStep.HAKIM -> players.any { it.alive && it.role == Role.HAKIM }
        NightStep.SEQAT -> players.any { it.alive && it.role == Role.SEQAT_OL_ISLAM } && !seqatUsed && bread > 0
        NightStep.INFORMANT -> players.any { it.alive && it.role == Role.BAZAAR_INFORMANT }
        NightStep.BAQER -> players.any { it.alive && it.role == Role.BAQER_KHAN } && (!baqerShootUsed || !baqerShieldUsed)
        NightStep.RESOLVE -> true
    }

    fun nextAvailableNightStep(current: NightStep): NightStep {
        val entries = NightStep.entries
        for (i in (current.ordinal + 1) until entries.size) {
            if (isStepAvailable(entries[i])) return entries[i]
        }
        return NightStep.RESOLVE
    }

    fun resolveNight() {
        val logs = mutableListOf<String>()
        val deadIds = mutableSetOf<Int>()
        val rahimAlive = players.any { it.role == Role.RAHIM_KHAN && it.alive }

        when (courtAction) {
            CourtAction.SABOTAGE -> {
                if (rahimAlive && sabotageCount < 2) {
                    if (sattarActTonight && baskervilleSacrificeTonight) {
                        sattarSabotageUsed = true
                        baskervilleSacrificedUsed = true
                        players.find { it.role == Role.BASKERVILLE && it.alive }?.let {
                            deadIds.add(it.id)
                            logs.add("${it.name} دیشب جان خود را فدا کرد.")
                        }
                        logs.add("خرابکاری (${sabotageType.title}) خنثی شد.")
                    } else if (sattarActTonight) {
                        sattarSabotageUsed = true
                        logs.add("خرابکاری (${sabotageType.title}) خنثی شد و نانی کم نشد.")
                    } else if (baskervilleSacrificeTonight) {
                        baskervilleSacrificedUsed = true
                        players.find { it.role == Role.BASKERVILLE && it.alive }?.let {
                            deadIds.add(it.id)
                            logs.add("${it.name} دیشب جان خود را فدا کرد.")
                        }
                        logs.add("خرابکاری (${sabotageType.title}) خنثی شد.")
                    } else {
                        sabotageCount += 1
                        bread = (bread - 1).coerceAtLeast(0)
                        logs.add("یک واحد از نان شهر کم شد (خرابکاری در شهر).")
                    }
                }
            }
            CourtAction.KILL -> {
                val target = players.find { it.id == courtTargetId && it.alive }
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE && it.alive }?.let {
                        deadIds.add(it.id)
                        logs.add("${it.name} دیشب جان خود را فدا کرد.")
                    }
                }
                if (sattarActTonight) sattarSabotageUsed = true
                if (target != null) {
                    val savedBySattar = (target.role == Role.SATTAR_KHAN && sattarProtectedTonight)
                    val savedByBaqer = (target.role == Role.BAQER_KHAN && baqerShieldTonight)
                    val savedByHakim = (target.id == hakimTargetTonight)
                    val savedBySeqat = (seqatActTonight && !seqatUsed && bread > 0)

                    if (savedBySeqat) {
                        seqatUsed = true
                        bread = (bread - 1).coerceAtLeast(0)
                        logs.add("یک واحد از نان شهر پرداخت شد و کسی کشته نشد.")
                    } else if (!savedBySattar && !savedByBaqer && !savedByHakim) {
                        deadIds.add(target.id)
                        logs.add("${target.name} دیشب کشته شد.")
                    }
                }
            }
            CourtAction.SIXTH_SENSE -> {
                val target = players.find { it.id == courtTargetId && it.alive }
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE && it.alive }?.let {
                        deadIds.add(it.id)
                        logs.add("${it.name} دیشب جان خود را فدا کرد.")
                    }
                }
                if (sattarActTonight) sattarSabotageUsed = true
                if (target != null && target.role == sixthSenseGuessedRole) {
                    deadIds.add(target.id)
                    logs.add("${target.name} دیشب کشته شد.")
                }
            }
            CourtAction.NONE -> {
                if (baskervilleSacrificeTonight) {
                    baskervilleSacrificedUsed = true
                    players.find { it.role == Role.BASKERVILLE && it.alive }?.let {
                        deadIds.add(it.id)
                        logs.add("${it.name} دیشب جان خود را فدا کرد.")
                    }
                }
            }
        }

        if (mirTargetTonight != null && !mirHashemUsed) {
            mirHashemUsed = true
            mirHashemTargetId = mirTargetTonight
        }

        // شلیک باقرخان: اگر به عین‌الدوله سپردار بخورد، بی‌صدا سپر می‌سوزد و راوی چیزی اعلام نمی‌کند
        if (baqerShootTargetTonight != null && !baqerShootUsed) {
            baqerShootUsed = true
            val shotTarget = players.find { it.id == baqerShootTargetTonight && it.alive }
            if (shotTarget != null) {
                if (shotTarget.role == Role.AYN_AL_DAWLA && !aynAlDawlaImmuneUsed) {
                    aynAlDawlaImmuneUsed = true
                    // هیچ گزارشی به راوی/شهر داده نمی‌شود
                } else {
                    deadIds.add(shotTarget.id)
                    if (shotTarget.role.team == Team.CONSTITUTIONALISTS) {
                        bread = (bread - 1).coerceAtLeast(0)
                    }
                    logs.add("${shotTarget.name} دیشب کشته شد.")
                }
            }
        }

        if (baqerShieldTonight) baqerShieldUsed = true
        hakimLastTargetId = hakimTargetTonight
        if (hakimTargetTonight == players.find { it.role == Role.HAKIM }?.id) {
            hakimSelfUsed = true
        }

        informantTargetTonight?.let { id ->
            val p = players.find { it.id == id && it.alive }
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
            logs.add("ای اهل تبریز! باسکرویل از دنیا رفته و به وصیت او، رأی $heir دو برابر محاسبه می‌شود!")
        }

        checkBothLeadersPenalty(logs)
        if (logs.isEmpty()) {
            logs.add("شب گذشته بدون تلفات به پایان رسید.")
        }

        sattarProtectedTonight = false
        votingCompletedToday = false
        voteCounts = emptyMap()
        voteResultText = ""
        nightReport = logs
        stopNightMusicAndPlayRooster()

        if (!checkVictory()) {
            dayNumber += 1
            phase = GamePhase.DAY
            players = players.map { it.copy(hasUsedChallengeThisRound = false) }
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E1714), Color(0xFF120E0C), Color(0xFF1A1412))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(16.dp)
    ) {
        // هدر بالایی
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2B211C)),
            border = BorderStroke(1.dp, Color(0x55D4AF37))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Siege of Tabriz",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "نان: $bread  |  خرابکاری: $sabotageCount/2",
                        fontSize = 13.sp,
                        color = Color(0xFFE0D5C8)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = {
                        if (phase == GamePhase.GUIDE) {
                            phase = previousPhaseBeforeGuide
                        } else {
                            previousPhaseBeforeGuide = phase
                            phase = GamePhase.GUIDE
                        }
                    }) {
                        Icon(Icons.Default.MenuBook, contentDescription = "راهنما", tint = Color(0xFFD4AF37))
                    }
                    IconButton(onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) }) {
                        Icon(
                            Icons.Default.MusicNote,
                            contentDescription = "موسیقی شب",
                            tint = if (nightMusicUri == null) Color.LightGray else Color(0xFF81C784)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = phase,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
            modifier = Modifier.weight(1f),
            label = "phase_transition"
        ) { currentPhase ->
            Column(modifier = Modifier.fillMaxSize()) {
                when (currentPhase) {
                    GamePhase.GUIDE -> {
                        Text(
                            "معرفی کامل کارت‌ها و تاریخچه‌ی واقعی",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(Role.entries) { role ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF28201C)),
                                    border = BorderStroke(
                                        1.dp,
                                        if (role.team == Team.CONSTITUTIONALISTS) Color(0x6681C784) else Color(0x66E57373)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Image(
                                                painter = painterResource(id = roleDrawableRes(role)),
                                                contentDescription = role.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(role.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                                                Text(
                                                    role.team.title,
                                                    fontSize = 13.sp,
                                                    color = if (role.team == Team.CONSTITUTIONALISTS) Color(0xFF81C784) else Color(0xFFE57373)
                                                )
                                                Text(role.abilitySummary, fontSize = 12.sp, color = Color(0xFFD7CCC8))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(role.history, fontSize = 13.sp, color = Color(0xFFECE5DF), lineHeight = 20.sp)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { phase = previousPhaseBeforeGuide },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("بازگشت") }
                    }

                    GamePhase.SETUP -> {
                        Text("تنظیم تعداد بازیکنان و نام‌ها", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تیم مشروطه‌خواهان: $tabrizCount", color = Color(0xFF81C784))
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
                            Text("تیم دربار: $courtCount", color = Color(0xFFE57373))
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
                        Spacer(modifier = Modifier.height(6.dp))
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

                                val constPool = mutableListOf(
                                    Role.SATTAR_KHAN, Role.BAQER_KHAN, Role.HAKIM,
                                    Role.BAZAAR_INFORMANT, Role.BASKERVILLE, Role.SEQAT_OL_ISLAM
                                )
                                while (constPool.size < tabrizCount) constPool.add(Role.MOJAHED)

                                val finalRoles = (courtPool.take(courtCount) + constPool.take(tabrizCount)).shuffled()
                                players = players.mapIndexed { idx, p -> p.copy(role = finalRoles[idx]) }
                                phase = GamePhase.ROLE_REVEAL
                            },
                            enabled = players.size == tabrizCount + courtCount,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("تقسیم تصادفی نقش‌ها") }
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
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0x44D4AF37))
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
                        ) { Text("شروع روز معارفه") }
                    }

                    GamePhase.INTRO_DAY, GamePhase.DAY -> {
                        val isIntro = (currentPhase == GamePhase.INTRO_DAY)
                        Text(
                            text = if (isIntro) "روز معارفه (بدون چالش و رأی‌گیری)" else "روز $dayNumber",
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
                                    Text("اعلام صبح (برای قرائت راوی):", fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                                    nightReport.forEach { line ->
                                        Text("• $line", color = Color.White, fontSize = 14.sp)
                                    }
                                }
                            }
                        }

                        if (!isIntro && voteResultText.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B3A4A))
                            ) {
                                Text(voteResultText, color = Color.White, modifier = Modifier.padding(10.dp), fontSize = 14.sp)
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
                                        .padding(vertical = 4.dp),
                                    border = BorderStroke(1.dp, Color(0x22FFFFFF))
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
                                                    kickLogs.add("با خروج باسکرویل، رأی $heir دو برابر محاسبه می‌شود!")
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
                                                activeSpeakerId = p.id
                                                timerSeconds = 60
                                            }) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                                Text("۱ دقیقه")
                                            }
                                            if (!isIntro && !p.hasUsedChallengeThisRound) {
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

                        if (!isIntro && !votingCompletedToday) {
                            Button(
                                onClick = {
                                    voteCounts = players.filter { it.alive }.associate { it.id to 0 }
                                    phase = GamePhase.VOTING
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E6B24))
                            ) {
                                Icon(Icons.Default.Gavel, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("شروع رأی‌گیری قبل از شب")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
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
                                    nightStep = if (isStepAvailable(NightStep.COURT_AND_MIR)) NightStep.COURT_AND_MIR else nextAvailableNightStep(NightStep.COURT_AND_MIR)
                                    phase = GamePhase.NIGHT
                                    startNightMusic()
                                }
                            },
                            enabled = isIntro || votingCompletedToday,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isIntro) "شروع شب معارفه" else "شروع شب")
                        }
                    }

                    GamePhase.VOTING -> {
                        val aliveList = players.filter { it.alive }
                        val eligibleVotersWeight = aliveList.sumOf { p ->
                            when {
                                mirHashemTargetId == p.id -> 0
                                baskervilleWillActive && baskervilleWillTargetId == p.id -> 2
                                else -> 1
                            }
                        }
                        val threshold = (eligibleVotersWeight + 1) / 2 // نصف یا بیشتر

                        Text("رأی‌گیری پایان روز $dayNumber", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                        Text("مجموع وزن رأی‌دهندگان زنده: $eligibleVotersWeight  |  حد نصاب خروج: $threshold رأی", fontSize = 13.sp, color = Color.LightGray)
                        if (mirHashemTargetId != null) {
                            val mutedName = players.find { it.id == mirHashemTargetId }?.name ?: ""
                            Text("اثر میرهاشم: $mutedName امروز حق رأی ندارد.", fontSize = 12.sp, color = Color(0xFFFFB74D))
                        }
                        if (baskervilleWillActive) {
                            val heirName = players.find { it.id == baskervilleWillTargetId }?.name ?: ""
                            Text("وصیت باسکرویل: رأی $heirName دو برابر محاسبه می‌شود.", fontSize = 12.sp, color = Color(0xFF81C784))
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(aliveList) { p ->
                                val votes = voteCounts[p.id] ?: 0
                                val isEliminatedCandidate = votes >= threshold && threshold > 0
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isEliminatedCandidate) Color(0xFF5D2626) else Color(0xFF261E1A)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${p.name} — $votes رأی", color = Color.White, fontWeight = FontWeight.Bold)
                                        Row {
                                            OutlinedButton(onClick = {
                                                if (votes > 0) voteCounts = voteCounts + (p.id to (votes - 1))
                                            }) { Text("-") }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Button(onClick = {
                                                voteCounts = voteCounts + (p.id to (votes + 1))
                                            }) { Text("+") }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val topEntry = voteCounts.maxByOrNull { it.value }
                                val logs = mutableListOf<String>()
                                if (topEntry != null && topEntry.value >= threshold && threshold > 0) {
                                    val eliminated = players.find { it.id == topEntry.key }
                                    if (eliminated != null) {
                                        players = players.map {
                                            if (it.id == eliminated.id) it.copy(alive = false) else it
                                        }
                                        val teamNote = if (eliminated.role.team == Team.COURT) {
                                            bread += 1
                                            " (از تیم دربار بود؛ ۱ نان اضافه شد)"
                                        } else ""
                                        voteResultText = "نتیجه رأی‌گیری: ${eliminated.name} با ${topEntry.value} رأی خارج شد$teamNote."
                                        if (eliminated.role == Role.BASKERVILLE && !baskervilleWillAnnounced) {
                                            baskervilleWillActive = true
                                            baskervilleWillAnnounced = true
                                            val heir = players.find { it.id == baskervilleWillTargetId }?.name ?: "نامشخص"
                                            logs.add("با خروج باسکرویل، رأی $heir دو برابر محاسبه می‌شود!")
                                        }
                                        checkBothLeadersPenalty(logs)
                                    }
                                } else {
                                    voteResultText = "نتیجه رأی‌گیری: هیچ‌کس به حد نصاب ($threshold رأی) نرسید و خروجی نداشتیم."
                                }
                                if (logs.isNotEmpty()) nightReport = logs
                                votingCompletedToday = true
                                if (!checkVictory()) {
                                    phase = GamePhase.DAY
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ثبت نتیجه‌ی رأی‌گیری") }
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
                                votingCompletedToday = false
                                nightReport = listOf("صبح اولین روز پس از معارفه آغاز شد.")
                                phase = GamePhase.DAY
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("پایان شب معارفه و طلوع صبح (صدای خروس)") }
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
                                        items(Role.entries.filter { it.team == Team.CONSTITUTIONALISTS }) { r ->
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
                                            Text("میرهاشم (محرومیت از رأی فردا):", color = Color(0xFFFFB74D))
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = sattarActTonight,
                                                onCheckedChange = { sattarActTonight = it }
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
                                    if (!baskervilleSacrificedUsed) {
                                        item {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(
                                                    checked = baskervilleSacrificeTonight,
                                                    onCheckedChange = { baskervilleSacrificeTonight = it }
                                                )
                                                Text("فداکاری برای خنثی‌سازی خرابکاری", color = Color.White)
                                            }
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = seqatActTonight,
                                                onCheckedChange = { seqatActTonight = it }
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
                                if (nightStep == NightStep.RESOLVE) {
                                    resolveNight()
                                } else {
                                    nightStep = nextAvailableNightStep(nightStep)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (nightStep == NightStep.RESOLVE) "پایان شب و طلوع صبح" else "مرحله بعد") }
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
                                votingCompletedToday = false
                                voteCounts = emptyMap()
                                voteResultText = ""
                                phase = GamePhase.SETUP
                            }) { Text("شروع بازی جدید") }
                        }
                    }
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
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("نقش: ${p.role.title}", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("جناح: ${p.role.team.title}", fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(p.role.abilitySummary, fontSize = 13.sp, color = Color.LightGray)
                }
            },
            confirmButton = {
                Button(onClick = { cardPlayer = null }) { Text("بستن") }
            }
        )
    }
}
