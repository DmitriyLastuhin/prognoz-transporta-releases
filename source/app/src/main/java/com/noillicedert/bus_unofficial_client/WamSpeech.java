package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.speech.tts.TextToSpeech;

import com.noillicedert.bus_unofficial_client.trip.TripService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Общие настройки синтезатора речи для всех объявлений приложения. */
public final class WamSpeech {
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

    public static ArrayList<EngineEntry> listEngines(Context context) {
        ArrayList<EngineEntry> result = new ArrayList<>();
        ArrayList<String> seen = new ArrayList<>();
        try {
            Intent intent = new Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE);
            List<ResolveInfo> services = context.getPackageManager().queryIntentServices(intent, 0);
            if (services != null) {
                for (int i = 0; i < services.size(); i++) {
                    ResolveInfo resolveInfo = services.get(i);
                    ServiceInfo service = resolveInfo == null ? null : resolveInfo.serviceInfo;
                    if (service == null || service.packageName == null
                            || seen.contains(service.packageName)) {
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
            }
        } catch (Throwable ignored) {
        }
        Collections.sort(result, (first, second) ->
                first.label.compareToIgnoreCase(second.label));
        return result;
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
