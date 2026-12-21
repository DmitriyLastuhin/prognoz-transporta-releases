package com.noillicedert.bus_unofficial_client.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamTripStops;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.recycler.TripStopAdapter;
import com.noillicedert.bus_unofficial_client.recycler.WamForecastA11y;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Экран «Следующие остановки этого рейса».
 *
 * Для выбранной машины запрашивает getVehicleForecasts.php и показывает
 * оставшиеся остановки в порядке времени прибытия — от ближайшей до конечной.
 * Список берётся только из ответа сервера; геометрия маршрута и локальная
 * база остановок для его построения не используются.
 */
public class TripStopsActivity extends WamLowVisionActivity {
    public static final String EXTRA_VEHICLE_ID = "vehicleId";
    public static final String EXTRA_ROUTE_TYPE = "vehicleRouteType";
    public static final String EXTRA_CITY_ID = "vehicleCityId";
    public static final String EXTRA_ROUTE_NAME = "routeName";
    public static final String EXTRA_BOARD = "boardNumber";
    public static final String EXTRA_DIRECTION = "direction";

    private String vehicleId = "";
    private String cityId = "";
    private int routeType;
    private boolean loading;
    private ExecutorService executor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private RecyclerView list;
    private TripStopAdapter adapter;
    private TextView info;
    private TextView summary;
    private TextView status;
    private ProgressBar progress;
    private Button refresh;

    public static void start(Context context, Transport transport, String cityId) {
        if (context == null || transport == null || transport.route == null) {
            return;
        }
        start(context, transport.route, transport.vehicleId, transport.gosNum,
                transport.direction, cityId);
    }

    public static void start(Context context, NewRoute route, String vehicleId,
                             String board, String direction, String cityId) {
        if (context == null || route == null) {
            return;
        }
        String id = vehicleId == null ? "" : vehicleId.trim();
        if (id.length() == 0) {
            return;
        }
        String routeName = route.getType() + "-" + route.getNum();
        String readableRoute = WamForecastA11y.routeOf(routeName);
        if (readableRoute != null && readableRoute.trim().length() > 0) {
            routeName = readableRoute.trim();
        }
        Intent intent = new Intent(context, TripStopsActivity.class);
        intent.putExtra(EXTRA_VEHICLE_ID, id);
        intent.putExtra(EXTRA_ROUTE_TYPE, route.getRouteId().getSimpleType());
        intent.putExtra(EXTRA_CITY_ID, cityId == null ? "" : cityId);
        intent.putExtra(EXTRA_ROUTE_NAME, routeName);
        intent.putExtra(EXTRA_BOARD, board == null ? "" : board.trim());
        intent.putExtra(EXTRA_DIRECTION, direction == null ? "" : direction.trim());
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_trip_stops);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarS);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Следующие остановки");
        }

        this.list = (RecyclerView) findViewById(R.id.trip_stops_list);
        this.info = (TextView) findViewById(R.id.trip_stops_info);
        this.summary = (TextView) findViewById(R.id.trip_stops_summary);
        this.status = (TextView) findViewById(R.id.trip_stops_status);
        this.progress = (ProgressBar) findViewById(R.id.trip_stops_progress);
        this.refresh = (Button) findViewById(R.id.trip_stops_refresh);

        this.vehicleId = clean(getIntent().getStringExtra(EXTRA_VEHICLE_ID));
        this.cityId = clean(getIntent().getStringExtra(EXTRA_CITY_ID));
        this.routeType = getIntent().getIntExtra(EXTRA_ROUTE_TYPE, 0);
        String routeName = clean(getIntent().getStringExtra(EXTRA_ROUTE_NAME));
        String board = clean(getIntent().getStringExtra(EXTRA_BOARD));
        String direction = clean(getIntent().getStringExtra(EXTRA_DIRECTION));
        this.info.setText(buildInfo(routeName, board, direction));
        this.info.setVisibility(this.info.getText().length() == 0 ? View.GONE : View.VISIBLE);

        this.adapter = new TripStopAdapter();
        this.list.setLayoutManager(new LinearLayoutManager(this));
        this.list.addItemDecoration(
                new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        this.list.setAdapter(this.adapter);

        this.refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadStops();
            }
        });

        if (this.vehicleId.length() == 0) {
            this.refresh.setEnabled(false);
            showError("Не удалось определить машину для этого рейса.");
            return;
        }
        this.executor = Executors.newSingleThreadExecutor();
        loadStops();
    }

    private String buildInfo(String routeName, String board, String direction) {
        StringBuilder text = new StringBuilder();
        if (routeName.length() > 0) {
            appendInfo(text, "Рейс: " + routeName);
        }
        if (board.length() > 0) {
            appendInfo(text, "Машина: " + board);
        }
        if (direction.length() > 0) {
            appendInfo(text, "Направление: " + direction);
        }
        return text.toString();
    }

    private void appendInfo(StringBuilder text, String value) {
        if (text.length() > 0) {
            text.append(". ");
        }
        text.append(value);
    }

    private void loadStops() {
        if (this.loading || this.executor == null) {
            return;
        }
        String url;
        try {
            GlobalDatabaseHelper database = new GlobalDatabaseHelper(this);
            String id = this.cityId.length() > 0
                    ? this.cityId : GlobalDatabaseHelper.getCurrentCityId(this);
            NewCity city = database.getCityInfo(id);
            if (city == null) {
                city = database.getCityInfo(GlobalDatabaseHelper.getCurrentCityId(this));
            }
            if (city == null) {
                showError("Не удалось определить город для прогноза рейса.");
                return;
            }
            url = city.getVehicleForecastUrl(this.vehicleId, String.valueOf(this.routeType));
        } catch (Throwable error) {
            showError("Не удалось подготовить запрос прогноза рейса. Попробуйте ещё раз.");
            return;
        }

        final boolean hadStops = this.adapter.getItemCount() > 0;
        this.loading = true;
        this.refresh.setEnabled(false);
        this.progress.setVisibility(View.VISIBLE);
        this.status.setVisibility(View.VISIBLE);
        if (hadStops) {
            this.status.setText("Обновляю прогноз…");
        } else {
            this.list.setVisibility(View.GONE);
            this.summary.setVisibility(View.GONE);
            this.status.setText("Запрашиваю прогноз рейса…");
        }

        final String requestUrl = url;
        this.executor.execute(new Runnable() {
            @Override
            public void run() {
                String response = "";
                try {
                    response = HtmlHelper.getResponse(new URL(requestUrl));
                } catch (Throwable ignored) {
                }
                final String body = response;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        handleResponse(body);
                    }
                });
            }
        });
    }

    private void handleResponse(String body) {
        this.loading = false;
        this.refresh.setEnabled(true);
        this.progress.setVisibility(View.GONE);
        List<WamTripStops.Stop> stops;
        try {
            stops = WamTripStops.parse(body);
        } catch (Throwable error) {
            if (this.adapter.getItemCount() > 0) {
                this.status.setVisibility(View.VISIBLE);
                this.status.setText("Не удалось обновить прогноз. Показаны ранее полученные остановки.");
            } else {
                showError("Не удалось получить прогноз рейса. Проверьте подключение к интернету и нажмите «Обновить».");
            }
            return;
        }

        this.adapter.setStops(stops);
        if (stops.isEmpty()) {
            this.list.setVisibility(View.GONE);
            this.summary.setVisibility(View.GONE);
            this.status.setVisibility(View.VISIBLE);
            this.status.setText("Сервер не прислал оставшиеся остановки. Возможно, рейс уже завершён.");
            return;
        }

        this.list.setVisibility(View.VISIBLE);
        this.status.setVisibility(View.GONE);
        this.summary.setText(WamTripStops.summary(stops));
        this.summary.setVisibility(View.VISIBLE);
        this.list.scrollToPosition(0);
    }

    private void showError(String message) {
        this.loading = false;
        this.refresh.setEnabled(this.vehicleId.length() > 0);
        this.progress.setVisibility(View.GONE);
        this.list.setVisibility(View.GONE);
        this.summary.setVisibility(View.GONE);
        this.status.setVisibility(View.VISIBLE);
        this.status.setText(message);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        this.loading = false;
        this.mainHandler.removeCallbacksAndMessages(null);
        if (this.executor != null) {
            this.executor.shutdownNow();
            this.executor = null;
        }
        super.onDestroy();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
