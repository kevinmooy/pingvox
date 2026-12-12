package id.kmooy.sapatws;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.media.*;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.speech.tts.*;
import android.text.InputFilter;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity {
    private TextView status, voiceStatus;
    private EditText sender, message, messageTemplate, callTemplate;
    private SharedPreferences prefs;
    private TextToSpeech preview;
    private boolean initialized, destroyed;
    private static final int CONTACT = 10;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("prefs",0);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int p = (int)(24 * getResources().getDisplayMetrics().density);
        page.setPadding(p,p*3,p,p*2);
        ScrollView scroll = new ScrollView(this); scroll.addView(page); setContentView(scroll);
        label(page,"VoiceNotify",30);
        label(page,"Notifikasi asli hanya dibacakan saat layar mati dan audio mengarah ke TWS pilihan.",16);
        status = label(page,"",16); status.setPadding(0,p,0,p);
        button(page,"Buka akses notifikasi", () -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        button(page,"Pilih TWS yang sudah terhubung", this::choose);
        button(page,"Lupakan TWS", () -> { prefs.edit().remove("address").remove("name").apply(); refresh(); });
        label(page,"Atur suara dan kalimat",23);
        voiceStatus = label(page,"Menyiapkan Text-to-Speech…",16);
        button(page,"Pilih suara Bahasa Indonesia", this::chooseVoice);
        label(page,"Pakai {nama} untuk nama dan {pesan} untuk isi pesan. Kosongkan untuk kalimat bawaan.",15);
        messageTemplate = field(page,"Pesan WhatsApp dari {nama}. {pesan}",prefs.getString("messageTemplate",""),240);
        callTemplate = field(page,"Telepon masuk dari {nama}",prefs.getString("callTemplate",""),240);
        button(page,"Simpan kalimat", () -> { prefs.edit().putString("messageTemplate", text(messageTemplate)).putString("callTemplate",text(callTemplate)).apply(); toast("Kalimat disimpan."); });
        label(page,"Jangan bacakan chat",23);
        label(page,"Tulis satu nama grup atau chat per baris, sesuai nama yang tampil di notifikasi. Ini hanya membisukan suara VoiceNotify; notifikasi WhatsApp tetap masuk.",15);
        EditText excluded = field(page,"Contoh: Grup Kantor",prefs.getString("excludedChats",""),8000);
        excluded.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        excluded.setMinLines(3);
        button(page,"Simpan daftar pengecualian", () -> {
            prefs.edit().putString("excludedChats",text(excluded)).apply();
            toast("Daftar pengecualian disimpan.");
        });
        label(page,"Tes suara",23);
        label(page,"Tes manual memakai output audio yang sedang aktif (termasuk speaker). Tidak mengirim pesan atau menelepon.",15);
        sender = field(page,"Nama pengirim atau penelepon","Rani",90);
        button(page,"Pilih dari kontak", this::pickContact);
        message = field(page,"Isi pesan contoh","Halo, ini pesan percobaan.",360);
        button(page,"Putar tes pesan", () -> play(false));
        button(page,"Putar tes telepon", () -> play(true));
        button(page,"Hentikan tes suara", () -> { if (preview != null) preview.stop(); });
        preview = new TextToSpeech(this, code -> new android.os.Handler(getMainLooper()).post(() -> {
            if (destroyed) return;
            initialized = code == TextToSpeech.SUCCESS;
            updateVoiceLabel();
        }));
    }
    private TextView label(LinearLayout page,String text,int size) {
        TextView t = new TextView(this); t.setText(text); t.setTextSize(size); page.addView(t); return t;
    }
    private EditText field(LinearLayout page,String hint,String value,int max) {
        EditText e = new EditText(this); e.setHint(hint); e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        e.setText(value); page.addView(e); return e;
    }
    private static String text(EditText e) { return e.getText().toString(); }
    private void toast(String text) { Toast.makeText(this,text,Toast.LENGTH_LONG).show(); }
    private void button(LinearLayout page,String label,Runnable action) {
        Button b = new Button(this); b.setText(label); b.setOnClickListener(v -> action.run()); page.addView(b);
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override protected void onStop() { if (preview != null) preview.stop(); super.onStop(); }
    @Override protected void onDestroy() { destroyed = true; if (preview != null) preview.shutdown(); super.onDestroy(); }
    private void refresh() {
        if (status == null) return;
        boolean access = getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,Reader.class));
        status.setText("Akses notifikasi: " + (access ? "diizinkan" : "belum diizinkan") + "\nTWS: " + prefs.getString("name", "belum dipilih"));
    }
    private void choose() {
        ArrayList<AudioDeviceInfo> devices = new ArrayList<>();
        for (AudioDeviceInfo dev : getSystemService(AudioManager.class).getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            if (Reader.headset(dev) && !dev.getAddress().isEmpty()) devices.add(dev);
        }
        if (devices.isEmpty()) { toast("Hubungkan TWS dan aktifkan Audio media di Bluetooth, lalu coba lagi."); return; }
        String[] names = new String[devices.size()];
        for (int i=0;i<devices.size();i++) names[i] = devices.get(i).getProductName().toString();
        new AlertDialog.Builder(this).setTitle("Pilih TWS").setItems(names,(dialog,i) -> {
            prefs.edit().putString("address", devices.get(i).getAddress()).putString("name", names[i]).apply();
            refresh();
        }).show();
    }
    private void pickContact() {
        try { startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI), CONTACT); }
        catch (ActivityNotFoundException e) { toast("Pemilih kontak tidak tersedia. Ketik nama secara manual."); }
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if (request != CONTACT || result != RESULT_OK || data == null || data.getData() == null) return;
        try (Cursor c = getContentResolver().query(data.getData(),new String[]{ContactsContract.Contacts.DISPLAY_NAME},null,null,null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) { sender.setText(c.getString(0)); return; }
        } catch (RuntimeException ignored) { }
        toast("Nama kontak tidak bisa dibaca. Ketik nama secara manual.");
    }
    private void updateVoiceLabel() {
        if (!initialized) { voiceStatus.setText("Mesin suara Android tidak siap."); return; }
        try {
            String name = prefs.getString("voice", "");
            boolean available = Voices.select(preview,name);
            Voice active = available ? preview.getVoice() : null;
            voiceStatus.setText(active == null ? "Suara belum tersedia. Unduh suara Indonesia offline di pengaturan TTS HP."
                : "Suara: " + (name.isEmpty() || !name.equals(active.getName()) ? "Otomatis · " : "") + active.getName());
        } catch (RuntimeException e) { voiceStatus.setText("Gagal memuat suara Android."); }
    }
    private void chooseVoice() {
        if (!initialized) { toast("Mesin suara Android belum siap."); return; }
        List<Voice> voices;
        try { voices = Voices.list(preview); }
        catch (RuntimeException e) { toast("Daftar suara tidak bisa dimuat."); return; }
        if (voices.isEmpty()) { toast("Unduh suara Indonesia offline di pengaturan Text-to-speech HP."); return; }
        String[] names = new String[voices.size()+1]; names[0] = "Otomatis";
        for (int i=0;i<voices.size();i++) names[i+1] = voices.get(i).getName();
        new AlertDialog.Builder(this).setTitle("Suara Indonesia offline").setItems(names, (d,i) -> {
            preview.stop();
            prefs.edit().putString("voice", i == 0 ? "" : names[i]).apply();
            updateVoiceLabel();
        }).show();
    }
    private void play(boolean call) {
        String spoken = Rules.format(text(call ? callTemplate : messageTemplate), text(sender), text(message), call);
        if (spoken == null || spoken.isEmpty()) { toast("Isi teks tes dulu."); return; }
        try {
            if (!initialized || !Voices.select(preview,prefs.getString("voice",""))) {
                toast("Suara Indonesia offline belum siap."); return;
            }
            preview.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            if (preview.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString()) != TextToSpeech.SUCCESS) toast("Pemutaran gagal dimulai.");
        } catch (RuntimeException e) { toast("Pemutaran gagal dimulai."); }
    }
}
