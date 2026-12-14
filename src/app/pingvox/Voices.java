package app.pingvox;

import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class Voices {
    static List<Voice> list(TextToSpeech tts, String lang) {
        Set<Voice> voices = tts.getVoices();
        ArrayList<Voice> out = new ArrayList<>();
        if (voices != null) for (Voice v : voices) {
            if (!v.isNetworkConnectionRequired() && ("id".equals(lang) ? Rules.language(v.getLocale().getLanguage()) : lang.equals(v.getLocale().getLanguage())) &&
                (v.getFeatures() == null || !v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))) out.add(v);
        }
        out.sort(Comparator.comparing(Voice::getName));
        return out;
    }
    static boolean select(TextToSpeech tts, String name, String lang) {
        List<Voice> voices = list(tts, lang);
        if (!name.isEmpty()) for (Voice v : voices) if (name.equals(v.getName()) && tts.setVoice(v) == TextToSpeech.SUCCESS) return true;
        if (tts.setLanguage(Locale.forLanguageTag("zh".equals(lang) ? "zh-CN" : lang)) >= TextToSpeech.LANG_AVAILABLE && voices.contains(tts.getVoice())) return true;
        for (Voice v : voices) if (tts.setVoice(v) == TextToSpeech.SUCCESS) return true;
        return false;
    }
}
