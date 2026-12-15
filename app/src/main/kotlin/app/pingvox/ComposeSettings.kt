package app.pingvox

import android.app.Activity
import android.app.AlertDialog
import android.widget.LinearLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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

object ComposeSettings {
    @JvmStatic
    fun mount(activity: Activity, section: LinearLayout, palette: UiTheme, dark: Boolean, onPolicyChanged: Runnable) {
        val prefs = activity.getSharedPreferences("prefs", Activity.MODE_PRIVATE)
        val language = prefs.getString("language", "en") ?: "en"
        fun label(key: String) = InterfaceText.label(language, key)
        val view = ComposePanels.view(activity)
        val colors = if (dark) darkColorScheme() else lightColorScheme()
        val font = FontFamily(Font(R.font.inter))
        view.setContent {
            var screenOff by remember { mutableStateOf(prefs.getBoolean(Rules.SCREEN_OFF_ONLY, true)) }
            MaterialTheme(colorScheme = colors.copy(primary = Color(palette.ACTION), onPrimary = Color(palette.ON_ACTION),
                surface = Color(palette.CARD), onSurface = Color(palette.TEXT))) {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsCard(label("Bahasa aplikasi"), palette, font) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                            AlertDialog.Builder(activity).setTitle(label("Bahasa aplikasi"))
                                .setSingleChoiceItems(InterfaceText.NAMES, InterfaceText.index(language)) { dialog, index ->
                                    dialog.dismiss()
                                    val selected = InterfaceText.CODES[index]
                                    if (selected != language) {
                                        prefs.edit().putString("language", selected).apply()
                                        activity.recreate()
                                    }
                                }.setNegativeButton(label("Tutup"), null).show()
                        }, verticalAlignment = Alignment.CenterVertically) {
                            Text(InterfaceText.NAMES[InterfaceText.index(language)], fontFamily = font)
                        }
                    }
                    SettingsCard(label("Tampilan"), palette, font) {
                        SettingsToggle(label("Mode gelap"), dark, Role.Switch, font, {
                            prefs.edit().putString("appearance", if (it) "dark" else "light").apply()
                            activity.recreate()
                        }) { Switch(dark, onCheckedChange = null) }
                    }
                    SettingsCard(label("Musik saat pengumuman"), palette, font) {
                        val keys = listOf("Biarkan", "Redupkan musik", "Jeda musik")
                        val values = listOf("unchanged", "duck", "pause")
                        var index by remember { mutableStateOf(values.indexOf(Rules.musicMode(prefs.getString(Rules.MUSIC_POLICY, "unchanged"))).coerceAtLeast(0)) }
                        DeviceAction(label("Volume media"), label(keys[index]), font) {
                            AlertDialog.Builder(activity).setTitle(label("Musik saat pengumuman"))
                                .setSingleChoiceItems(keys.map(::label).toTypedArray(), index) { dialog, selected ->
                                    index = selected
                                    prefs.edit().putString(Rules.MUSIC_POLICY, values[selected]).apply()
                                    dialog.dismiss()
                                }.setNegativeButton(label("Tutup"), null).show()
                        }
                        Text(label("Redup atau jeda bergantung pada pemutar. Volume media tetap."),
                            color = Color(palette.MUTED), fontFamily = font)
                    }
                    SettingsCard(label("Pembacaan otomatis"), palette, font) {
                        SettingsToggle(label("Bacakan hanya saat layar mati"), screenOff, Role.Checkbox, font, {
                            screenOff = it
                            prefs.edit().putBoolean(Rules.SCREEN_OFF_ONLY, it).apply()
                            onPolicyChanged.run()
                        }) { Checkbox(screenOff, onCheckedChange = null) }
                        Text(label("Jika tidak dicentang, notifikasi juga bisa dibacakan saat layar menyala. Output audio harus tetap sesuai pilihanmu."),
                            color = Color(palette.MUTED), fontFamily = font, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        section.addView(view, LinearLayout.LayoutParams(-1, -2))
    }
}

@Composable
internal fun SettingsCard(title: String, palette: UiTheme, font: FontFamily, color: Int = palette.CARD,
                          content: @Composable () -> Unit) {
    Surface(color = Color(color), contentColor = Color(palette.TEXT), shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(palette.BORDER))) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontFamily = font, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable
internal fun SettingsToggle(label: String, checked: Boolean, role: Role, font: FontFamily,
                           onChange: (Boolean) -> Unit, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = role, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), fontFamily = font)
        control()
    }
}
