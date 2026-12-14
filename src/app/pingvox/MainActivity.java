package app.pingvox;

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
import static app.pingvox.UiTheme.*;
import static app.pingvox.UiIcon.Shape.*;

public final class MainActivity extends Activity {
    private TextView status, voiceStatus, chatCount;
    private Button accessRow, outputRow;
    private final ScrollView[] contents=new ScrollView[3];
    private final LinearLayout[] sections=new LinearLayout[3];
    private final Button[] tabButtons=new Button[3];
    private int[] pendingScroll={-1,-1,-1};
    private int activePanel;
    private Button fab;
    private Dialog sheet;
    private boolean callDemo;
    private TextView spokenDemo, demoSource;
    private Button[] demoModes;
    private LinearLayout demoMessageFields, demoEditor;
    private EditText excluded;
    private LinearLayout phraseEditor, chatEditor;
    private EditText sender, message, messageTemplate, callTemplate, businessMessage, businessCall;
    private Switch businessEditor, businessPreview;
    private SharedPreferences prefs;
    private TextToSpeech preview;
    private boolean initialized, destroyed;
    private static final int CONTACT = 10;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("prefs",0);
        android.view.Window window = getWindow();
        window.setDecorFitsSystemWindows(false);
        window.getDecorView().getWindowInsetsController().setSystemBarsAppearance(0,
            android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        FrameLayout frame = new FrameLayout(this); frame.setBackgroundColor(BACKGROUND);
        LinearLayout root = column(); frame.addView(root,new FrameLayout.LayoutParams(-1,-1));
        int gutter = getResources().getConfiguration().screenWidthDp >= 600 ? 32 : 16;
        root.setPadding(dp(gutter),0,dp(gutter),0);
        LinearLayout header = column(); root.addView(header);
        buildHeader(header);
        HorizontalScrollView tabs = new HorizontalScrollView(this);
        tabs.setHorizontalScrollBarEnabled(false); tabs.setFillViewport(true);
        LinearLayout strip = new LinearLayout(this); strip.setBaselineAligned(false);
        strip.setPadding(dp(4),dp(4),dp(4),dp(4)); strip.setBackground(surface(CARD,24,BORDER));
        tabs.addView(strip,new FrameLayout.LayoutParams(-2,-2));
        root.addView(tabs,new LinearLayout.LayoutParams(-1,-2));
        FrameLayout content = new FrameLayout(this); root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        String[] names = {"Perangkat", "Suara", "Chat"};
        for (int i=0;i<names.length;i++) {
            final int index=i;
            Button tab = action(t(names[i]), () -> switchPanel(index));
            tab.setTextSize(14); tab.setPadding(dp(10),dp(6),dp(10),dp(6));
            LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(-2,-2,1);
            strip.addView(tab,tabLp); tabButtons[i]=tab;
            ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
            contents[i]=scroll; content.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
            LinearLayout section=column(); section.setPadding(0,dp(8),0,dp(104));
            scroll.addView(section); sections[i]=section;
        }
        devicePanel(sections[0]);
        voicePanel(sections[1]);
        chatPanel(sections[2]);
        for (LinearLayout panel : sections) buildFooter(panel);
        fab=action(t("Tes suara"), () -> showTest(null));
        primary(fab, PLAY); fab.setElevation(dp(6));
        FrameLayout.LayoutParams floater = new FrameLayout.LayoutParams(-2,-2,android.view.Gravity.BOTTOM | android.view.Gravity.END);
        floater.setMargins(dp(gutter),0,dp(gutter),dp(16)); frame.addView(fab,floater);
        frame.setOnApplyWindowInsetsListener((v,insets)-> {
            int mask=android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout();
            android.graphics.Insets bars=insets.getInsets(mask), keyboard=insets.getInsets(android.view.WindowInsets.Type.ime());
            frame.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,keyboard.bottom));
            fab.setVisibility(sheet == null && !insets.isVisible(android.view.WindowInsets.Type.ime()) ? android.view.View.VISIBLE : android.view.View.GONE);
            return insets;
        });
        setContentView(frame);
        if (state != null) {
            messageTemplate.setText(state.getString("messageDraft",text(messageTemplate)));
            callTemplate.setText(state.getString("callDraft",text(callTemplate)));
            businessMessage.setText(state.getString("businessMessageDraft",text(businessMessage)));
            businessCall.setText(state.getString("businessCallDraft",text(businessCall)));
            businessEditor.setChecked(state.getBoolean("businessEditor"));
            excluded.setText(state.getString("chatDraft",text(excluded)));
            phraseEditor.setVisibility(state.getBoolean("phrasesOpen") ? android.view.View.VISIBLE : android.view.View.GONE);
            chatEditor.setVisibility(state.getBoolean("chatOpen") ? android.view.View.VISIBLE : android.view.View.GONE);
            int[] positions=state.getIntArray("positions");
            if(positions!=null) pendingScroll=positions;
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
        LinearLayout brand=new LinearLayout(this); brand.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ImageView icon=new ImageView(this);
        icon.setImageResource(getApplicationInfo().icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconSize=new LinearLayout.LayoutParams(dp(44),dp(44)); iconSize.setMarginEnd(dp(12));
        brand.addView(icon,iconSize);
        LinearLayout identity=column(); brand.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        label(identity,"PingVox",26).setPadding(0,0,0,0);
        label(identity,"Notifikasi suara untuk WhatsApp",13).setPadding(0,0,0,0);
        header.addView(brand);
    }
    private void buildFooter(LinearLayout panel) {
        LinearLayout footer=column(); footer.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        footer.setPadding(dp(8),dp(12),dp(8),dp(4));
        TextView privacy=label(footer,"Isi chat tidak disimpan",14);
        privacy.setGravity(android.view.Gravity.CENTER);
        Button about=action(t("Tentang"),this::showAbout);
        about.setBackground(ripple(BACKGROUND,16,BACKGROUND));
        footer.addView(about,new LinearLayout.LayoutParams(-2,-2)); panel.addView(footer);
    }
    private void openProfile(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url))); }
        catch (ActivityNotFoundException e) { toast("Tidak ada aplikasi untuk membuka tautan."); }
    }
    private void showAbout() {
        String version="";
        try { version=getPackageManager().getPackageInfo(getPackageName(),0).versionName; }
        catch (android.content.pm.PackageManager.NameNotFoundException ignored) { }
        new AlertDialog.Builder(this).setTitle(t("Tentang PingVox"))
            .setMessage(t("Versi aplikasi") + " " + version + "\n" + t("Dikembangkan oleh") + " Kevin Moy (kevinmooy)\n\n"
                + t("Isi chat tidak disimpan") + "\n" + t("Penjelasan privasi") + "\n\n" + t("Tidak berafiliasi dengan WhatsApp atau Meta."))
            .setNeutralButton("Instagram",(d,w)->openProfile("https://www.instagram.com/kevinmooy/"))
            .setNegativeButton("GitHub",(d,w)->openProfile("https://github.com/kevinmooy"))
            .setPositiveButton(t("Tutup"),null).show();
    }
    private void devicePanel(LinearLayout section) {
        LinearLayout hero=card(section,null);
        android.graphics.drawable.GradientDrawable glow=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{HERO_START,HERO_END});
        glow.setCornerRadius(dp(28)); hero.setBackground(glow);
        TextView badge=label(hero,"Status pengaturan",13);
        badge.setTextColor(ACCENT); badge.setLetterSpacing(0.03f);
        status=label(hero,"",28);
        status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        label(hero,"Notifikasi dibacakan saat layar mati dan output audio sesuai pilihanmu.",15);
        LinearLayout page=card(section,"Perangkat dan izin");
        accessRow=setting(page,"Akses notifikasi",null,BELL,this::openNotificationSettings);
        outputRow=setting(page,"Output audio",null,HEADPHONES,this::chooseOutput);
        row(page,"Nonaktifkan output", () -> {
            prefs.edit().remove("address").remove("name").remove("outputMode").remove("speakerConsent").apply(); refresh();
        });
        LinearLayout details = disclosure(page,"Bantuan izin");
        label(details,"Akses dibatasi? Buka Info aplikasi dan periksa menu ⋮. Pilih Izinkan setelan terbatas hanya jika kamu mempercayai APK ini, lalu kembali ke Akses notifikasi.",15);
        button(details,"Buka info PingVox", () -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.fromParts("package", getPackageName(), null))));
    }
    private void openNotificationSettings() { startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)); }
    private void voicePanel(LinearLayout section) {
        LinearLayout page=card(section,"Atur suara dan kalimat");
        setting(page,"Bahasa aplikasi",InterfaceText.NAMES[InterfaceText.index(lang())],LANGUAGE, () -> new AlertDialog.Builder(this).setTitle(t("Bahasa aplikasi"))
            .setSingleChoiceItems(InterfaceText.NAMES, InterfaceText.index(lang()), (dialog,i) -> {
                dialog.dismiss();
                if (!lang().equals(InterfaceText.CODES[i])) {
                    prefs.edit().putString("language",InterfaceText.CODES[i]).apply();
                    recreate();
                }
            }).show());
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
        Switch personal = toggle(sources,"WhatsApp",prefs.getBoolean("whatsAppEnabled",true));
        personal.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean("whatsAppEnabled",on).apply());
        Switch business = toggle(sources,"WhatsApp Business",prefs.getBoolean("businessEnabled",true));
        business.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean("businessEnabled",on).apply());
        LinearLayout editor=disclosure(sources,"Edit kalimat");
        phraseEditor=editor;
        businessEditor=toggle(editor,"Edit kalimat WhatsApp Business",false);
        label(editor,"Pakai {nama} untuk nama dan {pesan} untuk isi pesan. Kosongkan untuk kalimat bawaan.",15);
        LinearLayout regular=column(), work=column(); editor.addView(regular); editor.addView(work);
        String msgHint=Rules.localized(voiceLang(),"","{name}","{message}",false);
        String callHint=Rules.localized(voiceLang(),"","{name}",null,true);
        messageTemplate=field(regular,msgHint,prefs.getString(Rules.templateKey(false,false),""),240);
        callTemplate=field(regular,callHint,prefs.getString(Rules.templateKey(false,true),""),240);
        businessMessage=field(work,msgHint,prefs.getString(Rules.templateKey(true,false),""),240);
        businessCall=field(work,callHint,prefs.getString(Rules.templateKey(true,true),""),240);
        work.setVisibility(android.view.View.GONE);
        businessEditor.setOnCheckedChangeListener((v,on)-> {
            regular.setVisibility(on ? android.view.View.GONE : android.view.View.VISIBLE);
            work.setVisibility(on ? android.view.View.VISIBLE : android.view.View.GONE);
        });
        button(editor,"Simpan kalimat", () -> {
            boolean useBusiness=businessEditor.isChecked();
            prefs.edit().putString(Rules.templateKey(useBusiness,false),text(useBusiness ? businessMessage : messageTemplate))
                .putString(Rules.templateKey(useBusiness,true),text(useBusiness ? businessCall : callTemplate)).apply();
            toast("Kalimat disimpan.");
        });
    }
    private void chatPanel(LinearLayout section) {
        LinearLayout page=card(section,"Jangan bacakan chat");
        chatCount = label(page,"",24);
        chatCount.setAccessibilityHeading(false);
        label(page,"Daftar berisi nama dari notifikasi WhatsApp dan WhatsApp Business, bukan seluruh daftar chat.",15);
        setting(page,"Pilih chat WhatsApp",null,CHAT, () -> chooseChats(excluded));
        LinearLayout manual = disclosure(page,"Edit daftar manual");
        chatEditor = manual;
        label(page,"Tulis satu nama grup atau chat per baris, sesuai nama yang tampil di notifikasi. Ini hanya membisukan suara PingVox; notifikasi WhatsApp tetap masuk.",15);
        excluded = field(manual,"Contoh: Grup Kantor",prefs.getString("excludedChats",""),8000);
        excluded.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        excluded.setMinLines(3);
        button(manual,"Simpan daftar pengecualian", () -> {
            prefs.edit().putString("excludedChats",text(excluded)).apply();
            refresh(); toast("Daftar pengecualian disimpan.");
        });
        LinearLayout privacy=card(section,"Privasi");
        label(privacy,"Isi chat tidak disimpan",15);
        setting(privacy,"Hapus riwayat nama chat",null,SHIELD, () -> {
            prefs.edit().remove("recentChats").apply();
            toast("Riwayat nama chat dihapus.");
        });
    }
    private void switchPanel(int index) {
        activePanel=index;
        for(int i=0;i<contents.length;i++) {
            boolean active=i==index;
            contents[i].setVisibility(active ? android.view.View.VISIBLE : android.view.View.GONE);
            tabButtons[i].setSelected(active);
            int color=active ? ACCENT : MUTED;
            tabButtons[i].setTextColor(color);
            tabButtons[i].setTypeface(android.graphics.Typeface.create(active ? "sans-serif-medium" : "sans-serif",0));
            tabButtons[i].setBackground(ripple(active ? SELECTED : CARD,20,active ? FIELD_BORDER : CARD));
            tabButtons[i].setCompoundDrawablesRelative(null,icon(new UiIcon.Shape[]{HEADPHONES,WAVE,CHAT}[i],color),null,null);
            tabButtons[i].setCompoundDrawablePadding(dp(3));
        }
        Button selected=tabButtons[index];
        selected.post(() -> { if(activePanel==index) selected.requestRectangleOnScreen(new android.graphics.Rect(0,0,selected.getWidth(),selected.getHeight()),true); });
        if(pendingScroll[index]>=0) contents[index].post(() -> { if(activePanel==index && pendingScroll[index]>=0) {
            contents[index].scrollTo(0,pendingScroll[index]); pendingScroll[index]=-1;
        }});
    }
    private void showTest(Bundle state) {
        if(sheet!=null) return;
        Dialog dialog=new Dialog(this); sheet=dialog; fab.setVisibility(android.view.View.GONE);
        callDemo=state!=null && state.getBoolean("callDemo");
        LinearLayout shell=column(); shell.setBackground(surface(CARD,28,BORDER));
        shell.setPadding(dp(16),dp(8),dp(16),dp(8));
        shell.setFocusableInTouchMode(true);
        LinearLayout heading=new LinearLayout(this); heading.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout identity=column(); heading.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        label(identity,"Studio suara",23);
        label(identity,"Pratinjau manual · dapat terdengar di speaker",13);
        Button close=action("×",dialog::dismiss); close.setContentDescription(t("Tutup"));
        close.setMinWidth(dp(48)); close.setTextSize(24); close.setBackground(ripple(CARD,14,CARD));
        heading.addView(close,new LinearLayout.LayoutParams(-2,-2)); shell.addView(heading);
        ScrollView sc=new ScrollView(this); sc.setFillViewport(true);
        shell.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout page=column(); sc.addView(page);
        LinearLayout modes=new LinearLayout(this); modes.setBaselineAligned(false);
        modes.setPadding(dp(4),dp(4),dp(4),dp(4)); modes.setBackground(surface(BACKGROUND,20,BORDER));
        page.addView(modes);
        Button messageMode=action(t("Pesan"),()->selectDemo(false));
        Button callMode=action(t("Panggilan"),()->selectDemo(true));
        for(Button mode:new Button[]{messageMode,callMode}) {
            mode.setTextSize(14); mode.setPadding(dp(6),dp(6),dp(6),dp(6));
            modes.addView(mode,new LinearLayout.LayoutParams(0,-2,1));
        }
        demoModes=new Button[]{messageMode,callMode};
        LinearLayout previewCard=card(page,null);
        android.graphics.drawable.GradientDrawable glow=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{HERO_START,HERO_END});
        glow.setCornerRadius(dp(24)); previewCard.setBackground(glow);
        TextView caption=label(previewCard,"Yang akan dibacakan",13);
        caption.setTextColor(ACCENT); caption.setCompoundDrawablesRelative(icon(WAVE,ACCENT),null,null,null);
        caption.setCompoundDrawablePadding(dp(8));
        spokenDemo=label(previewCard,"",18); spokenDemo.setTextColor(TEXT);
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
        Button stop=action(t("Stop"),this::stopDemo); stop.setBackground(ripple(CARD,16,BORDER));
        LinearLayout.LayoutParams stopSize=new LinearLayout.LayoutParams(-2,-2); stopSize.setMarginStart(dp(8));
        controls.addView(stop,stopSize);
        selectDemo(callDemo);
        dialog.setContentView(shell); dialog.setTitle(t("Tes suara")); shell.requestFocus();
        dialog.setOnDismissListener(d -> {
            if(!destroyed) stopDemo();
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
            demoModes[i].setTextColor(selected ? ACCENT : MUTED);
            demoModes[i].setBackground(ripple(selected ? SELECTED : BACKGROUND,16,selected ? FIELD_BORDER : BACKGROUND));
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
        return VoiceDemo.script(voiceLang(),text(business ? (call ? businessCall : businessMessage) : (call ? callTemplate : messageTemplate)),text(sender),text(message),sampleMessage(),call);
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("panel",activePanel);
        int[] positions=new int[contents.length];
        for(int i=0;i<positions.length;i++) positions[i]=pendingScroll[i]>=0 ? pendingScroll[i] : contents[i].getScrollY();
        state.putIntArray("positions",positions);
        state.putString("messageDraft",text(messageTemplate)); state.putString("callDraft",text(callTemplate));
        state.putString("businessMessageDraft",text(businessMessage)); state.putString("businessCallDraft",text(businessCall));
        state.putBoolean("businessEditor",businessEditor.isChecked());
        state.putString("chatDraft",text(excluded));
        state.putBoolean("phrasesOpen",phraseEditor.getVisibility()==android.view.View.VISIBLE);
        state.putBoolean("chatOpen",chatEditor.getVisibility()==android.view.View.VISIBLE);
        if(sheet!=null) {
            state.putBoolean("callDemo",callDemo);
            state.putBoolean("demoEditor",demoEditor.getVisibility()==android.view.View.VISIBLE);
            state.putBoolean("sheet",true); state.putString("testSender",text(sender)); state.putString("testMessage",text(message)); state.putBoolean("businessPreview",businessPreview.isChecked());
        }
    }
    private LinearLayout column() { LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); return box; }
    private LinearLayout disclosure(LinearLayout parent,String title) {
        LinearLayout box=column(); box.setVisibility(android.view.View.GONE);
        Button toggle=row(parent,title,()->box.setVisibility(box.getVisibility()==android.view.View.VISIBLE ? android.view.View.GONE : android.view.View.VISIBLE));
        toggle.setCompoundDrawablesRelative(null,null,icon(DOWN,MUTED),null);
        box.addOnLayoutChangeListener((v,a,b,c,d,e,f,g,h)->toggle.setSelected(box.getVisibility()==android.view.View.VISIBLE));
        toggle.setOnClickListener(v->{boolean open=box.getVisibility()!=android.view.View.VISIBLE;box.setVisibility(open?android.view.View.VISIBLE:android.view.View.GONE);toggle.setSelected(open);});
        parent.addView(box); return box;
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private android.graphics.drawable.GradientDrawable surface(int fill,int radius,int stroke) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(fill); bg.setCornerRadius(dp(radius)); bg.setStroke(dp(1),stroke); return bg;
    }
    private LinearLayout card(LinearLayout root,String title) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16); c.setPadding(p,p,p,p); c.setBackground(surface(CARD,24,BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.topMargin = dp(12);
        root.addView(c,lp);
        if(title!=null) label(c,title,21); return c;
    }
    private void chooseChats(EditText field) {
        java.util.LinkedHashSet<String> choices = new java.util.LinkedHashSet<>();
        for (String saved : new String[]{prefs.getString("recentChats",""),text(field)})
            for (String name : saved.split("\\R")) if (!name.isBlank() && !Rules.excluded(String.join("\n",choices),name)) choices.add(name.trim());
        if (choices.isEmpty()) { toast("Belum ada chat. Tunggu notifikasi WhatsApp masuk."); return; }
        String[] names = choices.toArray(new String[0]);
        java.util.Arrays.sort(names,String.CASE_INSENSITIVE_ORDER);
        boolean[] selected = new boolean[names.length];
        for (int i=0;i<names.length;i++) selected[i] = Rules.excluded(text(field),names[i]);
        new AlertDialog.Builder(this).setTitle(t("Pilih chat WhatsApp"))
            .setMultiChoiceItems(names,selected,(dialog,i,on)-> selected[i] = on)
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(t("Simpan daftar pengecualian"),(dialog,which)-> {
                java.util.ArrayList<String> result = new java.util.ArrayList<>();
                for (int i=0;i<names.length;i++) if (selected[i]) result.add(names[i]);
                String list = String.join("\n",result);
                field.setText(list); prefs.edit().putString("excludedChats",list).apply(); refresh();
                toast("Daftar pengecualian disimpan.");
            }).show();
    }
    private String voiceLang() { return prefs.getString("voiceLanguage", "en"); }
    private String lang() { return prefs.getString("language", "en"); }
    private String t(String key) { return InterfaceText.label(lang(), key); }
    private TextView label(LinearLayout page,String text,int size) {
        TextView t = new TextView(this);
        t.setText(t(text)); t.setTextSize(size); t.setTextColor(size >= 20 ? TEXT : MUTED);
        t.setLineSpacing(dp(3),1f);
        t.setPadding(0,dp(4),0,dp(4));
        if(size >= 20) { t.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD); t.setAccessibilityHeading(true); }
        page.addView(t); return t;
    }
    private EditText field(LinearLayout page,String hint,String value,int max) {
        EditText e = new EditText(this); e.setHint(t(hint)); e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        TextView fieldLabel = label(page,hint,14);
        e.setId(android.view.View.generateViewId());
        fieldLabel.setLabelFor(e.getId());
        e.setTextColor(TEXT); e.setHintTextColor(MUTED);
        e.setMinHeight(dp(52)); e.setPadding(dp(12),dp(10),dp(12),dp(10));
        android.graphics.drawable.StateListDrawable fieldBg=new android.graphics.drawable.StateListDrawable();
        fieldBg.addState(new int[]{android.R.attr.state_focused},surface(FIELD,14,ACCENT));
        fieldBg.addState(new int[]{},surface(FIELD,14,FIELD_BORDER));
        e.setBackground(fieldBg);
        e.setText(value);
        e.setSaveEnabled(false);
        page.addView(e); return e;
    }
    private static String text(EditText e) { return e.getText().toString(); }
    private void toast(String text) { Toast.makeText(this,t(text),Toast.LENGTH_LONG).show(); }
    private Switch toggle(LinearLayout page,String label,boolean checked) {
        Switch control=new Switch(this);
        control.setText(t(label)); control.setTextColor(TEXT); control.setTextSize(16);
        control.setMinHeight(dp(48)); control.setPadding(dp(12),dp(4),dp(12),dp(4)); control.setChecked(checked);
        control.setSwitchMinWidth(dp(44)); control.setSwitchPadding(dp(8));
        control.setThumbTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{ACCENT,MUTED}));
        control.setTrackTintList(android.content.res.ColorStateList.valueOf(FIELD_BORDER));
        control.setBackground(ripple(CARD,12,CARD));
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
        b.setBackground(ripple(ACCENT,20,ACCENT)); b.setTextColor(INK);
        b.setCompoundDrawablesRelative(icon(shape,INK),null,null,null); b.setCompoundDrawablePadding(dp(8));
        b.setPadding(dp(16),dp(10),dp(16),dp(10));
    }
    private Button setting(LinearLayout page,String title,String value,UiIcon.Shape shape,Runnable action) {
        Button b=action(t(title),action);
        b.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        b.setBackground(ripple(CARD,14,CARD));
        b.setCompoundDrawablesRelative(shape==null ? null : icon(shape,ACCENT),null,icon(CHEVRON,MUTED),null);
        b.setCompoundDrawablePadding(dp(12));
        settingText(b,title,value);
        page.addView(b,new LinearLayout.LayoutParams(-1,-2)); return b;
    }
    private void settingText(Button button,String title,String value) {
        String name=t(title);
        if (value==null) { button.setText(name); return; }
        android.text.SpannableString text=new android.text.SpannableString(name+"\n"+value);
        text.setSpan(new android.text.style.ForegroundColorSpan(MUTED),name.length()+1,text.length(),0);
        text.setSpan(new android.text.style.RelativeSizeSpan(0.875f),name.length()+1,text.length(),0);
        button.setText(text);
    }
    private android.graphics.drawable.Drawable ripple(int fill,int radius,int stroke) {
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused},surface(fill,radius,TEXT));
        bg.addState(new int[]{},surface(fill,radius,stroke));
        return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x45ffffff),bg,null);
    }
    private Button action(String text,Runnable action) {
        Button b=new Button(this); b.setText(text); b.setAllCaps(false); b.setTextSize(16);
        b.setTextColor(TEXT); b.setMinWidth(0); b.setMinHeight(dp(48)); b.setPadding(dp(12),dp(10),dp(12),dp(10));
        b.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
        b.setStateListAnimator(null);
        b.setBackground(ripple(SELECTED,14,BORDER));
        b.setOnClickListener(v -> action.run()); return b;
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override protected void onStop() { if (preview != null) preview.stop(); super.onStop(); }
    @Override protected void onDestroy() { destroyed = true; if (sheet != null) sheet.dismiss(); if (preview != null) preview.shutdown(); super.onDestroy(); }
    private void refresh() {
        if (status == null) return;
        if (chatCount != null) {
            long count=prefs.getString("excludedChats","").lines().filter(s->!s.isBlank()).count();
            chatCount.setText(t("Chat dikecualikan") + ": " + count);
        }
        boolean access = getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,Reader.class));
        boolean output="phone".equals(prefs.getString("outputMode","bluetooth"))
            ? prefs.getBoolean("speakerConsent",false) : !prefs.getString("address","").isEmpty();
        status.setText(setupTitle(lang(),access,output));
        status.setTextColor(access && output ? READY : WARNING);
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
        if (sheet == null || request != CONTACT || result != RESULT_OK || data == null || data.getData() == null) return;
        try (Cursor c = getContentResolver().query(data.getData(),new String[]{ContactsContract.Contacts.DISPLAY_NAME},null,null,null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) { sender.setText(c.getString(0)); return; }
        } catch (RuntimeException ignored) { }
        toast("Nama kontak tidak bisa dibaca. Ketik nama secara manual.");
    }
    private void updateVoiceLabel() {
        if (!initialized) { voiceStatus.setText(t("Mesin suara Android belum siap.")); return; }
        try {
            String name = prefs.getString("voice", "");
            boolean available = Voices.select(preview,name,voiceLang());
            Voice active = available ? preview.getVoice() : null;
            voiceStatus.setText(active == null ? t("Suara offline belum tersedia. Unduh di pengaturan Text-to-speech HP.")
                : t("Suara") + ": " + (name.isEmpty() || !name.equals(active.getName()) ? t("Otomatis") + " · " : "") + active.getName());
        } catch (RuntimeException e) { voiceStatus.setText(t("Gagal memuat suara Android.")); }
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
    private void play(boolean call) {
        String spoken = demoScript(call);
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
