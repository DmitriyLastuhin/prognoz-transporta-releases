package com.noillicedert.bus_unofficial_client;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Единые проверки и запросы разрешений.
 *
 * Уведомления нужны для объявлений при заблокированном экране, напоминаний,
 * поездки и сообщения после обновления. На Android 13+ это разрешение
 * запрашивается в момент, когда функция впервые становится нужна.
 */
public final class WamPermissions {

    private static final String PREFS = "wam_permission_prompts";

    private WamPermissions() {
    }

    public static boolean hasNotifications(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 33) {
            return true;
        }
        return ContextCompat.checkSelfPermission(context,
                "android.permission.POST_NOTIFICATIONS")
                == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasLocation(Context context) {
        if (context == null) {
            return false;
        }
        return ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void requestNotifications(Activity activity, int requestCode) {
        if (activity == null || Build.VERSION.SDK_INT < 33 || hasNotifications(activity)) {
            return;
        }
        try {
            ActivityCompat.requestPermissions(activity,
                    new String[]{"android.permission.POST_NOTIFICATIONS"}, requestCode);
        } catch (Throwable ignored) {
        }
    }

    public static void requestLocation(Activity activity, int requestCode) {
        if (activity == null || hasLocation(activity)) {
            return;
        }
        try {
            ActivityCompat.requestPermissions(activity, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, requestCode);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Возвращает true один раз для каждого ключа и запоминает, что запрос уже
     * показывали. Это нужно для автоматических функций вроде фоновых
     * объявлений у остановки, где бесконечный повтор запроса был бы навязчив.
     */
    public static boolean markAskedOnce(Context context, String key) {
        if (context == null || key == null) {
            return false;
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (prefs.getBoolean(key, false)) {
                return false;
            }
            prefs.edit().putBoolean(key, true).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
