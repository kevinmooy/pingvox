package app.pingvox

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object ComposeStudio {
    @JvmStatic
    fun mount(activity: Activity, dialog: Dialog, palette: UiTheme, dark: Boolean,
              state: Bundle?, bridge: PanelBridge.Studio) {
        val prefs = activity.getSharedPreferences("prefs", Activity.MODE_PRIVATE)
        val lang = prefs.getString("language", "en") ?: "en"
        val voice = prefs.getString("voiceLanguage", "en") ?: "en"
        val defaultMessage = InterfaceText.label(voice, "Halo, ini pesan percobaan.")
        fun label(key: String) = InterfaceText.label(lang, key)
        val view = ComposePanels.view(activity, dialog.window!!.decorView)
        val font = FontFamily(Font(R.font.inter))
        view.setContent {
            var call by remember { mutableStateOf(state?.getBoolean("callDemo") ?: false) }
            var editor by remember { mutableStateOf(state?.getBoolean("demoEditor") ?: false) }
            var business by remember { mutableStateOf(state?.getBoolean("businessPreview") ?: false) }
            var sender by remember { mutableStateOf(state?.getString("testSender") ?: "Andi") }
            var message by remember { mutableStateOf(state?.getString("testMessage") ?: defaultMessage) }
            DisposableEffect(Unit) {
                bridge.contactListener { sender = it }
                onDispose { bridge.contactListener(null) }
            }
            val script = bridge.format(call, business, sender, message)
            SideEffect { bridge.save(call, business, editor, sender, message) }
            val colors = if (dark) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colors.copy(primary = Color(palette.ACTION), onPrimary = Color(palette.ON_ACTION),
                surface = Color(palette.CARD), onSurface = Color(palette.TEXT))) {
                Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(label("Studio suara"), fontFamily = font, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text(label("Pratinjau manual · dapat terdengar di speaker"), fontFamily = font, color = Color(palette.MUTED))
                            }
                            TextButton(onClick = dialog::dismiss) { Text(label("Tutup"), fontFamily = font) }
                        }
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = !call, onClick = { if (call) bridge.stop(); call = false }, label = { Text(label("Pesan"), fontFamily = font) })
                                FilterChip(selected = call, onClick = { if (!call) bridge.stop(); call = true }, label = { Text(label("Panggilan"), fontFamily = font) })
                            }
                            SettingsCard(label("Yang akan dibacakan"), palette, font, palette.HERO_END) {
                                Text(script.orEmpty(), fontFamily = font)
                                Text((if (business) "WhatsApp Business" else "WhatsApp") + " · " + InterfaceText.NAMES[InterfaceText.index(voice)],
                                    color = Color(palette.MUTED), fontFamily = font)
                            }
                            DeviceAction(label("Ubah contoh"), null, font) { editor = !editor }
                            if (editor) {
                                OutlinedTextField(sender, { if (it.length <= 90) sender = it }, Modifier.fillMaxWidth(), label = { Text(label("Nama pengirim atau penelepon")) })
                                DeviceAction(label("Pilih dari kontak"), null, font, bridge::pickContact)
                                if (!call) OutlinedTextField(message, { if (it.length <= 360) message = it }, Modifier.fillMaxWidth(), label = { Text(label("Isi pesan contoh")) })
                                DeviceAction(label("Isi contoh bawaan"), null, font) { sender = "Andi"; message = defaultMessage }
                            }
                            SettingsToggle(label("Tes WhatsApp Business"), business, Role.Switch, font, {
                                bridge.stop()
                                business = it
                            }) { Switch(business, onCheckedChange = null) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { bridge.play(script) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text(label("Putar preview"), fontFamily = font)
                            }
                            OutlinedButton(onClick = bridge::stop, modifier = Modifier.heightIn(min = 48.dp)) { Text(label("Stop"), fontFamily = font) }
                        }
                    }
                }
            }
        }
        dialog.setContentView(view)
    }
}
