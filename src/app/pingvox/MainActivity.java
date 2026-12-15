package app.pingvox;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.text.InputFilter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import static app.pingvox.UiTheme.setupTitle;
import static app.pingvox.UiIcon.Shape.BELL;
import static app.pingvox.UiIcon.Shape.CHAT;
import static app.pingvox.UiIcon.Shape.CHEVRON;
import static app.pingvox.UiIcon.Shape.DOWN;
import static app.pingvox.UiIcon.Shape.HEADPHONES;
import static app.pingvox.UiIcon.Shape.LANGUAGE;
import static app.pingvox.UiIcon.Shape.PLAY;
import static app.pingvox.UiIcon.Shape.SETTINGS;
import static app.pingvox.UiIcon.Shape.SHIELD;
import static app.pingvox.UiIcon.Shape.WAVE;

public final class MainActivity extends Activity {
    private TextView status, voiceStatus, chatCount;
    private Button accessRow, outputRow;
    private PanelBridge.DeviceState composeDevice;
    private final String[][] voiceDraft = new String[2][3];
    private String voiceStatusText = "";
    private java.util.function.Consumer<String> voiceStatusObserver;
    private final List<Button> updateButtons=new ArrayList<>();
    private GitHubUpdate latestRelease;
    private boolean checkingUpdate, manualUpdate;
    private long lastUpdateCheck=-1;
    static MainActivity resumedUpdateActivity;
    private static boolean installingUpdate;
    private static final int INSTALL_PERMISSION=41;
    private GitHubUpdate permissionRelease;
    private final ScrollView[] contents=new ScrollView[4];
    private final LinearLayout[] sections=new LinearLayout[4];
    private final Button[] tabButtons=new Button[4];
    private final int[] pendingScroll={-1,-1,-1,-1};
    private TextView devicePolicy;
    private int activePanel;
    private UiTheme theme;
    private android.graphics.Typeface regularFont, semiboldFont, boldFont;
    private boolean darkMode;
    private Button fab;
    private LinearLayout brandRow;
    private Dialog sheet;
    private boolean callDemo;
    private Bundle composeStudioState;
    private java.util.function.Consumer<String> studioContact;
    private TextView spokenDemo, demoSource;
    private Button[] demoModes;
    private LinearLayout demoMessageFields, demoEditor;
    private EditText sender, message;
    private final EditText[][] templates=new EditText[2][3];
    private final LinearLayout[] sourcePanels=new LinearLayout[2];
    private final Button[] sourceButtons=new Button[2];
    private int sourceIndex;
    private Switch businessPreview;
    private SharedPreferences prefs;
    private TextToSpeech preview;
    private boolean initialized, destroyed;
    private static final int CONTACT = 10;
    @Override public void onCreate(Bundle state) {
        prefs = getSharedPreferences("prefs",0);
        SharedPreferences.Editor cleanChats=prefs.edit();
        for(String key:new String[]{"recentChats","excludedChats"}) {
            String old=prefs.getString(key,"");
            String normalized=Rules.normalizedChats(old);
            if(!normalized.equals(old)) cleanChats.putString(key,normalized);
        }
        cleanChats.apply();
        darkMode=UiTheme.dark(prefs.getString("appearance","light"));
        theme=darkMode ? UiTheme.DARK : UiTheme.LIGHT;
        setTheme(getResources().getIdentifier(darkMode ? "PingVoxDark" : "PingVoxLight","style",getPackageName()));
        android.graphics.Typeface inter=getResources().getFont(getResources().getIdentifier("inter","font",getPackageName()));
        regularFont=android.graphics.Typeface.create(inter,400,false);
        semiboldFont=android.graphics.Typeface.create(inter,600,false);
        boldFont=android.graphics.Typeface.create(inter,700,false);
        super.onCreate(state);
        android.view.Window window = getWindow();
        window.setDecorFitsSystemWindows(false);
        int lightBars=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        window.getDecorView().getWindowInsetsController().setSystemBarsAppearance(darkMode ? 0 : lightBars,lightBars);
        FrameLayout frame = new FrameLayout(this); frame.setBackgroundColor(theme.BACKGROUND);
        LinearLayout root = column(); frame.addView(root,new FrameLayout.LayoutParams(-1,-1));
        int gutter = getResources().getConfiguration().screenWidthDp >= 600 ? 32 : 16;
        root.setPadding(dp(gutter),0,dp(gutter),0);
        LinearLayout header = column(); root.addView(header);
        buildHeader(header);
        LinearLayout strip = new LinearLayout(this); strip.setBaselineAligned(false);
        strip.setPadding(dp(4),dp(4),dp(4),dp(4)); strip.setBackground(surface(theme.CARD,24,theme.BORDER));
        FrameLayout content = new FrameLayout(this); root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout.LayoutParams tabBar=new LinearLayout.LayoutParams(-1,-2);
        tabBar.topMargin=dp(6); tabBar.bottomMargin=dp(8);
        root.addView(strip,tabBar);
        String[] names = {"Perangkat", "Suara", "Chat", "Pengaturan"};
        for (int i=0;i<names.length;i++) {
            final int index=i;
            Button tab = action(t(names[i]), () -> switchPanel(index));
            tab.setTextSize(12); tab.setPadding(dp(2),dp(6),dp(2),dp(6));
            tab.setMaxLines(2);
            tab.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(0,-2,1);
            strip.addView(tab,tabLp); tabButtons[i]=tab;
            ScrollView scroll = contentScroll();
            contents[i]=scroll; content.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
            LinearLayout section=column(); section.setPadding(0,dp(8),0,dp(20));
            scroll.addView(section); sections[i]=section;
            TextView subtitle=label(section,"Notifikasi suara untuk WhatsApp",13);
            subtitle.setTypeface(boldFont);
            subtitle.setGravity(android.view.Gravity.CENTER);
            subtitle.setPadding(dp(4),dp(4),dp(4),dp(4));
        }
        if (!mountComposeDevice(sections[0])) devicePanel(sections[0]);
        if (!mountComposeSettings(sections[3])) settingsPanel(sections[3]);
        for (int i=0;i<2;i++) for(int j=0;j<3;j++) {
            String saved=prefs.getString(templateKey(i==1,j),"");
            voiceDraft[i][j]=state==null ? saved : state.getString("template_"+i+"_"+j,saved);
            if(voiceDraft[i][j].isBlank() && (state==null || !state.containsKey("template_"+i+"_"+j)))
                voiceDraft[i][j]=Rules.defaultTemplate(voiceLang(),j);
        }
        sourceIndex=state==null ? 0 : state.getInt("sourceIndex",0);
        voiceStatusText=t("Menyiapkan Text-to-Speech…");
        if (!mountComposeVoice(sections[1])) voicePanel(sections[1]);
        if (!mountComposeChats(sections[2])) chatPanel(sections[2]);
        for (LinearLayout panel : sections) buildFooter(panel);
        fab=action(t("Tes suara"), () -> showTest(null));
        primary(fab, PLAY);
        fab.setTextSize(12); fab.setPadding(dp(10),dp(4),dp(10),dp(4));
        fab.setCompoundDrawablesRelative(new UiIcon(PLAY,theme.ON_ACTION,dp(16)),null,null,null);
        fab.setCompoundDrawablePadding(dp(4));
        LinearLayout.LayoutParams testAction=new LinearLayout.LayoutParams(-2,-2); testAction.setMarginStart(dp(8));
        brandRow.addView(fab,testAction);
        frame.setOnApplyWindowInsetsListener((v,insets)-> {
            int mask=android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout();
            android.graphics.Insets bars=insets.getInsets(mask), keyboard=insets.getInsets(android.view.WindowInsets.Type.ime());
            frame.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,keyboard.bottom));
            return insets;
        });
        setContentView(frame);
        if (state != null) {

            int[] positions=state.getIntArray("positions");
            if(positions!=null) System.arraycopy(positions,0,pendingScroll,0,Math.min(positions.length,pendingScroll.length));
        }
        switchPanel(state == null ? 0 : state.getInt("panel"));
        if(state != null && state.getBoolean("sheet")) frame.post(() -> { if(!destroyed) showTest(state); });
        preview = new TextToSpeech(this, code -> new android.os.Handler(getMainLooper()).post(() -> {
            if (destroyed) return;
            initialized = code == TextToSpeech.SUCCESS;
            updateVoiceLabel();
        }));
    }
    private void buildHeader(LinearLayout header) {
        header.setPadding(0,dp(12),0,dp(12));
        LinearLayout brand=new LinearLayout(this); brandRow=brand; brand.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ImageView icon=new ImageView(this);
        icon.setImageResource(getApplicationInfo().icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconSize=new LinearLayout.LayoutParams(dp(44),dp(44)); iconSize.setMarginEnd(dp(12));
        brand.addView(icon,iconSize);
        LinearLayout identity=column(); brand.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        label(identity,"PingVox",26).setPadding(0,0,0,0);
        android.view.View divider=new android.view.View(this); divider.setBackgroundColor(theme.BORDER);
        header.addView(brand);
        LinearLayout.LayoutParams separator=new LinearLayout.LayoutParams(-1,dp(1)); separator.topMargin=dp(12);
        header.addView(divider,separator);
    }
    private void buildFooter(LinearLayout panel) {
        LinearLayout footer=column(); footer.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        footer.setPadding(dp(8),dp(12),dp(8),dp(4));
        TextView privacy=label(footer,"Isi chat tidak disimpan",14);
        privacy.setGravity(android.view.Gravity.CENTER);
        Button about=action(t("Tentang"),this::showAbout);
        about.setBackground(ripple(theme.BACKGROUND,16,theme.BACKGROUND));
        LinearLayout links=new LinearLayout(this);
        links.setGravity(android.view.Gravity.CENTER);
        links.addView(about,new LinearLayout.LayoutParams(-2,-2));
        Button update=action(t("Update")+" · v"+appVersion(),this::showUpdate);
        update.setBackground(ripple(theme.BACKGROUND,16,theme.BACKGROUND));
        links.addView(update,new LinearLayout.LayoutParams(-2,-2));
        updateButtons.add(update);
        footer.addView(links,new LinearLayout.LayoutParams(-2,-2));
        panel.addView(footer);
    }
    private void openProfile(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url))); }
        catch (ActivityNotFoundException e) { toast("Tidak ada aplikasi untuk membuka tautan."); }
    }
    private String appVersion() {
        try { return getPackageManager().getPackageInfo(getPackageName(),0).versionName; }
        catch (android.content.pm.PackageManager.NameNotFoundException ignored) { return ""; }
    }
    private void showUpdate() {
        if(latestRelease==null) { checkUpdate(true); return; }
        showUpdateDetails(null);
    }
    private void showUpdateDetails(String error) {
        GitHubUpdate release=latestRelease;
        boolean newer=release!=null && AppUpdate.newer(appVersion(),release.tag);
        String text=t("Versi aplikasi")+": "+appVersion();
        if(release!=null) {
            text+="\n"+t("Versi terbaru")+": "+release.tag;
            if(!newer && ("v"+appVersion()).equals(release.tag)) text+="\n"+t("PingVox sudah versi terbaru.");
            text+="\n\n"+t("Catatan rilis GitHub")+" ("+release.tag+")\n"+
                (release.notes.isEmpty() ? t("Tidak ada catatan rilis.") : release.notes);
        }
        if(error!=null) text+="\n\n"+t(error);
        AlertDialog.Builder details=new AlertDialog.Builder(this)
            .setTitle(t(newer ? "Update tersedia" : "Update"))
            .setMessage(text).setNegativeButton(t("Tutup"),null)
            .setNeutralButton(t("Cek lagi"),(d,w)->checkUpdate(true));
        if(newer) details.setPositiveButton(t("Unduh & Instal"),(d,w)->startUpdate(release));
        details.show();
    }
    private void startUpdate(GitHubUpdate release) {
        if(installingUpdate) { toast("Update sedang diproses…"); return; }
        if(!getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(this).setTitle(t("Izin instalasi update"))
                .setMessage(t("Izinkan PingVox memasang aplikasi dari sumber ini agar Android dapat melanjutkan update."))
                .setNegativeButton(t("Tutup"),null)
                .setPositiveButton(t("Buka pengaturan"),(d,w)->{
                    permissionRelease=release;
                    try { startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        android.net.Uri.parse("package:"+getPackageName())),INSTALL_PERMISSION); }
                    catch(ActivityNotFoundException ignored) { permissionRelease=null; toast("Android tidak dapat memasang update."); }
                }).show();
            return;
        }
        installingUpdate=true;
        toast("Mengunduh dan memeriksa update…");
        Context context=getApplicationContext();
        new Thread(()->{
            try { UpdateInstaller.install(context,release); }
            catch(Exception ignored) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
                    installingUpdate=false;
                    Toast.makeText(context,InterfaceText.label(context.getSharedPreferences("prefs",0).getString("language","en"),
                        "Update gagal diunduh atau diverifikasi."),Toast.LENGTH_LONG).show();
                });
            }
        },"PingVox-install").start();
    }
    void continueUpdateConfirmation() {
        Intent confirmation=UpdateInstallResult.confirmation;
        if(confirmation==null) return;
        try { startActivity(confirmation); UpdateInstallResult.confirmation=null; }
        catch(ActivityNotFoundException | SecurityException ignored) {
            UpdateInstallResult.confirmation=null; updateInstallFinished(); toast("Android tidak dapat memasang update.");
        }
    }
    static void updateInstallFinished() { installingUpdate=false; }
    private void checkUpdate(boolean manual) {
        long now=android.os.SystemClock.elapsedRealtime();
        if(manual) { manualUpdate=true; toast("Mengecek update…"); }
        if(checkingUpdate || (!manual && lastUpdateCheck>=0 && now-lastUpdateCheck<900_000L)) return;
        checkingUpdate=true; lastUpdateCheck=now;
        new Thread(()->{
            GitHubUpdate found=null;
            boolean ok=false;
            try { found=GitHubUpdate.fetch(); ok=true; }
            catch(java.io.IOException | org.json.JSONException ignored) { }
            GitHubUpdate result=found;
            boolean success=ok;
            runOnUiThread(()->{
                if(destroyed || isFinishing()) return;
                checkingUpdate=false;
                boolean requested=manualUpdate; manualUpdate=false;
                if(success) { latestRelease=result; updateBadge(); }
                if(requested && getLifecycleWindowActive()) {
                    showUpdateDetails(success ? null : "Gagal mengecek update. Coba lagi nanti.");
                }
            });
        },"PingVox-update").start();
    }
    private boolean getLifecycleWindowActive() { return hasWindowFocus() && sheet==null; }
    private void updateBadge() {
        boolean newer=latestRelease!=null && AppUpdate.newer(appVersion(),latestRelease.tag);
        for(Button b:updateButtons) {
            android.graphics.drawable.GradientDrawable dot=null;
            if(newer) {
                dot=new android.graphics.drawable.GradientDrawable();
                dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                dot.setColor(darkMode ? 0xffff7b88 : 0xffc32341); dot.setBounds(0,0,dp(8),dp(8));
            }
            b.setCompoundDrawablesRelative(null,null,dot,null);
            b.setCompoundDrawablePadding(dp(6));
            b.setContentDescription(t(newer ? "Update tersedia" : "Update")+" · v"+appVersion());
        }
    }
    private void showAbout() {
        String version=appVersion();
        new AlertDialog.Builder(this).setTitle(t("Tentang PingVox"))
            .setMessage(t("Versi aplikasi") + " " + version + "\n" + t("Dikembangkan oleh") + " Kevin Moy (kevinmooy)\n\n"
                + t("Isi chat tidak disimpan") + "\n" + t("Penjelasan privasi") + "\n\n" + t("Tidak berafiliasi dengan WhatsApp atau Meta."))
            .setNeutralButton("Instagram",(d,w)->openProfile("https://www.instagram.com/kevinmooy/"))
            .setNegativeButton("GitHub",(d,w)->openProfile("https://github.com/kevinmooy"))
            .setPositiveButton(t("Tutup"),null).show();
    }
    private boolean useComposePreview() { return "app.pingvox.compose".equals(getPackageName()); }

    private boolean mountComposeSettings(LinearLayout section) {
        if (!useComposePreview()) return false;
        // The legacy signed build does not package the optional Gradle-only UI.
        try {
            Class.forName("app.pingvox.ComposeSettings")
                .getMethod("mount", Activity.class, LinearLayout.class, UiTheme.class,
                    boolean.class, Runnable.class)
                .invoke(null,this,section,theme,darkMode,(Runnable)this::refreshDevicePolicy);
            return true;
        } catch (ClassNotFoundException legacyBuild) {
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot mount the Compose settings panel",failure);
        }
    }
    private void settingsPanel(LinearLayout section) {
        LinearLayout locale=card(section,"Bahasa aplikasi");
        setting(locale,"Bahasa aplikasi",InterfaceText.NAMES[InterfaceText.index(lang())],LANGUAGE, () -> new AlertDialog.Builder(this).setTitle(t("Bahasa aplikasi"))
            .setSingleChoiceItems(InterfaceText.NAMES, InterfaceText.index(lang()), (dialog,i) -> {
                dialog.dismiss();
                if (!lang().equals(InterfaceText.CODES[i])) {
                    prefs.edit().putString("language",InterfaceText.CODES[i]).apply();
                    recreate();
                }
            }).show());

        LinearLayout appearance=card(section,"Tampilan");
        Switch mode=toggle(appearance,"Mode gelap",darkMode);
        mode.setOnCheckedChangeListener((control,checked)->{
            prefs.edit().putString("appearance",checked ? "dark" : "light").apply();
            recreate();
        });
        LinearLayout media=card(section,"Musik saat pengumuman");
        setting(media,"Volume media",musicPolicyLabel(),WAVE,this::chooseMusicPolicy);
        label(media,"Redup atau jeda bergantung pada pemutar. Volume media tetap.",14);
        LinearLayout speech=card(section,"Pembacaan otomatis");
        CheckBox screenOff=new CheckBox(this);
        screenOff.setText(t("Bacakan hanya saat layar mati"));
        screenOff.setTypeface(regularFont);
        screenOff.setTextColor(theme.TEXT); screenOff.setTextSize(16);
        screenOff.setMinHeight(dp(48));
        screenOff.setButtonTintList(android.content.res.ColorStateList.valueOf(theme.TEXT));
        screenOff.setBackground(ripple(theme.CARD,12,theme.CARD));
        screenOff.setChecked(prefs.getBoolean(Rules.SCREEN_OFF_ONLY,true));
        speech.addView(screenOff,new LinearLayout.LayoutParams(-1,-2));
        screenOff.setOnCheckedChangeListener((control,checked)->{
            prefs.edit().putBoolean(Rules.SCREEN_OFF_ONLY,checked).apply();
            refreshDevicePolicy();
        });
        label(speech,"Jika tidak dicentang, notifikasi juga bisa dibacakan saat layar menyala. Output audio harus tetap sesuai pilihanmu.",14);
    }
    private static final String[] MUSIC_OPTIONS={"Biarkan", "Redupkan musik", "Jeda musik"};
    private static final String[] MUSIC_VALUES={"unchanged", "duck", "pause"};
    private int musicPolicyIndex() {
        return Math.max(0,Arrays.asList(MUSIC_VALUES).indexOf(Rules.musicMode(prefs.getString(Rules.MUSIC_POLICY,"unchanged"))));
    }
    private String musicPolicyLabel() { return t(MUSIC_OPTIONS[musicPolicyIndex()]); }
    private void chooseMusicPolicy() {
        String[] labels=Arrays.stream(MUSIC_OPTIONS).map(this::t).toArray(String[]::new);
        new AlertDialog.Builder(this).setTitle(t("Musik saat pengumuman"))
            .setSingleChoiceItems(labels,musicPolicyIndex(),(dialog,index)->{
                dialog.dismiss();
                prefs.edit().putString(Rules.MUSIC_POLICY,MUSIC_VALUES[index]).apply();
                recreate();
            }).setNegativeButton(android.R.string.cancel,null).show();
    }
    private boolean mountComposeDevice(LinearLayout section) {
        if (!useComposePreview()) return false;
        return PanelBridge.mount("ComposeDevice", new Class<?>[]{Activity.class, LinearLayout.class,
            UiTheme.class, boolean.class, java.util.function.Consumer.class, Runnable.class,
            Runnable.class, Runnable.class, Runnable.class}, this, section, theme, darkMode,
            (java.util.function.Consumer<PanelBridge.DeviceState>) state -> composeDevice = state,
            (Runnable) this::openNotificationSettings, (Runnable) this::chooseOutput,
            (Runnable) this::disableOutput, (Runnable) this::openAppDetails);
    }
    private void disableOutput() {
        prefs.edit().remove("address").remove("name").remove("outputMode").remove("speakerConsent").apply();
        refresh();
    }
    private void openAppDetails() {
        startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.fromParts("package", getPackageName(), null)));
    }
    private void refreshDevicePolicy() {
        if (composeDevice != null) refresh();
        if(devicePolicy!=null) devicePolicy.setText(t(prefs.getBoolean(Rules.SCREEN_OFF_ONLY,true)
            ? "Notifikasi dibacakan hanya saat layar mati, lewat output audio pilihanmu. Ubah di Pengaturan."
            : "Notifikasi dapat dibacakan saat layar menyala atau mati, lewat output audio pilihanmu. Ubah di Pengaturan."));
    }
    private void devicePanel(LinearLayout section) {
        LinearLayout hero=card(section,null);
        hero.setBackground(outlinedPanel(theme.ACCENT,28));
        TextView badge=label(hero,"Status pengaturan",13);
        badge.setTextColor(theme.TEXT); badge.setLetterSpacing(0.03f);
        status=label(hero,"",28);
        status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        devicePolicy=label(hero,"",15);
        refreshDevicePolicy();
        LinearLayout page=card(section,"Perangkat dan izin");
        accessRow=setting(page,"Akses notifikasi",null,BELL,this::openNotificationSettings);
        outputRow=setting(page,"Output audio",null,HEADPHONES,this::chooseOutput);
        setting(page,"Nonaktifkan output",null,HEADPHONES,this::disableOutput);
        LinearLayout details = disclosure(page,"Bantuan izin");
        label(details,"Akses dibatasi? Buka Info aplikasi dan periksa menu ⋮. Pilih Izinkan setelan terbatas hanya jika kamu mempercayai APK ini, lalu kembali ke Akses notifikasi.",15);
        button(details,"Buka info PingVox",this::openAppDetails);
    }
    private void openNotificationSettings() { startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); }
    private boolean mountComposeVoice(LinearLayout section) {
        if (!useComposePreview()) return false;
        PanelBridge.VoiceDraft draft=new PanelBridge.VoiceDraft() {
            public String text(int source,int kind) { return voiceDraft[source][kind]; }
            public void setText(int source,int kind,String value) { voiceDraft[source][kind]=value; }
            public int source() { return sourceIndex; }
            public void select(int index) { sourceIndex=index; }
            public void save(int source) { saveVoiceDraft(source); }
            public String status() { return voiceStatusText; }
            public void observe(java.util.function.Consumer<String> listener) { voiceStatusObserver=listener; }
        };
        return PanelBridge.mount("ComposeVoice",new Class<?>[]{Activity.class,LinearLayout.class,UiTheme.class,
            boolean.class,PanelBridge.VoiceDraft.class,Runnable.class},this,section,theme,darkMode,draft,(Runnable)this::chooseVoice);
    }
    private String templateText(int source,int kind) {
        EditText legacy=templates[source][kind];
        return legacy==null ? voiceDraft[source][kind] : text(legacy);
    }
    private void saveVoiceDraft(int source) {
        SharedPreferences.Editor editor=prefs.edit();
        for(int kind=0;kind<3;kind++) {
            String value=templateText(source,kind), fallback=Rules.defaultTemplate(voiceLang(),kind);
            String key=templateKey(source==1,kind);
            if(value.isBlank() || value.equals(fallback)) {
                editor.remove(key);
                voiceDraft[source][kind]=fallback;
                if(templates[source][kind]!=null) templates[source][kind].setText(fallback);
            } else editor.putString(key,value);
        }
        editor.apply();
        toast("Kalimat disimpan.");
    }
    private void voicePanel(LinearLayout section) {
        LinearLayout page=card(section,"Atur suara dan kalimat");
        setting(page,"Bahasa suara",InterfaceText.NAMES[InterfaceText.index(voiceLang())],WAVE, () ->
            new AlertDialog.Builder(this).setTitle(t("Bahasa suara"))
                .setSingleChoiceItems(InterfaceText.NAMES, InterfaceText.index(voiceLang()), (d,i)-> {
                    d.dismiss();
                    if (!voiceLang().equals(InterfaceText.CODES[i])) {
                        prefs.edit().putString("voiceLanguage",InterfaceText.CODES[i]).remove("voice").apply();
                        recreate();
                    }
                }).show());
        voiceStatus = label(page,"Menyiapkan Text-to-Speech…",16);
        setting(page,"Pilih suara",null,HEADPHONES,this::chooseVoice);
        LinearLayout sources=card(section,"Sumber notifikasi");
        LinearLayout selector=new LinearLayout(this);
        selector.setBaselineAligned(false);
        selector.setPadding(dp(4),dp(4),dp(4),dp(4));
        selector.setBackground(surface(theme.FIELD,18,theme.BORDER));
        sources.addView(selector);
        String[] names={"WhatsApp","WhatsApp Business"};
        for(int i=0;i<2;i++) {
            final int index=i;
            boolean work=i==1;
            Button control=action(names[i],()->selectSource(index));
            control.setTextSize(13); control.setPadding(dp(4),dp(6),dp(4),dp(6));
            selector.addView(control,new LinearLayout.LayoutParams(0,-2,1));
            sourceButtons[i]=control;
            LinearLayout panel=column(); sources.addView(panel); sourcePanels[i]=panel;
            String enabled=work ? "businessEnabled" : "whatsAppEnabled";
            toggle(panel,"Bacakan notifikasi",prefs.getBoolean(enabled,true))
                .setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(enabled,on).apply());
            label(panel,"Ketuk token untuk menyisipkan teks. Kosongkan kolom untuk memakai kalimat bawaan.",13);
            String[] labels={"Pesan pribadi","Pesan grup","Panggilan masuk"};
            String[][] tokens={{"{name}","{message}"},{"{name}","{message}","{group name}"},{"{name}"}};
            for(int j=0;j<3;j++) {
                EditText entry=field(panel,labels[j],voiceDraft[i][j],240);
                templates[i][j]=entry;
                tokenButtons(panel,entry,tokens[j]);
            }
            button(panel,"Simpan kalimat",()->saveVoiceDraft(index));
        }
        selectSource(sourceIndex);
    }
    private void tokenButtons(LinearLayout panel,EditText entry,String[] tokens) {
        LinearLayout row=new LinearLayout(this);
        row.setBaselineAligned(false);
        row.setPadding(0,dp(4),0,dp(8));
        for(String token:tokens) {
            Button chip=action(token,()->{
                int start=entry.getSelectionStart(),end=entry.getSelectionEnd();
                String before=text(entry);
                String inserted=Rules.insertTemplateToken(before,start,end,token);
                if(inserted.length()>240) { toast("Template maksimal 240 karakter."); return; }
                int cursor=(start<0 || end<0 ? before.length() : Math.min(start,end))+token.length();
                entry.requestFocus();
                entry.setText(inserted); entry.setSelection(cursor);
            });
            chip.setTextSize(12); chip.setMaxLines(2); chip.setMinimumWidth(dp(48));
            chip.setPadding(dp(3),dp(4),dp(3),dp(4));
            chip.setBackground(ripple(theme.FIELD,16,theme.FIELD_BORDER));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            lp.setMarginEnd(dp(4)); row.addView(chip,lp);
        }
        panel.addView(row);
    }
    private String templateKey(boolean business,int kind) {
        return kind==1 ? Rules.groupTemplateKey(business) : Rules.templateKey(business,kind==2);
    }
    private void selectSource(int index) {
        sourceIndex=index==1 ? 1 : 0;
        for(int i=0;i<2;i++) {
            boolean selected=i==sourceIndex;
            sourcePanels[i].setVisibility(selected ? android.view.View.VISIBLE : android.view.View.GONE);
            sourceButtons[i].setSelected(selected);
            sourceButtons[i].setBackground(ripple(selected ? theme.ACCENT : theme.FIELD,14,selected ? theme.BORDER : theme.FIELD));
        }
    }
    private boolean mountComposeChats(LinearLayout section) {
        if (!useComposePreview()) return false;
        try {
            Class.forName("app.pingvox.ComposeChats")
                .getMethod("mount", Activity.class, LinearLayout.class, UiTheme.class,
                    boolean.class, Runnable.class, Runnable.class)
                .invoke(null, this, section, theme, darkMode,
                    (Runnable) this::chooseChats, (Runnable) this::confirmClearChatNames);
            return true;
        } catch (ClassNotFoundException legacyBuild) {
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot mount the Compose chats panel", failure);
        }
    }
    private void chatPanel(LinearLayout section) {
        LinearLayout page=card(section,"Jangan bacakan chat");
        chatCount=label(page,"",16);
        label(page,"Daftar berisi nama dari notifikasi WhatsApp dan WhatsApp Business, bukan seluruh daftar chat.",15);
        setting(page,"Pilih chat WhatsApp",null,CHAT,this::chooseChats);
        LinearLayout privacy=card(section,"Privasi");
        label(privacy,"Isi chat tidak disimpan",15);
        setting(privacy,"Hapus riwayat nama chat",null,SHIELD,this::confirmClearChatNames);
    }
    private void confirmClearChatNames() {
        new AlertDialog.Builder(this)
            .setTitle(t("Hapus riwayat nama chat"))
            .setMessage(t("Hapus nama chat yang terdeteksi dari perangkat ini? Daftar pengecualian tetap tersimpan."))
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(t("Hapus"),(d,w)->{
                prefs.edit().remove("recentChats").apply(); toast("Riwayat nama chat dihapus.");
            }).show();
    }
    private void switchPanel(int index) {
        activePanel=index;
        for(int i=0;i<contents.length;i++) {
            boolean active=i==index;
            contents[i].setVisibility(active ? android.view.View.VISIBLE : android.view.View.GONE);
            tabButtons[i].setSelected(active);
            int color=active ? theme.TEXT : theme.MUTED;
            tabButtons[i].setTextColor(color);
            tabButtons[i].setTypeface(active ? semiboldFont : regularFont);
            tabButtons[i].setBackground(ripple(active ? theme.ACCENT : theme.CARD,20,active ? theme.FIELD_BORDER : theme.CARD));
            tabButtons[i].setCompoundDrawablesRelative(null,icon(new UiIcon.Shape[]{HEADPHONES,WAVE,CHAT,SETTINGS}[i],color),null,null);
            tabButtons[i].setCompoundDrawablePadding(dp(3));
        }
        if(pendingScroll[index]>=0) contents[index].post(() -> { if(activePanel==index && pendingScroll[index]>=0) {
            contents[index].scrollTo(0,pendingScroll[index]); pendingScroll[index]=-1;
        }});
    }
    private void showTest(Bundle state) {
        if(sheet!=null) return;
        Dialog dialog=new Dialog(this); sheet=dialog; fab.setVisibility(android.view.View.GONE);
        if (mountComposeStudio(dialog,state)) {
            openStudioDialog(dialog);
            return;
        }
        callDemo=state!=null && state.getBoolean("callDemo");
        LinearLayout shell=column(); shell.setBackground(surface(theme.CARD,28,theme.BORDER));
        shell.setPadding(dp(16),dp(8),dp(16),dp(8));
        shell.setFocusableInTouchMode(true);
        LinearLayout heading=new LinearLayout(this); heading.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout identity=column(); heading.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        label(identity,"Studio suara",23);
        label(identity,"Pratinjau manual · dapat terdengar di speaker",13);
        Button close=action("×",dialog::dismiss); close.setContentDescription(t("Tutup"));
        close.setMinWidth(dp(48)); close.setTextSize(24); close.setBackground(ripple(theme.CARD,14,theme.CARD));
        heading.addView(close,new LinearLayout.LayoutParams(-2,-2)); shell.addView(heading);
        ScrollView sc=contentScroll();
        shell.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout page=column(); sc.addView(page);
        LinearLayout modes=new LinearLayout(this); modes.setBaselineAligned(false);
        modes.setPadding(dp(4),dp(4),dp(4),dp(4)); modes.setBackground(surface(theme.BACKGROUND,20,theme.BORDER));
        page.addView(modes);
        Button messageMode=action(t("Pesan"),()->selectDemo(false));
        Button callMode=action(t("Panggilan"),()->selectDemo(true));
        for(Button mode:new Button[]{messageMode,callMode}) {
            mode.setTextSize(14); mode.setPadding(dp(6),dp(6),dp(6),dp(6));
            modes.addView(mode,new LinearLayout.LayoutParams(0,-2,1));
        }
        demoModes=new Button[]{messageMode,callMode};
        LinearLayout previewCard=card(page,null);
        previewCard.setBackground(outlinedPanel(theme.HERO_END,24));
        TextView caption=label(previewCard,"Yang akan dibacakan",13);
        caption.setTextColor(theme.TEXT); caption.setCompoundDrawablesRelative(icon(WAVE,theme.TEXT),null,null,null);
        caption.setCompoundDrawablePadding(dp(8));
        spokenDemo=label(previewCard,"",18); spokenDemo.setTextColor(theme.TEXT);
        spokenDemo.setMaxLines(5); spokenDemo.setEllipsize(android.text.TextUtils.TruncateAt.END);
        demoSource=label(previewCard,"",13);
        LinearLayout editor=disclosure(page,"Ubah contoh");
        sender=field(editor,"Nama pengirim atau penelepon","Andi",90);
        row(editor,"Pilih dari kontak",this::pickContact);
        demoMessageFields=column(); editor.addView(demoMessageFields);
        message=field(demoMessageFields,"Isi pesan contoh",sampleMessage(),360);
        row(editor,"Isi contoh bawaan",()->{ sender.setText("Andi"); message.setText(sampleMessage()); });
        businessPreview=toggle(page,"Tes WhatsApp Business",state!=null && state.getBoolean("businessPreview"));
        if(state!=null) {
            sender.setText(state.getString("testSender",text(sender)));
            message.setText(state.getString("testMessage",text(message)));
            if(state.getBoolean("demoEditor")) editor.setVisibility(android.view.View.VISIBLE);
        }
        demoEditor=editor;
        android.text.TextWatcher watcher=new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { updateDemo(); }
            public void afterTextChanged(android.text.Editable s) {}
        };
        sender.addTextChangedListener(watcher); message.addTextChangedListener(watcher);
        businessPreview.setOnCheckedChangeListener((v,on)->{ stopDemo(); updateDemo(); });
        LinearLayout controls=new LinearLayout(this); controls.setGravity(android.view.Gravity.CENTER_VERTICAL);
        controls.setPadding(0,dp(8),0,dp(4)); shell.addView(controls);
        Button play=action(t("Putar preview"),()->play(callDemo)); primary(play,PLAY);
        controls.addView(play,new LinearLayout.LayoutParams(0,-2,1));
        Button stop=action(t("Stop"),this::stopDemo); stop.setBackground(ripple(theme.CARD,16,theme.BORDER));
        LinearLayout.LayoutParams stopSize=new LinearLayout.LayoutParams(-2,-2); stopSize.setMarginStart(dp(8));
        controls.addView(stop,stopSize);
        selectDemo(callDemo);
        dialog.setContentView(shell);
        shell.requestFocus();
        openStudioDialog(dialog);
    }
    private boolean mountComposeStudio(Dialog dialog,Bundle state) {
        if (!useComposePreview()) return false;
        Bundle snapshot=new Bundle();
        if(state!=null) snapshot.putAll(state.getBundle("composeStudio") != null ? state.getBundle("composeStudio") : state);
        PanelBridge.Studio bridge=new PanelBridge.Studio() {
            public String format(boolean call,boolean business,String sender,String message) {
                return VoiceDemo.script(voiceLang(),templateText(business ? 1 : 0,call ? 2 : 0),sender,message,sampleMessage(),call);
            }
            public void save(boolean call,boolean business,boolean editor,String sender,String message) {
                snapshot.putBoolean("callDemo",call);
                snapshot.putBoolean("businessPreview",business);
                snapshot.putBoolean("demoEditor",editor);
                snapshot.putString("testSender",sender);
                snapshot.putString("testMessage",message);
            }
            public void play(String script) { playScript(script); }
            public void stop() { stopDemo(); }
            public void pickContact() { MainActivity.this.pickContact(); }
            public void contactListener(java.util.function.Consumer<String> listener) { studioContact=listener; }
        };
        boolean mounted=PanelBridge.mount("ComposeStudio",new Class<?>[]{Activity.class,Dialog.class,UiTheme.class,
            boolean.class,Bundle.class,PanelBridge.Studio.class},this,dialog,theme,darkMode,snapshot,bridge);
        if(mounted) composeStudioState=snapshot;
        return mounted;
    }
    private void openStudioDialog(Dialog dialog) {
        dialog.setTitle(t("Tes suara"));
        dialog.setOnDismissListener(d -> {
            if(!destroyed) stopDemo();
            composeStudioState=null; studioContact=null;
            sheet=null; fab.setVisibility(android.view.View.VISIBLE); fab.requestFocus();
        });
        android.view.Window w=dialog.getWindow();
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        w.setGravity(android.view.Gravity.BOTTOM);
        android.graphics.Rect available=getWindowManager().getCurrentWindowMetrics().getBounds();
        dialog.show();
        w.setLayout(Math.min(available.width(),dp(600)),Math.round(available.height()*0.82f));
    }
    private void selectDemo(boolean call) {
        if(callDemo!=call) stopDemo();
        callDemo=call;
        for(int i=0;i<demoModes.length;i++) {
            boolean selected=(i==1)==call;
            demoModes[i].setSelected(selected);
            demoModes[i].setTextColor(selected ? theme.TEXT : theme.MUTED);
            demoModes[i].setBackground(ripple(selected ? theme.ACCENT : theme.BACKGROUND,16,selected ? theme.FIELD_BORDER : theme.BACKGROUND));
        }
        demoMessageFields.setVisibility(call ? android.view.View.GONE : android.view.View.VISIBLE);
        updateDemo();
    }
    private void updateDemo() {
        spokenDemo.setText(demoScript(callDemo));
        demoSource.setText((businessPreview.isChecked() ? "WhatsApp Business" : "WhatsApp")+" · "+InterfaceText.NAMES[InterfaceText.index(voiceLang())]);
    }
    private void stopDemo() { if(preview!=null) preview.stop(); }
    private String demoScript(boolean call) {
        boolean business=businessPreview.isChecked();
        return VoiceDemo.script(voiceLang(),templateText(business ? 1 : 0,call ? 2 : 0),text(sender),text(message),sampleMessage(),call);
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("panel",activePanel);
        int[] positions=new int[contents.length];
        for(int i=0;i<positions.length;i++) positions[i]=pendingScroll[i]>=0 ? pendingScroll[i] : contents[i].getScrollY();
        state.putIntArray("positions",positions);
        for(int i=0;i<2;i++) for(int j=0;j<3;j++) state.putString("template_"+i+"_"+j,templateText(i,j));
        state.putInt("sourceIndex",sourceIndex);
        if(sheet!=null) {
            state.putBoolean("sheet",true);
            if(composeStudioState!=null) {
                state.putBundle("composeStudio",new Bundle(composeStudioState));
                return;
            }
            state.putBoolean("callDemo",callDemo);
            state.putBoolean("demoEditor",demoEditor.getVisibility()==android.view.View.VISIBLE);
            state.putBoolean("sheet",true); state.putString("testSender",text(sender)); state.putString("testMessage",text(message)); state.putBoolean("businessPreview",businessPreview.isChecked());
        }
    }
    private ScrollView contentScroll() {
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        return scroll;
    }
    private LinearLayout column() { LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); return box; }
    private LinearLayout disclosure(LinearLayout parent,String title) {
        LinearLayout box=column(); box.setVisibility(android.view.View.GONE);
        Button toggle=row(parent,title,()->box.setVisibility(box.getVisibility()==android.view.View.VISIBLE ? android.view.View.GONE : android.view.View.VISIBLE));
        toggle.setCompoundDrawablesRelative(null,null,icon(DOWN,theme.MUTED),null);
        box.addOnLayoutChangeListener((v,a,b,c,d,e,f,g,h)->toggle.setSelected(box.getVisibility()==android.view.View.VISIBLE));
        toggle.setOnClickListener(v->{boolean open=box.getVisibility()!=android.view.View.VISIBLE;box.setVisibility(open?android.view.View.VISIBLE:android.view.View.GONE);toggle.setSelected(open);});
        parent.addView(box); return box;
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private android.graphics.drawable.GradientDrawable surface(int fill,int radius,int stroke) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(fill); bg.setCornerRadius(dp(radius)); bg.setStroke(dp(1),stroke); return bg;
    }
    private android.graphics.drawable.Drawable outlinedPanel(int fill,int radius) {
        android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[]{surface(theme.SHADOW,radius,theme.SHADOW),surface(fill,radius,theme.BORDER)});
        layers.setLayerInset(0,0,dp(4),0,0);
        layers.setLayerInset(1,0,0,0,dp(4));
        return layers;
    }
    private LinearLayout card(LinearLayout root,String title) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16); c.setPadding(p,p,p,p); c.setBackground(outlinedPanel(theme.CARD,24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.topMargin = dp(12);
        root.addView(c,lp);
        if(title!=null) label(c,title,21); return c;
    }
    private void chooseChats() {
        String exclusions=Rules.normalizedChats(prefs.getString("excludedChats",""));
        String choices=Rules.normalizedChats(prefs.getString("recentChats","")+"\n"+exclusions);
        if (choices.isEmpty()) { toast("Belum ada chat. Tunggu notifikasi WhatsApp masuk."); return; }
        String[] names = choices.split("\n");
        java.util.Arrays.sort(names,String.CASE_INSENSITIVE_ORDER);
        boolean[] selected = new boolean[names.length];
        for (int i=0;i<names.length;i++) selected[i] = Rules.excluded(exclusions,names[i]);
        AlertDialog picker=new AlertDialog.Builder(this).setTitle(t("Pilih chat WhatsApp"))
            .setMultiChoiceItems(names,selected,(dialog,i,on)-> selected[i] = on)
            .setNegativeButton(android.R.string.cancel,null)
            .setNeutralButton(t("Pilih semua"),null)
            .setPositiveButton(t("Simpan daftar pengecualian"),(dialog,which)-> {
                java.util.ArrayList<String> result = new java.util.ArrayList<>();
                for (int i=0;i<names.length;i++) if (selected[i]) result.add(names[i]);
                String list = String.join("\n",result);
                prefs.edit().putString("excludedChats",list).apply(); refresh();
                toast("Daftar pengecualian disimpan.");
            }).show();
        Button all=picker.getButton(AlertDialog.BUTTON_NEUTRAL);
        Runnable update=()->all.setText(t(allSelected(selected) ? "Hapus semua pilihan" : "Pilih semua"));
        all.setOnClickListener(v->{
            boolean checked=!allSelected(selected);
            Arrays.fill(selected,checked);
            for(int i=0;i<selected.length;i++) picker.getListView().setItemChecked(i,checked);
            update.run();
        });
        picker.getListView().setOnItemClickListener((list,row,i,id)->{
            selected[i]=picker.getListView().isItemChecked(i); update.run();
        });
        update.run();
    }
    private boolean allSelected(boolean[] selected) {
        for(boolean checked:selected) if(!checked) return false;
        return true;
    }
    private String voiceLang() { return prefs.getString("voiceLanguage", "en"); }
    private String lang() { return prefs.getString("language", "en"); }
    private String t(String key) { return InterfaceText.label(lang(), key); }
    private TextView label(LinearLayout page,String text,int size) {
        TextView t = new TextView(this);
        t.setText(t(text)); t.setTextSize(size); t.setTextColor(size >= 20 ? theme.TEXT : theme.MUTED);
        t.setLineSpacing(dp(3),1f);
        t.setPadding(0,dp(4),0,dp(4));
        t.setTypeface(size >= 20 ? boldFont : regularFont);
        if(size >= 20) t.setAccessibilityHeading(true);
        page.addView(t); return t;
    }
    private EditText field(LinearLayout page,String hint,String value,int max) {
        EditText e = new EditText(this); e.setHint(t(hint)); e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        TextView fieldLabel = label(page,hint,14);
        e.setId(android.view.View.generateViewId());
        fieldLabel.setLabelFor(e.getId());
        e.setTypeface(regularFont);
        e.setTextColor(theme.TEXT); e.setHintTextColor(theme.MUTED);
        e.setMinHeight(dp(52)); e.setPadding(dp(12),dp(10),dp(12),dp(10));
        android.graphics.drawable.StateListDrawable fieldBg=new android.graphics.drawable.StateListDrawable();
        fieldBg.addState(new int[]{android.R.attr.state_focused},surface(theme.FIELD,14,theme.TEXT));
        fieldBg.addState(new int[]{},surface(theme.FIELD,14,theme.FIELD_BORDER));
        e.setBackground(fieldBg);
        e.setText(value);
        e.setSaveEnabled(false);
        page.addView(e); return e;
    }
    private static String text(EditText e) { return e.getText().toString(); }
    private void toast(String text) { Toast.makeText(this,t(text),Toast.LENGTH_LONG).show(); }
    private Switch toggle(LinearLayout page,String label,boolean checked) {
        Switch control=new Switch(this);
        control.setTypeface(regularFont);
        control.setText(t(label)); control.setTextColor(theme.TEXT); control.setTextSize(16);
        control.setMinHeight(dp(48)); control.setPadding(dp(12),dp(4),dp(12),dp(4)); control.setChecked(checked);
        control.setSwitchMinWidth(dp(44)); control.setSwitchPadding(dp(8));
        control.setThumbTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{theme.ACTION,theme.CARD}));
        control.setTrackTintList(android.content.res.ColorStateList.valueOf(theme.FIELD_BORDER));
        control.setBackground(ripple(theme.CARD,12,theme.CARD));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(8);
        page.addView(control,lp); return control;
    }
    private Button button(LinearLayout page,String label,Runnable action) {
        Button b=action(t(label),action);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(8); page.addView(b,lp);
        return b;
    }
    private Button row(LinearLayout page,String label,Runnable action) {
        Button b=setting(page,label,null,null,action);
        b.setCompoundDrawablesRelative(null,null,null,null);
        return b;
    }
    private UiIcon icon(UiIcon.Shape shape,int color) { return new UiIcon(shape,color,dp(20)); }
    private void primary(Button b,UiIcon.Shape shape) {
        b.setBackground(ripple(theme.ACTION,24,theme.ACTION)); b.setTextColor(theme.ON_ACTION);
        b.setCompoundDrawablesRelative(icon(shape,theme.ON_ACTION),null,null,null); b.setCompoundDrawablePadding(dp(8));
        b.setPadding(dp(16),dp(10),dp(16),dp(10));
    }
    private Button setting(LinearLayout page,String title,String value,UiIcon.Shape shape,Runnable action) {
        Button b=action(t(title),action);
        b.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        b.setBackground(ripple(theme.CARD,14,theme.CARD));
        b.setCompoundDrawablesRelative(shape==null ? null : icon(shape,theme.TEXT),null,icon(CHEVRON,theme.MUTED),null);
        b.setCompoundDrawablePadding(dp(12));
        settingText(b,title,value);
        page.addView(b,new LinearLayout.LayoutParams(-1,-2)); return b;
    }
    private void settingText(Button button,String title,String value) {
        String name=t(title);
        if (value==null) { button.setText(name); return; }
        android.text.SpannableString text=new android.text.SpannableString(name+"\n"+value);
        text.setSpan(new android.text.style.ForegroundColorSpan(theme.MUTED),name.length()+1,text.length(),0);
        text.setSpan(new android.text.style.RelativeSizeSpan(0.875f),name.length()+1,text.length(),0);
        button.setText(text);
    }
    private android.graphics.drawable.Drawable ripple(int fill,int radius,int stroke) {
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused},surface(fill,radius,fill==theme.ACTION ? theme.ON_ACTION : theme.TEXT));
        bg.addState(new int[]{},surface(fill,radius,stroke));
        return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf((fill==theme.ACTION ? !darkMode : darkMode) ? 0x36ffffff : 0x28000000),bg,null);
    }
    private Button action(String text,Runnable action) {
        Button b=new Button(this); b.setText(text); b.setAllCaps(false); b.setTextSize(16);
        b.setTextColor(theme.TEXT); b.setMinWidth(0); b.setMinHeight(dp(48)); b.setPadding(dp(12),dp(10),dp(12),dp(10));
        b.setTypeface(semiboldFont);
        b.setStateListAnimator(null);
        b.setBackground(ripple(theme.ACCENT,14,theme.BORDER));
        b.setOnClickListener(v -> action.run()); return b;
    }
    @Override protected void onResume() {
        super.onResume(); resumedUpdateActivity=this; refresh(); checkUpdate(false); continueUpdateConfirmation();
    }
    @Override protected void onPause() {
        if(resumedUpdateActivity==this) resumedUpdateActivity=null;
        super.onPause();
    }
    @Override protected void onStop() { if (preview != null) preview.stop(); super.onStop(); }
    @Override protected void onDestroy() { destroyed = true; if (sheet != null) sheet.dismiss(); if (preview != null) preview.shutdown(); super.onDestroy(); }
    private void refresh() {
        if (chatCount != null) {
            long count=prefs.getString("excludedChats","").lines().filter(s->!s.isBlank()).count();
            chatCount.setText(t("Chat dikecualikan") + ": " + count);
        }
        boolean access = getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,Reader.class));
        boolean output="phone".equals(prefs.getString("outputMode","bluetooth"))
            ? prefs.getBoolean("speakerConsent",false) : !prefs.getString("address","").isEmpty();
        if (composeDevice != null) composeDevice.update(access, outputLabel(), output,
            prefs.getBoolean(Rules.SCREEN_OFF_ONLY, true));
        if (status == null) return;
        status.setText(setupTitle(lang(),access,output));
        status.setTextColor(access && output ? theme.READY : theme.WARNING);
        settingText(accessRow,"Akses notifikasi",t(access ? "Diizinkan" : "Belum diizinkan"));
        settingText(outputRow,"Output audio",outputLabel());
    }
    private String outputLabel() {
        String mode=prefs.getString("outputMode","bluetooth");
        if ("phone".equals(mode)) return t("Speaker HP");
        return prefs.getString("name", t("Belum dipilih"));
    }
    private void warnSpeaker(Runnable confirm) {
        new AlertDialog.Builder(this).setTitle(t("Peringatan privasi speaker"))
            .setMessage(t("Pesan dan nama penelepon dapat terdengar oleh orang di sekitar. Gunakan perangkat pribadi jika ingin menjaga privasi."))
            .setNegativeButton(android.R.string.cancel,null).setPositiveButton(t("Saya paham, lanjutkan"),(d,w)->confirm.run()).show();
    }
    private void chooseOutput() {
        String[] labels={t("Earbuds Bluetooth"),t("Speaker HP"),t("Speaker Bluetooth")};
        new AlertDialog.Builder(this).setTitle(t("Pilih output audio")).setItems(labels,(d,i)-> {
            if(i==0) warnSpeaker(()->choose(false));
            else if(i==1) warnSpeaker(()-> {
                prefs.edit().putString("outputMode","phone").putBoolean("speakerConsent",true).remove("name").remove("address").apply();
                refresh();
            });
            else warnSpeaker(()->choose(true));
        }).show();
    }
    private void choose(boolean shared) {
        ArrayList<AudioDeviceInfo> devices = new ArrayList<>();
        for (AudioDeviceInfo dev : getSystemService(AudioManager.class).getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            if (Reader.headset(dev) && (shared || dev.getType() != AudioDeviceInfo.TYPE_BLE_SPEAKER) && !dev.getAddress().isEmpty()) devices.add(dev);
        }
        if (devices.isEmpty()) { toast("Hubungkan TWS dan aktifkan Audio media di Bluetooth, lalu coba lagi."); return; }
        String[] names = new String[devices.size()];
        for (int i=0;i<devices.size();i++) names[i] = devices.get(i).getProductName().toString();
        new AlertDialog.Builder(this).setTitle(t(shared ? "Speaker Bluetooth" : "Earbuds Bluetooth")).setItems(names,(dialog,i) -> {
            prefs.edit().putString("address", devices.get(i).getAddress()).putString("name", names[i])
                .putString("outputMode",shared ? "bluetoothSpeaker" : "bluetooth").putBoolean("speakerConsent",shared).apply();
            refresh();
        }).show();
    }
    private void pickContact() {
        try { startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI), CONTACT); }
        catch (ActivityNotFoundException e) { toast("Pemilih kontak tidak tersedia. Ketik nama secara manual."); }
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==INSTALL_PERMISSION) {
            GitHubUpdate release=permissionRelease; permissionRelease=null;
            if(release!=null && getPackageManager().canRequestPackageInstalls()) startUpdate(release);
            return;
        }
        if (sheet == null || request != CONTACT || result != RESULT_OK || data == null || data.getData() == null) return;
        try (Cursor c = getContentResolver().query(data.getData(),new String[]{ContactsContract.Contacts.DISPLAY_NAME},null,null,null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) {
                if(studioContact!=null) studioContact.accept(c.getString(0));
                else if(sender!=null) sender.setText(c.getString(0));
                return;
            }
        } catch (RuntimeException ignored) { }
        toast("Nama kontak tidak bisa dibaca. Ketik nama secara manual.");
    }
    private void setVoiceStatus(String value) {
        voiceStatusText=value;
        if(voiceStatus!=null) voiceStatus.setText(value);
        if(voiceStatusObserver!=null) voiceStatusObserver.accept(value);
    }
    private void updateVoiceLabel() {
        if (!initialized) { setVoiceStatus(t("Mesin suara Android belum siap.")); return; }
        try {
            String name = prefs.getString("voice", "");
            boolean available = Voices.select(preview,name,voiceLang());
            Voice active = available ? preview.getVoice() : null;
            setVoiceStatus(active == null ? t("Suara offline belum tersedia. Unduh di pengaturan Text-to-speech HP.")
                : t("Suara") + ": " + (name.isEmpty() || !name.equals(active.getName()) ? t("Otomatis") + " · " : "") + active.getName());
        } catch (RuntimeException e) { setVoiceStatus(t("Gagal memuat suara Android.")); }
    }
    private void chooseVoice() {
        if (!initialized) { toast("Mesin suara Android belum siap."); return; }
        List<Voice> voices;
        try { voices = Voices.list(preview,voiceLang()); }
        catch (RuntimeException e) { toast("Gagal memuat suara Android."); return; }
        if (voices.isEmpty()) { toast("Suara offline belum tersedia. Unduh di pengaturan Text-to-speech HP."); return; }
        String[] names = new String[voices.size()+1]; names[0] = t("Otomatis");
        for (int i=0;i<voices.size();i++) names[i+1] = voices.get(i).getName();
        new AlertDialog.Builder(this).setTitle(t("Pilih suara")).setItems(names, (d,i) -> {
            preview.stop();
            prefs.edit().putString("voice", i == 0 ? "" : names[i]).apply();
            updateVoiceLabel();
        }).show();
    }
    private String sampleMessage() { return InterfaceText.label(voiceLang(),"Halo, ini pesan percobaan."); }
    private void play(boolean call) { playScript(demoScript(call)); }
    private void playScript(String spoken) {
        if (spoken == null || spoken.isEmpty()) { toast("Isi teks tes dulu."); return; }
        try {
            if (!initialized || !Voices.select(preview,prefs.getString("voice",""),voiceLang())) {
                toast("Suara offline belum tersedia. Unduh di pengaturan Text-to-speech HP."); return;
            }
            preview.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            if (preview.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString()) != TextToSpeech.SUCCESS) toast("Pemutaran gagal dimulai.");
        } catch (RuntimeException e) { toast("Pemutaran gagal dimulai."); }
    }
}
