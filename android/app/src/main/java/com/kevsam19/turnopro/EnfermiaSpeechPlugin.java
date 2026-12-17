package com.kevsam19.turnopro;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import java.util.ArrayList;

/**
 * Reconocimiento de voz nativo (dictado) para Enfermia.
 *
 * Nota: SpeechRecognizer usa el servicio de reconocimiento del celular.
 * En muchos Android ese servicio es el de Google y puede requerir internet;
 * solo funciona sin conexión si el paquete de idioma es-MX está descargado
 * para uso sin conexión en los ajustes del servicio de voz.
 */
@CapacitorPlugin(
    name = "EnfermiaSpeech",
    permissions = @Permission(strings = { Manifest.permission.RECORD_AUDIO }, alias = "microphone")
)
public class EnfermiaSpeechPlugin extends Plugin {

    private SpeechRecognizer recognizer;
    private PluginCall pendingCall;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @PluginMethod
    public void requestPermission(PluginCall call) {
        if (getPermissionState("microphone") == PermissionState.GRANTED) {
            JSObject ret = new JSObject();
            ret.put("granted", true);
            call.resolve(ret);
        } else {
            requestPermissionForAlias("microphone", call, "requestPermissionCallback");
        }
    }

    @PermissionCallback
    private void requestPermissionCallback(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("granted", getPermissionState("microphone") == PermissionState.GRANTED);
        call.resolve(ret);
    }

    @PluginMethod
    public void start(PluginCall call) {
        if (pendingCall != null) {
            call.reject("Ya hay una escucha en curso.", "ALREADY_LISTENING");
            return;
        }
        if (getPermissionState("microphone") != PermissionState.GRANTED) {
            requestPermissionForAlias("microphone", call, "startPermissionCallback");
            return;
        }
        beginListening(call);
    }

    @PermissionCallback
    private void startPermissionCallback(PluginCall call) {
        if (getPermissionState("microphone") == PermissionState.GRANTED) {
            beginListening(call);
        } else {
            call.reject(
                "Falta el permiso de micrófono. Actívalo en Ajustes > Aplicaciones > Enfermia > Permisos.",
                "PERMISSION_DENIED"
            );
        }
    }

    private void beginListening(PluginCall call) {
        if (getActivity() == null) {
            call.reject("La app no está lista para escuchar.", "NOT_READY");
            return;
        }
        // SpeechRecognizer debe crearse y usarse en el hilo principal.
        getActivity().runOnUiThread(() -> {
            if (pendingCall != null) {
                call.reject("Ya hay una escucha en curso.", "ALREADY_LISTENING");
                return;
            }
            if (!SpeechRecognizer.isRecognitionAvailable(getContext())) {
                call.reject("Este celular no tiene reconocimiento de voz disponible.", "RECOGNIZER_UNAVAILABLE");
                return;
            }

            destroyRecognizer();
            recognizer = SpeechRecognizer.createSpeechRecognizer(getContext());
            recognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {}

                @Override
                public void onBeginningOfSpeech() {}

                @Override
                public void onRmsChanged(float rmsdB) {}

                @Override
                public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {}

                @Override
                public void onError(int error) {
                    rejectPending(errorMessage(error), errorCode(error));
                }

                @Override
                public void onResults(Bundle results) {
                    String text = firstResult(results);
                    JSObject ret = new JSObject();
                    ret.put("text", text);
                    resolvePending(ret);
                }

                @Override
                public void onPartialResults(Bundle partialResults) {
                    String text = firstResult(partialResults);
                    if (!text.isEmpty()) {
                        JSObject ret = new JSObject();
                        ret.put("text", text);
                        notifyListeners("partialResult", ret);
                    }
                }

                @Override
                public void onEvent(int eventType, Bundle params) {}
            });

            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX");
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX");
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getContext().getPackageName());

            pendingCall = call;
            bridge.saveCall(call);
            try {
                recognizer.startListening(intent);
            } catch (Exception e) {
                rejectPending("No se pudo iniciar el micrófono. Inténtalo otra vez.", "START_FAILED");
            }
        });
    }

    @PluginMethod
    public void stop(PluginCall call) {
        if (getActivity() == null) {
            call.resolve(new JSObject());
            return;
        }
        getActivity().runOnUiThread(() -> {
            if (recognizer != null && pendingCall != null) {
                // stopListening pide el resultado final: la promesa de start()
                // se resuelve (o rechaza) en onResults/onError.
                PluginCall waiting = pendingCall;
                try {
                    recognizer.stopListening();
                } catch (Exception e) {
                    rejectPending("Se canceló la escucha.", "CANCELLED");
                }
                // Respaldo por si el servicio nunca contesta tras detener.
                mainHandler.postDelayed(() -> {
                    if (pendingCall == waiting) {
                        rejectPending("No se escuchó nada. Toca el micrófono y habla.", "SPEECH_TIMEOUT");
                    }
                }, 3000);
            } else {
                destroyRecognizer();
            }
            call.resolve(new JSObject());
        });
    }

    private String firstResult(Bundle results) {
        if (results == null) return "";
        ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (matches == null || matches.isEmpty() || matches.get(0) == null) return "";
        return matches.get(0).trim();
    }

    // Los callbacks del recognizer llegan en el hilo principal.
    private void resolvePending(JSObject ret) {
        PluginCall call = pendingCall;
        pendingCall = null;
        destroyRecognizer();
        if (call != null) {
            bridge.releaseCall(call);
            call.resolve(ret);
        }
    }

    private void rejectPending(String message, String code) {
        PluginCall call = pendingCall;
        pendingCall = null;
        destroyRecognizer();
        if (call != null) {
            bridge.releaseCall(call);
            call.reject(message, code);
        }
    }

    private void destroyRecognizer() {
        if (recognizer != null) {
            try {
                recognizer.cancel();
            } catch (Exception ignored) {}
            try {
                recognizer.destroy();
            } catch (Exception ignored) {}
            recognizer = null;
        }
    }

    private String errorCode(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "AUDIO";
            case SpeechRecognizer.ERROR_CLIENT:
                return "CANCELLED";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "PERMISSION_DENIED";
            case SpeechRecognizer.ERROR_NETWORK:
                return "NETWORK";
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "NETWORK_TIMEOUT";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "NO_MATCH";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "RECOGNIZER_BUSY";
            case SpeechRecognizer.ERROR_SERVER:
                return "SERVER";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "SPEECH_TIMEOUT";
            default:
                return "UNKNOWN";
        }
    }

    private String errorMessage(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "Hubo un problema con el micrófono.";
            case SpeechRecognizer.ERROR_CLIENT:
                return "Se canceló la escucha.";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "Falta el permiso de micrófono. Actívalo en Ajustes > Aplicaciones > Enfermia > Permisos.";
            case SpeechRecognizer.ERROR_NETWORK:
                return "Sin conexión: el reconocimiento de voz necesita internet en este celular.";
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "La red tardó demasiado. Revisa tu conexión e inténtalo otra vez.";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "No se entendió lo que dijiste. Inténtalo otra vez, cerca del micrófono.";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "El reconocimiento de voz está ocupado. Espera un momento e inténtalo otra vez.";
            case SpeechRecognizer.ERROR_SERVER:
                return "El servicio de voz falló. Inténtalo otra vez.";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "No se escuchó nada. Toca el micrófono y habla.";
            default:
                return "Error de reconocimiento de voz (" + error + "). Inténtalo otra vez.";
        }
    }

    @Override
    protected void handleOnDestroy() {
        // handleOnDestroy llega en el hilo principal (onDestroy de la actividad).
        PluginCall call = pendingCall;
        pendingCall = null;
        destroyRecognizer();
        if (call != null) {
            bridge.releaseCall(call);
            call.reject("Se canceló la escucha.", "CANCELLED");
        }
        super.handleOnDestroy();
    }
}
