package com.noillicedert.bus_unofficial_client.trip;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSpeech;
import com.noillicedert.bus_unofficial_client.activities.TripActivity;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Служба объявления остановок.
 *
 * Работает как foreground-служба с типом «location»: получает координаты,
 * определяет ближайшие попутные остановки и озвучивает их даже при погашенном
 * экране и свёрнутом приложении. В уведомлении есть кнопки «Повторить» и
 * «Остановить», а нажатие на уведомление открывает экран поездки.
 */
public class TripService extends Service {

    public static final String ACTION_START =
            "com.noillicedert.bus_unofficial_client.trip.START";
    public static final String ACTION_STOP =
            "com.noillicedert.bus_unofficial_client.trip.STOP";
    public static final String ACTION_REPEAT =
            "com.noillicedert.bus_unofficial_client.trip.REPEAT";
    public static final String ACTION_NEXT =
            "com.noillicedert.bus_unofficial_client.trip.NEXT";
    public static final String ACTION_RELOAD =
            "com.noillicedert.bus_unofficial_client.trip.RELOAD";

    /** Необязательная цель поездки: остановка, до которой едет пассажир. */
    public static final String EXTRA_DEST_NAME =
            "com.noillicedert.bus_unofficial_client.trip.DEST_NAME";
    public static final String EXTRA_DEST_LAT =
            "com.noillicedert.bus_unofficial_client.trip.DEST_LAT";
    public static final String EXTRA_DEST_LON =
            "com.noillicedert.bus_unofficial_client.trip.DEST_LON";
    public static final String EXTRA_ROUTE_LABEL =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_LABEL";
    public static final String EXTRA_ROUTE_STOP_KEYS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_STOP_KEYS";
    public static final String EXTRA_ROUTE_STOP_NAMES =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_STOP_NAMES";
    public static final String EXTRA_ROUTE_STOP_LATS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_STOP_LATS";
    public static final String EXTRA_ROUTE_STOP_LONS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_STOP_LONS";
    public static final String EXTRA_ROUTE_DEST_KEY =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE_DEST_KEY";
    public static final String EXTRA_ROUTE2_LABEL =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_LABEL";
    public static final String EXTRA_ROUTE2_STOP_KEYS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_STOP_KEYS";
    public static final String EXTRA_ROUTE2_STOP_NAMES =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_STOP_NAMES";
    public static final String EXTRA_ROUTE2_STOP_LATS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_STOP_LATS";
    public static final String EXTRA_ROUTE2_STOP_LONS =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_STOP_LONS";
    public static final String EXTRA_ROUTE2_DEST_KEY =
            "com.noillicedert.bus_unofficial_client.trip.ROUTE2_DEST_KEY";
    public static final String EXTRA_TRANSFER_KEY =
            "com.noillicedert.bus_unofficial_client.trip.TRANSFER_KEY";
    public static final String EXTRA_TRANSFER_NAME =
            "com.noillicedert.bus_unofficial_client.trip.TRANSFER_NAME";

    public static final int STATUS_OFF = 0;
    public static final int STATUS_WAITING = 1;
    public static final int STATUS_MOVING = 2;
    public static final int STATUS_IDLE = 3;
    public static final int STATUS_NO_PERMISSION = 4;
    public static final int STATUS_LOCATION_OFF = 5;
    public static final int STATUS_NO_DATA = 6;

    private static final String TAG = "WamTripService";
    private static final String CHANNEL_ID = "wam_trip";
    private static final int NOTIFICATION_ID = 0x5452;

    private static final long SCHEDULER_PERIOD_MS = 2000L;
    private static final long STALE_FIX_MS = 20000L;
    private static final double DEST_APPROACH_METERS = 500.0d;
    private static final double DEST_NEAR_METERS = 150.0d;
    private static final double DEST_ARRIVE_METERS = 60.0d;

    private static volatile TripService sInstance;
    private static volatile boolean sRunning;
    private static volatile Snapshot sSnapshot = Snapshot.stopped();

    private final Handler handler = new Handler(Looper.getMainLooper());

    private FusedLocationProviderClient locationClient;
    private LocationCallback locationCallback;
    private TripEngine engine;
    private WamTripSpeech speech;
    private String currentEngine = "";
    private PowerManager.WakeLock wakeLock;
    private NotificationManager notificationManager;

    private long startedAt;
    private long lastFixAt;
    private long lastNotifyAt;
    private String notifiedText = "";
    private int status = STATUS_OFF;
    private String nextName;
    private int nextDistance = -1;
    private String lastAnnouncement = "";
    private long lastAnnouncementAt;
    private String destinationName;
    private double destinationLat = Double.NaN;
    private double destinationLon = Double.NaN;
    private int destinationDistance = -1;
    private boolean destApproachAnnounced;
    private boolean destNearAnnounced;
    private boolean destArrivedAnnounced;
    private ArrayList<TripStop> routeStops;
    private String routeLabel;
    private String routeDestinationKey;
    private int routeDestinationIndex = -1;
    private int remainingStops = -1;
    private int lastAnnouncedRemaining = -1;
    private ArrayList<TripStop> routeStops2;
    private String routeLabel2;
    private String routeDestinationKey2;
    private int routeDestinationIndex2 = -1;
    private String routeTargetName;
    private String transferKey;
    private String transferName;
    private boolean transferActivated;

    private final Runnable scheduler = new Runnable() {
        @Override
        public void run() {
            if (!sRunning) {
                return;
            }
            try {
                tick();
            } catch (Throwable error) {
                Log.e(TAG, "Ошибка в планировщике поездки", error);
            }
            handler.postDelayed(this, SCHEDULER_PERIOD_MS);
        }
    };

    // ------------------------------------------------------------------
    // Данные для экрана
    // ------------------------------------------------------------------

    /** Снимок состояния службы для экрана «Объявление остановок». */
    public static final class Snapshot {
        public final boolean running;
        public final int status;
        public final String nextName;
        public final int nextDistanceMeters;
        public final String lastAnnouncement;
        public final long startedAt;
        /** Синтезатор речи не смог инициализироваться — объявления не звучат. */
        public final boolean speechFailed;
        /** Выбранный синтезатор не поддерживает русский язык. */
        public final boolean speechLanguageMissing;
        /** Выбранная цель поездки; null — обычный режим объявления остановок. */
        public final String destinationName;
        public final int destinationDistanceMeters;
        public final int remainingStops;

        Snapshot(boolean running, int status, String nextName, int nextDistanceMeters,
                 String lastAnnouncement, long startedAt, boolean speechFailed,
                 boolean speechLanguageMissing, String destinationName,
                 int destinationDistanceMeters, int remainingStops) {
            this.running = running;
            this.status = status;
            this.nextName = nextName;
            this.nextDistanceMeters = nextDistanceMeters;
            this.lastAnnouncement = lastAnnouncement;
            this.startedAt = startedAt;
            this.speechFailed = speechFailed;
            this.speechLanguageMissing = speechLanguageMissing;
            this.destinationName = destinationName;
            this.destinationDistanceMeters = destinationDistanceMeters;
            this.remainingStops = remainingStops;
        }

        static Snapshot stopped() {
            return new Snapshot(false, STATUS_OFF, null, -1, "", 0L, false, false,
                    null, -1, -1);
        }
    }

    public static Snapshot snapshot() {
        return sSnapshot;
    }

    public static boolean isRunning() {
        return sRunning;
    }

    /** Текст состояния, одинаковый на экране и в уведомлении. */
    public static String statusText(int status) {
        switch (status) {
            case STATUS_WAITING:
                return "Ищу геолокацию…";
            case STATUS_MOVING:
                return "В пути";
            case STATUS_IDLE:
                return "Нет движения — объявления приостановлены";
            case STATUS_NO_PERMISSION:
                return "Нет разрешения на геолокацию";
            case STATUS_LOCATION_OFF:
                return "Геолокация выключена";
            case STATUS_NO_DATA:
                return "Нет данных об остановках этого города";
            default:
                return "Объявление остановок выключено";
        }
    }

    /** Применить новые настройки, не перезапуская поездку. */
    public static void applyPrefs(Context context) {
        TripService service = sInstance;
        if (service == null) {
            return;
        }
        try {
            service.applyPrefsInternal(context);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось применить настройки", error);
        }
    }

    // ------------------------------------------------------------------
    // Жизненный цикл
    // ------------------------------------------------------------------

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createChannel();
        createSpeech();
    }

    private void createSpeech() {
        if (speech != null) {
            speech.stop();
            speech.shutdown();
            speech = null;
        }
        currentEngine = WamSpeech.selectedEngine(this);
        speech = new WamTripSpeech(this, TripPrefs.speechRate(this), currentEngine);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        // Служба с типом location не может выйти на передний план без разрешения
        // на геолокацию: в этом случае честно завершаемся, экран уже объяснил причину.
        if (!startForegroundNow()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (ACTION_STOP.equals(action)) {
                stopTrip(true);
                return START_NOT_STICKY;
            }
            if (ACTION_REPEAT.equals(action)) {
                if (!sRunning) {
                    if (speech != null) {
                        speech.speak("Поездка не запущена.");
                    }
                    stopTrip(false);
                    return START_NOT_STICKY;
                }
                repeatLast();
                return START_NOT_STICKY;
            }
            if (ACTION_NEXT.equals(action)) {
                if (!sRunning) {
                    if (speech != null) {
                        speech.speak("Поездка не запущена.");
                    }
                    stopTrip(false);
                    return START_NOT_STICKY;
                }
                announceNext();
                return START_NOT_STICKY;
            }
            if (ACTION_RELOAD.equals(action)) {
                if (sRunning) {
                    reloadStops();
                }
                return START_NOT_STICKY;
            }
            if (ACTION_START.equals(action)) {
                readDestination(intent);
                readRoute(intent);
                readRoute2(intent);
                startTrip();
                return START_NOT_STICKY;
            }
        } catch (Throwable error) {
            Log.e(TAG, "Ошибка обработки команды " + action, error);
        }
        stopSelf();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        sRunning = false;
        stopLocationUpdates();
        releaseWakeLock();
        handler.removeCallbacksAndMessages(null);
        if (speech != null) {
            speech.stop();
            speech.shutdown();
            speech = null;
        }
        sSnapshot = Snapshot.stopped();
        if (sInstance == this) {
            sInstance = null;
        }
        super.onDestroy();
    }

    // ------------------------------------------------------------------
    // Запуск и остановка поездки
    // ------------------------------------------------------------------

    private boolean startForegroundNow() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Нет разрешения на геолокацию — служба не запускается");
            return false;
        }
        try {
            Notification notification = buildNotification();
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIFICATION_ID, notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось вывести службу на передний план", error);
            return false;
        }
    }

    /** Читает необязательную цель поездки из команды запуска. */
    private void readDestination(Intent intent) {
        destinationName = null;
        destinationLat = Double.NaN;
        destinationLon = Double.NaN;
        destinationDistance = -1;
        destApproachAnnounced = false;
        destNearAnnounced = false;
        destArrivedAnnounced = false;
        if (intent == null) {
            return;
        }
        String name = intent.getStringExtra(EXTRA_DEST_NAME);
        if (name == null || name.trim().length() == 0
                || !intent.hasExtra(EXTRA_DEST_LAT) || !intent.hasExtra(EXTRA_DEST_LON)) {
            return;
        }
        double lat = intent.getDoubleExtra(EXTRA_DEST_LAT, Double.NaN);
        double lon = intent.getDoubleExtra(EXTRA_DEST_LON, Double.NaN);
        if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90.0d || lat > 90.0d
                || lon < -180.0d || lon > 180.0d) {
            return;
        }
        destinationName = name.trim();
        destinationLat = lat;
        destinationLon = lon;
    }

    private boolean hasDestination() {
        return destinationName != null && destinationName.length() > 0
                && !Double.isNaN(destinationLat) && !Double.isNaN(destinationLon);
    }

    /** Читает последовательность остановок выбранного маршрута. */
    private void readRoute(Intent intent) {
        routeStops = null;
        routeLabel = null;
        routeDestinationKey = null;
        routeDestinationIndex = -1;
        routeStops2 = null;
        routeLabel2 = null;
        routeDestinationKey2 = null;
        routeDestinationIndex2 = -1;
        routeTargetName = destinationName;
        transferKey = null;
        transferName = null;
        transferActivated = false;
        remainingStops = -1;
        lastAnnouncedRemaining = -1;
        if (intent == null) {
            return;
        }
        String[] keys = intent.getStringArrayExtra(EXTRA_ROUTE_STOP_KEYS);
        String[] names = intent.getStringArrayExtra(EXTRA_ROUTE_STOP_NAMES);
        double[] lats = intent.getDoubleArrayExtra(EXTRA_ROUTE_STOP_LATS);
        double[] lons = intent.getDoubleArrayExtra(EXTRA_ROUTE_STOP_LONS);
        routeDestinationKey = intent.getStringExtra(EXTRA_ROUTE_DEST_KEY);
        routeLabel = intent.getStringExtra(EXTRA_ROUTE_LABEL);
        transferKey = intent.getStringExtra(EXTRA_TRANSFER_KEY);
        transferName = intent.getStringExtra(EXTRA_TRANSFER_NAME);
        if (transferName != null && transferName.trim().length() > 0) {
            routeTargetName = transferName.trim();
        }
        if (keys == null || names == null || lats == null || lons == null
                || keys.length != names.length || keys.length != lats.length
                || keys.length != lons.length || keys.length < 2
                || routeDestinationKey == null || routeDestinationKey.length() == 0) {
            return;
        }
        ArrayList<TripStop> stops = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            if (names[i] == null || names[i].trim().length() == 0) {
                continue;
            }
            stops.add(new TripStop(keys[i], names[i], lats[i], lons[i]));
        }
        if (stops.size() < 2) {
            return;
        }
        int destinationIndex = -1;
        for (int i = 0; i < stops.size(); i++) {
            if (routeDestinationKey.equals(stops.get(i).key)) {
                destinationIndex = i;
                break;
            }
        }
        if (destinationIndex < 0) {
            return;
        }
        routeStops = stops;
        routeDestinationIndex = destinationIndex;
    }

    private boolean hasRoute() {
        return routeStops != null && routeDestinationIndex >= 0;
    }

    private void readRoute2(Intent intent) {
        if (intent == null) {
            return;
        }
        String[] keys = intent.getStringArrayExtra(EXTRA_ROUTE2_STOP_KEYS);
        String[] names = intent.getStringArrayExtra(EXTRA_ROUTE2_STOP_NAMES);
        double[] lats = intent.getDoubleArrayExtra(EXTRA_ROUTE2_STOP_LATS);
        double[] lons = intent.getDoubleArrayExtra(EXTRA_ROUTE2_STOP_LONS);
        String destKey = intent.getStringExtra(EXTRA_ROUTE2_DEST_KEY);
        routeLabel2 = intent.getStringExtra(EXTRA_ROUTE2_LABEL);
        if (keys == null || names == null || lats == null || lons == null
                || keys.length != names.length || keys.length != lats.length
                || keys.length != lons.length || keys.length < 2
                || destKey == null || destKey.length() == 0) {
            return;
        }
        ArrayList<TripStop> stops = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            if (names[i] != null && names[i].trim().length() > 0) {
                stops.add(new TripStop(keys[i], names[i], lats[i], lons[i]));
            }
        }
        if (stops.size() < 2) {
            return;
        }
        int destinationIndex = -1;
        for (int i = 0; i < stops.size(); i++) {
            if (destKey.equals(stops.get(i).key)) {
                destinationIndex = i;
                break;
            }
        }
        if (destinationIndex < 0) {
            return;
        }
        routeStops2 = stops;
        routeDestinationKey2 = destKey;
        routeDestinationIndex2 = destinationIndex;
    }

    private boolean hasTransfer() {
        return routeStops2 != null && routeDestinationIndex2 >= 0
                && transferName != null && transferName.trim().length() > 0;
    }

    private void startTrip() {
        if (sRunning) {
            applyPrefsInternal(this);
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            failStart(STATUS_NO_PERMISSION,
                    "Нет разрешения на геолокацию. Разрешите доступ в настройках приложения.");
            return;
        }
        if (!isLocationEnabled()) {
            failStart(STATUS_LOCATION_OFF, "Геолокация выключена. Включите её и начните поездку заново.");
            return;
        }

        ArrayList<TripStop> stops = loadStops();
        if (stops.isEmpty() && !hasDestination()) {
            failStart(STATUS_NO_DATA, TripPrefs.onlyFavorites(this)
                    ? "Нет избранных остановок. Добавьте остановки в избранное или выключите фильтр."
                    : "Нет данных об остановках этого города.");
            return;
        }

        engine = new TripEngine(stops);
        applyEnginePrefs();

        sRunning = true;
        startedAt = SystemClock.elapsedRealtime();
        status = STATUS_WAITING;
        nextName = null;
        nextDistance = -1;
        lastAnnouncement = "";
        lastAnnouncementAt = 0L;
        lastFixAt = 0L;
        destinationDistance = -1;
        destApproachAnnounced = false;
        destNearAnnounced = false;
        destArrivedAnnounced = false;
        remainingStops = -1;
        lastAnnouncedRemaining = -1;
        TripPrefs.setActive(this, true);
        refreshSnapshot();

        acquireWakeLock();

        if (!startLocationUpdates()) {
            failStart(STATUS_LOCATION_OFF, "Геолокация недоступна. Проверьте настройки и попробуйте снова.");
            return;
        }

        if (hasDestination()) {
            speech.speak("Поездка до остановки «" + destinationName
                    + "» включена. Слежу за остановками и целью.");
        } else {
            speech.speak("Объявление остановок включено. Слежу за остановками по геолокации.");
        }
        Log.i(TAG, "Поездка началась, остановок в городе: " + engine.getStopCount());
        updateNotification();
        handler.removeCallbacks(scheduler);
        handler.postDelayed(scheduler, SCHEDULER_PERIOD_MS);
    }

    private void failStart(int newStatus, String message) {
        sRunning = true;
        startedAt = SystemClock.elapsedRealtime();
        status = newStatus;
        refreshSnapshot();
        updateNotification();
        if (speech != null) {
            speech.speak(message);
        }
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!sRunning || status == STATUS_NO_PERMISSION
                        || status == STATUS_LOCATION_OFF || status == STATUS_NO_DATA) {
                    stopTrip(false);
                }
            }
        }, 4000L);
    }

    private void stopTrip(boolean speak) {
        boolean wasRunning = sRunning;
        sRunning = false;
        status = STATUS_OFF;
        nextName = null;
        nextDistance = -1;
        destinationName = null;
        destinationDistance = -1;
        destApproachAnnounced = false;
        destNearAnnounced = false;
        destArrivedAnnounced = false;
        routeStops = null;
        routeLabel = null;
        routeDestinationKey = null;
        routeDestinationIndex = -1;
        routeStops2 = null;
        routeLabel2 = null;
        routeDestinationKey2 = null;
        routeDestinationIndex2 = -1;
        routeTargetName = null;
        transferKey = null;
        transferName = null;
        transferActivated = false;
        remainingStops = -1;
        lastAnnouncedRemaining = -1;
        Log.i(TAG, "Поездка остановлена");
        stopLocationUpdates();
        releaseWakeLock();
        handler.removeCallbacks(scheduler);
        TripPrefs.setActive(this, false);
        refreshSnapshot();
        if (speak && wasRunning && speech != null) {
            speech.speak("Объявление остановок выключено.");
        }
        if (notificationManager != null) {
            try {
                notificationManager.cancel(NOTIFICATION_ID);
            } catch (Throwable ignored) {
            }
        }
        try {
            stopForeground(true);
        } catch (Throwable ignored) {
        }
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!sRunning) {
                    stopSelf();
                }
            }
        }, 2500L);
    }

    private void repeatLast() {
        if (speech == null) {
            return;
        }
        if (lastAnnouncement != null && !lastAnnouncement.isEmpty()) {
            speech.speak(lastAnnouncement);
        } else {
            speech.speak("Пока нечего повторять.");
        }
    }

    private void announceNext() {
        if (speech == null) {
            return;
        }
        if (hasRoute() && remainingStops >= 0) {
            if (hasTransfer() && !transferActivated) {
                speech.speak(TripText.remainingStopsToTransfer(remainingStops, routeTargetName));
            } else {
                speech.speak(TripText.remainingStops(remainingStops, maybeDestinationName()));
            }
            return;
        }
        if (hasDestination()) {
            speech.speak(TripText.destinationNext(destinationName, destinationDistance));
            return;
        }
        speech.speak(TripText.nextStop(nextName, nextDistance));
    }

    /** Перечитывает остановки после смены фильтра «только избранные». */
    private void reloadStops() {
        ArrayList<TripStop> stops = loadStops();
        if (stops.isEmpty() && !hasDestination()) {
            if (speech != null) {
                speech.speak("Нет остановок для объявления. Проверьте избранное и данные города.");
            }
            return;
        }
        engine = new TripEngine(stops);
        applyEnginePrefs();
        nextName = null;
        nextDistance = -1;
        lastAnnouncement = "";
        lastAnnouncementAt = 0L;
        refreshSnapshot();
        if (speech != null) {
            speech.speak("Фильтр остановок изменён.");
        }
    }

    private void applyPrefsInternal(Context context) {
        String engine = WamSpeech.selectedEngine(context);
        if (!engine.equals(currentEngine)) {
            createSpeech();
            if (sRunning && speech != null) {
                speech.speak("Синтезатор речи изменён.");
            }
        }
        if (speech != null) {
            speech.setRate(TripPrefs.speechRate(context));
        }
        applyEnginePrefs();
    }

    private void applyEnginePrefs() {
        if (engine == null) {
            return;
        }
        engine.setApproachMeters(TripPrefs.approachMeters(this));
        engine.setAnnouncePassed(TripPrefs.announcePassed(this));
    }

    // ------------------------------------------------------------------
    // Геолокация
    // ------------------------------------------------------------------

    private boolean startLocationUpdates() {
        try {
            locationClient = LocationServices.getFusedLocationProviderClient(this);
            locationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult locationResult) {
                    if (locationResult == null) {
                        return;
                    }
                    List<Location> locations = locationResult.getLocations();
                    for (int i = 0; i < locations.size(); i++) {
                        try {
                            handleLocation(locations.get(i));
                        } catch (Throwable error) {
                            Log.e(TAG, "Ошибка обработки координаты", error);
                        }
                    }
                }
            };
            LocationRequest request = LocationRequest.create()
                    .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                    .setInterval(4000L)
                    .setFastestInterval(2000L)
                    .setSmallestDisplacement(5.0f);
            locationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
            locationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null && sRunning) {
                    try {
                        handleLocation(location);
                    } catch (Throwable error) {
                        Log.e(TAG, "Ошибка обработки последней координаты", error);
                    }
                }
            });
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось подписаться на геолокацию", error);
            return false;
        }
    }

    private void stopLocationUpdates() {
        if (locationClient != null && locationCallback != null) {
            try {
                locationClient.removeLocationUpdates(locationCallback);
            } catch (Throwable error) {
                Log.w(TAG, "Не удалось отписаться от геолокации", error);
            }
        }
        locationClient = null;
        locationCallback = null;
    }

    private void handleLocation(Location location) {
        if (!sRunning || location == null || engine == null) {
            return;
        }
        lastFixAt = SystemClock.elapsedRealtime();
        double accuracy = location.hasAccuracy() ? location.getAccuracy() : -1.0d;
        double speed = location.hasSpeed() ? location.getSpeed() : -1.0d;
        double bearing = location.hasBearing() ? location.getBearing() : -1.0d;

        List<TripEngine.Event> events = engine.onFix(location.getLatitude(), location.getLongitude(),
                accuracy, SystemClock.elapsedRealtime(), speed, bearing);
        TripEngine.Snapshot state = engine.snapshot();

        if (state.hasFix) {
            status = state.idle ? STATUS_IDLE : STATUS_MOVING;
        }
        nextName = state.nextStop == null ? null : state.nextStop.name;
        nextDistance = state.nextDistanceMeters;

        for (int i = 0; i < events.size(); i++) {
            announce(events.get(i));
        }
        handleDestination(location.getLatitude(), location.getLongitude(), accuracy);
        handleRouteProgress(location.getLatitude(), location.getLongitude());
        refreshSnapshot();
        updateNotification();
        if (wakeLock != null && !wakeLock.isHeld()) {
            acquireWakeLock();
        }
    }

    private void announce(TripEngine.Event event) {
        if (event == null || event.stop == null) {
            return;
        }
        if (hasDestination() && event.stop.name != null
                && event.stop.name.equalsIgnoreCase(destinationName)) {
            // Цель объявляет отдельный трекер, чтобы не дублировать
            // «Остановка …» и «Вы приехали».
            return;
        }
        String text;
        switch (event.type) {
            case TripEngine.EVENT_APPROACH:
                text = TripText.approach(event.stop.name, event.distanceMeters,
                        TripPrefs.announceDistance(this));
                break;
            case TripEngine.EVENT_ARRIVE:
                text = TripText.arrive(event.stop.name);
                break;
            case TripEngine.EVENT_PASSED:
                text = TripText.passed(event.stop.name);
                break;
            default:
                return;
        }
        long now = SystemClock.elapsedRealtime();
        if (text.equals(lastAnnouncement) && now - lastAnnouncementAt < 8000L) {
            return;
        }
        lastAnnouncement = text;
        lastAnnouncementAt = now;
        Log.i(TAG, "Объявление: " + text);
        if (TripPrefs.vibrate(this)) {
            vibrateForEvent(event.type);
        }
        if (speech != null) {
            speech.speak(text);
        }
        refreshSnapshot();
    }

    /**
     * Отслеживает расстояние до выбранной цели и объявляет приближение.
     * Порог 60 метров — «вы приехали», 150 — «цель рядом», 500 — «до цели …».
     */
    private void handleDestination(double lat, double lon, double accuracy) {
        if (!hasDestination()) {
            return;
        }
        if (accuracy > 0.0d && accuracy > 150.0d) {
            return;
        }
        double d = distanceMeters(lat, lon, destinationLat, destinationLon);
        destinationDistance = (int) Math.round(d);
        if (d > 1000.0d) {
            destApproachAnnounced = false;
            destNearAnnounced = false;
            destArrivedAnnounced = false;
            return;
        }
        if (d <= DEST_ARRIVE_METERS) {
            if (!destArrivedAnnounced) {
                destApproachAnnounced = true;
                destNearAnnounced = true;
                destArrivedAnnounced = true;
                announceDestination(TripText.destinationArrived(destinationName),
                        TripEngine.EVENT_ARRIVE);
            }
        } else if (d <= DEST_NEAR_METERS) {
            if (!destNearAnnounced) {
                destApproachAnnounced = true;
                destNearAnnounced = true;
                announceDestination(TripText.destinationNear(destinationName, destinationDistance),
                        TripEngine.EVENT_APPROACH);
            }
        } else if (d <= DEST_APPROACH_METERS) {
            if (!destApproachAnnounced) {
                destApproachAnnounced = true;
                announceDestination(TripText.destinationApproach(destinationName, destinationDistance),
                        TripEngine.EVENT_APPROACH);
            }
        }
    }

    /**
     * Считает остановки выбранного маршрута до цели. Текущая позиция
     * привязывается к ближайшей остановке маршрута; если пассажир сошёл
     * с линии или цель уже позади, счёт не показывается.
     */
    private void handleRouteProgress(double lat, double lon) {
        if (!hasRoute()) {
            remainingStops = -1;
            return;
        }
        int currentIndex = -1;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < routeStops.size(); i++) {
            TripStop stop = routeStops.get(i);
            double distance = distanceMeters(lat, lon, stop.lat, stop.lon);
            if (distance < nearest) {
                nearest = distance;
                currentIndex = i;
            }
        }
        if (currentIndex < 0 || nearest > 250.0d) {
            remainingStops = -1;
            return;
        }
        int remaining = routeDestinationIndex - currentIndex;
        if (remaining < 0) {
            remainingStops = -1;
            return;
        }
        remainingStops = remaining;
        if (remaining == 0 && hasTransfer() && !transferActivated) {
            activateTransfer();
            return;
        }
        if (remaining == lastAnnouncedRemaining) {
            return;
        }
        int previous = lastAnnouncedRemaining;
        lastAnnouncedRemaining = remaining;
        if (remaining == 0) {
            return;
        }
        if (remaining <= 5) {
            announceRemainingStops(remaining);
        } else if (previous < 0) {
            announceRemainingStops(remaining);
        }
    }

    private void activateTransfer() {
        if (!hasTransfer()) {
            return;
        }
        String nextLabel = routeLabel2;
        String stopName = transferName;
        transferActivated = true;
        routeStops = routeStops2;
        routeDestinationIndex = routeDestinationIndex2;
        routeDestinationKey = routeDestinationKey2;
        routeLabel = routeLabel2;
        routeTargetName = destinationName;
        remainingStops = -1;
        lastAnnouncedRemaining = -1;
        String text = "Пересадка. Выходите на «" + stopName + "». Пересаживайтесь на "
                + (nextLabel == null ? "следующий маршрут" : nextLabel)
                + " до «" + destinationName + "».";
        long now = SystemClock.elapsedRealtime();
        lastAnnouncement = text;
        lastAnnouncementAt = now;
        Log.i(TAG, "Пересадка: " + text);
        if (TripPrefs.vibrate(this)) {
            vibrateForExit(1);
        }
        if (speech != null) {
            speech.speak(text);
        }
        routeStops2 = null;
        routeDestinationIndex2 = -1;
        routeLabel2 = null;
        refreshSnapshot();
    }

    private void announceRemainingStops(int remaining) {
        boolean toTransfer = hasTransfer() && !transferActivated;
        String text = toTransfer
                ? TripText.remainingStopsToTransfer(remaining, routeTargetName)
                : TripText.remainingStops(remaining, maybeDestinationName());
        if (text == null || text.length() == 0) {
            return;
        }        long now = SystemClock.elapsedRealtime();
        if (text.equals(lastAnnouncement) && now - lastAnnouncementAt < 8000L) {
            return;
        }
        lastAnnouncement = text;
        lastAnnouncementAt = now;
        Log.i(TAG, "Осталось остановок: " + text);
        if (TripPrefs.vibrate(this)) {
            vibrateForExit(remaining);
        }
        if (speech != null) {
            speech.speak(text);
        }
        refreshSnapshot();
    }

    private String maybeDestinationName() {
        if (routeTargetName != null && routeTargetName.length() > 0) {
            return routeTargetName;
        }
        return destinationName == null ? "" : destinationName;
    }

    private void vibrateForExit(int remainingStops) {
        long[] pattern;
        if (remainingStops <= 1) {
            pattern = new long[]{0L, 600L, 150L, 600L, 150L, 900L};
        } else if (remainingStops == 2) {
            pattern = new long[]{0L, 300L, 120L, 300L, 120L, 500L};
        } else {
            pattern = new long[]{0L, 200L, 100L, 200L};
        }
        try {
            Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (Throwable ignored) {
        }
    }

    private void announceDestination(String text, int eventType) {        if (text == null || text.length() == 0) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (text.equals(lastAnnouncement) && now - lastAnnouncementAt < 8000L) {
            return;
        }
        lastAnnouncement = text;
        lastAnnouncementAt = now;
        Log.i(TAG, "Объявление цели: " + text);
        if (TripPrefs.vibrate(this)) {
            vibrateForEvent(eventType);
        }
        if (speech != null) {
            speech.speak(text);
        }
        refreshSnapshot();
    }

    private static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371000.0d;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0d) * Math.sin(dLat / 2.0d)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0d) * Math.sin(dLon / 2.0d);
        double c = 2.0d * Math.atan2(Math.sqrt(a), Math.sqrt(1.0d - a));
        return earthRadius * c;
    }

    private void vibrateForEvent(int eventType) {        long[] pattern;
        if (eventType == TripEngine.EVENT_ARRIVE) {
            pattern = new long[]{0L, 350L};
        } else if (eventType == TripEngine.EVENT_APPROACH) {
            pattern = new long[]{0L, 120L, 80L, 120L};
        } else {
            pattern = new long[]{0L, 80L};
        }
        try {
            Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isLocationEnabled() {
        try {
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (manager == null) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= 28) {
                return manager.isLocationEnabled();
            }
            return manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось проверить геолокацию", error);
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Остановки города
    // ------------------------------------------------------------------

    private ArrayList<TripStop> loadStops() {
        ArrayList<TripStop> result = new ArrayList<>();
        try {
            String cityId = GlobalDatabaseHelper.getCurrentCityId(this);
            if (cityId == null) {
                return result;
            }
            CityDatabaseHelper database = CityDatabaseHelper.getInstance(this, cityId);
            ArrayList<NewStop> stops = database.getAllStations();
            boolean onlyFavorites = TripPrefs.onlyFavorites(this);
            HashSet<String> favoriteKeys = new HashSet<>();
            if (onlyFavorites) {
                ArrayList<FavoriteStop> favorites = database.getFavoriteStations();
                if (favorites != null) {
                    for (int i = 0; i < favorites.size(); i++) {
                        FavoriteStop favorite = favorites.get(i);
                        if (favorite != null) {
                            favoriteKeys.add(favorite.getStopId().getType() + ":" + favorite.getStopId().getId());
                        }
                    }
                }
            }
            for (int i = 0; i < stops.size(); i++) {
                NewStop stop = stops.get(i);
                if (stop == null) {
                    continue;
                }
                String key = stop.getStopId().getType() + ":" + stop.getStopId().getId();
                if (onlyFavorites && !favoriteKeys.contains(key)) {
                    continue;
                }
                result.add(new TripStop(key, stop.getName(),
                        stop.getCoord().getLatitudeE6() / 1000000.0d,
                        stop.getCoord().getLongitudeE6() / 1000000.0d));
            }
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось загрузить остановки города", error);
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Уведомление и состояние
    // ------------------------------------------------------------------

    private void tick() {
        long now = SystemClock.elapsedRealtime();
        if (lastFixAt == 0L || now - lastFixAt > STALE_FIX_MS) {
            if (status != STATUS_NO_PERMISSION && status != STATUS_LOCATION_OFF) {
                status = STATUS_WAITING;
            }
        }
        if (status != STATUS_NO_PERMISSION) {
            boolean enabled = isLocationEnabled();
            if (!enabled && status != STATUS_LOCATION_OFF) {
                status = STATUS_LOCATION_OFF;
            } else if (enabled && status == STATUS_LOCATION_OFF) {
                status = STATUS_WAITING;
            }
        }
        refreshSnapshot();
        updateNotification();
    }

    private void refreshSnapshot() {
        boolean speechFailed = speech != null && speech.isFailed();
        boolean languageMissing = speech != null && speech.isLanguageMissing();
        sSnapshot = new Snapshot(sRunning, status, nextName, nextDistance,
                lastAnnouncement, startedAt, speechFailed, languageMissing,
                destinationName, destinationDistance, remainingStops);
    }

    private String notificationText() {
        StringBuilder text = new StringBuilder(statusText(status));
        if (sRunning && hasDestination()) {
            text.append(" · до «").append(maybeDestinationName()).append("»");
            if (hasRoute() && remainingStops >= 0) {
                text.append(" · ").append(remainingStops).append(" ост.");
            } else if (destinationDistance > 0) {
                text.append(" ").append(destinationDistance).append(" м");
            }
        } else if (sRunning && nextName != null && nextDistance > 0) {
            text.append(" · «").append(nextName).append("» ").append(nextDistance).append(" м");
        }
        return text.toString();
    }

    private void updateNotification() {
        if (notificationManager == null) {
            return;
        }
        try {
            String text = notificationText();
            long now = SystemClock.elapsedRealtime();
            if (!sRunning) {
                return;
            }
            if (text.equals(notifiedText) && now - lastNotifyAt < 10000L) {
                return;
            }
            notifiedText = text;
            lastNotifyAt = now;
            notificationManager.notify(NOTIFICATION_ID, buildNotification());
        } catch (Throwable error) {
            Log.e(TAG, "Не удалось обновить уведомление", error);
        }
    }

    private Notification buildNotification() {
        Intent contentIntent = new Intent(this, TripActivity.class);
        contentIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(this, 10, contentIntent, pendingFlags());
        PendingIntent repeat = PendingIntent.getService(this, 11,
                new Intent(this, TripService.class).setAction(ACTION_REPEAT), pendingFlags());
        PendingIntent next = PendingIntent.getService(this, 13,
                new Intent(this, TripService.class).setAction(ACTION_NEXT), pendingFlags());
        PendingIntent stop = PendingIntent.getService(this, 12,
                new Intent(this, TripService.class).setAction(ACTION_STOP), pendingFlags());

        String text = notificationText();
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trip_notification)
                .setContentTitle(hasDestination() ? "Поездка до «" + destinationName + "»"
                        : "Объявление остановок")
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(content)
                .addAction(0, "Следующая", next)
                .addAction(0, "Повторить", repeat)
                .addAction(0, "Остановить", stop);
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE);
        }
        return builder.build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26 || notificationManager == null) {
            return;
        }
        try {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Объявление остановок", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Озвучивание остановок во время поездки");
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

    // ------------------------------------------------------------------
    // Wake lock: без него процесс засыпает и координаты приходят редко
    // ------------------------------------------------------------------

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager manager = (PowerManager) getSystemService(POWER_SERVICE);
                if (manager == null) {
                    return;
                }
                wakeLock = manager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "wam:trip");
                wakeLock.setReferenceCounted(false);
            }
            if (!wakeLock.isHeld()) {
                wakeLock.acquire(2 * 60 * 60 * 1000L);
            }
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
