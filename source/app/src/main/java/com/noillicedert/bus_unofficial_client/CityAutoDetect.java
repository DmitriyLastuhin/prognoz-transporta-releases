package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.preference.PreferenceManager;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.noillicedert.bus_unofficial_client.activities.HomeActivity;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.trip.TripService;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import org.osmdroid.util.GeoPoint;

/**
 * Определение города по геолокации.
 *
 * Город никогда не переключается молча: приложение только предлагает
 * переключиться, если текущее место явно ближе к остановкам другого
 * скачанного города. Решение всегда остаётся за пассажиром.
 */
public final class CityAutoDetect {

    private static final String PREFS = "wam_city_autodetect";
    private static final String KEY_LAST_PROMPT_CITY = "last_prompt_city";
    private static final String KEY_LAST_PROMPT_AT = "last_prompt_at";
    private static final String KEY_LAST_MANUAL_SWITCH = "last_manual_switch";
    private static final long CHECK_INTERVAL_MS = 60_000L;
    private static final long MANUAL_SWITCH_QUIET_MS = 10 * 60_000L;
    private static final long DECLINED_QUIET_MS = 6 * 60 * 60_000L;
    private static final int MARGIN_METERS = 800;
    private static final int MAX_CANDIDATE_DISTANCE = 3000;

    private static long lastCheckAt;
    private static volatile boolean checking;

    private CityAutoDetect() {
    }

    public static boolean isEnabled(Context context) {
        try {
            return PreferenceManager.getDefaultSharedPreferences(context)
                    .getBoolean("pref_auto_city", true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Вызывается после ручного выбора города, чтобы не предлагать сразу же. */
    public static void noteManualSwitch(Context context) {
        try {
            prefs(context).edit().putLong(KEY_LAST_MANUAL_SWITCH,
                    System.currentTimeMillis()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void maybeSuggest(final Activity activity) {
        if (activity == null || !isEnabled(activity)) {
            return;
        }
        final String currentCityId = GlobalDatabaseHelper.getCurrentCityId(activity);
        if (currentCityId == null) {
            return;
        }
        try {
            if (TripService.isRunning()) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now - lastCheckAt < CHECK_INTERVAL_MS) {
                return;
            }
            lastCheckAt = now;
            if (now - prefs(activity).getLong(KEY_LAST_MANUAL_SWITCH, 0L) < MANUAL_SWITCH_QUIET_MS) {
                return;
            }
            if (ContextCompat.checkSelfPermission(activity, android.Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(activity,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            if (checking) {
                return;
            }
            checking = true;
            FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(activity);
            CancellationTokenSource cancellation = new CancellationTokenSource();
            client.getCurrentLocation(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY,
                            cancellation.getToken())
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                checking = false;
                                evaluateAsync(activity, currentCityId, location);
                            } else {
                                lastKnown(activity, currentCityId, client);
                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(Exception e) {
                            lastKnown(activity, currentCityId, client);
                        }
                    });
        } catch (Throwable ignored) {
            checking = false;
        }
    }

    private static void lastKnown(final Activity activity, final String currentCityId,
                                  FusedLocationProviderClient client) {
        try {
            client.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    checking = false;
                    if (location != null) {
                        evaluateAsync(activity, currentCityId, location);
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(Exception e) {
                    checking = false;
                }
            });
        } catch (Throwable ignored) {
            checking = false;
        }
    }

    private static void evaluateAsync(final Activity activity, final String currentCityId,
                                      final Location location) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (location.getAccuracy() > 200.0f) {
                        return;
                    }
                    if (System.currentTimeMillis() - location.getTime() > 30 * 60_000L) {
                        return;
                    }
                    final NewCity candidate = findCandidate(activity, currentCityId, location);
                    if (candidate == null) {
                        return;
                    }
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showSuggestion(activity, currentCityId, candidate);
                        }
                    });
                } catch (Throwable ignored) {
                } finally {
                    checking = false;
                }
            }
        }, "wam-city-detect").start();
    }

    private static NewCity findCandidate(Context context, String currentCityId, Location location) {
        GlobalDatabaseHelper global = new GlobalDatabaseHelper(context);
        ArrayList<NewCity> cities = global.getAllCities();
        HashMap<String, GeoPoint> centers = new HashMap<>();
        for (int i = 0; i < cities.size(); i++) {
            NewCity city = cities.get(i);
            if (city != null) {
                GeoPoint center = global.getCityCenter(city.getId());
                if (center != null) {
                    centers.put(city.getId(), center);
                }
            }
        }
        int currentDistance = nearestStationDistance(context, currentCityId,
                location.getLatitude(), location.getLongitude(), centers);
        int bestDistance = Integer.MAX_VALUE;
        NewCity best = null;
        for (int i = 0; i < cities.size(); i++) {
            NewCity city = cities.get(i);
            if (city == null || currentCityId.equals(city.getId())) {
                continue;
            }
            int distance = nearestStationDistance(context, city.getId(),
                    location.getLatitude(), location.getLongitude(), centers);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = city;
            }
        }
        if (best == null || bestDistance > MAX_CANDIDATE_DISTANCE) {
            return null;
        }
        if (currentDistance != Integer.MAX_VALUE
                && bestDistance + MARGIN_METERS >= currentDistance) {
            return null;
        }
        return best;
    }

    private static int nearestStationDistance(Context context, String cityId,
                                              double latitude, double longitude,
                                              HashMap<String, GeoPoint> centers) {
        File databaseFile = context.getDatabasePath(cityId + "bus_db");
        if (!databaseFile.exists()) {
            return Integer.MAX_VALUE;
        }
        SQLiteDatabase database = null;
        Cursor cursor = null;
        try {
            database = SQLiteDatabase.openDatabase(databaseFile.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY);
            cursor = database.rawQuery("SELECT lat, lng FROM stations", null);
            int best = Integer.MAX_VALUE;
            float[] result = new float[1];
            while (cursor.moveToNext()) {
                double lat = cursor.getInt(0) / 1000000.0d;
                double lng = cursor.getInt(1) / 1000000.0d;
                if (!nearestToThisCity(cityId, lat, lng, centers)) {
                    continue;
                }
                Location.distanceBetween(latitude, longitude, lat, lng, result);
                int distance = Math.round(result[0]);
                if (distance < best) {
                    best = distance;
                }
            }
            return best;
        } catch (Throwable ignored) {
            return Integer.MAX_VALUE;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (database != null) {
                database.close();
            }
        }
    }

    private static boolean nearestToThisCity(String cityId, double latitude, double longitude,
                                             HashMap<String, GeoPoint> centers) {
        GeoPoint own = centers.get(cityId);
        if (own == null) {
            return true;
        }
        float[] result = new float[1];
        Location.distanceBetween(latitude, longitude, own.getLatitude(), own.getLongitude(), result);
        float ownDistance = result[0];
        for (GeoPoint center : centers.values()) {
            if (center == own) {
                continue;
            }
            Location.distanceBetween(latitude, longitude, center.getLatitude(), center.getLongitude(), result);
            if (result[0] < ownDistance) {
                return false;
            }
        }
        return true;
    }

    private static void showSuggestion(final Activity activity, final String currentCityId,
                                       final NewCity candidate) {
        if (activity.isFinishing()) {
            return;
        }
        if (!activity.hasWindowFocus()) {
            return;
        }
        long now = System.currentTimeMillis();
        SharedPreferences preferences = prefs(activity);
        String lastCity = preferences.getString(KEY_LAST_PROMPT_CITY, "");
        long lastAt = preferences.getLong(KEY_LAST_PROMPT_AT, 0L);
        if (candidate.getId().equals(lastCity) && now - lastAt < DECLINED_QUIET_MS) {
            return;
        }
        preferences.edit()
                .putString(KEY_LAST_PROMPT_CITY, candidate.getId())
                .putLong(KEY_LAST_PROMPT_AT, now)
                .apply();
        String currentName = candidateName(activity, currentCityId);
        AlertDialog cityDialog = new AlertDialog.Builder(activity)
                .setTitle("Вы в другом городе?")
                .setMessage("Похоже, вы в городе " + candidate.getName() + ". Переключить город?"
                        + "\n\nИзбранное и списки маршрутов останутся для каждого города отдельно.")
                .setPositiveButton("Переключить на " + candidate.getName(),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                GuestCityPrefs.setPrimaryIfEmpty(activity, currentCityId);
                                GuestCityPrefs.setGuest(activity, candidate.getId());
                                GlobalDatabaseHelper.setCurrentCityId(activity, candidate.getId());
                                if (activity instanceof HomeActivity) {
                                    ((HomeActivity) activity).switchCityFromAutoDetect(candidate.getId());
                                }
                            }
                        })
                .setNegativeButton("Остаться в " + currentName,
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                prefs(activity).edit()
                                        .putLong(KEY_LAST_PROMPT_AT, System.currentTimeMillis())
                                        .apply();
                            }
                        })
                .show();
        WamDialogA11y.styleButtons(cityDialog, activity);
    }

    private static String candidateName(Context context, String currentCityId) {
        try {
            NewCity current = new GlobalDatabaseHelper(context).getCityInfo(currentCityId);
            return current == null ? "текущем городе" : current.getName();
        } catch (Throwable ignored) {
            return "текущем городе";
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }
}
