package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

/**
 * Основной и гостевой город.
 *
 * Основной город — «домашний», гостевой — второй город для поездок.
 * Текущий город приложения переключается между ними кнопкой на главном
 * экране, а избранное и списки маршрутов у каждого города свои.
 */
public final class GuestCityPrefs {

    private static final String KEY_PRIMARY = "wam_primary_city";
    private static final String KEY_GUEST = "wam_guest_city";

    private GuestCityPrefs() {
    }

    public static String getPrimary(Context context) {
        try {
            String value = prefs(context).getString(KEY_PRIMARY, "");
            if (value != null && value.length() > 0) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        return GlobalDatabaseHelper.getCurrentCityId(context);
    }

    public static void setPrimary(Context context, String cityId) {
        if (cityId == null || cityId.length() == 0) {
            return;
        }
        try {
            SharedPreferences.Editor editor = prefs(context).edit().putString(KEY_PRIMARY, cityId);
            if (cityId.equals(getGuest(context))) {
                editor.remove(KEY_GUEST);
            }
            editor.apply();
        } catch (Throwable ignored) {
        }
    }

    /** Ставит основной город, только если он ещё не выбран. */
    public static void setPrimaryIfEmpty(Context context, String cityId) {
        try {
            if (prefs(context).getString(KEY_PRIMARY, "").length() == 0) {
                setPrimary(context, cityId);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String getGuest(Context context) {
        try {
            String guest = prefs(context).getString(KEY_GUEST, "");
            if (guest == null || guest.length() == 0) {
                return "";
            }
            String primary = getPrimary(context);
            return guest.equals(primary) ? "" : guest;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void setGuest(Context context, String cityId) {
        try {
            SharedPreferences.Editor editor = prefs(context).edit();
            if (cityId == null || cityId.length() == 0) {
                editor.remove(KEY_GUEST);
            } else {
                if (prefs(context).getString(KEY_PRIMARY, "").length() == 0) {
                    String current = GlobalDatabaseHelper.getCurrentCityId(context);
                    if (current != null) {
                        editor.putString(KEY_PRIMARY, current);
                    }
                }
                if (cityId.equals(getPrimary(context))) {
                    editor.remove(KEY_GUEST);
                } else {
                    editor.putString(KEY_GUEST, cityId);
                }
            }
            editor.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void clearGuest(Context context) {
        try {
            prefs(context).edit().remove(KEY_GUEST).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean hasGuest(Context context) {
        String guest = getGuest(context);
        if (guest.length() == 0) {
            return false;
        }
        try {
            return new GlobalDatabaseHelper(context).isCityInDB(guest);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isInGuestCity(Context context) {        String guest = getGuest(context);
        String current = GlobalDatabaseHelper.getCurrentCityId(context);
        return guest.length() > 0 && guest.equals(current);
    }

    /** Искать ли сразу в основном и гостевом городе. */
    public static boolean isCombinedSearchEnabled(Context context) {
        try {
            return prefs(context).getBoolean("pref_search_both_cities", true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Куда переключит кнопка на главном экране. */
    public static String switchTarget(Context context) {
        String guest = getGuest(context);
        String primary = getPrimary(context);
        String current = GlobalDatabaseHelper.getCurrentCityId(context);
        if (guest.length() == 0) {
            return "";
        }
        if (guest.equals(current)) {
            return primary == null ? "" : primary;
        }
        return guest;
    }

    public static void noteManualCitySelected(Context context, String cityId) {
        if (cityId == null || cityId.length() == 0) {
            return;
        }
        setPrimary(context, cityId);
        if (cityId.equals(getGuest(context))) {
            clearGuest(context);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }
}
