package com.noillicedert.bus_unofficial_client.trip;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Озвучка объявлений.
 *
 * Используется штатный синтезатор речи Android с аудиопотоком доступности
 * (USAGE_ASSISTANCE_ACCESSIBILITY) — так же говорит и TalkBack. Поэтому
 * объявления слышны и при погашенном экране, и когда приложение свёрнуто,
 * а громкость регулируется вместе с речью TalkBack.
 *
 * Пока синтезатор инициализируется, короткие объявления придерживаются
 * в очереди и произносятся после готовности.
 */
public final class WamTripSpeech implements TextToSpeech.OnInitListener {

    private static final String TAG = "WamTripSpeech";
    private static final int MAX_PENDING = 3;

    private final Object lock = new Object();
    private final ArrayDeque<String> pending = new ArrayDeque<>();

    private TextToSpeech tts;
    private int initStatus = Integer.MIN_VALUE;
    private boolean ready;
    private boolean failed;
    private boolean languageMissing;
    private float rate = 1.0f;
    private int utteranceCounter;
    private final String engineName;

    public WamTripSpeech(Context context, float rate) {
        this(context, rate, "");
    }

    /**
     * @param engine имя пакета TTS-движка; пустая строка — системный по умолчанию.
     */
    public WamTripSpeech(Context context, float rate, String engine) {
        this.rate = rate;
        this.engineName = engine == null ? "" : engine;
        try {
            Context appContext = context.getApplicationContext();
            if (this.engineName.isEmpty()) {
                this.tts = new TextToSpeech(appContext, this);
            } else {
                this.tts = new TextToSpeech(appContext, this, this.engineName);
            }
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось создать синтезатор речи " + engineName, error);
            this.failed = true;
        }
    }

    @Override
    public void onInit(int status) {
        initStatus = status;
        if (tts != null) {
            configure(status);
        }
    }

    private void configure(int status) {
        synchronized (lock) {
            configureLocked(status);
        }
    }

    private void configureLocked(int status) {
        if (ready || failed) {
            return;
        }
        if (status != TextToSpeech.SUCCESS) {
            failed = true;
            Log.w(TAG, "Синтезатор речи не инициализировался: " + status);
            return;
        }
        try {
            int result = tts.setLanguage(new Locale("ru", "RU"));
            languageMissing = result == TextToSpeech.LANG_MISSING_DATA
                    || result == TextToSpeech.LANG_NOT_SUPPORTED;
            if (languageMissing) {
                Log.w(TAG, "Русский язык не поддерживается синтезатором "
                        + (engineName.isEmpty() ? "(системный)" : engineName)
                        + ", говорю голосом по умолчанию");
            }
            if (Build.VERSION.SDK_INT >= 21) {
                tts.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build());
            }
            tts.setSpeechRate(rate);
            tts.setPitch(1.0f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String utteranceId) {
                }

                @Override
                public void onDone(String utteranceId) {
                }

                @Override
                public void onError(String utteranceId) {
                    Log.w(TAG, "Ошибка озвучки: " + utteranceId);
                }

                @Override
                public void onError(String utteranceId, int errorCode) {
                    Log.w(TAG, "Ошибка озвучки: " + utteranceId + " (" + errorCode + ")");
                }
            });
        } catch (Throwable error) {
            failed = true;
            Log.e(TAG, "Не удалось настроить синтезатор речи", error);
            return;
        }
        ready = true;
        int spoken = 0;
        while (!pending.isEmpty() && spoken < MAX_PENDING) {
            speakNow(pending.poll());
            spoken++;
        }
        pending.clear();
    }

    /** Произнести объявление. Безопасно вызывать из любого потока. */
    public void speak(String text) {
        if (text == null) {
            return;
        }
        String message = text.trim();
        if (message.isEmpty()) {
            return;
        }
        synchronized (lock) {
            if (failed) {
                return;
            }
            if (!ready) {
                ensureConfigured();
                if (!ready) {
                    if (pending.size() >= MAX_PENDING) {
                        pending.poll();
                    }
                    pending.add(message);
                    return;
                }
            }
            speakNow(message);
        }
    }

    /** Мгновенно замолчать и очистить очередь. */
    public void stop() {
        synchronized (lock) {
            pending.clear();
            if (tts != null) {
                try {
                    tts.stop();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public void setRate(float rate) {
        synchronized (lock) {
            this.rate = rate;
            if (ready && tts != null) {
                try {
                    tts.setSpeechRate(rate);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public void shutdown() {
        synchronized (lock) {
            pending.clear();
            ready = false;
            if (tts != null) {
                try {
                    tts.stop();
                    tts.shutdown();
                } catch (Throwable ignored) {
                }
                tts = null;
            }
        }
    }

    public boolean isFailed() {
        return failed;
    }

    /** Выбранный синтезатор не умеет говорить по-русски. */
    public boolean isLanguageMissing() {
        return languageMissing;
    }

    private void ensureConfigured() {
        if (ready || failed || tts == null || initStatus == Integer.MIN_VALUE) {
            return;
        }
        configure(initStatus);
    }

    private void speakNow(String text) {
        if (tts == null) {
            return;
        }
        try {
            utteranceCounter++;
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "wam-trip-" + utteranceCounter);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось произнести объявление", error);
        }
    }
}
