package com.noillicedert.bus_unofficial_client.activities;

import android.content.DialogInterface;
import android.os.Bundle;
import android.preference.EditTextPreference;
import android.preference.Preference;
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
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.activities.PrefActivity;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.TransportIconCreator;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class PrefActivity extends AppCompatActivity {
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
        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ void lambda$null$0(DialogInterface dialogInterface, int i) {
        }

        @Override // android.preference.PreferenceFragment, android.app.Fragment
        public void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            addPreferencesFromResource(R.xml.pref);
            PreferenceScreen preferenceScreen = getPreferenceScreen();
            WamSettings.install(preferenceScreen);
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
            return "Не выбран. Кнопка переключения появится на главном экране.";
        }
        NewCity city = new GlobalDatabaseHelper(context).getCityInfo(guest);
        String name = city == null ? guest : city.getName();
        return "Гостевой город: " + name + ". Кнопка переключения — на главном экране.";
    }
}
