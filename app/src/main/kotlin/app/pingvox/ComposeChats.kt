package app.pingvox

import android.app.Activity
import android.content.SharedPreferences
import android.widget.LinearLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

object ComposeChats {
    @JvmStatic
    fun mount(activity: Activity, section: LinearLayout, palette: UiTheme, dark: Boolean,
              onChoose: Runnable, onClear: Runnable) {
        val preferences = activity.getSharedPreferences("prefs", Activity.MODE_PRIVATE)
        val language = preferences.getString("language", "en") ?: "en"
        fun label(key: String) = InterfaceText.label(language, key)
        fun exclusionCount() = preferences.getString("excludedChats", "").orEmpty()
            .lineSequence().count { it.isNotBlank() }

        val view = ComposePanels.view(activity)
        val colors = if (dark) darkColorScheme() else lightColorScheme()
        val font = FontFamily(Font(R.font.inter))
        view.setContent {
            var count by remember { mutableIntStateOf(exclusionCount()) }
            DisposableEffect(preferences) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == "excludedChats" || key == null) count = exclusionCount()
                }
                preferences.registerOnSharedPreferenceChangeListener(listener)
                count = exclusionCount()
                onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
            }
            MaterialTheme(colorScheme = colors.copy(primary = Color(palette.TEXT),
                surface = Color(palette.CARD), onSurface = Color(palette.TEXT))) {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsCard(label("Jangan bacakan chat"), palette, font) {
                        Text("${label("Chat dikecualikan")}: $count", fontFamily = font,
                            modifier = Modifier.padding(top = 8.dp))
                        Text(label("Daftar berisi nama dari notifikasi WhatsApp dan WhatsApp Business, bukan seluruh daftar chat."),
                            fontFamily = font, color = Color(palette.MUTED))
                        TextButton(onClick = { onChoose.run() }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(label("Pilih chat WhatsApp"), fontFamily = font)
                        }
                    }
                    SettingsCard(label("Privasi"), palette, font) {
                        Text(label("Isi chat tidak disimpan"), fontFamily = font, color = Color(palette.MUTED))
                        TextButton(onClick = { onClear.run() }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(label("Hapus riwayat nama chat"), fontFamily = font)
                        }
                    }
                }
            }
        }
        section.addView(view, LinearLayout.LayoutParams(-1, -2))
    }
}
