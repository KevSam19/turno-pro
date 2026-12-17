package com.kevsam19.turnopro;

import android.speech.tts.TextToSpeech;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.Locale;

@CapacitorPlugin(name = "EnfermiaTTS")
public class EnfermiaTTSPlugin extends Plugin {

    private TextToSpeech tts;
    private boolean ready = false;
    private String pending = null;

    @Override
    public void load() {
        tts = new TextToSpeech(getContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("es", "MX"));
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(new Locale("es"));
                }
                tts.setSpeechRate(0.98f);
                ready = true;
                if (pending != null) {
                    speakText(pending);
                    pending = null;
                }
            }
        });
    }

    private void speakText(String text) {
        // Android limita cada utterance; se parte en frases.
        String[] parts = text.split("(?<=[.!?])\\s+");
        boolean first = true;
        for (String part : parts) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            while (p.length() > 3500) {
                tts.speak(p.substring(0, 3500), first ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "enf" + System.nanoTime());
                first = false;
                p = p.substring(3500);
            }
            tts.speak(p, first ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "enf" + System.nanoTime());
            first = false;
        }
    }

    @PluginMethod
    public void speak(PluginCall call) {
        String text = call.getString("text", "");
        if (tts == null) load();
        if (!ready) {
            pending = text;
        } else {
            speakText(text);
        }
        call.resolve(new JSObject());
    }

    @PluginMethod
    public void stop(PluginCall call) {
        pending = null;
        if (tts != null) tts.stop();
        call.resolve(new JSObject());
    }

    @Override
    protected void handleOnDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.handleOnDestroy();
    }
}
