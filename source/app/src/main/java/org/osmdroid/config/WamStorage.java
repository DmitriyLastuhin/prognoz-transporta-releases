package org.osmdroid.config;

import android.content.Context;

import androidx.preference.PreferenceManager;

/**
 * Совместимость: в оригинальном APK osmdroid был собран с правкой WamStorage,
 * которая настраивала общие настройки карты и User-Agent.
 */
public final class WamStorage {

    private WamStorage() {
    }

    public static void apply(Context context) {
        IConfigurationProvider configuration = Configuration.getInstance();
        configuration.load(context, PreferenceManager.getDefaultSharedPreferences(context));
        configuration.setUserAgentValue(context.getPackageName());
    }
}
