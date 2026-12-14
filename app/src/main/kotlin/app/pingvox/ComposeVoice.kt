package app.pingvox

import android.app.Activity
import android.app.AlertDialog
import android.widget.LinearLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

object ComposeVoice {
    @JvmStatic
    fun mount(activity: Activity, section: LinearLayout, palette: UiTheme, dark: Boolean,
              draft: PanelBridge.VoiceDraft, selectVoice: Runnable) {
        val prefs = activity.getSharedPreferences("prefs", Activity.MODE_PRIVATE)
        val lang = prefs.getString("language", "en") ?: "en"
        val voiceLang = prefs.getString("voiceLanguage", "en") ?: "en"
        fun label(key: String) = InterfaceText.label(lang, key)
        val view = ComposePanels.view(activity)
        val font = FontFamily(Font(R.font.inter))
        view.setContent {
            var source by remember { mutableIntStateOf(draft.source()) }
            val fields = remember { mutableStateListOf(*Array(6) { i -> TextFieldValue(draft.text(i / 3, i % 3)) }) }
            val enabled = remember { mutableStateListOf(prefs.getBoolean("whatsAppEnabled", true), prefs.getBoolean("businessEnabled", true)) }
            var status by remember { mutableStateOf(draft.status()) }
            DisposableEffect(draft) {
                draft.observe { status = it }
                status = draft.status()
                onDispose { draft.observe(null) }
            }
            val colors = if (dark) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colors.copy(primary = Color(palette.TEXT), surface = Color(palette.CARD), onSurface = Color(palette.TEXT))) {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsCard(label("Atur suara dan kalimat"), palette, font) {
                        DeviceAction(label("Bahasa suara"), InterfaceText.NAMES[InterfaceText.index(voiceLang)], font) {
                            AlertDialog.Builder(activity).setTitle(label("Bahasa suara"))
                                .setSingleChoiceItems(InterfaceText.NAMES, InterfaceText.index(voiceLang)) { dialog, index ->
                                    dialog.dismiss()
                                    val selected = InterfaceText.CODES[index]
                                    if (selected != voiceLang) {
                                        prefs.edit().putString("voiceLanguage", selected).remove("voice").apply()
                                        activity.recreate()
                                    }
                                }.show()
                        }
                        Text(status, color = Color(palette.MUTED), fontFamily = font)
                        DeviceAction(label("Pilih suara"), null, font, selectVoice::run)
                    }
                    SettingsCard(label("Sumber notifikasi"), palette, font) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("WhatsApp", "WhatsApp Business").forEachIndexed { index, title ->
                                FilterChip(selected = source == index, onClick = { source = index; draft.select(index) },
                                    label = { Text(title, fontFamily = font) }, modifier = Modifier.weight(1f))
                            }
                        }
                        SettingsToggle(label("Bacakan notifikasi"), enabled[source], androidx.compose.ui.semantics.Role.Switch, font, {
                            enabled[source] = it
                            prefs.edit().putBoolean(if (source == 0) "whatsAppEnabled" else "businessEnabled", it).apply()
                        }) { Switch(enabled[source], onCheckedChange = null) }
                        Text(label("Ketuk token untuk menyisipkan teks. Kosongkan kolom untuk memakai kalimat bawaan."), fontFamily = font)
                        val labels = listOf("Pesan pribadi", "Pesan grup", "Panggilan masuk")
                        val tokens = listOf(listOf("{name}", "{message}"), listOf("{name}", "{message}", "{group name}"), listOf("{name}"))
                        for (kind in labels.indices) {
                            val slot = source * 3 + kind
                            key(slot) {
                                OutlinedTextField(value = fields[slot], onValueChange = { value ->
                                    if (value.text.length <= 240) {
                                        fields[slot] = value
                                        draft.setText(source, kind, value.text)
                                    }
                                }, label = { Text(label(labels[kind]), fontFamily = font) }, modifier = Modifier.fillMaxWidth())
                                Row(Modifier.fillMaxWidth()) {
                                    tokens[kind].forEach { token ->
                                        TextButton(onClick = {
                                            val current = fields[slot]
                                            val inserted = Rules.insertTemplateToken(current.text, current.selection.start, current.selection.end, token)
                                            if (inserted.length <= 240) {
                                                fields[slot] = TextFieldValue(inserted, TextRange(current.selection.min + token.length))
                                                draft.setText(source, kind, inserted)
                                            } else android.widget.Toast.makeText(activity, label("Template maksimal 240 karakter."), android.widget.Toast.LENGTH_SHORT).show()
                                        }, modifier = Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(2.dp)) {
                                            Text(token, fontFamily = font)
                                        }
                                    }
                                }
                            }
                        }
                        DeviceAction(label("Simpan kalimat"), null, font) {
                            draft.save(source)
                            repeat(3) { kind ->
                                val slot = source * 3 + kind
                                if (fields[slot].text != draft.text(source, kind)) fields[slot] = TextFieldValue(draft.text(source, kind))
                            }
                        }
                    }
                }
            }
        }
        section.addView(view, LinearLayout.LayoutParams(-1, -2))
    }
}
