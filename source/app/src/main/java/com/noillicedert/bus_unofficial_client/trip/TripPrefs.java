package com.noillicedert.bus_unofficial_client.trip;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 * Настройки объявления остановок.
 *
 * Хранятся в общих настройках приложения, поэтому доступны и экрану,
 * и службе, которая работает с погашенным экраном.
 */
public final class TripPrefs {

    /**
     * Дистанции приближения, между которыми выбирает пассажир.
     *
     * Обычный промежуток между остановками в городской базе — примерно
     * 250–400 метров. Прежние 400 метров оказывались больше этого промежутка:
     * предупреждение о следующей остановке звучало, когда предыдущая ещё не
     * осталась позади. Верхние значения теперь не больше 200 метров; для
     * близко стоящих остановок TripEngine дополнительно уменьшает порог.
     */
    public static final int[] APPROACH_VALUES = {100, 150, 200};
    private static final int DEFAULT_APPROACH = 150;

    /** Варианты скорости речи. */
    public static final float[] SPEECH_RATES = {0.8f, 1.0f, 1.2f, 1.5f};

    private static final String KEY_APPROACH = "wam_trip_approach";
    private static final String KEY_ANNOUNCE_DISTANCE = "wam_trip_announce_distance";
    private static final String KEY_ANNOUNCE_PASSED = "wam_trip_announce_passed";
    private static final String KEY_VIBRATE = "wam_trip_vibrate";
    private static final String KEY_ONLY_FAVORITES = "wam_trip_only_favorites";
    private static final String KEY_SPEECH_RATE = "wam_trip_speech_rate";
    private static final String KEY_TTS_ENGINE = "wam_trip_tts_engine";
    private static final String KEY_ACTIVE = "wam_trip_active";

    private TripPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static int approachMeters(Context context) {
        int value = DEFAULT_APPROACH;
        try {
            value = prefs(context).getInt(KEY_APPROACH, DEFAULT_APPROACH);
        } catch (Throwable ignored) {
        }
        for (int allowed : APPROACH_VALUES) {
            if (allowed == value) {
                return value;
            }
        }
        return DEFAULT_APPROACH;
    }

    public static void setApproachMeters(Context context, int meters) {
        try {
            prefs(context).edit().putInt(KEY_APPROACH, meters).apply();
        } catch (Throwable ignored) {
        }
    }

    /** Озвучивать ли расстояние («через 250 метров остановка …»). */
    public static boolean announceDistance(Context context) {
        try {
            return prefs(context).getBoolean(KEY_ANNOUNCE_DISTANCE, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setAnnounceDistance(Context context, boolean value) {
        try {
            prefs(context).edit().putBoolean(KEY_ANNOUNCE_DISTANCE, value).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean announcePassed(Context context) {
        try {
            return prefs(context).getBoolean(KEY_ANNOUNCE_PASSED, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setAnnouncePassed(Context context, boolean value) {
        try {
            prefs(context).edit().putBoolean(KEY_ANNOUNCE_PASSED, value).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean vibrate(Context context) {
        try {
            return prefs(context).getBoolean(KEY_VIBRATE, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setVibrate(Context context, boolean value) {
        try {
            prefs(context).edit().putBoolean(KEY_VIBRATE, value).apply();
        } catch (Throwable ignored) {
        }
    }

    /** Объявлять только избранные остановки, а не все подряд. */
    public static boolean onlyFavorites(Context context) {
        try {
            return prefs(context).getBoolean(KEY_ONLY_FAVORITES, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setOnlyFavorites(Context context, boolean value) {
        try {
            prefs(context).edit().putBoolean(KEY_ONLY_FAVORITES, value).apply();
        } catch (Throwable ignored) {
        }
    }

    public static float speechRate(Context context) {
        float value = 1.0f;
        try {
            value = prefs(context).getFloat(KEY_SPEECH_RATE, 1.0f);
        } catch (Throwable ignored) {
        }
        if (value < 0.5f) {
            return 0.5f;
        }
        return value > 2.0f ? 2.0f : value;
    }

    public static void setSpeechRate(Context context, float rate) {
        try {
            prefs(context).edit().putFloat(KEY_SPEECH_RATE, rate).apply();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Выбранный синтезатор речи: имя пакета установленного TTS-движка.
     * Пустая строка — системный синтезатор по умолчанию.
     */
    public static String ttsEngine(Context context) {
        try {
            String value = prefs(context).getString(KEY_TTS_ENGINE, "");
            return value == null ? "" : value;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void setTtsEngine(Context context, String engine) {
        try {
            prefs(context).edit().putString(KEY_TTS_ENGINE, engine == null ? "" : engine).apply();
        } catch (Throwable ignored) {
        }
    }

    /** Поездка была запущена (переживает перезапуск процесса для подсказки на экране). */
    public static boolean isActive(Context context) {
        try {
            return prefs(context).getBoolean(KEY_ACTIVE, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setActive(Context context, boolean active) {
        try {
            prefs(context).edit().putBoolean(KEY_ACTIVE, active).apply();
        } catch (Throwable ignored) {
        }
    }
}
