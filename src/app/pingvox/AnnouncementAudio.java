package app.pingvox;

import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Handler;

final class AnnouncementAudio {
    private final AudioManager audio;
    private final AudioAttributes attributes;
    private final Handler main;
    private AudioFocusRequest focus;

    AnnouncementAudio(AudioManager audio, AudioAttributes attributes, Handler main) {
        this.audio = audio;
        this.attributes = attributes;
        this.main = main;
    }

    void begin(String policy, Runnable onFocusLoss) {
        release();
        String mode=Rules.musicMode(policy);
        if ("unchanged".equals(mode)) return;
        try {
            if (!audio.isMusicActive()) return;
            int gain="pause".equals(mode) ? AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                : AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
            // Music and speech share STREAM_MUSIC; request focus without changing volume.
            AudioFocusRequest request = new AudioFocusRequest.Builder(gain)
                    .setAudioAttributes(attributes)
                    .setOnAudioFocusChangeListener(change -> {
                        if (focus != null && change < 0) onFocusLoss.run();
                    }, main).build();
            if (audio.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) focus = request;
        } catch (RuntimeException unavailable) { release(); }
    }

    void release() {
        if (focus != null) {
            AudioFocusRequest request = focus;
            focus = null;
            try { audio.abandonAudioFocusRequest(request); } catch (RuntimeException ignored) { }
        }
    }
}
