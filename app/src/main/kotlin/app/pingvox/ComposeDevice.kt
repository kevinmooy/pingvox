package app.pingvox

import android.app.Activity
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private class DeviceStatus : PanelBridge.DeviceState {
    var access by mutableStateOf(false)
        private set
    var output by mutableStateOf("")
        private set
    var configured by mutableStateOf(false)
        private set
    var screenOff by mutableStateOf(true)
        private set

    override fun update(access: Boolean, output: String, configured: Boolean, screenOff: Boolean) {
        this.access = access
        this.output = output
        this.configured = configured
        this.screenOff = screenOff
    }
}

object ComposeDevice {
    @JvmStatic
    fun mount(activity: Activity, section: LinearLayout, palette: UiTheme, dark: Boolean,
              register: java.util.function.Consumer<PanelBridge.DeviceState>, access: Runnable,
              output: Runnable, disable: Runnable, info: Runnable) {
        val prefs = activity.getSharedPreferences("prefs", Activity.MODE_PRIVATE)
        val lang = prefs.getString("language", "en") ?: "en"
        fun label(key: String) = InterfaceText.label(lang, key)
        val state = DeviceStatus().also(register::accept)
        val view = ComposePanels.view(activity)
        val font = FontFamily(Font(R.font.inter))
        view.setContent {
            var help by remember { mutableStateOf(false) }
            val colors = if (dark) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colors.copy(primary = Color(palette.TEXT), surface = Color(palette.CARD), onSurface = Color(palette.TEXT))) {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsCard(label("Status pengaturan"), palette, font, palette.ACCENT) {
                        Text(UiTheme.setupTitle(lang, state.access, state.configured), fontFamily = font,
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall,
                            color = Color(if (state.access && state.configured) palette.READY else palette.WARNING))
                        Text(label(if (state.screenOff) "Notifikasi dibacakan hanya saat layar mati, lewat output audio pilihanmu. Ubah di Pengaturan."
                            else "Notifikasi dapat dibacakan saat layar menyala atau mati, lewat output audio pilihanmu. Ubah di Pengaturan."), fontFamily = font)
                    }
                    SettingsCard(label("Perangkat dan izin"), palette, font) {
                        DeviceAction(label("Akses notifikasi"), label(if (state.access) "Diizinkan" else "Belum diizinkan"), font, access::run)
                        DeviceAction(label("Output audio"), state.output, font, output::run)
                        DeviceAction(label("Nonaktifkan output"), null, font, disable::run)
                        DeviceAction(label("Bantuan izin"), null, font) { help = !help }
                        if (help) {
                            Text(label("Akses dibatasi? Buka Info aplikasi dan periksa menu ⋮. Pilih Izinkan setelan terbatas hanya jika kamu mempercayai APK ini, lalu kembali ke Akses notifikasi."), fontFamily = font)
                            DeviceAction(label("Buka info PingVox"), null, font, info::run)
                        }
                    }
                }
            }
        }
        section.addView(view, LinearLayout.LayoutParams(-1, -2))
    }
}

@Composable
internal fun DeviceAction(title: String, value: String?, font: FontFamily, action: () -> Unit) {
    TextButton(onClick = action, modifier = Modifier.heightIn(min = 48.dp)) {
        Column {
            Text(title, fontFamily = font, fontWeight = FontWeight.SemiBold)
            if (value != null) Text(value, fontFamily = font)
        }
    }
}
