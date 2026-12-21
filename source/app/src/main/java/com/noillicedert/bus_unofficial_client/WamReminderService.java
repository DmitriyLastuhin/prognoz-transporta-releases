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
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import com.noillicedert.bus_unofficial_client.trip.TripPrefs;
import com.noillicedert.bus_unofficial_client.trip.WamTripSpeech;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Фоновые напоминания о выбранном маршруте на остановке.
 *
 * Пока напоминание активно, раз в минуту запрашивается прогноз остановки,
 * выбирается ближайшая машина нужного маршрута и произносится её положение.
 * По истечении заданного времени напоминание удаляется, служба останавливается.
 */
public final class WamReminderService extends Service {
    public static final String ACTION_STOP_ALL = "com.noillicedert.bus_unofficial_client.REMINDER_STOP_ALL";
    private static final String CHANNEL_ID = "wam_reminders";
    private static final int NOTIFICATION_ID = 0x52454D;
    private static final long POLL_MS = 60000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            poll();
        }
    };
    /** Даёт синтезатору речи договорить последнее напоминание перед остановкой службы. */
    private final Runnable stopWhenFinished = new Runnable() {
        @Override
        public void run() {
            if (WamReminderStore.load(WamReminderService.this).isEmpty()) {
                stopSelf();
            }
        }
    };
    private WamTripSpeech speech;
    private String currentEngine = "";
    private float currentRate = -1.0f;
    private boolean polling;

    public static void start(Context context) {
        try {
            ContextCompat.startForegroundService(context.getApplicationContext(),
                    new Intent(context.getApplicationContext(), WamReminderService.class));
        } catch (Throwable ignored) {
        }
    }

    public static void refresh(Context context) {
        if (WamReminderStore.load(context).isEmpty()) {
            context.stopService(new Intent(context, WamReminderService.class));
        } else {
            start(context);
        }
    }

    public static void stopAll(Context context) {
        context.stopService(new Intent(context, WamReminderService.class));
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
        ensureSpeech();
    }

    private void ensureSpeech() {
        String engine = WamSpeech.selectedEngine(this);
        float rate = TripPrefs.speechRate(this);
        if (speech != null && engine.equals(currentEngine) && rate == currentRate) {
            return;
        }
        if (speech != null) {
            speech.stop();
            speech.shutdown();
            speech = null;
        }
        try {
            speech = new WamTripSpeech(this, rate, engine);
            currentEngine = engine;
            currentRate = rate;
        } catch (Throwable ignored) {
            speech = null;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP_ALL.equals(intent.getAction())) {
            WamReminderStore.clear(this);
            stopSelf();
            return START_NOT_STICKY;
        }
        Notification notification = buildNotification("Подготовка напоминания…");
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        ensureSpeech();
        WamReminderStore.removeExpired(this, System.currentTimeMillis());
        if (WamReminderStore.load(this).isEmpty()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        handler.removeCallbacks(stopWhenFinished);
        handler.removeCallbacks(pollRunnable);
        handler.post(pollRunnable);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(pollRunnable);
        handler.removeCallbacks(stopWhenFinished);
        if (speech != null) {
            speech.shutdown();
            speech = null;
        }
        super.onDestroy();
    }

    private void poll() {
        if (polling) {
            return;
        }
        polling = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                WamReminderStore.removeExpired(WamReminderService.this, System.currentTimeMillis());
                ArrayList<WamReminder> reminders = WamReminderStore.load(WamReminderService.this);
                if (reminders.isEmpty()) {
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            polling = false;
                            stopSelf();
                        }
                    });
                    return;
                }
                StringBuilder summary = new StringBuilder();
                ArrayList<String> firedKeys = new ArrayList<>();
                for (WamReminder reminder : reminders) {
                    String message;
                    if (reminder.mode == WamReminder.MODE_ARRIVAL) {
                        ArrivalCheck check = checkArrival(reminder);
                        message = check.message;
                        if (check.fire) {
                            firedKeys.add(reminder.key());
                            if (speech != null) {
                                speech.speak(message);
                            }
                        }
                    } else {
                        message = describe(reminder);
                        if (speech != null) {
                            speech.speak(message);
                        }
                    }
                    if (summary.length() > 0) {
                        summary.append("  ");
                    }
                    summary.append(message);
                }
                for (int i = 0; i < firedKeys.size(); i++) {
                    WamReminderStore.remove(WamReminderService.this, firedKeys.get(i));
                }
                final String notificationText = summary.length() > 500
                        ? summary.substring(0, 500) + "…" : summary.toString();
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        updateNotification(notificationText);
                        polling = false;
                        handler.removeCallbacks(pollRunnable);
                        if (WamReminderStore.load(WamReminderService.this).isEmpty()) {
                            handler.removeCallbacks(stopWhenFinished);
                            handler.postDelayed(stopWhenFinished, 15000L);
                            return;
                        }
                        handler.postDelayed(pollRunnable, POLL_MS);
                    }
                });
            }
        }, "wam-reminder").start();
    }

    private String describe(WamReminder reminder) {
        try {
            String body = HtmlHelper.getResponse(new URL(reminder.forecastUrl));
            JSONArray array = new JSONArray(body);
            JSONObject best = null;
            int bestTime = Integer.MAX_VALUE;
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                if (item.optInt("rid", -1) != reminder.routeId
                        || !reminder.routeType.equals(item.optString("rtype", ""))) {
                    continue;
                }
                int arrival = item.optInt("arrt", -1);
                if (arrival >= 0 && arrival < bestTime) {
                    bestTime = arrival;
                    best = item;
                }
            }
            String route = reminder.routeLabel;
            String stop = reminder.stopName;
            if (best == null) {
                return "Напоминание: " + route + ", остановка " + stop
                        + ". Прогноза по маршруту пока нет.";
            }
            String lastStop = best.optString("lastst", "").trim();
            String direction = best.optString("where", "").trim();
            return buildArrivalMessage(reminder, bestTime, lastStop, direction);
        } catch (Throwable error) {
            return "Напоминание: " + reminder.routeLabel + ", остановка "
                    + reminder.stopName + ". Не удалось получить прогноз.";
        }
    }

    private String buildArrivalMessage(WamReminder reminder, int bestTime,
                                       String lastStop, String direction) {
        String route = reminder.routeLabel;
        String stop = reminder.stopName;
        if (bestTime <= 30) {
            StringBuilder text = new StringBuilder("Напоминание: ")
                    .append(route).append(" подъезжает к остановке ").append(stop);
            if (lastStop.length() > 0 && !lastStop.equals(stop)) {
                text.append(". Сейчас на остановке ").append(lastStop);
            }
            return text.append(".").toString();
        }
        int minutes = (bestTime + 59) / 60;
        StringBuilder text = new StringBuilder("Напоминание: ")
                .append(route).append(" будет на остановке ").append(stop)
                .append(" через ").append(minutesText(minutes));
        if (lastStop.length() > 0) {
            text.append(". Сейчас на остановке ").append(lastStop);
        }
        if (direction.length() > 0) {
            text.append(", направление ").append(direction);
        }
        return text.append(".").toString();
    }

    private static final class ArrivalCheck {
        final boolean fire;
        final String message;

        ArrivalCheck(boolean fire, String message) {
            this.fire = fire;
            this.message = message;
        }
    }

    /**
     * Проверяет, пора ли однократно сообщить о прибытии выбранного маршрута.
     * Решение принимается только по свежему ответу сервера (поле arrt).
     */
    private ArrivalCheck checkArrival(WamReminder reminder) {
        String route = reminder.routeLabel;
        String stop = reminder.stopName;
        int threshold = Math.max(1, reminder.thresholdMinutes);
        try {
            String body = HtmlHelper.getResponse(new URL(reminder.forecastUrl));
            JSONArray array = new JSONArray(body);
            JSONObject best = null;
            int bestTime = Integer.MAX_VALUE;
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                if (item.optInt("rid", -1) != reminder.routeId
                        || !reminder.routeType.equals(item.optString("rtype", ""))) {
                    continue;
                }
                int arrival = item.optInt("arrt", -1);
                if (arrival >= 0 && arrival < bestTime) {
                    bestTime = arrival;
                    best = item;
                }
            }
            if (best == null) {
                return new ArrivalCheck(false, "Напоминание: " + route + ", остановка "
                        + stop + ". Жду, когда появится прогноз. Сообщу, когда до прибытия "
                        + "останется не больше " + threshold + " минут.");
            }
            if (bestTime <= threshold * 60) {
                return new ArrivalCheck(true, buildArrivalMessage(reminder, bestTime,
                        best.optString("lastst", "").trim(),
                        best.optString("where", "").trim()));
            }
            return new ArrivalCheck(false, "Напоминание: " + route + ", остановка " + stop
                    + ". По прогнозу сервера прибытие через "
                    + minutesText((bestTime + 59) / 60) + ". Сообщу, когда останется не больше "
                    + threshold + " минут.");
        } catch (Throwable error) {
            return new ArrivalCheck(false, "Напоминание: " + route + ", остановка " + stop
                    + ". Не удалось получить прогноз. Жду данные сервера.");
        }
    }

    private static String minutesText(int minutes) {
        int lastTwo = minutes % 100;
        int last = minutes % 10;
        if (last == 1 && lastTwo != 11) {
            return minutes + " минуту";
        }
        if (last >= 2 && last <= 4 && (lastTwo < 12 || lastTwo > 14)) {
            return minutes + " минуты";
        }
        return minutes + " минут";
    }

    private void createChannel() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Напоминания о транспорте", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Фоновые голосовые напоминания о выбранном маршруте");
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
    }

    private Notification buildNotification(String text) {
        Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent openIntent = null;
        if (open != null) {
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            openIntent = PendingIntent.getActivity(this, 2, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }
        Intent stop = new Intent(this, WamReminderService.class).setAction(ACTION_STOP_ALL);
        PendingIntent stopIntent = PendingIntent.getService(this, 3, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trip_notification)
                .setContentTitle("Напоминание о транспорте")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .addAction(new Notification.Action.Builder(
                        R.drawable.ic_trip_notification, "Остановить", stopIntent).build());
        if (openIntent != null) {
            builder.setContentIntent(openIntent);
        }
        return builder.build();
    }

    private void updateNotification(String text) {
        try {
            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(NOTIFICATION_ID, buildNotification(text));
            }
        } catch (Throwable ignored) {
        }
    }
}
