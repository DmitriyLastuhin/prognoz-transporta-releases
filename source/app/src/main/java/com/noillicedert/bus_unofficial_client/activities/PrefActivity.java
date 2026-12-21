package com.noillicedert.bus_unofficial_client.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.CheckBoxPreference;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.GuestCityPrefs;
import com.noillicedert.bus_unofficial_client.WamInstaller;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamPermissions;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamSpeech;
import com.noillicedert.bus_unofficial_client.activities.PrefActivity;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.trip.TripPrefs;
import com.noillicedert.bus_unofficial_client.trip.TripService;
import com.noillicedert.bus_unofficial_client.trip.WamTripSpeech;
import com.noillicedert.bus_unofficial_client.utils.TransportIconCreator;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class PrefActivity extends WamLowVisionActivity {
    protected static Preference cityPref;
    protected static Preference guestPref;
    private GlobalDatabaseHelper globalDB;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_pref_with_actionbar);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbarS));
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        this.globalDB = new GlobalDatabaseHelper(this);
        getFragmentManager().beginTransaction().replace(R.id.content_frame, new MyPreferenceFragment()).commit();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        finish();
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    /* loaded from: classes.dex */
    public static class MyPreferenceFragment extends PreferenceFragment {
        private Preference speechEnginePref;
        private Preference speechRatePref;
        private WamTripSpeech preview;
        private final Handler speechHandler = new Handler(Looper.getMainLooper());

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ void lambda$null$0(DialogInterface dialogInterface, int i) {
        }

        private static final int REQUEST_LOCATION_AUTO_CITY = 305;

        @Override // android.preference.PreferenceFragment, android.app.Fragment
        public void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            addPreferencesFromResource(R.xml.pref);
            PreferenceScreen preferenceScreen = getPreferenceScreen();
            WamSettings.install(preferenceScreen);
            installLowVisionSettings(preferenceScreen);
            installSpeechSettings(preferenceScreen);
            installTripSettings(preferenceScreen);
            CheckBoxPreference autoCity =
                    (CheckBoxPreference) preferenceScreen.findPreference("pref_auto_city");
            if (autoCity != null) {
                autoCity.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(Preference preference, Object value) {
                        if (Boolean.TRUE.equals(value)) {
                            android.app.Activity activity = getActivity();
                            if (activity != null && !WamPermissions.hasLocation(activity)) {
                                WamPermissions.requestLocation(activity, REQUEST_LOCATION_AUTO_CITY);
                            }
                        }
                        return true;
                    }
                });
            }
            PrefActivity.cityPref = preferenceScreen.findPreference("current_city");
            PrefActivity.cityPref.setSummary(new GlobalDatabaseHelper(getActivity()).getCityInfo(GlobalDatabaseHelper.getCurrentCityId(getActivity())).getName());
            PrefActivity.guestPref = preferenceScreen.findPreference("pref_guest_city");
            updateGuestSummary();
            if (PrefActivity.guestPref != null) {
                PrefActivity.guestPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                    @Override
                    public boolean onPreferenceClick(Preference preference) {
                        showGuestCityDialog();
                        return true;
                    }
                });
            }
            Preference deletePref = preferenceScreen.findPreference("pref_delete_city");
            if (deletePref != null) {
                deletePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                    @Override
                    public boolean onPreferenceClick(Preference preference) {
                        showDeleteCityDialog();
                        return true;
                    }
                });
            }
            Preference findPreference = preferenceScreen.findPreference("pref_theme");
            if (findPreference != null) {
                findPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$PrefActivity$MyPreferenceFragment$i1vF_kBwSk6SGHEkc_RF9raSR2Q
                    @Override // android.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return PrefActivity.MyPreferenceFragment.lambda$onCreate$1(PrefActivity.MyPreferenceFragment.this, preference, obj);
                    }
                });
            }
            final EditTextPreference editTextPreference = (EditTextPreference) preferenceScreen.findPreference("marker_font_size");
            editTextPreference.setSummary(editTextPreference.getText() + " единиц");
            editTextPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$PrefActivity$MyPreferenceFragment$ey5Ua3nTu5zlQnCRQ2PxFXOG5D4
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return PrefActivity.MyPreferenceFragment.lambda$onCreate$2(editTextPreference, preference, obj);
                }
            });
        }

        private void installLowVisionSettings(PreferenceScreen screen) {
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            PreferenceCategory category = (PreferenceCategory) screen.findPreference("category_accessibility");
            if (category == null) {
                category = new PreferenceCategory(context);
                category.setTitle("Специальные возможности");
                screen.addPreference(category);
            }

            final CheckBoxPreference enable = new CheckBoxPreference(context);
            enable.setKey(WamLowVision.KEY_ENABLED);
            enable.setTitle("Режим для слабовидящих");
            enable.setDefaultValue(Boolean.FALSE);
            enable.setChecked(WamLowVision.isEnabled(context));
            enable.setSummary(WamLowVision.isEnabled(context) ? "Включён" : "Выключен");
            enable.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    boolean enabled = Boolean.TRUE.equals(value);
                    WamLowVision.setEnabled(context, enabled);
                    preference.setSummary(enabled ? "Включён" : "Выключен");
                    if (getActivity() != null) {
                        getActivity().recreate();
                    }
                    return true;
                }
            });
            category.addPreference(enable);

            final ListPreference theme = new ListPreference(context);
            theme.setKey(WamLowVision.KEY_THEME);
            theme.setTitle("Фон в режиме для слабовидящих");
            theme.setEntries(new CharSequence[]{
                    "Как в системе",
                    "Светлый: чёрный текст на белом",
                    "Тёмный: белый текст на чёрном"
            });
            theme.setEntryValues(new CharSequence[]{
                    WamLowVision.THEME_SYSTEM,
                    WamLowVision.THEME_LIGHT,
                    WamLowVision.THEME_DARK
            });
            theme.setDefaultValue(WamLowVision.THEME_SYSTEM);
            theme.setValue(WamLowVision.themeMode(context));
            theme.setSummary(lowVisionThemeSummary(WamLowVision.themeMode(context)));
            theme.setEnabled(WamLowVision.isEnabled(context));
            theme.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    String mode = String.valueOf(value);
                    WamLowVision.setThemeMode(context, mode);
                    preference.setSummary(lowVisionThemeSummary(mode));
                    if (WamLowVision.isEnabled(context) && getActivity() != null) {
                        getActivity().recreate();
                    }
                    return true;
                }
            });
            category.addPreference(theme);
        }

        private String lowVisionThemeSummary(String mode) {
            if (WamLowVision.THEME_LIGHT.equals(mode)) {
                return "Чёрный текст на белом фоне";
            }
            if (WamLowVision.THEME_DARK.equals(mode)) {
                return "Белый текст на чёрном фоне";
            }
            return "Светлый или тёмный — по теме телефона";
        }

        private void installSpeechSettings(PreferenceScreen screen) {
            android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            PreferenceCategory category = (PreferenceCategory) screen.findPreference("category_accessibility");
            if (category == null) {
                category = new PreferenceCategory(context);
                category.setTitle("Специальные возможности");
                screen.addPreference(category);
            }

            speechEnginePref = new Preference(context);
            speechEnginePref.setKey("pref_speech_engine");
            speechEnginePref.setTitle("Синтезатор речи для объявлений");
            speechEnginePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    showVoiceDialog();
                    return true;
                }
            });
            category.addPreference(speechEnginePref);

            speechRatePref = new Preference(context);
            speechRatePref.setKey("pref_speech_rate");
            speechRatePref.setTitle("Скорость речи");
            speechRatePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    showRateDialog();
                    return true;
                }
            });
            category.addPreference(speechRatePref);

            Preference test = new Preference(context);
            test.setKey("pref_speech_test");
            test.setTitle("Проверить синтезатор речи");
            test.setSummary("Произнести короткий пример выбранным голосом");
            test.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    android.content.Context context = getActivity();
                    if (context != null) {
                        previewEngine(WamSpeech.selectedEngine(context));
                    }
                    return true;
                }
            });
            category.addPreference(test);
            updateSpeechSummaries();
        }

        private void installTripSettings(PreferenceScreen screen) {
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            PreferenceCategory category = (PreferenceCategory) screen.findPreference("category_trip");
            if (category == null) {
                category = new PreferenceCategory(context);
                category.setTitle("Объявление остановок");
                screen.addPreference(category);
            }

            final CheckBoxPreference announceDistance = new CheckBoxPreference(context);
            announceDistance.setKey("pref_trip_announce_distance_ui");
            announceDistance.setTitle("Объявлять расстояние до остановки");
            announceDistance.setSingleLineTitle(false);
            announceDistance.setChecked(TripPrefs.announceDistance(context));
            announceDistance.setSummary(TripPrefs.announceDistance(context) ? "Включено" : "Выключено");
            announceDistance.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    boolean enabled = Boolean.TRUE.equals(value);
                    TripPrefs.setAnnounceDistance(context, enabled);
                    preference.setSummary(enabled ? "Включено" : "Выключено");
                    TripService.applyPrefs(context);
                    return true;
                }
            });
            category.addPreference(announceDistance);

            final Preference distancePref = new Preference(context);
            distancePref.setKey("pref_trip_approach_ui");
            distancePref.setTitle("Дистанция приближения");
            distancePref.setSingleLineTitle(false);
            distancePref.setSummary(approachSummary(TripPrefs.approachMeters(context)));
            distancePref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    showTripDistanceDialog(context, preference);
                    return true;
                }
            });
            category.addPreference(distancePref);

            final CheckBoxPreference announcePassed = new CheckBoxPreference(context);
            announcePassed.setKey("pref_trip_announce_passed_ui");
            announcePassed.setTitle("Объявлять проезд остановки");
            announcePassed.setSingleLineTitle(false);
            announcePassed.setChecked(TripPrefs.announcePassed(context));
            announcePassed.setSummary(TripPrefs.announcePassed(context) ? "Включено" : "Выключено");
            announcePassed.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    boolean enabled = Boolean.TRUE.equals(value);
                    TripPrefs.setAnnouncePassed(context, enabled);
                    preference.setSummary(enabled ? "Включено" : "Выключено");
                    TripService.applyPrefs(context);
                    return true;
                }
            });
            category.addPreference(announcePassed);

            final CheckBoxPreference onlyFavorites = new CheckBoxPreference(context);
            onlyFavorites.setKey("pref_trip_only_favorites_ui");
            onlyFavorites.setTitle("Только избранные остановки");
            onlyFavorites.setSingleLineTitle(false);
            onlyFavorites.setChecked(TripPrefs.onlyFavorites(context));
            onlyFavorites.setSummary(TripPrefs.onlyFavorites(context) ? "Включено" : "Выключено");
            onlyFavorites.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    boolean enabled = Boolean.TRUE.equals(value);
                    TripPrefs.setOnlyFavorites(context, enabled);
                    preference.setSummary(enabled ? "Включено" : "Выключено");
                    if (TripService.isRunning()) {
                        try {
                            context.startService(new Intent(context, TripService.class)
                                    .setAction(TripService.ACTION_RELOAD));
                        } catch (Throwable ignored) {
                        }
                    }
                    return true;
                }
            });
            category.addPreference(onlyFavorites);

            final CheckBoxPreference vibrate = new CheckBoxPreference(context);
            vibrate.setKey("pref_trip_vibrate_ui");
            vibrate.setTitle("Вибрация перед объявлением");
            vibrate.setSingleLineTitle(false);
            vibrate.setChecked(TripPrefs.vibrate(context));
            vibrate.setSummary(TripPrefs.vibrate(context) ? "Включено" : "Выключено");
            vibrate.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object value) {
                    boolean enabled = Boolean.TRUE.equals(value);
                    TripPrefs.setVibrate(context, enabled);
                    preference.setSummary(enabled ? "Включено" : "Выключено");
                    TripService.applyPrefs(context);
                    return true;
                }
            });
            category.addPreference(vibrate);
        }

        private void showTripDistanceDialog(final android.content.Context context,
                                            final Preference preference) {
            final int[] values = TripPrefs.APPROACH_VALUES;
            String[] items = new String[values.length];
            int current = TripPrefs.approachMeters(context);
            int checked = 0;
            for (int i = 0; i < values.length; i++) {
                items[i] = values[i] + " метров";
                if (values[i] == current) {
                    checked = i;
                }
            }
            new AlertDialog.Builder(context)
                    .setTitle("Дистанция приближения")
                    .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            TripPrefs.setApproachMeters(context, values[which]);
                            TripService.applyPrefs(context);
                            preference.setSummary(approachSummary(values[which]));
                            dialog.dismiss();
                        }
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        }

        private String approachSummary(int meters) {
            return "За сколько метров до следующей остановки один раз прозвучит предупреждение. "
                    + "Сейчас: " + meters + " метров.";
        }

        private void updateSpeechSummaries() {
            android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            if (speechEnginePref != null) {
                speechEnginePref.setSummary("Сейчас: " + WamSpeech.engineLabel(context,
                        WamSpeech.selectedEngine(context)));
            }
            if (speechRatePref != null) {
                speechRatePref.setSummary("Сейчас: " + WamSpeech.rateLabel(TripPrefs.speechRate(context)));
            }
        }

        private void showVoiceDialog() {
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            ArrayList<WamSpeech.EngineEntry> engines = WamSpeech.listEngines(context);
            final ArrayList<String> items = new ArrayList<>();
            final ArrayList<String> values = new ArrayList<>();
            items.add("Системный (по умолчанию)");
            values.add("");
            String current = WamSpeech.selectedEngine(context);
            int checked = current.isEmpty() ? 0 : -1;
            for (int i = 0; i < engines.size(); i++) {
                WamSpeech.EngineEntry engine = engines.get(i);
                items.add(engine.label);
                values.add(engine.packageName);
                if (engine.packageName.equals(current)) {
                    checked = items.size() - 1;
                }
            }
            if (checked < 0) {
                checked = 0;
            }
            new AlertDialog.Builder(context)
                    .setTitle("Синтезатор речи для объявлений")
                    .setSingleChoiceItems(items.toArray(new String[0]), checked,
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    String engine = values.get(which);
                                    TripPrefs.setTtsEngine(context, engine);
                                    updateSpeechSummaries();
                                    WamSpeech.apply(context);
                                    dialog.dismiss();
                                    if (!TripService.isRunning()) {
                                        previewEngine(engine);
                                    }
                                }
                            })
                    .setNegativeButton("Отмена", null)
                    .show();
        }

        private void showRateDialog() {
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            final float[] rates = TripPrefs.SPEECH_RATES;
            String[] items = new String[rates.length];
            int checked = 0;
            float current = TripPrefs.speechRate(context);
            float bestDiff = Float.MAX_VALUE;
            for (int i = 0; i < rates.length; i++) {
                items[i] = WamSpeech.rateLabel(rates[i]);
                float diff = Math.abs(rates[i] - current);
                if (diff < bestDiff) {
                    bestDiff = diff;
                    checked = i;
                }
            }
            new AlertDialog.Builder(context)
                    .setTitle("Скорость речи")
                    .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            TripPrefs.setSpeechRate(context, rates[which]);
                            updateSpeechSummaries();
                            WamSpeech.apply(context);
                            dialog.dismiss();
                        }
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        }

        private void previewEngine(String engine) {
            stopPreview();
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            final WamTripSpeech player;
            try {
                player = new WamTripSpeech(context, TripPrefs.speechRate(context), engine);
            } catch (Throwable error) {
                Toast.makeText(context, "Не удалось запустить синтезатор: "
                        + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
                return;
            }
            preview = player;
            speechHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (preview != player) {
                        return;
                    }
                    if (player.isFailed()) {
                        Toast.makeText(context, "Синтезатор речи не запустился.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (player.isLanguageMissing()) {
                        Toast.makeText(context, "Этот синтезатор не поддерживает русский язык.",
                                Toast.LENGTH_LONG).show();
                    }
                    player.speak("Проверка синтезатора речи. Следующая остановка «Площадь Победы».");
                }
            }, 1200L);
            speechHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (preview == player) {
                        player.shutdown();
                        preview = null;
                    }
                }
            }, 9000L);
        }

        private void stopPreview() {
            if (preview != null) {
                preview.stop();
                preview.shutdown();
                preview = null;
            }
        }

        @Override
        public void onPause() {
            stopPreview();
            super.onPause();
        }

        @Override
        public void onDestroy() {
            stopPreview();
            speechHandler.removeCallbacksAndMessages(null);
            super.onDestroy();
        }

        public static /* synthetic */ boolean lambda$onCreate$1(MyPreferenceFragment myPreferenceFragment, Preference preference, Object obj) {
            new AlertDialog.Builder(myPreferenceFragment.getActivity()).setMessage("Для применения темы необходим перезапуск приложения.").setPositiveButton("ОК", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$PrefActivity$MyPreferenceFragment$Es_173A4U_ZB_26Fn-SRLND9Srk
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    PrefActivity.MyPreferenceFragment.lambda$null$0(dialogInterface, i);
                }
            }).create().show();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$onCreate$2(EditTextPreference editTextPreference, Preference preference, Object obj) {
            try {
                float parseFloat = Float.parseFloat(obj.toString());
                if (parseFloat < 10.0f || parseFloat > 20.0f) {
                    Toast.makeText(preference.getContext(), "Размер должен быть числом от 10 до 20, например 14.5", 1).show();
                    return false;
                }
                editTextPreference.setSummary(obj.toString() + " единиц");
                TransportIconCreator.fontSize = 0.0f;
                return true;
            } catch (NumberFormatException unused) {
                Toast.makeText(preference.getContext(), "Размер должен быть числом от 10 до 20, например 14.5", 1).show();
                return false;
            }
        }

        private void updateGuestSummary() {
            if (PrefActivity.guestPref != null && getActivity() != null) {
                PrefActivity.guestPref.setSummary(PrefActivity.guestSummary(getActivity()));
            }
        }

        private void showGuestCityDialog() {
            android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            ArrayList<NewCity> cities = new GlobalDatabaseHelper(context).getAllCities();
            String[] items = new String[cities.size() + 1];
            for (int i = 0; i < cities.size(); i++) {
                items[i] = cities.get(i).getName();
            }
            items[cities.size()] = "Не выбирать гостевой город";
            new AlertDialog.Builder(context)
                    .setTitle("Гостевой город")
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            android.content.Context activity = getActivity();
                            if (activity == null) {
                                return;
                            }
                            if (which >= cities.size()) {
                                GuestCityPrefs.clearGuest(activity);
                                Toast.makeText(activity, "Гостевой город убран", 0).show();
                            } else {
                                GuestCityPrefs.setGuest(activity, cities.get(which).getId());
                                if (GuestCityPrefs.getGuest(activity).length() == 0) {
                                    Toast.makeText(activity, "Этот город уже основной", 0).show();
                                } else {
                                    Toast.makeText(activity, "Гостевой город: " + cities.get(which).getName(), 0).show();
                                }
                            }
                            updateGuestSummary();
                        }
                    })
                    .show();
        }

        private void showDeleteCityDialog() {
            final android.content.Context context = getActivity();
            if (context == null) {
                return;
            }
            final ArrayList<NewCity> cities = new GlobalDatabaseHelper(context).getAllCities();
            if (cities.isEmpty()) {
                Toast.makeText(context, "Нет скачанных городов", 0).show();
                return;
            }
            String[] items = new String[cities.size()];
            for (int i = 0; i < cities.size(); i++) {
                items[i] = cities.get(i).getName();
            }
            new AlertDialog.Builder(context)
                    .setTitle("Удалить скачанный город")
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            final android.content.Context activity = getActivity();
                            if (activity == null) {
                                return;
                            }
                            final NewCity city = cities.get(which);
                            String current = GlobalDatabaseHelper.getCurrentCityId(activity);
                            String guest = GuestCityPrefs.getGuest(activity);
                            String primary = GuestCityPrefs.getPrimary(activity);
                            if (city.getId().equals(current) || city.getId().equals(guest)
                                    || city.getId().equals(primary)) {
                                Toast.makeText(activity,
                                        "Это текущий, основной или гостевой город. Сначала переключитесь и смените гостевой город.",
                                        Toast.LENGTH_LONG).show();
                                return;
                            }
                            new AlertDialog.Builder(activity)
                                    .setTitle("Удалить город?")
                                    .setMessage("Удалить " + city.getName()
                                            + "? Вместе с ним удалятся его избранные остановки и списки маршрутов.")
                                    .setPositiveButton("Удалить", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            new GlobalDatabaseHelper(activity).deleteCity(city.getId());
                                            CityDatabaseHelper.deleteCityData(activity, city.getId());
                                            Toast.makeText(activity, "Город удалён: " + city.getName(),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .setNegativeButton("Отмена", null)
                                    .show();
                        }
                    })
                    .show();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        cityPref.setSummary(this.globalDB.getCityInfo(GlobalDatabaseHelper.getCurrentCityId(this)).getName());
        if (guestPref != null) {
            guestPref.setSummary(guestSummary(this));
        }
        super.onResume();
        WamInstaller.resume(this);
    }

    public static String guestSummary(android.content.Context context) {
        String guest = GuestCityPrefs.getGuest(context);
        if (guest.length() == 0) {
            return "Не выбран. Пункт переключения появится в боковом меню.";
        }
        NewCity city = new GlobalDatabaseHelper(context).getCityInfo(guest);
        String name = city == null ? guest : city.getName();
        return "Гостевой город: " + name + ". Пункт переключения — в боковом меню.";
    }
}
