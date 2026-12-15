package com.noillicedert.bus_unofficial_client.activities;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.trip.TripPrefs;
import com.noillicedert.bus_unofficial_client.trip.TripService;


/**
 * Экран «Объявление остановок».
 *
 * Крупная кнопка запускает поездку, ниже — состояние, следующая остановка,
 * последнее объявление и настройки озвучки. Всё управление доступно TalkBack:
 * подписи у кнопок и флажков, состояние поездки объявляется само (live region).
 */
public class TripActivity extends WamLowVisionActivity {

    private static final int REQUEST_LOCATION = 201;
    private static final int REQUEST_NOTIFICATIONS = 202;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView statusView;
    private TextView nextView;
    private TextView lastView;
    private TextView warningView;
    private Button startButton;
    private Button repeatButton;
    private Button nextButton;
    private CheckBox distanceCheck;
    private Button distancePick;
    private CheckBox passedCheck;
    private CheckBox onlyFavoritesCheck;
    private CheckBox vibrateCheck;

    private boolean notificationAsked;
    /** Прошлая поездка оборвалась без «Остановить» (службу выгрузила система). */
    private boolean interrupted;

    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            try {
                updateUi();
            } catch (Throwable ignored) {
            }
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle bundle) {
        // Тема выставляется до super.onCreate: иначе окно остаётся светлым,
        // а цвета текста берутся из тёмной темы — получаются белые надписи на белом.
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_trip);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarTR);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        statusView = (TextView) findViewById(R.id.trip_status);
        nextView = (TextView) findViewById(R.id.trip_next);
        lastView = (TextView) findViewById(R.id.trip_last);
        warningView = (TextView) findViewById(R.id.trip_warning);
        startButton = (Button) findViewById(R.id.trip_button);
        repeatButton = (Button) findViewById(R.id.trip_repeat);
        nextButton = (Button) findViewById(R.id.trip_next_button);
        distanceCheck = (CheckBox) findViewById(R.id.trip_announce_distance);
        distancePick = (Button) findViewById(R.id.trip_distance_pick);
        passedCheck = (CheckBox) findViewById(R.id.trip_announce_passed);
        onlyFavoritesCheck = (CheckBox) findViewById(R.id.trip_only_favorites);
        vibrateCheck = (CheckBox) findViewById(R.id.trip_vibrate);

        startButton.setOnClickListener(view -> onStartStopClicked());
        repeatButton.setOnClickListener(view -> sendAction(TripService.ACTION_REPEAT));
        nextButton.setOnClickListener(view -> sendAction(TripService.ACTION_NEXT));
        distanceCheck.setOnClickListener(view -> {
            TripPrefs.setAnnounceDistance(this, distanceCheck.isChecked());
            TripService.applyPrefs(this);
        });
        passedCheck.setOnClickListener(view -> {
            TripPrefs.setAnnouncePassed(this, passedCheck.isChecked());
            TripService.applyPrefs(this);
        });
        onlyFavoritesCheck.setChecked(TripPrefs.onlyFavorites(this));
        onlyFavoritesCheck.setOnClickListener(view -> {
            TripPrefs.setOnlyFavorites(this, onlyFavoritesCheck.isChecked());
            if (TripService.isRunning()) {
                sendAction(TripService.ACTION_RELOAD);
            }
        });
        vibrateCheck.setOnClickListener(view -> TripPrefs.setVibrate(this, vibrateCheck.isChecked()));
        distancePick.setOnClickListener(view -> showDistanceDialog());

        loadPrefsIntoViews();
        interrupted = !TripService.isRunning() && TripPrefs.isActive(this);
        if (interrupted) {
            TripPrefs.setActive(this, false);
        }
        updateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(poll);
        handler.post(poll);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(poll);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------------
    // Кнопки
    // ------------------------------------------------------------------

    private void onStartStopClicked() {
        if (TripService.isRunning()) {
            sendAction(TripService.ACTION_STOP);
        } else {
            startTrip();
        }
    }

    private void startTrip() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                // На Android 12+ можно выбрать «Примерно». Для остановок нужен точный доступ.
                showApproximatePermissionDialog();
                return;
            }
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && !notificationAsked
                && ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            notificationAsked = true;
            ActivityCompat.requestPermissions(this,
                    new String[]{"android.permission.POST_NOTIFICATIONS"}, REQUEST_NOTIFICATIONS);
            return;
        }
        launchService();
    }

    private void launchService() {
        interrupted = false;
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(TripService.ACTION_START);
            ContextCompat.startForegroundService(this, intent);
            handler.postDelayed(poll, 400L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось запустить объявления остановок: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    private void sendAction(String action) {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(action);
            startService(intent);
            handler.postDelayed(poll, 300L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось отправить команду: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startTrip();
            } else {
                showLocationPermissionDialog();
            }
            return;
        }
        if (requestCode == REQUEST_NOTIFICATIONS) {
            startTrip();
            return;
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void showLocationPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Нужен доступ к геолокации")
                .setMessage("Без геолокации приложение не знает, где вы находитесь, "
                        + "и не может объявлять остановки. Разрешите доступ в настройках приложения.")
                .setPositiveButton("Открыть настройки", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        openAppSettings();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showApproximatePermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Нужен точный доступ")
                .setMessage("Остановки объявляются за 250 метров, поэтому нужен точный доступ "
                        + "к геолокации, а не приблизительный. Разрешите «Точно» в настройках приложения.")
                .setPositiveButton("Открыть настройки", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        openAppSettings();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openAppSettings() {
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS",
                    Uri.parse("package:" + getPackageName()));
            intent.addCategory("android.intent.category.DEFAULT");
            intent.setFlags(268435456);
            startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------
    // Настройки
    // ------------------------------------------------------------------

    private void loadPrefsIntoViews() {
        distanceCheck.setChecked(TripPrefs.announceDistance(this));
        passedCheck.setChecked(TripPrefs.announcePassed(this));
        vibrateCheck.setChecked(TripPrefs.vibrate(this));
        updateDistanceLabel();
    }

    private void updateDistanceLabel() {
        distancePick.setText("Дистанция приближения: " + TripPrefs.approachMeters(this) + " метров");
    }

    private void showDistanceDialog() {
        final int[] values = TripPrefs.APPROACH_VALUES;
        String[] items = new String[values.length];
        int checked = 0;
        int current = TripPrefs.approachMeters(this);
        for (int i = 0; i < values.length; i++) {
            items[i] = values[i] + " метров";
            if (values[i] == current) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Дистанция приближения")
                .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        TripPrefs.setApproachMeters(TripActivity.this, values[which]);
                        TripService.applyPrefs(TripActivity.this);
                        updateDistanceLabel();
                        dialog.dismiss();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // ------------------------------------------------------------------
    // Состояние
    // ------------------------------------------------------------------

    private void updateUi() {
        TripService.Snapshot snapshot = TripService.snapshot();
        boolean running = snapshot.running;
        if (running) {
            interrupted = false;
        }

        setTextIfChanged(startButton, getString(running ? R.string.trip_stop : R.string.trip_start));
        repeatButton.setEnabled(running);
        nextButton.setEnabled(running);

        String warning = null;
        if (running && snapshot.speechFailed) {
            warning = "Синтезатор речи недоступен — объявления не озвучиваются. "
                    + "Проверьте синтез речи в настройках системы.";
        } else if (running && snapshot.speechLanguageMissing) {
            warning = "Выбранный синтезатор не поддерживает русский язык — объявления "
                    + "могут звучать неправильно. Выберите другой синтезатор.";
        }
        if (warning != null) {
            setTextIfChanged(warningView, warning);
            warningView.setVisibility(View.VISIBLE);
        } else {
            warningView.setVisibility(View.GONE);
        }

        String status = TripService.statusText(snapshot.status);
        if (running && snapshot.destinationName != null && snapshot.destinationName.length() > 0) {
            status = "Цель: «" + snapshot.destinationName + "»";
        }
        setTextIfChanged(statusView, status);

        if (running) {
            if (snapshot.destinationName != null && snapshot.destinationName.length() > 0) {
                if (snapshot.remainingStops >= 0) {
                    setTextIfChanged(nextView, "До цели осталось остановок: "
                            + snapshot.remainingStops);
                } else {
                    String destination = "До цели: «" + snapshot.destinationName + "»";
                    if (snapshot.destinationDistanceMeters > 0) {
                        destination += ", " + snapshot.destinationDistanceMeters + " м";
                    }
                    setTextIfChanged(nextView, destination);
                }
            } else if (snapshot.nextName != null && snapshot.nextDistanceMeters > 0) {
                setTextIfChanged(nextView, "Следующая остановка: «" + snapshot.nextName + "», "
                        + snapshot.nextDistanceMeters + " м");
            } else {
                setTextIfChanged(nextView, "Ищу остановки поблизости…");
            }
        } else {
            setTextIfChanged(nextView, "");
        }

        if (snapshot.lastAnnouncement != null && !snapshot.lastAnnouncement.isEmpty()) {
            setTextIfChanged(lastView, "Последнее объявление: " + snapshot.lastAnnouncement);
        } else if (!running && interrupted) {
            setTextIfChanged(lastView, "Предыдущая поездка была прервана. Начните заново.");
        } else {
            setTextIfChanged(lastView, "");
        }
    }

    private static void setTextIfChanged(TextView view, String text) {
        if (view == null) {
            return;
        }
        CharSequence current = view.getText();
        if (current == null || !current.toString().contentEquals(text)) {
            view.setText(text);
        }
    }
}
