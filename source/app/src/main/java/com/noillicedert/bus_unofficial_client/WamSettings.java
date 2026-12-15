package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import androidx.appcompat.app.AppCompatDelegate;
/* loaded from: classes.dex */
public final class WamSettings {
    private static final String AUTO_OFF = "Транспорт сам не обновляется. Включите, чтобы данные обновлялись автоматически.";
    private static final String AUTO_ON = "Транспорт обновляется сам на всех экранах. Выключите, чтобы обновлять только вручную.";
    private static final String AUTO_TITLE = "Автообновление транспорта";
    public static final String KEY_AUTO_REFRESH = "wam_auto_refresh";
    private static final String KEY_THEME = "pref_theme";
    public static final String THEME_SYSTEM = "system";
    private static final String THEME_TITLE = "Как в системе";
    private static final String KEY_THEME_DEFAULTED = "theme_default_system_v1";

    /**
     * Один раз переводит старые сохранённые «Светлая»/«Тёмная» на системную
     * тему. После этого выбор пользователя больше не перезаписывается.
     */
    public static void applyDefaultThemeOnce(Context context) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences preferences = prefs(context);
            if (preferences.getBoolean(KEY_THEME_DEFAULTED, false)) {
                return;
            }
            preferences.edit()
                    .putString(KEY_THEME, THEME_SYSTEM)
                    .putBoolean(KEY_THEME_DEFAULTED, true)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isNightNow(Context context) {
        if (context != null) {
            try {
                if (WamLowVision.isEnabled(context)) {
                    return WamLowVision.isDark(context);
                }
                int mode = themeMode(context);
                if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
                    return true;
                }
                if (mode == AppCompatDelegate.MODE_NIGHT_NO) {
                    return false;
                }
                return (context.getResources().getConfiguration().uiMode & 48) == 32;
            } catch (Throwable th) {
                return false;
            }
        }
        return false;
    }

    public static int themeMode(Context context) {
        if (context != null) {
            try {
                if (WamLowVision.isEnabled(context)) {
                    return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                }
                String value = prefs(context).getString(KEY_THEME, "system");
                if ("dark".equals(value)) {
                    return AppCompatDelegate.MODE_NIGHT_YES;
                }
                if ("light".equals(value)) {
                    return AppCompatDelegate.MODE_NIGHT_NO;
                }
            } catch (Throwable ignored) {
            }
        }
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    private WamSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean isAutoRefresh(Context context) {
        if (context == null) {
            return true;
        }
        try {
            return prefs(context).getBoolean(KEY_AUTO_REFRESH, true);
        } catch (Throwable th) {
            return true;
        }
    }

    public static void setAutoRefresh(Context context, boolean z) {
        if (context == null) {
            return;
        }
        try {
            prefs(context).edit().putBoolean(KEY_AUTO_REFRESH, z).apply();
        } catch (Throwable th) {
        }
    }

    public static void install(PreferenceScreen preferenceScreen) {
        Context context;
        if (preferenceScreen == null) {
            return;
        }
        try {
            context = preferenceScreen.getContext();
        } catch (Throwable th) {
            context = null;
        }
        addAutoRefresh(preferenceScreen, context);
    }

    private static void addAutoRefresh(PreferenceScreen preferenceScreen, Context context) {
        try {
            if (preferenceScreen.findPreference(KEY_AUTO_REFRESH) != null || context == null) {
                return;
            }
            PreferenceGroup target = preferenceScreen;
            try {
                Preference general = preferenceScreen.findPreference("category_general");
                if (general instanceof PreferenceCategory) {
                    target = (PreferenceCategory) general;
                }
            } catch (Throwable ignored) {
            }
            CheckBoxPreference checkBoxPreference = new CheckBoxPreference(context);
            checkBoxPreference.setKey(KEY_AUTO_REFRESH);
            checkBoxPreference.setTitle(AUTO_TITLE);
            checkBoxPreference.setDefaultValue(Boolean.TRUE);
            boolean isAutoRefresh = isAutoRefresh(context);
            checkBoxPreference.setChecked(isAutoRefresh);
            checkBoxPreference.setSummary(isAutoRefresh ? AUTO_ON : AUTO_OFF);
            checkBoxPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.noillicedert.bus_unofficial_client.WamSettings.1
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object obj) {
                    preference.setSummary(Boolean.TRUE.equals(obj) ? WamSettings.AUTO_ON : WamSettings.AUTO_OFF);
                    return true;
                }
            });
            target.addPreference(checkBoxPreference);
        } catch (Throwable th) {
        }
    }
}
