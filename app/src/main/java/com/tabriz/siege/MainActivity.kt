package com.tabriz.siege

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class Screen { HOME, SETUP, GUIDE, GAME }

class MainActivity : ComponentActivity() {
    private lateinit var sounds: SoundBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        sounds = SoundBox(applicationContext)
        val store = Store(applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SiegeTheme { TabrizSiegeApp(store, sounds) }
            }
        }
    }

    override fun onPause() {
        sounds.pauseAll()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        sounds.resumeAll()
    }

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }
}

@Composable
fun TabrizSiegeApp(store: Store, sounds: SoundBox) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var guideFrom by rememberSaveable { mutableStateOf(Screen.HOME) }
    var settings by remember { mutableStateOf(store.loadSettings()) }
    var game by remember { mutableStateOf(store.loadGame()) }
    var soundDialog by rememberSaveable { mutableStateOf(false) }

    // هر تغییر بلافاصله ذخیره می‌شود تا با چرخیدن یا بستن برنامه چیزی نپرد
    val setSettings: (Settings) -> Unit = { settings = it; store.saveSettings(it) }
    val setGame: (Game?) -> Unit = { game = it; store.saveGame(it) }
    sounds.effects = settings.effects

    val phase = game?.phase
    val isNight = screen == Screen.GAME && (phase == GamePhase.NIGHT || phase == GamePhase.INTRO_NIGHT)
    LaunchedEffect(isNight, settings.nightMusic) {
        if (isNight) sounds.startNight(settings.nightMusic) else sounds.stopNight()
    }

    val view = LocalView.current
    DisposableEffect(screen) {
        view.keepScreenOn = screen == Screen.GAME
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        screen = if (screen == Screen.GUIDE) guideFrom else Screen.HOME
    }

    var splash by rememberSaveable { mutableStateOf(true) }
    if (splash) {
        SplashScreen { splash = false }
        return
    }

    val openGuide = { guideFrom = screen; screen = Screen.GUIDE }

    TileBackground(night = isNight) {
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (screen != Screen.HOME) {
                    IconButton(onClick = { screen = Screen.HOME }) { Icon(Icons.Default.Home, "خانه", tint = Gold) }
                }
                Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text("محاصره‌ی تبریز", color = Parchment, style = MaterialTheme.typography.headlineSmall)
                    val g = game
                    if (screen == Screen.GAME && g != null && g.phase != GamePhase.ROLE_REVEAL) {
                        Text(
                            "نان: " + (if (g.bread in 1..6) "🍞".repeat(g.bread) else g.bread.toString()) +
                                "   خرابکاری: ${g.sabotageCount}/۲",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (screen != Screen.GUIDE) {
                    IconButton(onClick = openGuide) { Icon(Icons.Default.MenuBook, "راهنما", tint = Gold) }
                }
                IconButton(onClick = { soundDialog = true }) { Icon(Icons.Default.MusicNote, "صدا", tint = Gold) }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                val g = game
                when (screen) {
                    Screen.HOME -> HomeScreen(
                        hasGame = g != null && g.phase != GamePhase.GAME_OVER,
                        onContinue = { screen = Screen.GAME },
                        onNew = { sounds.play(Sfx.TAP); screen = Screen.SETUP },
                        onGuide = openGuide
                    )
                    Screen.SETUP -> SetupScreen(
                        settings = settings,
                        hasRunningGame = g != null && g.phase != GamePhase.GAME_OVER,
                        onChange = setSettings,
                        onStart = {
                            sounds.play(Sfx.FLIP)
                            setGame(Engine.newGame(settings))
                            screen = Screen.GAME
                        }
                    )
                    Screen.GUIDE -> GuideScreen(onBack = { screen = guideFrom })
                    Screen.GAME -> if (g == null) {
                        LaunchedEffect(Unit) { screen = Screen.HOME }
                    } else {
                        GameScreen(
                            game = g, sounds = sounds, onGame = setGame,
                            onNewGame = { setGame(null); screen = Screen.SETUP }
                        )
                    }
                }
            }
        }
    }

    if (soundDialog) SoundDialog(settings, setSettings) { soundDialog = false }
}

@Composable
private fun SoundDialog(settings: Settings, onChange: (Settings) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val latest by rememberUpdatedState(settings)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            onChange(latest.copy(nightMusic = uri.toString()))
        }
    }
    val custom = settings.nightMusic != "default" && settings.nightMusic != "none"

    @Composable
    fun Option(label: String, selected: Boolean, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            TextButton(onClick = onClick) { Text(label) }
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("تنظیمات صدا") },
        text = {
            Column {
                Text("صدای شب", color = Gold, fontWeight = FontWeight.Bold)
                Option("پیش‌فرض (شب تبریز)", settings.nightMusic == "default") { onChange(settings.copy(nightMusic = "default")) }
                Option(if (custom) "فایل انتخابی من ✓ (تعویض)" else "انتخاب از گوشی…", custom) { picker.launch(arrayOf("audio/*")) }
                Option("بی‌صدا", settings.nightMusic == "none") { onChange(settings.copy(nightMusic = "none")) }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("افکت‌های صوتی و خروس", Modifier.weight(1f))
                    Switch(checked = settings.effects, onCheckedChange = { onChange(settings.copy(effects = it)) })
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("بستن") } }
    )
}
