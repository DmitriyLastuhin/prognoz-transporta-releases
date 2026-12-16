package com.noillicedert.bus_unofficial_client.activities;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.CityUrl;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.recycler.CityPickerAdapter;
import com.noillicedert.bus_unofficial_client.utils.CityDownloader;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
/* loaded from: classes.dex */
public class CityPickerActivity extends WamLowVisionActivity {
    private ArrayList<CityUrl> cities;
    private boolean firstStart;
    private Disposable mDisposable;
    private ProgressDialog mProgressDialog;
    private String migrationFrom;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_city_picker);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        getSupportActionBar().setTitle(getString(R.string.city_picker));
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.cities_r);
        this.firstStart = isFirstStart();
        if (!this.firstStart) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, 1, false));
        this.mProgressDialog = new ProgressDialog(this);
        this.mProgressDialog.setIndeterminate(true);
        this.mProgressDialog.setProgressStyle(1);
        this.mProgressDialog.setCancelable(true);
        this.mProgressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$-_suWCEe0bdVoKCfzdMuwjIhWEI
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                CityPickerActivity.this.disposeSubscription();
            }
        });
        CityPickerAdapter.ViewHolder.RecyclerItemClicks recyclerItemClicks = new CityPickerAdapter.ViewHolder.RecyclerItemClicks() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$fcXlqMUjAUCvmjvXFMNASh3Zo1c
            @Override // com.noillicedert.bus_unofficial_client.recycler.CityPickerAdapter.ViewHolder.RecyclerItemClicks
            public final void onViewClick(View view, CityUrl cityUrl) {
                CityPickerActivity.lambda$onCreate$3(CityPickerActivity.this, view, cityUrl);
            }
        };
        this.migrationFrom = getIntent().getStringExtra("migration");
        if (bundle != null) {
            this.cities = bundle.getParcelableArrayList("cities");
        } else {
            this.cities = getAvailableCities(this);
        }
        if (this.migrationFrom != null) {
            migrate(this.migrationFrom);
        }
        recyclerView.setAdapter(new CityPickerAdapter(this.cities, recyclerItemClicks));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, 1));
    }

    public static /* synthetic */ void lambda$onCreate$3(final CityPickerActivity cityPickerActivity, View view, final CityUrl cityUrl) {
        final GlobalDatabaseHelper globalDatabaseHelper = new GlobalDatabaseHelper(cityPickerActivity);
        if (globalDatabaseHelper.isCityExist(cityUrl.getName())) {
            AlertDialog.Builder builder = new AlertDialog.Builder(cityPickerActivity);
            builder.setMessage("Файлы для города " + cityUrl.getName() + " уже были загружены раньше. Загрузить повторно?").setPositiveButton("Обновить город", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$mcVFK_yXpyePprlzb6Vsr2GKIys
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    cityPickerActivity.updateExistingData(cityUrl);
                }
            }).setNegativeButton("Выбрать без загрузки", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$brmJTGNDBEpE5TbmJR1O1YLlEDY
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    cityPickerActivity.changeCurrentCity(cityUrl, globalDatabaseHelper);
                }
            }).show();
            return;
        }
        cityPickerActivity.downloadAndSave(cityUrl);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeCurrentCity(CityUrl cityUrl, GlobalDatabaseHelper globalDatabaseHelper) {
        GlobalDatabaseHelper.setCurrentCityId(this, globalDatabaseHelper.getCityIdByName(cityUrl.getName()));
        Toast.makeText(this, "Город изменён", 1).show();
        setResult(RESULT_OK);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disposeSubscription() {
        if (this.mDisposable != null) {
            this.mDisposable.dispose();
            this.mDisposable = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSubscription(Disposable disposable) {
        disposeSubscription();
        this.mDisposable = disposable;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        disposeSubscription();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateExistingData(CityUrl cityUrl) {
        showProgress(CityDownloader.reactiveUpdate(getApplicationContext(), cityUrl.getName(), cityUrl.getUrl(), cityUrl.isSecure()));
    }

    private void showProgress(Observable<CityDownloader.ProgressInfo> observable) {
        observable.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Observer<CityDownloader.ProgressInfo>() { // from class: com.noillicedert.bus_unofficial_client.activities.CityPickerActivity.1
            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
                CityPickerActivity.this.saveSubscription(disposable);
                CityPickerActivity.this.mProgressDialog.setMessage("Загрузка сведений");
                CityPickerActivity.this.mProgressDialog.show();
            }

            @Override // io.reactivex.Observer
            public void onNext(CityDownloader.ProgressInfo progressInfo) {
                CityPickerActivity.this.mProgressDialog.setIndeterminate(false);
                CityPickerActivity.this.mProgressDialog.setMessage(progressInfo.message);
                CityPickerActivity.this.mProgressDialog.setMax(progressInfo.max);
                CityPickerActivity.this.mProgressDialog.setProgress(progressInfo.progress);
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
                CityPickerActivity.this.mProgressDialog.dismiss();
                if (CityPickerActivity.this.firstStart || CityPickerActivity.this.migrationFrom != null) {
                    CityPickerActivity.this.finish();
                }
                CityPickerActivity cityPickerActivity = CityPickerActivity.this;
                Toast.makeText(cityPickerActivity, "Ошибка во время загрузки данных: " + th.getMessage(), 1).show();
            }

            @Override // io.reactivex.Observer
            public void onComplete() {
                CityPickerActivity.this.mProgressDialog.dismiss();
                CityPickerActivity.this.setResult(RESULT_OK);
                CityPickerActivity.this.finish();
                Toast.makeText(CityPickerActivity.this, "Данные для города сохранены", 1).show();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void migrate(final String str) {
        if (!isNetworkAvailable()) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Отсутствует доступ к интернету");
            builder.setMessage("Чтобы перейти на новую версию, необходимо подключение к интернету.\nПроверьте его наличие и нажмите \"ОК\".");
            builder.setPositiveButton("ОК", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$keS8c4pbUtOx8h_Huj2KH29M5Dg
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    CityPickerActivity.this.migrate(str);
                }
            });
            builder.create().show();
            return;
        }
        showProgress(CityDownloader.reactiveMigration(this, str, this.cities));
    }

    private void downloadAndSave(CityUrl cityUrl) {
        showProgress(CityDownloader.reactiveInitialization(this, cityUrl.getName(), cityUrl.getUrl(), cityUrl.isSecure()));
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putParcelableArrayList("cities", this.cities);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        finish();
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.firstStart) {
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.HOME");
            intent.setFlags(268435456);
            startActivity(intent);
            return;
        }
        super.onBackPressed();
    }

    private boolean isFirstStart() {
        return GlobalDatabaseHelper.getCurrentCityId(this) == null;
    }

    public static String readAllData(InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        while (true) {
            String readLine = bufferedReader.readLine();
            if (readLine != null) {
                sb.append(readLine);
            } else {
                bufferedReader.close();
                return sb.toString();
            }
        }
    }

    private static ArrayList<CityUrl> getAvailableCities(Context context) {
        ArrayList<CityUrl> arrayList = new ArrayList<>();
        try {
            JSONArray jSONArray = new JSONArray(readAllData(context.getResources().openRawResource(R.raw.cities)));
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                arrayList.add(new CityUrl(jSONObject.getString("name"), jSONObject.getString("url"), jSONObject.optBoolean("secure")));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (JSONException e2) {
            e2.printStackTrace();
        }
        Collections.sort(arrayList, new Comparator() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$CityPickerActivity$ckiXnR69WZSNujw8iJ-3CpKzcuo
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compareTo;
                compareTo = ((CityUrl) obj).getName().compareTo(((CityUrl) obj2).getName());
                return compareTo;
            }
        });
        return arrayList;
    }

    public static void checkAndUpdateCityUrl(NewCity newCity, GlobalDatabaseHelper globalDatabaseHelper, Context context) {
        Iterator<CityUrl> it = getAvailableCities(context).iterator();
        while (it.hasNext()) {
            CityUrl next = it.next();
            if (next.getName().equals(newCity.getName()) && !next.getUrl().equals(newCity.getUrl())) {
                globalDatabaseHelper.updateUrl(newCity.getId(), next.getUrl(), next.isSecure());
                newCity.setUrl(next.getUrl(), next.isSecure());
            }
        }
    }

    private boolean isNetworkAvailable() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) getSystemService("connectivity")).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}
