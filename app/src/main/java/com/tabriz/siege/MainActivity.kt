package com.tabriz.siege

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class Screen { HOME, SETUP, GUIDE, SETTINGS, GAME }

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
        Tilt.stop()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        sounds.resumeAll()
        Tilt.start(this)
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
    var settingsFrom by rememberSaveable { mutableStateOf(Screen.HOME) }

    // هر تغییر بلافاصله ذخیره می‌شود تا با چرخیدن یا بستن برنامه چیزی نپرد
    val setSettings: (Settings) -> Unit = { settings = it; store.saveSettings(it) }
    var past by remember { mutableStateOf(store.loadPast()) }
    val setGame: (Game?) -> Unit = { next ->
        val old = game
        past = if (next == null || old == null || next.phase == GamePhase.ROLE_REVEAL && old.players.map { it.role } != next.players.map { it.role }) {
            emptyList()
        } else if (old != next) (past + old).takeLast(30) else past
        store.savePast(past)
        game = next
        store.saveGame(next)
    }
    val undo = {
        past.lastOrNull()?.let {
            game = it
            past = past.dropLast(1)
            store.saveGame(it)
            store.savePast(past)
        }
        Unit
    }
    sounds.effects = settings.effects
    sounds.effectsVolume = settings.effectsVolume / 100f
    sounds.musicVolume = settings.musicVolume / 100f

    val phase = game?.phase
    val isNight = screen == Screen.GAME && (phase == GamePhase.NIGHT || phase == GamePhase.INTRO_NIGHT)
    // در صفحه‌ی تنظیمات، صدای انتخاب‌شده برای پیش‌شنیدن پخش می‌شود
    val playNight = isNight || screen == Screen.SETTINGS
    LaunchedEffect(playNight, settings.nightMusic) {
        if (playNight) sounds.startNight(settings.nightMusic) else sounds.stopNight()
    }

    val view = LocalView.current
    DisposableEffect(screen) {
        view.keepScreenOn = screen == Screen.GAME
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        screen = when (screen) {
            Screen.GUIDE -> guideFrom
            Screen.SETTINGS -> settingsFrom
            else -> Screen.HOME
        }
    }

    var splash by rememberSaveable { mutableStateOf(true) }
    if (splash) {
        SplashScreen { splash = false }
        return
    }

    // پرده هنگام رفتن روز به شب و برعکس
    var wasNight by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var curtain by remember { mutableStateOf<Boolean?>(null) }
    var showMap by remember { mutableStateOf(false) }
    val gameNight = phase == GamePhase.NIGHT || phase == GamePhase.INTRO_NIGHT
    LaunchedEffect(screen, gameNight, phase == null) {
        if (screen == Screen.GAME && phase != null && phase != GamePhase.GAME_OVER) {
            if (wasNight != null && wasNight != gameNight) curtain = gameNight
            wasNight = gameNight
        }
        if (phase == null || phase == GamePhase.ROLE_REVEAL) wasNight = null
    }
    val openGuide = { guideFrom = screen; screen = Screen.GUIDE }
    val openSettings = {
        if (screen != Screen.SETTINGS) {
            settingsFrom = screen
            screen = Screen.SETTINGS
        }
    }

    TileBackground(night = isNight) {
        Column(Modifier.fillMaxSize().padding(horizontal = 19.dp, vertical = 17.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (screen != Screen.HOME) {
                    IconButton(onClick = { screen = Screen.HOME }) { Icon(Icons.Default.Home, "خانه", tint = Gold) }
                }
                Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text("محاصره‌ی تبریز", color = Parchment, style = MaterialTheme.typography.headlineSmall)
                    val g = game
                    if (screen == Screen.GAME && g != null && g.phase != GamePhase.ROLE_REVEAL) {
                        Row(
                            Modifier.clickable { showMap = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BreadRow(g.bread, g.startBread)
                            Text("  نقشه ‹   خرابکاری: ${fa(g.sabotageCount)}/۲", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (screen == Screen.GAME && past.isNotEmpty()) {
                    TextButton(onClick = undo) { Text("↶ برگشت", color = Gold) }
                }
                if (screen != Screen.GUIDE) {
                    IconButton(onClick = openGuide) { Icon(Icons.Default.Info, "راهنما", tint = Gold) }
                }
                IconButton(onClick = openSettings) { Icon(Icons.Default.Settings, "تنظیمات", tint = Gold) }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                val g = game
                when (screen) {
                    Screen.HOME -> HomeScreen(
                        hasGame = g != null && g.phase != GamePhase.GAME_OVER,
                        onContinue = { screen = Screen.GAME },
                        onNew = { sounds.play(Sfx.TAP); screen = Screen.SETUP },
                        onGuide = openGuide,
                        onSettings = openSettings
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
                    Screen.SETTINGS -> SettingsScreen(settings, setSettings, sounds, onBack = { screen = settingsFrom })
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

    curtain?.let { night -> key(night) { Curtain(night) { curtain = null } } }
    val current = game
    if (showMap && current != null) {
        Dialog(onDismissRequest = { showMap = false }) {
            SiegeMap(current.bread, current.startBread, Modifier.clickable { showMap = false })
        }
    }
}
