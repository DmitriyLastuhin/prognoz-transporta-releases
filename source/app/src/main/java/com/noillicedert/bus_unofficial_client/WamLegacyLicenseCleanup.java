package com.noillicedert.bus_unofficial_client;

import android.content.Context;

import java.io.File;

/**
 * Удаляет локальные данные прежней платной активации. Начиная со свободной
 * версии они не нужны: приложение не проверяет код, срок или пробный период.
 */
final class WamLegacyLicenseCleanup {
    private static final String LEGACY_PREFS = "wam_license";
    private static final String LEGACY_STATE_FILE = "wl_state.dat";

    private WamLegacyLicenseCleanup() {
    }

    static void run(Context context) {
        try {
            context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .commit();
        } catch (Throwable ignored) {
        }
        try {
            File state = new File(context.getFilesDir(), LEGACY_STATE_FILE);
            if (state.exists()) {
                state.delete();
            }
        } catch (Throwable ignored) {
        }
    }
}
