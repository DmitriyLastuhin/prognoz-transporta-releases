package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
/* loaded from: classes.dex */
public class PreferenceStorage {
    public static boolean isForecastAutoUpdateEnabled(Context context) {
        return WamSettings.isAutoRefresh(context);
    }

    public static boolean isMapAutoUpdateEnabled(Context context) {
        return WamSettings.isAutoRefresh(context);
    }

    public static void setForecastAutoUpdateEnabled(Context context, boolean z) {
        WamSettings.setAutoRefresh(context, z);
    }

    public static void setMapAutoUpdateEnabled(Context context, boolean z) {
        WamSettings.setAutoRefresh(context, z);
    }

    public static int getAutoUpdateInterval(Context context) {
        return Integer.parseInt(getPreferences(context).getString("auto_update_interval", "15"));
    }

    public static float getFontSize(Context context) {
        return Float.parseFloat(getPreferences(context).getString("marker_font_size", "14"));
    }

    public static boolean isLightTheme(Context context) {
        return getPreferences(context).getString("pref_theme", "light").equals("light");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String getFavoritesStops(Context context, NewCity newCity) {
        SharedPreferences preferences = getPreferences(context);
        return preferences.getString("fav" + newCity.getId(), null);
    }

    public static String getCurrentCity(Context context) {
        return getPreferences(context).getString("current_city", null);
    }

    public static void setCurrentCity(Context context, String str) {
        getPreferences(context).edit().putString("current_city", str).apply();
    }

    private static SharedPreferences getPreferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }
}
