package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.ActivityCompat;

import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

import java.util.ArrayList;

/**
 * Первый запуск: объясняет, зачем нужны уведомления и геолокация, и запрашивает
 * их. Повторно не показывается.
 */
public final class WamPermissionOnboarding {

    private static final String PREFS = "wam_permission_prompts";
    private static final String KEY_DONE = "onboarding_v1_done";
    private static final int REQUEST_ONBOARDING = 401;

    private static boolean sActive;

    private WamPermissionOnboarding() {
    }

    public static boolean isDone(Context context) {
        if (context == null) {
            return true;
        }
        try {
            return prefs(context).getBoolean(KEY_DONE, false);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean isActive() {
        return sActive;
    }

    /** Сбрасывает незавершённый диалог при пересоздании HomeActivity. */
    public static void cancelActive() {
        sActive = false;
    }

    /**
     * Показывает объяснение и запускает запросы, если это первый запуск и
     * приложение уже готово к работе (лицензия проверена, город выбран).
     */
    public static void maybeShow(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (sActive || isDone(activity)) {
            return;
        }
        if (!activity.hasWindowFocus()) {
            // Не перекрываем лицензионное окно или выбор города.
            return;
        }
        String cityId = GlobalDatabaseHelper.getCurrentCityId(activity);
        if (cityId == null || cityId.length() == 0
                || !new GlobalDatabaseHelper(activity).isCityInDB(cityId)) {
            return;
        }
        final boolean needNotifications = !WamPermissions.hasNotifications(activity);
        final boolean needLocation = !WamPermissions.hasLocation(activity);
        if (!needNotifications && !needLocation) {
            markDone(activity);
            return;
        }

        markDone(activity);
        sActive = true;
        if (needNotifications) {
            // Не повторять тот же вопрос при следующем открытии остановки.
            WamPermissions.markAskedOnce(activity, "stop_watch_notifications");
        }

        StringBuilder message = new StringBuilder(
                "Чтобы приложение работало полностью, разрешите:");
        if (needNotifications) {
            message.append("\n\n• Уведомления — чтобы объявлять «Подъезжает» и ")
                    .append("«Уехал» при заблокированном экране, напоминать о маршруте ")
                    .append("и сообщать после обновления.");
        }
        if (needLocation) {
            message.append("\n\n• Геолокация — чтобы показывать ближайшие остановки, ")
                    .append("искать рядом, вести поездку и определять город. ")
                    .append("Для поездки нужен точный доступ, для остального подойдёт ")
                    .append("приблизительное местоположение.");
        }
        message.append("\n\nРазрешение на установку обновлений приложение попросит ")
                .append("отдельно, только когда будет ставиться обновление. ")
                .append("Выданные разрешения можно изменить в настройках Android.");

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Разрешения")
                .setMessage(message.toString())
                .setPositiveButton("Продолжить", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        requestAll(activity, needNotifications, needLocation);
                    }
                })
                .setNegativeButton("Не сейчас", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        sActive = false;
                        WamPermissions.markAskedOnce(activity, "stop_watch_notifications");
                    }
                })
                .setCancelable(false)
                .show();
        WamDialogA11y.styleButtons(dialog, activity);
    }

    private static void requestAll(Activity activity, boolean needNotifications,
                                   boolean needLocation) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            sActive = false;
            return;
        }
        ArrayList<String> permissions = new ArrayList<>();
        if (needNotifications && Build.VERSION.SDK_INT >= 33
                && !WamPermissions.hasNotifications(activity)) {
            permissions.add("android.permission.POST_NOTIFICATIONS");
        }
        if (needLocation && !WamPermissions.hasLocation(activity)) {
            permissions.add("android.permission.ACCESS_FINE_LOCATION");
            permissions.add("android.permission.ACCESS_COARSE_LOCATION");
        }
        if (permissions.isEmpty()) {
            sActive = false;
            return;
        }
        try {
            ActivityCompat.requestPermissions(activity,
                    permissions.toArray(new String[0]), REQUEST_ONBOARDING);
        } catch (Throwable ignored) {
            sActive = false;
        }
    }

    /**
     * Возвращает true, если результат относится к этому онбордингу.
     * Вызывать из onRequestPermissionsResult активности.
     */
    public static boolean onRequestPermissionsResult(int requestCode) {
        if (requestCode != REQUEST_ONBOARDING) {
            return false;
        }
        sActive = false;
        return true;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void markDone(Context context) {
        try {
            prefs(context).edit().putBoolean(KEY_DONE, true).apply();
        } catch (Throwable ignored) {
        }
    }
}
