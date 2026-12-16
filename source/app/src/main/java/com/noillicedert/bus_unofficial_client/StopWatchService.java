package com.noillicedert.bus_unofficial_client;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.noillicedert.bus_unofficial_client.activities.ForecastActivity;

/**
 * Фоновая служба для объявлений у открытой остановки.
 *
 * Сама служба прогноз не загружает: пока экран заблокирован, активность
 * продолжает обновлять открытую остановку, а служба удерживает процесс,
 * будит телефон и показывает постоянное уведомление. После разблокировки
 * служба останавливается, и приложение снова работает в обычном режиме.
 */
public final class StopWatchService extends Service {

    private static final String TAG = "StopWatchService";
    private static final String CHANNEL_ID = "wam_stop_watch";
    private static final int NOTIFICATION_ID = 0x53544F57;
    private static final long WAKE_LOCK_TIMEOUT_MS = 4 * 60 * 60 * 1000L;

    private static final String ACTION_STOP =
            "com.noillicedert.bus_unofficial_client.STOP_WATCH_STOP";
    private static final String EXTRA_CITY = "cityId";
    private static final String EXTRA_STOP_ID = "stopId";
    private static final String EXTRA_STOP_TYPE = "stopType";
    private static final String EXTRA_STOP_NAME = "stopName";

    private static StopWatchService sInstance;

    private NotificationManager notificationManager;
    private PowerManager.WakeLock wakeLock;
    private String cityId = "";
    private int stopId = -1;
    private String stopType = "";
    private String stopName = "остановка";
    private String latestMessage = "";

    public static void start(Context context, String cityId, int stopId,
                             String stopType, String stopName) {
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(context, StopWatchService.class)
                    .putExtra(EXTRA_CITY, cityId)
                    .putExtra(EXTRA_STOP_ID, stopId)
                    .putExtra(EXTRA_STOP_TYPE, stopType)
                    .putExtra(EXTRA_STOP_NAME, stopName);
            ContextCompat.startForegroundService(context.getApplicationContext(), intent);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось запустить фоновую службу", error);
        }
    }

    public static void stop(Context context) {
        if (context == null) {
            return;
        }
        try {
            context.stopService(new Intent(context, StopWatchService.class));
        } catch (Throwable ignored) {
        }
    }

    /** Показывает последнюю фразу в уведомлении, если фоновая служба работает. */
    public static void updateAnnouncement(String message) {
        StopWatchService service = sInstance;
        if (service != null) {
            service.setLatestMessage(message);
        }
    }

    public static boolean isActive() {
        return sInstance != null;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createChannel();
        acquireWakeLock();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            if (ACTION_STOP.equals(intent.getAction())) {
                stopSelf();
                return START_NOT_STICKY;
            }
            cityId = intent.getStringExtra(EXTRA_CITY);
            stopId = intent.getIntExtra(EXTRA_STOP_ID, -1);
            stopType = intent.getStringExtra(EXTRA_STOP_TYPE);
            stopName = intent.getStringExtra(EXTRA_STOP_NAME);
            if (cityId == null) {
                cityId = "";
            }
            if (stopType == null) {
                stopType = "";
            }
            if (stopName == null || stopName.trim().length() == 0) {
                stopName = "остановка";
            }
        }
        startForegroundCompat();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (sInstance == this) {
            sInstance = null;
        }
        releaseWakeLock();
        super.onDestroy();
    }

    private void setLatestMessage(String message) {
        if (message == null || message.trim().length() == 0) {
            return;
        }
        if (message.equals(latestMessage)) {
            return;
        }
        latestMessage = message;
        acquireWakeLock();
        if (notificationManager != null) {
            try {
                notificationManager.notify(NOTIFICATION_ID, buildNotification());
            } catch (Throwable error) {
                Log.e(TAG, "Не удалось обновить уведомление", error);
            }
        }
    }

    private void startForegroundCompat() {
        try {
            Notification notification = buildNotification();
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIFICATION_ID, notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось показать уведомление", error);
            stopSelf();
        }
    }

    private Notification buildNotification() {
        Intent open = new Intent(this, ForecastActivity.class)
                .putExtra("cityId", cityId)
                .putExtra(" stId", stopId)
                .putExtra("stType", stopType);
        open.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(this, 100, open, pendingFlags());

        String title = "Объявления у остановки «" + stopName + "»";
        String text = latestMessage.length() > 0
                ? latestMessage
                : "Экран заблокирован — объявления продолжаются.";
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trip_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(content);
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setForegroundServiceBehavior(
                    NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE);
        }
        return builder.build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26 || notificationManager == null) {
            return;
        }
        try {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Объявления у остановки", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription(
                    "Фоновые объявления «Подъезжает» и «Уехал» при заблокированном экране");
            channel.setShowBadge(false);
            channel.setSound(null, null);
            channel.enableVibration(false);
            notificationManager.createNotificationChannel(channel);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось создать канал уведомлений", error);
        }
    }

    private static int pendingFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager manager = (PowerManager) getSystemService(POWER_SERVICE);
                if (manager == null) {
                    return;
                }
                wakeLock = manager.newWakeLock(
                        PowerManager.PARTIAL_WAKE_LOCK, "wam:stopwatch");
                wakeLock.setReferenceCounted(false);
            }
            wakeLock.acquire(WAKE_LOCK_TIMEOUT_MS);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось взять wake lock", error);
        }
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {
        }
    }
}
