package app.pingvox;

import android.app.Notification;
import android.app.Person;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.telecom.TelecomManager;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

public final class Reader extends NotificationListenerService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private static final AudioAttributes MEDIA = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
    private final LinkedHashMap<String,Long> seen = new LinkedHashMap<>();
    private AudioManager audio;
    private AnnouncementAudio announcementAudio;
    private PowerManager power;
    private TextToSpeech tts;
    private boolean ready;
    private boolean alive;
    private String activeSpeech;
    private boolean audioSession;
    private final AnnouncementQueue pending = new AnnouncementQueue(12, 60_000);
    private final Runnable speechTimeout=this::stopSpeech;
    private final Runnable watchRoute=new Runnable() {
        @Override public void run() {
            if(activeSpeech==null) return;
            if(!allowed()) stopSpeech();
            // The output can change while a device stays connected, without a removal callback.
            else main.postDelayed(this,60);
        }
    };
    private SharedPreferences prefs;
    private final SharedPreferences.OnSharedPreferenceChangeListener settingsChanged = (p,k) -> {
        if ("voice".equals(k) || "voiceLanguage".equals(k) || "whatsAppEnabled".equals(k) || "businessEnabled".equals(k)) {
            stopSpeech();
            if (this.initialized && ("voice".equals(k) || "voiceLanguage".equals(k))) configureVoice();
        } else stopIfUnsafe();
    };
    private boolean initialized;
    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if(AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) stopSpeech();
            else stopIfUnsafe();
        }
    };
    private final AudioDeviceCallback routes = new AudioDeviceCallback() {
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] removed) {
            stopSpeech();
        }
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] added) { stopIfUnsafe(); }
    };
    @Override public void onCreate() {
        super.onCreate();
        alive = true;
        audio = getSystemService(AudioManager.class);
        announcementAudio=new AnnouncementAudio(audio,MEDIA,main);
        power = getSystemService(PowerManager.class);
        prefs = getSharedPreferences("prefs",0);
        prefs.registerOnSharedPreferenceChangeListener(settingsChanged);
        IntentFilter safetyEvents=new IntentFilter(Intent.ACTION_SCREEN_ON);
        safetyEvents.addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        registerReceiver(screen,safetyEvents,Context.RECEIVER_NOT_EXPORTED);
        audio.registerAudioDeviceCallback(routes,main);
        tts = new TextToSpeech(this, code -> main.post(() -> {
            android.util.Log.i("PingVox", "TTS init=" + code);
            if (!alive || code != TextToSpeech.SUCCESS || tts == null) return;
            initialized = true;
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { main.post(() -> { if(id.equals(activeSpeech)) stopIfUnsafe(); }); }
                @Override public void onDone(String id) {
                    main.post(() -> {
                        if (!id.equals(activeSpeech)) return;
                        resetUtterance();
                        playNext();
                    });
                }
                @Override public void onError(String id) { abort(id); }
                @Override public void onStop(String id,boolean interrupted) { abort(id); }
                private void abort(String id) { main.post(() -> { if(id.equals(activeSpeech)) stopSpeech(); }); }
            });
            configureVoice();
        }));
    }
    private void configureVoice() {
        try {
            ready = Voices.select(tts, prefs.getString("voice", ""), prefs.getString("voiceLanguage", "en")) && tts.setAudioAttributes(MEDIA) == TextToSpeech.SUCCESS;
        } catch (RuntimeException error) { ready = false; android.util.Log.w("PingVox", "TTS setup: " + error.getClass().getSimpleName()); }
        android.util.Log.i("PingVox", "Offline voice ready=" + ready);
    }
    @Override public void onDestroy() {
        alive = false;
        prefs.unregisterOnSharedPreferenceChangeListener(settingsChanged);
        unregisterReceiver(screen);
        audio.unregisterAudioDeviceCallback(routes);
        stopSpeech();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
    @Override public void onListenerDisconnected() { stopSpeech(); }
    static boolean headset(AudioDeviceInfo dev) {
        return dev.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || dev.getType() == AudioDeviceInfo.TYPE_BLE_HEADSET || dev.getType() == AudioDeviceInfo.TYPE_BLE_SPEAKER;
    }
    private boolean allowed() {
        String address = prefs.getString("address", "");
        String mode = prefs.getString("outputMode", "bluetooth");
        boolean screenOffOnly=prefs.getBoolean(Rules.SCREEN_OFF_ONLY,true);
        if (!Rules.announcementAllowed(screenOffOnly,power.isInteractive(),true) || (!"phone".equals(mode) && address.isEmpty())) return false;
        try {
            List<AudioDeviceInfo> output = audio.getAudioDevicesForAttributes(MEDIA);
            List<AudioDeviceInfo> connected = Arrays.asList(audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS));
            boolean matched = !output.isEmpty() && output.stream().allMatch(d -> headset(d) &&
                (address.equals(d.getAddress()) || connected.stream().anyMatch(c -> headset(c) && c.getId() == d.getId() && address.equals(c.getAddress()))));
            boolean phone = !output.isEmpty() && output.stream().allMatch(d -> d.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);
            return Rules.announcementAllowed(screenOffOnly, power.isInteractive(), Rules.outputAllowed(mode, phone, matched, prefs.getBoolean("speakerConsent", false)));
        } catch (RuntimeException ignored) { return false; }
    }
    private void resetUtterance() {
        activeSpeech=null;
        main.removeCallbacks(watchRoute);
        main.removeCallbacks(speechTimeout);
    }
    private void stopSpeech() {
        pending.clear();
        audioSession=false;
        resetUtterance();
        if(tts!=null) tts.stop();
        if(announcementAudio!=null) announcementAudio.release();
    }
    private void stopIfUnsafe() { if (activeSpeech!=null && !allowed()) stopSpeech(); }
    private boolean sourceEnabled(String pkg) {
        return Rules.sourceEnabled(pkg,prefs.getBoolean("whatsAppEnabled",true),prefs.getBoolean("businessEnabled",true));
    }
    @Override public void onListenerConnected() {
        try {
            StatusBarNotification[] active = getActiveNotifications();
            if (active != null) for (StatusBarNotification entry : active) rememberChat(entry);
        } catch (RuntimeException ignored) { }
    }
    private void rememberChat(StatusBarNotification sbn) {
        if (sbn == null) return;
        String pkg = sbn.getPackageName();
        if (!sourceEnabled(pkg)) return;
        Notification n = sbn.getNotification();
        if (n == null || n.extras == null || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0
            || Notification.CATEGORY_CALL.equals(n.category)
            || !Rules.messageNotification(Notification.CATEGORY_MESSAGE.equals(n.category), n.extras.containsKey(Notification.EXTRA_MESSAGES))) return;
        String name = Rules.chatName(str(n.extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)),str(n.extras.getCharSequence(Notification.EXTRA_TITLE)));
        if (name == null) return;
        String names = prefs.getString("recentChats", "");
        if (Rules.excluded(names,name)) return;
        String updated = Rules.toggleChat(names,name,true);
        String[] entries = updated.split("\n");
        if (entries.length > 100) updated = String.join("\n", Arrays.copyOfRange(entries,entries.length-100,entries.length));
        prefs.edit().putString("recentChats",updated).apply();
    }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || !alive) return;
        try { rememberChat(sbn); } catch (RuntimeException ignored) { }
        String pkg = sbn.getPackageName();
        boolean business = "com.whatsapp.w4b".equals(pkg);
        boolean wa = "com.whatsapp".equals(pkg) || business;
        if (wa && !sourceEnabled(pkg)) return;
        Notification n = sbn.getNotification();
        // Android group summaries repeat child notifications; announce the child only.
        if (n == null || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0 || n.extras == null) return;
        Bundle x = n.extras;
        boolean call = Rules.incoming(Notification.CATEGORY_CALL.equals(n.category),x.getInt(Notification.EXTRA_CALL_TYPE,-1),n.fullScreenIntent != null);
        if (!wa && (!call || !pkg.equals(getSystemService(TelecomManager.class).getDefaultDialerPackage()))) return;
        long now = System.currentTimeMillis();
        boolean routeAllowed = allowed();
        android.util.Log.i("PingVox", "Event: voiceReady=" + ready + " screenOn=" + power.isInteractive() + " routeAllowed=" + routeAllowed + " call=" + call);
        if (!ready || !routeAllowed || now - sbn.getPostTime() > 15000) return;
        String spoken;
        String chat=null;
        String marker = sbn.getKey();
        try {
            if (call) {
                Person person = x.getParcelable(Notification.EXTRA_CALL_PERSON, Person.class);
                spoken = Rules.localized(prefs.getString("voiceLanguage", "en"), prefs.getString(Rules.templateKey(business,true), ""), person == null ? str(x.getCharSequence(Notification.EXTRA_TITLE)) : str(person.getName()), null, true);
                marker += ":call";
            } else if (wa && Rules.messageNotification(Notification.CATEGORY_MESSAGE.equals(n.category), x.containsKey(Notification.EXTRA_MESSAGES))) {
                String group = str(x.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE));
                String title = str(x.getCharSequence(Notification.EXTRA_TITLE));
                boolean groupChat=group!=null && !group.isBlank() && x.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION,false);
                String groupTemplate=groupChat ? prefs.getString(Rules.groupTemplateKey(business),"") : "";
                if(groupChat && groupTemplate.isBlank()) groupTemplate=Rules.defaultTemplate(prefs.getString("voiceLanguage","en"),1);
                String exclusions = prefs.getString("excludedChats", "");
                chat=Rules.chatName(group,title);
                if (Rules.excluded(exclusions, chat)) return;
                android.os.Parcelable[] raw = x.getParcelableArray(Notification.EXTRA_MESSAGES);
                List<Notification.MessagingStyle.Message> messages = raw == null ? Collections.emptyList()
                    : Notification.MessagingStyle.Message.getMessagesFromBundleArray(raw);
                if (messages.isEmpty()) {
                    String lang=prefs.getString("voiceLanguage","en"), body=str(x.getCharSequence(Notification.EXTRA_TEXT));
                    spoken=groupTemplate.isBlank() ? Rules.localized(lang,prefs.getString(Rules.templateKey(business,false),""),title,body,false)
                        : Rules.localizedGroup(lang,groupTemplate,title,body,group);
                    marker += ":plain:" + n.when;
                } else {
                    Notification.MessagingStyle.Message last = messages.get(messages.size()-1);
                    if (last.getSenderPerson() == null || now - last.getTimestamp() > 30000) return;
                    String lang=prefs.getString("voiceLanguage","en"), sender=str(last.getSenderPerson().getName()), body=str(last.getText());
                    spoken=groupTemplate.isBlank() ? Rules.localized(lang,prefs.getString(Rules.templateKey(business,false),""),sender,body,false)
                        : Rules.localizedGroup(lang,groupTemplate,sender,body,group);
                    marker += ":msg:" + last.getTimestamp();
                }
            } else return;
        } catch (RuntimeException ignored) { return; }
        if (spoken == null || !allowed()) return;
        // Messaging apps can repost the same message as a notification is updated.
        Long previous = seen.get(marker);
        if (previous != null && now - previous < (call ? 30000 : 120000)) return;
        if(!pending.offer(spoken,chat,android.os.SystemClock.elapsedRealtime())) return;
        seen.put(marker,now);
        while (seen.size() > 96) seen.remove(seen.keySet().iterator().next());
        if(activeSpeech==null) playNext();
    }
    private void playNext() {
        if(!alive || !ready || !allowed()) { stopSpeech(); return; }
        AnnouncementQueue.Entry entry;
        do {
            entry=pending.poll(android.os.SystemClock.elapsedRealtime());
        } while(entry!=null && Rules.excluded(prefs.getString("excludedChats",""),entry.chat));
        if(entry==null) { stopSpeech(); return; }
        activeSpeech=UUID.randomUUID().toString();
        if(!audioSession) {
            audioSession=true;
            announcementAudio.begin(prefs.getString(Rules.MUSIC_POLICY,"unchanged"),this::stopSpeech);
        }
        if (!allowed()) { stopSpeech(); return; }
        try {
            if (tts.speak(entry.speech,TextToSpeech.QUEUE_ADD,null,activeSpeech)==TextToSpeech.SUCCESS) {
                main.post(watchRoute);
                main.postDelayed(speechTimeout,90_000);
            } else stopSpeech();
        } catch (RuntimeException ignored) {
            stopSpeech();
        }
    }
    private static String str(CharSequence text) { return text == null ? null : text.toString(); }
}
