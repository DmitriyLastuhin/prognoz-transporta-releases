package com.noillicedert.bus_unofficial_client.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.CityDownloader;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
/* loaded from: classes.dex */
public class UnknownRouteActivity extends WamLowVisionActivity {
    private Disposable mDisposable;
    private ProgressDialog mProgressDialog;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_unknown_route);
        int intExtra = getIntent().getIntExtra("routeId", -1);
        int intExtra2 = getIntent().getIntExtra("routeType", 1);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbarUR));
        ActionBar supportActionBar = getSupportActionBar();
        supportActionBar.setDisplayHomeAsUpEnabled(true);
        supportActionBar.setTitle("Неизвестный маршрут");
        this.mProgressDialog = new ProgressDialog(this);
        this.mProgressDialog.setIndeterminate(true);
        this.mProgressDialog.setProgressStyle(1);
        this.mProgressDialog.setCancelable(true);
        this.mProgressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$UnknownRouteActivity$GWlj8UjvjTT2vDUBveBKlSWxDCw
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                UnknownRouteActivity.this.disposeSubscription();
            }
        });
        ((TextView) findViewById(R.id.errorText)).setText(String.format(getString(R.string.route_not_found), Storage.getRouteNameOfType(this, intExtra2, true).toLowerCase(), Integer.valueOf(intExtra)));
        ((Button) findViewById(R.id.but_check_updates)).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$UnknownRouteActivity$awuLOnGE321ywruUv-kdJaqSeVM
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UnknownRouteActivity.this.updateCityData();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        disposeSubscription();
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

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCityData() {
        NewCity cityInfo = new GlobalDatabaseHelper(this).getCityInfo(GlobalDatabaseHelper.getCurrentCityId(this));
        showProgress(CityDownloader.reactiveUpdate(getApplicationContext(), cityInfo.getName(), cityInfo.getUrl(), cityInfo.isSecured()));
    }

    private void showProgress(Observable<CityDownloader.ProgressInfo> observable) {
        observable.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Observer<CityDownloader.ProgressInfo>() { // from class: com.noillicedert.bus_unofficial_client.activities.UnknownRouteActivity.1
            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
                UnknownRouteActivity.this.saveSubscription(disposable);
                UnknownRouteActivity.this.mProgressDialog.setMessage("Загрузка сведений");
                UnknownRouteActivity.this.mProgressDialog.show();
            }

            @Override // io.reactivex.Observer
            public void onNext(CityDownloader.ProgressInfo progressInfo) {
                UnknownRouteActivity.this.mProgressDialog.setIndeterminate(false);
                UnknownRouteActivity.this.mProgressDialog.setMessage(progressInfo.message);
                UnknownRouteActivity.this.mProgressDialog.setMax(progressInfo.max);
                UnknownRouteActivity.this.mProgressDialog.setProgress(progressInfo.progress);
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
                UnknownRouteActivity.this.mProgressDialog.dismiss();
                UnknownRouteActivity unknownRouteActivity = UnknownRouteActivity.this;
                Toast.makeText(unknownRouteActivity, "Ошибка во время загрузки данных: " + th.getMessage(), 1).show();
            }

            @Override // io.reactivex.Observer
            public void onComplete() {
                UnknownRouteActivity.this.mProgressDialog.dismiss();
                Toast.makeText(UnknownRouteActivity.this, "Следующий прогноз будет содержать обновлённые данные.", 1).show();
                UnknownRouteActivity.this.finish();
            }
        });
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        finish();
        return super.onOptionsItemSelected(menuItem);
    }
}
