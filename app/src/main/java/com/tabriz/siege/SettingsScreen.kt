package com.tabriz.siege

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val builtInSounds = listOf(
    "default" to "شب تبریز ۱",
    "night2" to "شب تبریز ۲",
    "night3" to "شب تبریز ۳"
)

private fun fileName(context: Context, uri: String): String = runCatching {
    context.contentResolver.query(Uri.parse(uri), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
        if (it.moveToFirst()) it.getString(0) else null
    }
}.getOrNull() ?: "صدای من"

@Composable
fun SettingsScreen(settings: Settings, onChange: (Settings) -> Unit, sounds: SoundBox, onBack: () -> Unit) {
    val context = LocalContext.current
    val latest by rememberUpdatedState(settings)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val u = uri.toString()
            onChange(latest.copy(nightMusic = u, customSounds = (latest.customSounds + u).distinct()))
        }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Heading("تنظیمات", "همه‌چیز خودکار ذخیره می‌شود")
            Panel {
                Text("موسیقی شب: ${settings.musicVolume}٪", color = Gold, fontWeight = FontWeight.Bold)
                Slider(
                    value = settings.musicVolume.toFloat(), valueRange = 0f..100f,
                    onValueChange = { onChange(settings.copy(musicVolume = it.toInt())) }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("صداهای بازی", Modifier.weight(1f), color = Gold, fontWeight = FontWeight.Bold)
                    Switch(settings.effects, onCheckedChange = { onChange(settings.copy(effects = it)) })
                }
                Text("بلندی صداهای بازی: ${settings.effectsVolume}٪")
                Slider(
                    value = settings.effectsVolume.toFloat(), valueRange = 0f..100f, enabled = settings.effects,
                    onValueChange = { onChange(settings.copy(effectsVolume = it.toInt())) },
                    onValueChangeFinished = { sounds.play(Sfx.GAVEL) }
                )
            }
            Panel {
                Text("صدای شب", color = Gold, style = MaterialTheme.typography.titleLarge)
                val options = builtInSounds +
                    settings.customSounds.map { it to fileName(context, it) } + ("none" to "بی‌صدا")
                options.forEach { (key, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(settings.nightMusic == key, onClick = { onChange(settings.copy(nightMusic = key)) })
                        TextButton(
                            onClick = { onChange(settings.copy(nightMusic = key)) },
                            modifier = Modifier.weight(1f)
                        ) { Text(label, Modifier.fillMaxWidth(), color = Parchment, maxLines = 1) }
                        if (key in settings.customSounds) {
                            IconButton(onClick = {
                                onChange(
                                    settings.copy(
                                        customSounds = settings.customSounds - key,
                                        nightMusic = if (settings.nightMusic == key) "default" else settings.nightMusic
                                    )
                                )
                            }) { Icon(Icons.Default.Close, "حذف", tint = Crimson) }
                        }
                    }
                }
                GhostButton("+ افزودن صدا از گوشی", Modifier.fillMaxWidth()) { picker.launch(arrayOf("audio/*")) }
            }
            Panel {
                Text("آزمایش صداهای شب", color = Gold, style = MaterialTheme.typography.titleLarge)
                listOf(
                    Sfx.COURT to "تیراندازی و خنده‌ی دربار", Sfx.MIR to "سکه‌ی میرهاشم", Sfx.SATTAR to "طبل ایستادگی ستارخان",
                    Sfx.BASKERVILLE to "شیپور حمله‌ی باسکرویل", Sfx.HAKIM to "ضربان قلب حکیم",
                    Sfx.SEQAT to "زنگ ثقةالاسلام", Sfx.INFORMANT to "پچ‌پچ خبرچین", Sfx.BAQER to "شاتگان باقرخان"
                ).forEach { (sfx, label) ->
                    GhostButton("▶ $label", Modifier.fillMaxWidth(), enabled = settings.effects) { sounds.play(sfx) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GoldButton("بازگشت", onClick = onBack)
    }
}
