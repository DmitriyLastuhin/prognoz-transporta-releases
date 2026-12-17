package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.speech.tts.TextToSpeech;

import com.noillicedert.bus_unofficial_client.trip.TripPrefs;
import com.noillicedert.bus_unofficial_client.trip.TripService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Общие настройки синтезатора речи для всех объявлений приложения. */
public final class WamSpeech {
    /**
     * На Android 15 и новее Samsung TTS принимает запросы только от приложений
     * Samsung. Для нашего пакета движок отвечает «not allowed to bind to private
     * engine», поэтому не показываем его как рабочий вариант.
     */
    private static final String SAMSUNG_TTS_PACKAGE = "com.samsung.SMT";
    private static final int SAMSUNG_TTS_RESTRICTED_FROM_SDK = 35;

    private WamSpeech() {
    }

    public static final class EngineEntry {
        public final String packageName;
        public final String label;

        EngineEntry(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }

    private static List<ResolveInfo> queryTtsServices(Context context) {
        try {
            Intent intent = new Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE);
            List<ResolveInfo> services = context.getPackageManager()
                    .queryIntentServices(intent, 0);
            return services == null ? Collections.<ResolveInfo>emptyList() : services;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    /** Samsung TTS закрыт для сторонних приложений на Android 15 и новее. */
    public static boolean isEngineRestricted(String engine) {
        return SAMSUNG_TTS_PACKAGE.equals(engine)
                && Build.VERSION.SDK_INT >= SAMSUNG_TTS_RESTRICTED_FROM_SDK;
    }

    public static ArrayList<EngineEntry> listEngines(Context context) {
        ArrayList<EngineEntry> result = new ArrayList<>();
        ArrayList<String> seen = new ArrayList<>();
        List<ResolveInfo> services = queryTtsServices(context);
        for (int i = 0; i < services.size(); i++) {
            ResolveInfo resolveInfo = services.get(i);
            ServiceInfo service = resolveInfo == null ? null : resolveInfo.serviceInfo;
            if (service == null || service.packageName == null
                    || seen.contains(service.packageName)
                    || isEngineRestricted(service.packageName)) {
                continue;
            }
            seen.add(service.packageName);
            String label = service.packageName;
            try {
                CharSequence appLabel = service.applicationInfo == null ? null
                        : service.applicationInfo.loadLabel(context.getPackageManager());
                if (appLabel != null && appLabel.length() > 0) {
                    label = appLabel.toString();
                }
            } catch (Throwable ignored) {
            }
            result.add(new EngineEntry(service.packageName, label));
        }
        Collections.sort(result, (first, second) ->
                first.label.compareToIgnoreCase(second.label));
        return result;
    }

    /**
     * Выбранный движок, пригодный для этого приложения. Если сохранён
     * недоступный Samsung TTS или движок удалён, возвращаем системный
     * синтезатор по умолчанию и очищаем устаревший выбор.
     */
    public static String selectedEngine(Context context) {
        String engine = TripPrefs.ttsEngine(context);
        if (engine.isEmpty()) {
            return "";
        }
        if (!isEngineRestricted(engine)) {
            ArrayList<EngineEntry> engines = listEngines(context);
            for (int i = 0; i < engines.size(); i++) {
                if (engine.equals(engines.get(i).packageName)) {
                    return engine;
                }
            }
        }
        TripPrefs.setTtsEngine(context, "");
        return "";
    }

    public static String engineLabel(Context context, String engine) {
        if (engine == null || engine.isEmpty()) {
            return "Системный (по умолчанию)";
        }
        ArrayList<EngineEntry> engines = listEngines(context);
        for (int i = 0; i < engines.size(); i++) {
            if (engine.equals(engines.get(i).packageName)) {
                return engines.get(i).label;
            }
        }
        return engine;
    }

    public static String rateLabel(float rate) {
        if (rate < 0.95f) {
            return "медленная";
        }
        if (rate < 1.1f) {
            return "обычная";
        }
        if (rate < 1.35f) {
            return "быстрая";
        }
        return "очень быстрая";
    }

    /** Применить новые настройки к текущей поездке и активным напоминаниям. */
    public static void apply(Context context) {
        try {
            TripService.applyPrefs(context);
        } catch (Throwable ignored) {
        }
        try {
            WamReminderService.refresh(context);
        } catch (Throwable ignored) {
        }
    }
}
