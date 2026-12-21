package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/** Хранилище фоновых напоминаний о маршрутах. */
public final class WamReminderStore {
    private static final String PREFS = "wam_stop_reminders";
    private static final String KEY = "items";
    private static final long MAX_AGE_MS = 3600000L;

    private WamReminderStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, 0);
    }

    public static synchronized ArrayList<WamReminder> load(Context context) {
        ArrayList<WamReminder> result = new ArrayList<>();
        try {
            String raw = prefs(context).getString(KEY, "");
            if (raw == null || raw.length() == 0) {
                return result;
            }
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                WamReminder reminder = new WamReminder();
                reminder.cityId = item.optString("cityId", "");
                reminder.stopType = item.optString("stopType", "");
                reminder.stopId = item.optInt("stopId", 0);
                reminder.stopName = item.optString("stopName", "");
                reminder.routeType = item.optString("routeType", "");
                reminder.routeId = item.optInt("routeId", 0);
                reminder.routeLabel = item.optString("routeLabel", "");
                reminder.forecastUrl = item.optString("forecastUrl", "");
                reminder.expiresAt = item.optLong("expiresAt", 0L);
                reminder.durationMinutes = item.optInt("durationMinutes", 0);
                reminder.mode = item.optInt("mode", WamReminder.MODE_DURATION);
                reminder.thresholdMinutes = item.optInt("thresholdMinutes", 0);
                if (reminder.forecastUrl.length() > 0 && reminder.expiresAt > 0L
                        && reminder.stopName.length() > 0 && reminder.routeLabel.length() > 0) {
                    result.add(reminder);
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    public static synchronized void save(Context context, ArrayList<WamReminder> reminders) {
        try {
            JSONArray array = new JSONArray();
            for (WamReminder reminder : reminders) {
                JSONObject item = new JSONObject();
                item.put("cityId", reminder.cityId);
                item.put("stopType", reminder.stopType);
                item.put("stopId", reminder.stopId);
                item.put("stopName", reminder.stopName);
                item.put("routeType", reminder.routeType);
                item.put("routeId", reminder.routeId);
                item.put("routeLabel", reminder.routeLabel);
                item.put("forecastUrl", reminder.forecastUrl);
                item.put("expiresAt", reminder.expiresAt);
                item.put("durationMinutes", reminder.durationMinutes);
                item.put("mode", reminder.mode);
                item.put("thresholdMinutes", reminder.thresholdMinutes);
                array.put(item);
            }
            prefs(context).edit().putString(KEY, array.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void put(Context context, WamReminder reminder) {
        ArrayList<WamReminder> reminders = load(context);
        for (int i = reminders.size() - 1; i >= 0; i--) {
            if (reminders.get(i).key().equals(reminder.key())) {
                reminders.remove(i);
            }
        }
        reminders.add(reminder);
        save(context, reminders);
    }

    public static synchronized boolean remove(Context context, String key) {
        ArrayList<WamReminder> reminders = load(context);
        boolean removed = false;
        for (int i = reminders.size() - 1; i >= 0; i--) {
            if (reminders.get(i).key().equals(key)) {
                reminders.remove(i);
                removed = true;
            }
        }
        save(context, reminders);
        return removed;
    }

    public static synchronized boolean has(Context context, String key, long now) {
        for (WamReminder reminder : load(context)) {
            if (reminder.key().equals(key) && reminder.expiresAt > now) {
                return true;
            }
        }
        return false;
    }

    public static synchronized void removeExpired(Context context, long now) {
        ArrayList<WamReminder> reminders = load(context);
        boolean changed = false;
        for (int i = reminders.size() - 1; i >= 0; i--) {
            if (reminders.get(i).expiresAt <= now) {
                reminders.remove(i);
                changed = true;
            }
        }
        if (changed) {
            save(context, reminders);
        }
    }

    public static synchronized void clear(Context context) {
        prefs(context).edit().remove(KEY).apply();
    }
}
