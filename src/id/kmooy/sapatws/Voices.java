package id.kmooy.sapatws;

import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.*;

final class Voices {
    static List<Voice> list(TextToSpeech tts) {
        Set<Voice> voices = tts.getVoices();
        ArrayList<Voice> out = new ArrayList<>();
        if (voices != null) for (Voice v : voices) {
            if (!v.isNetworkConnectionRequired() && Rules.language(v.getLocale().getLanguage()) &&
                (v.getFeatures() == null || !v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))) out.add(v);
        }
        out.sort(Comparator.comparing(Voice::getName));
        return out;
    }
    static boolean select(TextToSpeech tts, String name) {
        List<Voice> voices = list(tts);
        if (!name.isEmpty()) for (Voice v : voices) if (name.equals(v.getName()) && tts.setVoice(v) == TextToSpeech.SUCCESS) return true;
        if (tts.setLanguage(Locale.forLanguageTag("id-ID")) >= TextToSpeech.LANG_AVAILABLE && voices.contains(tts.getVoice())) return true;
        for (Voice v : voices) if (tts.setVoice(v) == TextToSpeech.SUCCESS) return true;
        return false;
    }
}
