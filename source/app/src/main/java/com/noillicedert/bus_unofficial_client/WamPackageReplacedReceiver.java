package com.noillicedert.bus_unofficial_client;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * После замены пакета система присылает MY_PACKAGE_REPLACED.
 *
 * На Android 10+ прямой запуск Activity из фонового broadcast блокируется
 * (Background activity launch). Поэтому сначала пробуем открыть приложение,
 * а также показываем уведомление «Приложение обновлено» с переходом в него.
 * Пользователь всегда сможет открыть приложение одним касанием.
 */
public final class WamPackageReplacedReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "wam_update_open";
    private static final int NOTIFICATION_ID = 0x57414D;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null
                || !Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) {
            return;
        }
        showOpenNotification(context);
        launch(context);
    }

    static void launch(Context context) {
        try {
            Intent launch = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                context.startActivity(launch);
            }
        } catch (Throwable ignored) {
        }
    }

    static void showOpenNotification(Context context) {
        try {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) {
                return;
            }
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Обновление приложения", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Открыть приложение после обновления");
            manager.createNotificationChannel(channel);

            Intent launch = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) {
                return;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context, 1, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification notification = new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_trip_notification)
                    .setContentTitle("Приложение обновлено")
                    .setContentText("Нажмите, чтобы открыть")
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .setPriority(Notification.PRIORITY_HIGH)
                    .build();
            manager.notify(NOTIFICATION_ID, notification);
        } catch (Throwable ignored) {
        }
    }

    static void cancelOpenNotification(Context context) {
        try {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }
}
