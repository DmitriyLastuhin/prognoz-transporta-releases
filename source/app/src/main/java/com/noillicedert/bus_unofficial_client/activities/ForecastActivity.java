package com.noillicedert.bus_unofficial_client.activities;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.os.PowerManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.StopWatchService;
import com.noillicedert.bus_unofficial_client.WamPermissions;
import com.noillicedert.bus_unofficial_client.WamA11yFocus;
import com.noillicedert.bus_unofficial_client.WamA11yScreens;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamSpeech;
import com.noillicedert.bus_unofficial_client.WamHeaderA11y;
import com.noillicedert.bus_unofficial_client.WamMapA11y;
import com.noillicedert.bus_unofficial_client.WamReminder;
import com.noillicedert.bus_unofficial_client.WamReminderService;
import com.noillicedert.bus_unofficial_client.WamReminderStore;
import com.noillicedert.bus_unofficial_client.WamVehicleCardA11y;
import com.noillicedert.bus_unofficial_client.activities.ForecastActivity;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.MergedRoutesList;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.entities.TransportMarkerInfo;
import com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment;
import com.noillicedert.bus_unofficial_client.recycler.ForecastListAdapter;
import com.noillicedert.bus_unofficial_client.recycler.WamForecastA11y;
import com.noillicedert.bus_unofficial_client.trip.Journey;
import com.noillicedert.bus_unofficial_client.trip.JourneyPlanner;
import com.noillicedert.bus_unofficial_client.trip.RoutePath;
import com.noillicedert.bus_unofficial_client.trip.TripPrefs;
import com.noillicedert.bus_unofficial_client.trip.TripService;
import com.noillicedert.bus_unofficial_client.trip.WamTripSpeech;
import com.noillicedert.bus_unofficial_client.utils.ForecastCache;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import com.noillicedert.bus_unofficial_client.utils.PreferenceStorage;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.WamEta;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.net.URL;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.TreeMap;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONObject;
/* loaded from: classes.dex */
public class ForecastActivity extends WamLowVisionActivity implements TransportMapFragment.OnFragmentInteractionListener {
    private final int REQUEST_CODE_STORAGE_PERMISSION = 123;
    private static final int REQUEST_TRIP_LOCATION = 301;
    private static final int REQUEST_TRIP_NOTIFICATIONS = 302;
    private static final int REQUEST_STOPWATCH_NOTIFICATIONS = 303;
    private static final int REQUEST_REMINDER_NOTIFICATIONS = 304;
    private static final long CACHE_MAX_AGE_MS = 5L * 60L * 1000L;
    private Timer autoUpdateTimer;
    private NewCity cityConfig;
    private CityDatabaseHelper cityDB;
    private RoutesList filter;
    private GetVehicles getVehiclesTask;
    private ForecastListAdapter mAdapter;
    private BottomSheetBehavior mBottomSheetBehavior;
    private Calendar mCalendar;
    private TextView mLastUpdate;
    private TextView mNoTransport;
    private TextView mOfflineBanner;
    private RecyclerView mRecyclerView;
    private SwipeRefreshLayout mSwipeLayout;
    private Toolbar mToolbar;
    private TextView mToolbarSubtitle;
    private TextView mToolbarTitle;
    private TransportMapFragment mapFragment;
    private boolean progressIsShow;
    private TextView rGos;
    private TextView rName;
    private TextView rStop;
    private TextView rTime;
    private NewStop stop;
    private TabHost tabs;
    private ArrayList<Transport> transportForMap;
    private int updateIntervalSec;
    public boolean wamAnnounceResult;
    private long lastCacheAnnouncedAt = -1L;
    private WamTripSpeech announcementSpeech;
    private String announcementSpeechEngine = "";
    private float announcementSpeechRate = -1.0f;

    /** Крупная кнопка «Начать поездку» внизу экрана прогноза остановки. */
    private Button tripButton;
    private Button tripDestinationButton;
    private TextView tripStatus;
    private NewStop pendingDestination;
    private NewRoute pendingRoute;
    private RoutePath pendingPath;
    private Journey pendingJourney;
    private WamReminder pendingReminder;
    private boolean tripNotificationAsked;
    private final Handler tripHandler = new Handler(Looper.getMainLooper());
    private final Runnable tripPoll = new Runnable() {
        @Override
        public void run() {
            try {
                updateTripButton();
            } catch (Throwable ignored) {
            }
            tripHandler.postDelayed(this, 1500L);
        }
    };

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showAdditionalTransportDialog$3(DialogInterface dialogInterface, int i) {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showAdditionalTransportDialog$4(DialogInterface dialogInterface, int i) {
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(NewStop newStop) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        String forecastCityId = getIntent().getStringExtra("cityId");
        GlobalDatabaseHelper globalDatabase = new GlobalDatabaseHelper(this);
        if (forecastCityId == null || forecastCityId.length() == 0
                || !globalDatabase.isCityInDB(forecastCityId)) {
            forecastCityId = GlobalDatabaseHelper.getCurrentCityId(this);
        }
        this.cityDB = CityDatabaseHelper.getInstance(this, forecastCityId);
        this.cityConfig = globalDatabase.getCityInfo(forecastCityId);
        initUI();
        Toolbar.OnMenuItemClickListener onMenuItemClickListener = getOnMenuItemClickListener();
        this.mCalendar = GregorianCalendar.getInstance();
        this.mToolbar.setOnMenuItemClickListener(onMenuItemClickListener);
        this.transportForMap = new ArrayList<>();
        int intExtra = getIntent().getIntExtra(" stId", 88);
        String stringExtra = getIntent().getStringExtra("stType");
        boolean booleanExtra = getIntent().getBooleanExtra("isFav", false);
        this.updateIntervalSec = PreferenceStorage.getAutoUpdateInterval(this);
        if (booleanExtra) {
            FavoriteStop favoriteStation = this.cityDB.getFavoriteStation(new StopId(intExtra, stringExtra));
            this.stop = favoriteStation;
            this.filter = favoriteStation.getFilter();
        } else {
            this.stop = this.cityDB.getStation(intExtra, Integer.parseInt(stringExtra));
            this.filter = null;
        }
        this.mToolbarTitle.setText(this.stop.getName());
        this.mToolbarSubtitle.setText(this.stop.getDescr());
        WamHeaderA11y.installStopHeader(this);
        updateTripButton();
        focusUpButtonForTalkBack();
        announceStopForTalkBack();
    }

    /** При открытии остановки TalkBack называет, на какую остановку зашли. */
    private void announceStopForTalkBack() {
        try {
            if (this.stop == null) {
                return;
            }
            String name = this.stop.getName();
            String descr = this.stop.getDescr();
            StringBuilder message = new StringBuilder();
            if (name != null && name.trim().length() > 0) {
                message.append("Остановка: ").append(name.trim());
            }
            if (descr != null && descr.trim().length() > 0) {
                if (message.length() > 0) {
                    message.append(", ");
                }
                message.append(descr.trim());
            }
            if (message.length() == 0) {
                return;
            }
            final String text = message.toString();
            final View decor = getWindow().getDecorView();
            decor.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!isFinishing() && !isDestroyed()) {
                            decor.announceForAccessibility(text);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, 950L);
        } catch (Throwable ignored) {
        }
    }

    /** При открытии остановки TalkBack начинает с кнопки «Перейти вверх». */
    private void focusUpButtonForTalkBack() {
        try {
            final View up = findViewWithDescription(this.mToolbar, "Перейти вверх");
            if (up == null) {
                return;
            }
            up.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!isFinishing() && !isDestroyed() && up.isAttachedToWindow()
                                && !up.isAccessibilityFocused()) {
                            up.performAccessibilityAction(
                                    AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, 450L);
        } catch (Throwable ignored) {
        }
    }

    private static View findViewWithDescription(View view, String description) {
        if (view == null) {
            return null;
        }
        CharSequence own = view.getContentDescription();
        if (own != null && description.contentEquals(own)) {
            return view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findViewWithDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private Toolbar.OnMenuItemClickListener getOnMenuItemClickListener() {
        return new Toolbar.OnMenuItemClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$QG9B7gYAt-J9dayaob_Xmi4mbNQ
            @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                return ForecastActivity.lambda$getOnMenuItemClickListener$0(ForecastActivity.this, menuItem);
            }
        };
    }

    public static /* synthetic */ boolean lambda$getOnMenuItemClickListener$0(ForecastActivity forecastActivity, MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case R.id.action_add_transport /* 2131361806 */:
                forecastActivity.showAdditionalTransportDialog();
                break;
            case R.id.action_autorefresh /* 2131361807 */:
                boolean z = !menuItem.isChecked();
                PreferenceStorage.setForecastAutoUpdateEnabled(forecastActivity, z);
                menuItem.setChecked(z);
                if (menuItem.isChecked()) {
                    forecastActivity.refreshData();
                    break;
                } else {
                    forecastActivity.autoUpdateTimer.cancel();
                    break;
                }
            case R.id.action_favorite /* 2131361821 */:
                if (forecastActivity.cityDB.isFavoriteStop(forecastActivity.stop)) {
                    forecastActivity.cityDB.deleteFavoriteStop(forecastActivity.stop);
                    Toast.makeText(forecastActivity, forecastActivity.getString(R.string.fav_stop_deleted, new Object[]{forecastActivity.stop.getName()}), 0).show();
                    menuItem.setIcon(Storage.getColoredDrawable(forecastActivity, R.drawable.all_staroutlined_24dp, R.color.icons));
                    menuItem.setTitle(R.string.add_to_fav);
                    break;
                } else {
                    forecastActivity.cityDB.insertFavoriteStop(forecastActivity.stop);
                    Toast.makeText(forecastActivity, forecastActivity.getString(R.string.fav_stop_added, new Object[]{forecastActivity.stop.getName()}), 0).show();
                    menuItem.setIcon(Storage.getColoredDrawable(forecastActivity, R.drawable.all_starfilled_24dp, R.color.favorite));
                    menuItem.setTitle(R.string.delete_from_fav);
                    break;
                }
            case R.id.action_filter /* 2131361822 */:
                forecastActivity.showFilterDialog();
                break;
            case R.id.action_refresh /* 2131361830 */:
                forecastActivity.wamAnnounceResult = true;
                forecastActivity.refreshData();
                break;
            default:
                forecastActivity.finish();
                break;
        }
        return false;
    }

    private void showAdditionalTransportDialog() {
        final ArrayList<RoutesList> routesTypesAmountInRList = this.cityDB.getRoutesTypesAmountInRList();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (routesTypesAmountInRList.size() > 0) {
            final MergedRoutesList mergedRoutesListForStop = this.cityDB.getMergedRoutesListForStop(this.stop.getStopId());
            String[] strArr = new String[routesTypesAmountInRList.size()];
            final boolean[] zArr = new boolean[routesTypesAmountInRList.size()];
            for (int i = 0; i < routesTypesAmountInRList.size(); i++) {
                strArr[i] = routesTypesAmountInRList.get(i).getName();
                zArr[i] = mergedRoutesListForStop.containsRoutesList(routesTypesAmountInRList.get(i).getId());
            }
            builder.setTitle("Выберите список для добавления маршрутов");
            builder.setMultiChoiceItems(strArr, zArr, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$44SvxmfROkg_0l9pBGwAK9BYgMk
                @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                public final void onClick(DialogInterface dialogInterface, int i2, boolean z) {
                    ForecastActivity.lambda$showAdditionalTransportDialog$1(zArr, dialogInterface, i2, z);
                }
            });
            builder.setPositiveButton("ОК", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$SHT57AHt_TKnzC6k6c72JpymCLc
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    ForecastActivity.lambda$showAdditionalTransportDialog$2(ForecastActivity.this, routesTypesAmountInRList, zArr, mergedRoutesListForStop, dialogInterface, i2);
                }
            });
            builder.setNegativeButton("Отмена", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$BxLPtAQupEbWtBP9FYGIJBMx3GM
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    ForecastActivity.lambda$showAdditionalTransportDialog$3(dialogInterface, i2);
                }
            });
        } else {
            builder.setTitle("Списки маршрутов не найдены");
            builder.setMessage("Для отображения на карте дополнительного транспорта необходимо создать список маршрутов.");
            builder.setPositiveButton("ОК", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$OR_LTU4xh-esDLPtxCczac4aI2I
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    ForecastActivity.lambda$showAdditionalTransportDialog$4(dialogInterface, i2);
                }
            });
        }
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showAdditionalTransportDialog$1(boolean[] zArr, DialogInterface dialogInterface, int i, boolean z) {
        zArr[i] = z;
    }

    public static /* synthetic */ void lambda$showAdditionalTransportDialog$2(ForecastActivity forecastActivity, ArrayList arrayList, boolean[] zArr, MergedRoutesList mergedRoutesList, DialogInterface dialogInterface, int i) {
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            RoutesList routesList = (RoutesList) arrayList.get(i2);
            if (zArr[i2] && !mergedRoutesList.containsRoutesList(routesList.getId())) {
                forecastActivity.cityDB.bindRoutesListToFavoriteStop(forecastActivity.stop.getStopId(), routesList.getId());
            } else if (!zArr[i2] && mergedRoutesList.containsRoutesList(routesList.getId())) {
                forecastActivity.cityDB.unbindRoutesListFromFavoriteStop(forecastActivity.stop.getStopId(), routesList.getId());
            }
        }
        Toast.makeText(forecastActivity, "Добавленные маршруты появятся на карте после получения следующего прогноза.", 1).show();
    }

    private void showFilterDialog() {
        final ArrayList<RoutesList> routesTypesAmountInRList = this.cityDB.getRoutesTypesAmountInRList();
        String[] strArr = new String[routesTypesAmountInRList.size() + 1];
        int i = 0;
        strArr[0] = "Без фильтрации";
        while (i < routesTypesAmountInRList.size()) {
            int i2 = i + 1;
            strArr[i2] = routesTypesAmountInRList.get(i).getName();
            i = i2;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите фильтр");
        builder.setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$NUUjZz5y5rFRVKmG6ILomwxrzb4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                ForecastActivity.lambda$showFilterDialog$5(ForecastActivity.this, routesTypesAmountInRList, dialogInterface, i3);
            }
        });
        builder.create().show();
    }

    public static /* synthetic */ void lambda$showFilterDialog$5(ForecastActivity forecastActivity, ArrayList arrayList, DialogInterface dialogInterface, int i) {
        long j;
        int i2 = i - 1;
        if (i2 >= 0) {
            j = ((RoutesList) arrayList.get(i2)).getId();
            forecastActivity.filter = forecastActivity.cityDB.getRoutesList(j);
        } else {
            j = -1;
            forecastActivity.filter = null;
        }
        forecastActivity.cityDB.bindFilterToFavoriteStop(forecastActivity.stop.getStopId(), j);
        if (forecastActivity.filter != null) {
            Toast.makeText(forecastActivity, "Фильтр " + forecastActivity.filter.getName() + " будет применён при следующем получении прогноза", 1).show();
            return;
        }
        Toast.makeText(forecastActivity, "Следующий полученный прогноз будет отображён без фильтрации", 1).show();
    }

    private void initUI() {
        setContentView(R.layout.activity_forecast);
        this.mToolbar = (Toolbar) findViewById(R.id.toolbarF);
        this.mToolbarTitle = (TextView) this.mToolbar.findViewById(R.id.forecast_toolbar_title);
        this.mToolbarSubtitle = (TextView) this.mToolbar.findViewById(R.id.forecast_toolbar_subtitle);
        this.mLastUpdate = (TextView) findViewById(R.id.update_time);
        this.mNoTransport = (TextView) findViewById(R.id.no_transport);
        this.mOfflineBanner = (TextView) findViewById(R.id.forecast_offline_banner);
        this.tripStatus = (TextView) findViewById(R.id.trip_start_status);
        this.tripButton = (Button) findViewById(R.id.trip_start_button);
        this.tripDestinationButton = (Button) findViewById(R.id.trip_destination_button);
        if (this.tripButton != null) {
            this.tripButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    pendingDestination = null;
                    pendingRoute = null;
                    pendingPath = null;
            pendingJourney = null;
                    onTripButtonClicked();
                }
            });
        }
        if (this.tripDestinationButton != null) {
            this.tripDestinationButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onDestinationButtonClicked();
                }
            });
        }
        setSupportActionBar(this.mToolbar);
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        initializeTabs();
        this.mSwipeLayout = (SwipeRefreshLayout) findViewById(R.id.swipe_refresh);
        this.mSwipeLayout.setColorSchemeResources(R.color.primary, R.color.accent);
        this.mSwipeLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$HXiRpccLZ2ZQNM5F_0nNnlzGMMw
            @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
            public final void onRefresh() {
                ForecastActivity forecastActivity = ForecastActivity.this;
                forecastActivity.wamAnnounceResult = true;
                forecastActivity.refreshData();
            }
        });
        this.mBottomSheetBehavior = BottomSheetBehavior.from((RelativeLayout) findViewById(R.id.bottom_sheet));
        this.mBottomSheetBehavior.setState(5);
        this.mBottomSheetBehavior.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() { // from class: com.noillicedert.bus_unofficial_client.activities.ForecastActivity.1
            @Override // com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
            public void onSlide(View view, float f) {
            }

            @Override // com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
            public void onStateChanged(View view, int i) {
                if (i == 5) {
                    ForecastActivity.this.mapFragment.clearRoutesCoordinates();
                    ForecastActivity.this.getSupportActionBar().setHomeAsUpIndicator(0);
                }
                if (i == 3 || i == 4) {
                    ForecastActivity.this.getSupportActionBar().setHomeAsUpIndicator(Storage.getColoredDrawable(ForecastActivity.this, R.drawable.all_close_24dp, R.color.icons));
                }
            }
        });
        this.rName = (TextView) findViewById(R.id.route_name);
        this.rStop = (TextView) findViewById(R.id.route_stop);
        this.rTime = (TextView) findViewById(R.id.route_time);
        this.rGos = (TextView) findViewById(R.id.route_gos);
        ((FloatingActionButton) findViewById(R.id.fh_fab_zoom_in)).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$M7hNA-FodYWs0C655byWWqQPmn4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ForecastActivity.lambda$initUI$6(ForecastActivity.this, view);
            }
        });
        ((FloatingActionButton) findViewById(R.id.fh_fab_zoom_out)).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$SPYfFl63b2_pVdtru3ScmCPfEPk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ForecastActivity.lambda$initUI$7(ForecastActivity.this, view);
            }
        });
    }

    public static /* synthetic */ void lambda$initUI$6(ForecastActivity forecastActivity, View view) {
        if (forecastActivity.mapFragment != null) {
            forecastActivity.mapFragment.zoomIn();
        }
    }

    public static /* synthetic */ void lambda$initUI$7(ForecastActivity forecastActivity, View view) {
        if (forecastActivity.mapFragment != null) {
            forecastActivity.mapFragment.zoomOut();
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.forecast, menu);
        MenuItem findItem = menu.findItem(R.id.action_favorite);
        if (this.tabs != null && this.tabs.getCurrentTabTag().equals("map")) {
            menu.removeItem(findItem.getItemId());
            menu.removeItem(R.id.action_filter);
        } else if (this.cityDB.isFavoriteStop(this.stop)) {
            findItem.setIcon(Storage.getColoredDrawable(this, R.drawable.all_starfilled_24dp, R.color.favorite));
            findItem.setTitle(R.string.delete_from_fav);
        }
        getMenuInflater().inflate(R.menu.auto_refresh_item, menu);
        menu.findItem(R.id.action_autorefresh).setChecked(PreferenceStorage.isForecastAutoUpdateEnabled(this));
        MenuTintUtils.tintAllIcons(menu);
        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                WamA11yScreens.fixTree(getWindow().getDecorView());
            }
        });
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public void finish() {
        setResult(-1);
        super.finish();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (this.mBottomSheetBehavior.getState() == 5) {
            finish();
        } else {
            this.mBottomSheetBehavior.setState(5);
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.mBottomSheetBehavior.getState() != 5) {
            this.mBottomSheetBehavior.setState(5);
        } else {
            super.onBackPressed();
        }
    }

    public void refreshData() {
        if (!this.mSwipeLayout.isRefreshing()) {
            this.mSwipeLayout.setRefreshing(true);
        }
        if (PreferenceStorage.isForecastAutoUpdateEnabled(this)) {
            createRepeatingAsyncTask();
            return;
        }
        if (this.getVehiclesTask != null) {
            this.getVehiclesTask.cancel(true);
        }
        this.getVehiclesTask = new GetVehicles();
        GetVehicles getVehicles = this.getVehiclesTask;
        getVehicles.execute(this.stop.getId() + "");
    }

    private void createRepeatingAsyncTask() {
        if (this.autoUpdateTimer != null) {
            this.autoUpdateTimer.cancel();
        }
        this.autoUpdateTimer = new Timer();
        TimerTask createAutoUpdatingTask = createAutoUpdatingTask();
        Timer timer = this.autoUpdateTimer;
        int autoUpdateInterval = PreferenceStorage.getAutoUpdateInterval(this);
        this.updateIntervalSec = autoUpdateInterval;
        if (autoUpdateInterval > 0) {
            autoUpdateInterval = 15;
        }
        timer.scheduleAtFixedRate(createAutoUpdatingTask, 0L, autoUpdateInterval * 1000);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.noillicedert.bus_unofficial_client.activities.ForecastActivity$2  reason: invalid class name */
    /* loaded from: classes.dex */
    public class AnonymousClass2 extends TimerTask {
        final /* synthetic */ Handler val$handler;

        AnonymousClass2(Handler handler) {
            this.val$handler = handler;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (PreferenceStorage.isForecastAutoUpdateEnabled(ForecastActivity.this)) {
                this.val$handler.post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$2$bMQJ1xipkn13yLcLc3USHZSl7us
                    @Override // java.lang.Runnable
                    public final void run() {
                        ForecastActivity.AnonymousClass2.this.lambda$run$0();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$run$0() {
            try {
                if (ForecastActivity.this.getVehiclesTask != null) {
                    return;
                }
                ForecastActivity.this.getVehiclesTask = new GetVehicles();
                GetVehicles getVehicles = ForecastActivity.this.getVehiclesTask;
                getVehicles.execute(ForecastActivity.this.stop.getId() + "");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private TimerTask createAutoUpdatingTask() {
        return new AnonymousClass2(new Handler());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        StopWatchService.stop(this);
        requestStopWatchNotificationIfNeeded();
        refreshData();
        tripHandler.removeCallbacks(tripPoll);
        tripHandler.post(tripPoll);
    }

    /**
     * Фоновые объявления при заблокированном экране используют постоянное
     * уведомление. Спрашиваем разрешение при открытии остановки, пока экран
     * ещё разблокирован; один раз на установку.
     */
    private void requestStopWatchNotificationIfNeeded() {
        if (!PreferenceStorage.isForecastAutoUpdateEnabled(this)
                || WamPermissions.hasNotifications(this)) {
            return;
        }
        if (WamPermissions.markAskedOnce(this, "stop_watch_notifications")) {
            WamPermissions.requestNotifications(this, REQUEST_STOPWATCH_NOTIFICATIONS);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        tripHandler.removeCallbacks(tripPoll);
        boolean screenOff = false;
        try {
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            screenOff = powerManager != null && !powerManager.isInteractive();
        } catch (Throwable ignored) {
        }
        if (screenOff && PreferenceStorage.isForecastAutoUpdateEnabled(this)) {
            // Экран заблокирован: не прекращаем обновление остановки, а
            // уведомление и wake lock не дают процессу уснуть.
            if (this.stop != null && this.cityConfig != null && this.stop.getStopId() != null) {
                StopWatchService.start(this, this.cityConfig.getId(),
                        this.stop.getStopId().getId(), this.stop.getStopId().getType(),
                        this.stop.getName());
            }
        } else {
            stopForecastUpdates();
            StopWatchService.stop(this);
        }
    }

    private void stopForecastUpdates() {
        if (this.autoUpdateTimer != null) {
            this.autoUpdateTimer.cancel();
        }
        GetVehicles getVehicles = this.getVehiclesTask;
        if (getVehicles != null) {
            getVehicles.cancel(true);
            this.getVehiclesTask = null;
        }
    }

    @Override
    public void onDestroy() {
        StopWatchService.stop(this);
        stopForecastUpdates();
        if (this.announcementSpeech != null) {
            this.announcementSpeech.shutdown();
            this.announcementSpeech = null;
        }
        super.onDestroy();
    }

    private WamTripSpeech announcementSpeech() {
        String engine = WamSpeech.selectedEngine(this);
        float rate = TripPrefs.speechRate(this);
        if (this.announcementSpeech == null
                || !engine.equals(this.announcementSpeechEngine)
                || rate != this.announcementSpeechRate) {
            if (this.announcementSpeech != null) {
                this.announcementSpeech.shutdown();
                this.announcementSpeech = null;
            }
            this.announcementSpeech = new WamTripSpeech(this, rate, engine);
            this.announcementSpeechEngine = engine;
            this.announcementSpeechRate = rate;
        }
        return this.announcementSpeech;
    }

    // ------------------------------------------------------------------
    // Большая кнопка «Начать поездку» внизу прогноза остановки
    // ------------------------------------------------------------------

    private void onTripButtonClicked() {
        if (TripService.isRunning()) {
            pendingDestination = null;
            pendingRoute = null;
            pendingPath = null;
            pendingJourney = null;
            sendTripAction(TripService.ACTION_STOP);
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                showTripApproximateDialog();
                return;
            }
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_TRIP_LOCATION);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && !tripNotificationAsked
                && ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
            tripNotificationAsked = true;
            ActivityCompat.requestPermissions(this,
                    new String[]{"android.permission.POST_NOTIFICATIONS"}, REQUEST_TRIP_NOTIFICATIONS);
            return;
        }
        continueTripStart();
    }

    private void continueTripStart() {
        NewStop destination = pendingDestination;
        NewRoute route = pendingRoute;
        RoutePath path = pendingPath;
        Journey journey = pendingJourney;
        pendingDestination = null;
        pendingRoute = null;
        pendingPath = null;
        pendingJourney = null;
        if (destination != null && journey != null) {
            launchTripService(destination, journey);
        } else if (destination != null && path != null) {
            launchTripService(destination, route, path);
        } else if (destination != null && route != null) {
            new LoadRouteTask(destination, route).execute();
        } else {
            launchTripService(destination, null, null);
        }
    }

    private void onDestinationButtonClicked() {
        if (TripService.isRunning()) {
            pendingDestination = null;
            pendingRoute = null;
            pendingPath = null;
            pendingJourney = null;
            sendTripAction(TripService.ACTION_STOP);
            return;
        }
        final ArrayList<NewRoute> routes = getForecastRoutes();
        if (routes.isEmpty()) {
            pendingDestination = stop;
            pendingRoute = null;
            pendingPath = null;
            pendingJourney = null;
            onTripButtonClicked();
            return;
        }
        final Location location = getLastKnownLocation();
        if (location != null) {
            if (mSwipeLayout != null) {
                mSwipeLayout.announceForAccessibility("Проверяю маршруты");
            }
            Toast.makeText(this, "Проверяю маршруты…", Toast.LENGTH_SHORT).show();
            new PlanJourneysTask(routes, location).execute();
            return;
        }
        showRouteDialog(routes, null);
    }

    private void showRouteDialog(final ArrayList<NewRoute> routes,
                                 final HashMap<String, RoutePath> paths) {
        String[] labels = new String[routes.size()];
        for (int i = 0; i < routes.size(); i++) {
            labels[i] = routeLabel(routes.get(i));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите маршрут до «" + stop.getName() + "»");
        builder.setItems(labels, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                NewRoute route = routes.get(which);
                pendingDestination = stop;
                pendingRoute = route;
                pendingPath = paths == null ? null : paths.get(routeKey(route));
                onTripButtonClicked();
            }
        });
        builder.setNegativeButton("Только по расстоянию", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                pendingDestination = stop;
                pendingRoute = null;
                pendingPath = null;
            pendingJourney = null;
                onTripButtonClicked();
            }
        });
        builder.show();
    }

    private void showNoMatchingRouteDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Подходящий маршрут не найден")
                .setMessage("Ни один из маршрутов этой остановки не проходит рядом с вами "
                        + "по направлению к ней. Можно следить за расстоянием до цели.")
                .setPositiveButton("По расстоянию", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        pendingDestination = stop;
                        pendingRoute = null;
                        pendingPath = null;
            pendingJourney = null;
                        onTripButtonClicked();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private Location getLastKnownLocation() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                return null;
            }
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (manager == null) {
                return null;
            }
            Location best = null;
            for (String provider : manager.getProviders(true)) {
                Location location = manager.getLastKnownLocation(provider);
                if (location != null && (best == null
                        || location.getTime() > best.getTime())) {
                    best = location;
                }
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private String routeKey(NewRoute route) {
        return route.getType() + "|" + route.getId();
    }

    private void showJourneyDialog(final ArrayList<Journey> journeys) {
        String[] labels = new String[journeys.size()];
        for (int i = 0; i < journeys.size(); i++) {
            labels[i] = journeys.get(i).label();
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите поездку до «" + stop.getName() + "»");
        builder.setItems(labels, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Journey journey = journeys.get(which);
                pendingDestination = stop;
                pendingJourney = journey;
                pendingRoute = journey.firstRoute;
                pendingPath = journey.firstPath;
                onTripButtonClicked();
            }
        });
        builder.setNegativeButton("Только по расстоянию", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                pendingDestination = stop;
                pendingJourney = null;
                pendingRoute = null;
                pendingPath = null;
                onTripButtonClicked();
            }
        });
        builder.show();
    }

    private class PlanJourneysTask extends AsyncTask<Void, Void, ArrayList<Journey>> {
        private final ArrayList<NewRoute> routes;
        private final Location location;

        PlanJourneysTask(ArrayList<NewRoute> routes, Location location) {
            this.routes = routes;
            this.location = location;
        }

        @Override
        protected ArrayList<Journey> doInBackground(Void... values) {
            try {
                return JourneyPlanner.find(ForecastActivity.this, cityConfig, cityDB,
                        stop, routes, location);
            } catch (Throwable ignored) {
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(ArrayList<Journey> journeys) {
            if (journeys.isEmpty()) {
                showNoMatchingRouteDialog();
            } else {
                showJourneyDialog(journeys);
            }
        }
    }

    private ArrayList<NewRoute> getForecastRoutes() {
        LinkedHashMap<String, NewRoute> routes = new LinkedHashMap<>();
        try {
            if (mAdapter != null) {
                Object dataset = mAdapter.getDataset();
                if (dataset instanceof ArrayList) {
                    ArrayList<?> groups = (ArrayList<?>) dataset;
                    for (int i = 0; i < groups.size(); i++) {
                        Object group = groups.get(i);
                        if (!(group instanceof ArrayList)) {
                            continue;
                        }
                        ArrayList<?> transports = (ArrayList<?>) group;
                        for (int j = 0; j < transports.size(); j++) {
                            Object item = transports.get(j);
                            if (!(item instanceof Transport)) {
                                continue;
                            }
                            NewRoute route = ((Transport) item).route;
                            if (route == null) {
                                continue;
                            }
                            String key = route.getType() + "|" + route.getId();
                            if (!routes.containsKey(key)) {
                                routes.put(key, route);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new ArrayList<>(routes.values());
    }

    private String routeLabel(NewRoute route) {
        if (route == null) {
            return "Маршрут";
        }
        String type = route.getType();
        String num = route.getNum();
        String name = route.getName();
        String label = (type == null ? "" : type) + " " + (num == null ? "" : num);
        if (name != null && name.trim().length() > 0 && !"Неизвестный".equals(name)) {
            label = label + " — " + name;
        }
        return label.trim();
    }

    private void launchTripService(NewStop destination, Journey journey) {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(TripService.ACTION_START);
            if (destination != null) {
                intent.putExtra(TripService.EXTRA_DEST_NAME, destination.getName());
                intent.putExtra(TripService.EXTRA_DEST_LAT,
                        destination.getCoord().getLatitudeE6() / 1000000.0d);
                intent.putExtra(TripService.EXTRA_DEST_LON,
                        destination.getCoord().getLongitudeE6() / 1000000.0d);
            }
            putRouteExtras(intent, journey.firstPath, routeLabel(journey.firstRoute), false);
            if (journey.hasTransfer()) {
                putRouteExtras(intent, journey.secondPath, routeLabel(journey.secondRoute), true);
                intent.putExtra(TripService.EXTRA_TRANSFER_KEY, journey.transferKey);
                intent.putExtra(TripService.EXTRA_TRANSFER_NAME, journey.transferName);
            }
            ContextCompat.startForegroundService(this, intent);
            Toast.makeText(this, destination != null
                            ? "Поездка до «" + destination.getName() + "» включена. Экран можно погасить."
                            : "Объявление остановок включено. Экран можно погасить.",
                    Toast.LENGTH_SHORT).show();
            tripHandler.removeCallbacks(tripPoll);
            tripHandler.postDelayed(tripPoll, 500L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось запустить поездку: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    private void putRouteExtras(Intent intent, RoutePath path, String label, boolean second) {
        if (path == null || path.stops == null || path.stops.size() < 2) {
            return;
        }
        String[] keys = new String[path.stops.size()];
        String[] names = new String[path.stops.size()];
        double[] lats = new double[path.stops.size()];
        double[] lons = new double[path.stops.size()];
        for (int i = 0; i < path.stops.size(); i++) {
            keys[i] = path.stops.get(i).key;
            names[i] = path.stops.get(i).name;
            lats[i] = path.stops.get(i).lat;
            lons[i] = path.stops.get(i).lon;
        }
        if (second) {
            intent.putExtra(TripService.EXTRA_ROUTE2_LABEL, label);
            intent.putExtra(TripService.EXTRA_ROUTE2_STOP_KEYS, keys);
            intent.putExtra(TripService.EXTRA_ROUTE2_STOP_NAMES, names);
            intent.putExtra(TripService.EXTRA_ROUTE2_STOP_LATS, lats);
            intent.putExtra(TripService.EXTRA_ROUTE2_STOP_LONS, lons);
            intent.putExtra(TripService.EXTRA_ROUTE2_DEST_KEY, path.destinationKey);
        } else {
            intent.putExtra(TripService.EXTRA_ROUTE_LABEL, label);
            intent.putExtra(TripService.EXTRA_ROUTE_STOP_KEYS, keys);
            intent.putExtra(TripService.EXTRA_ROUTE_STOP_NAMES, names);
            intent.putExtra(TripService.EXTRA_ROUTE_STOP_LATS, lats);
            intent.putExtra(TripService.EXTRA_ROUTE_STOP_LONS, lons);
            intent.putExtra(TripService.EXTRA_ROUTE_DEST_KEY, path.destinationKey);
        }
    }

    private void launchTripService(NewStop destination, NewRoute route, RoutePath routePath) {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(TripService.ACTION_START);
            if (destination != null) {
                intent.putExtra(TripService.EXTRA_DEST_NAME, destination.getName());
                intent.putExtra(TripService.EXTRA_DEST_LAT,
                        destination.getCoord().getLatitudeE6() / 1000000.0d);
                intent.putExtra(TripService.EXTRA_DEST_LON,
                        destination.getCoord().getLongitudeE6() / 1000000.0d);
            }
            if (routePath != null && routePath.stops != null && routePath.stops.size() >= 2) {
                String[] keys = new String[routePath.stops.size()];
                String[] names = new String[routePath.stops.size()];
                double[] lats = new double[routePath.stops.size()];
                double[] lons = new double[routePath.stops.size()];
                for (int i = 0; i < routePath.stops.size(); i++) {
                    keys[i] = routePath.stops.get(i).key;
                    names[i] = routePath.stops.get(i).name;
                    lats[i] = routePath.stops.get(i).lat;
                    lons[i] = routePath.stops.get(i).lon;
                }
                intent.putExtra(TripService.EXTRA_ROUTE_LABEL, routeLabel(route));
                intent.putExtra(TripService.EXTRA_ROUTE_STOP_KEYS, keys);
                intent.putExtra(TripService.EXTRA_ROUTE_STOP_NAMES, names);
                intent.putExtra(TripService.EXTRA_ROUTE_STOP_LATS, lats);
                intent.putExtra(TripService.EXTRA_ROUTE_STOP_LONS, lons);
                intent.putExtra(TripService.EXTRA_ROUTE_DEST_KEY, routePath.destinationKey);
            }
            ContextCompat.startForegroundService(this, intent);
            Toast.makeText(this, destination != null
                            ? "Поездка до «" + destination.getName() + "» включена. Экран можно погасить."
                            : "Объявление остановок включено. Экран можно погасить.",
                    Toast.LENGTH_SHORT).show();
            tripHandler.removeCallbacks(tripPoll);
            tripHandler.postDelayed(tripPoll, 500L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось запустить поездку: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    private void sendTripAction(String action) {
        try {
            Intent intent = new Intent(this, TripService.class);
            intent.setAction(action);
            startService(intent);
            Toast.makeText(this, "Объявление остановок выключено", Toast.LENGTH_SHORT).show();
            tripHandler.removeCallbacks(tripPoll);
            tripHandler.postDelayed(tripPoll, 400L);
        } catch (Throwable error) {
            Toast.makeText(this, "Не удалось остановить объявления: "
                    + error.getClass().getSimpleName(), Toast.LENGTH_LONG).show();
        }
    }

    /** Обновляет подпись кнопки и строку состояния над ней. */
    private void updateTripButton() {
        if (this.tripButton == null) {
            return;
        }
        boolean running = TripService.isRunning();
        String label = getString(running ? R.string.trip_stop : R.string.trip_start);
        if (!label.contentEquals(this.tripButton.getText())) {
            this.tripButton.setText(label);
        }
        if (this.tripDestinationButton != null) {
            this.tripDestinationButton.setVisibility(running ? View.GONE : View.VISIBLE);
        }
        if (this.tripStatus == null) {
            return;
        }
        if (running) {
            TripService.Snapshot snapshot = TripService.snapshot();
            String tripState = TripService.statusText(snapshot.status);
            String text = snapshot.destinationName != null && snapshot.destinationName.length() > 0
                    ? "Поездка до «" + snapshot.destinationName + "» включена"
                    : "Объявление остановок включено";
            if (snapshot.destinationName == null
                    && tripState != null && tripState.length() > 0 && !"В пути".equals(tripState)) {
                text = text + " · " + tripState;
            }
            if (!text.contentEquals(this.tripStatus.getText())) {
                this.tripStatus.setText(text);
            }
            this.tripStatus.setVisibility(View.VISIBLE);
        } else {
            this.tripStatus.setVisibility(View.GONE);
        }
    }

    private void showTripLocationDialog() {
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

    private void showTripApproximateDialog() {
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

    private void initializeTabs() {
        this.tabs = (TabHost) findViewById(R.id.TabHost02);
        this.tabs.setup();
        // Корневой TabHost иначе получает начальный фокус TalkBack, но не имеет
        // подписи и ничего не озвучивает. Детям фокус по-прежнему доступен.
        this.tabs.setFocusable(false);
        this.tabs.setFocusableInTouchMode(false);
        this.tabs.setDescendantFocusability(android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS);
        TabHost.TabSpec newTabSpec = this.tabs.newTabSpec("list");
        newTabSpec.setIndicator("Список");
        this.mRecyclerView = (RecyclerView) findViewById(R.id.forecast_list);
        this.mRecyclerView.setHasFixedSize(true);
        this.mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.mRecyclerView.addItemDecoration(new DividerItemDecoration(this, 1));
        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        itemAnimator.setSupportsChangeAnimations(false);
        this.mRecyclerView.setItemAnimator(itemAnimator);
        newTabSpec.setContent(R.id.first_tab);
        TabHost.TabSpec newTabSpec2 = this.tabs.newTabSpec("map");
        this.tabs.setOnTabChangedListener(new TabHost.OnTabChangeListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$1NcZvIeYwSyBU0WWFmAJHX_bZM0
            @Override // android.widget.TabHost.OnTabChangeListener
            public final void onTabChanged(String str) {
                ForecastActivity.lambda$initializeTabs$9(ForecastActivity.this, str);
            }
        });
        newTabSpec2.setIndicator("Карта");
        newTabSpec2.setContent(R.id.map_tab);
        ((FrameLayout) findViewById(R.id.layout_for_map)).removeAllViews();
        this.tabs.addTab(newTabSpec);
        this.tabs.addTab(newTabSpec2);
        this.tabs.setCurrentTabByTag("list");
        decorateForecastTabs();
    }

    private void decorateForecastTabs() {
        try {
            TabWidget tabWidget = findViewById(android.R.id.tabs);
            if (tabWidget == null) {
                return;
            }
            int count = tabWidget.getChildCount();
            for (int i = 0; i < count; i++) {
                View tab = tabWidget.getChildAt(i);
                if (tab == null) {
                    continue;
                }
                final String label = i == 0 ? "Список"
                        : (i == 1 ? "Карта" : "Вкладка " + (i + 1));
                tab.setContentDescription(label);
                if (tab instanceof android.view.ViewGroup) {
                    android.view.ViewGroup group = (android.view.ViewGroup) tab;
                    for (int j = 0; j < group.getChildCount(); j++) {
                        View child = group.getChildAt(j);
                        if (child instanceof TextView) {
                            child.setImportantForAccessibility(
                                    View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        }
                    }
                }
                ViewCompat.setAccessibilityDelegate(tab,
                        new AccessibilityDelegateCompat() {
                            @Override
                            public void onInitializeAccessibilityNodeInfo(
                                    View host, AccessibilityNodeInfoCompat info) {
                                super.onInitializeAccessibilityNodeInfo(host, info);
                                info.setRoleDescription("Вкладка");
                            }
                        });
            }
        } catch (Throwable ignored) {
        }
    }

    public static /* synthetic */ void lambda$initializeTabs$9(final ForecastActivity forecastActivity, String str) {
        forecastActivity.invalidateOptionsMenu();
        forecastActivity.decorateForecastTabs();
        if (str.equals("map")) {
            if (0 != 0) {
                new AlertDialog.Builder(forecastActivity).setMessage("Для отображения карты необходим доступ к накопителю.").setPositiveButton("Ок", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$MZLQ8rzBrXZE8KAga1qo1GIDT0M
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        ActivityCompat.requestPermissions(forecastActivity, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 123);
                    }
                }).show();
            } else if (forecastActivity.mapFragment != null) {
                forecastActivity.mBottomSheetBehavior.setState(5);
                forecastActivity.mapFragment.setStopPosition(forecastActivity.stop.getCoord());
                WamMapA11y.installStopMap(forecastActivity);
            } else {
                forecastActivity.mapFragment = new TransportMapFragment();
                FragmentTransaction beginTransaction = forecastActivity.getSupportFragmentManager().beginTransaction();
                beginTransaction.replace(R.id.layout_for_map, forecastActivity.mapFragment);
                beginTransaction.setTransition(4097);
                beginTransaction.commitNowAllowingStateLoss();
                forecastActivity.mapFragment.setVehicles(forecastActivity.transportForMap);
                forecastActivity.mapFragment.setCenter(forecastActivity.stop.getCoord());
                forecastActivity.mapFragment.setStopPosition(forecastActivity.stop.getCoord());
                WamMapA11y.installStopMap(forecastActivity);
            }
        } else if (!str.equals("list") || forecastActivity.mBottomSheetBehavior == null) {
        } else {
            forecastActivity.mBottomSheetBehavior.setState(5);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity, androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i == REQUEST_TRIP_LOCATION) {
            if (iArr.length > 0 && iArr[0] == PackageManager.PERMISSION_GRANTED) {
                continueTripStart();
            } else {
                pendingDestination = null;
                pendingRoute = null;
                pendingPath = null;
            pendingJourney = null;
                showTripLocationDialog();
            }
            return;
        }
        if (i == REQUEST_TRIP_NOTIFICATIONS) {
            continueTripStart();
            return;
        }
        if (i == REQUEST_STOPWATCH_NOTIFICATIONS) {
            if (!WamPermissions.hasNotifications(this)) {
                Toast.makeText(this,
                        "Фоновые объявления будут без уведомления: разрешите уведомления в настройках",
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (i == REQUEST_REMINDER_NOTIFICATIONS) {
            WamReminder reminder = pendingReminder;
            pendingReminder = null;
            if (reminder != null) {
                enableReminder(reminder);
                if (!WamPermissions.hasNotifications(this)) {
                    Toast.makeText(this,
                            "Напоминание включено, но уведомление будет скрыто без разрешения",
                            Toast.LENGTH_LONG).show();
                }
            }
            return;
        }
        if (i == 123) {
            if (iArr[0] != 0) {
                Toast.makeText(this, "Нет доступа к накопителю", 0).show();
                this.tabs.setCurrentTab(0);
                return;
            }
            this.tabs.setCurrentTab(0);
            this.tabs.setCurrentTab(1);
            return;
        }
        super.onRequestPermissionsResult(i, strArr, iArr);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(TransportMarkerInfo transportMarkerInfo, Transport transport, NewRoute newRoute) {
        this.rName.setText(Storage.getRouteLongName(this, newRoute));
        if (transport.stop != null) {
            this.rStop.setText(transport.stop);
            TextView textView = this.rTime;
            textView.setText(transport.getTime() + " мин.");
        } else {
            this.rStop.setText("Время прибытия неизвестно");
            this.rTime.setText("");
        }
        this.rGos.setText(transport.gosNum);
        this.mBottomSheetBehavior.setState(4);
        this.mapFragment.drawRoutesCoordinates(newRoute);
        WamVehicleCardA11y.update(this);
    }

    public static void startActivity(Context context, StopId stopId) {
        Intent intent = new Intent(context, ForecastActivity.class);
        intent.putExtra(" stId", stopId.getId());
        intent.putExtra("stType", stopId.getType());
        context.startActivity(intent);
    }

    public static void startActivityForResult(Activity activity, StopId stopId, int i) {
        startActivityForResult(activity, stopId, i, null);
    }

    public static void startActivityForResult(Activity activity, StopId stopId, int i, String cityId) {
        Intent intent = new Intent(activity, ForecastActivity.class);
        intent.putExtra(" stId", stopId.getId());
        intent.putExtra("stType", stopId.getType());
        if (cityId != null && cityId.length() > 0) {
            intent.putExtra("cityId", cityId);
        }
        activity.startActivityForResult(intent, i);
    }

    public static void startFavoriteStop(Context context, StopId stopId, boolean z) {
        Intent intent = new Intent(context, ForecastActivity.class);
        intent.putExtra("isFav", z);
        intent.putExtra(" stId", stopId.getId());
        intent.putExtra("stType", stopId.getType());
        context.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    private void showReminderDialog(final NewRoute route) {
        if (route == null || this.stop == null || this.cityConfig == null) {
            return;
        }
        final String routeLabel = WamForecastA11y.routeOf(route.getType() + "-" + route.getNum());
        final String label = routeLabel == null ? route.getType() + "-" + route.getNum() : routeLabel;
        final String key = this.cityConfig.getId() + ":" + this.stop.getStopId().getType()
                + ":" + this.stop.getStopId().getId() + ":" + route.getType() + ":" + route.getId();
        final boolean active = WamReminderStore.has(this, key, System.currentTimeMillis());

        float density = getResources().getDisplayMetrics().density;
        int padding = (int) (20.0f * density + 0.5f);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, padding, padding, padding);

        final TextView explanation = new TextView(this);
        explanation.setText("Выберите время, в течение которого приложение будет в фоне "
                + "сообщать о движении ближайшей машины выбранного маршрута. "
                + "После этого напоминание отключится само.");
        explanation.setTextSize(16.0f);
        explanation.setFocusable(true);
        explanation.setFocusableInTouchMode(true);
        content.addView(explanation, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Напоминание о маршруте " + label)
                .setView(content)
                .create();

        final String[] labels = active
                ? new String[]{"15 минут", "30 минут", "1 час", "Остановить напоминание"}
                : new String[]{"15 минут", "30 минут", "1 час"};
        for (int i = 0; i < labels.length; i++) {
            final int which = i;
            Button choice = new Button(this);
            choice.setText(labels[i]);
            choice.setAllCaps(false);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = (int) (4.0f * density + 0.5f);
            choice.setLayoutParams(params);
            choice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    applyReminderChoice(route, label, key, which, active);
                }
            });
            content.addView(choice);
        }
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                explanation.post(new Runnable() {
                    @Override
                    public void run() {
                        explanation.requestFocus();
                        explanation.performAccessibilityAction(
                                AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                    }
                });
            }
        });
        dialog.show();
    }

    private void applyReminderChoice(NewRoute route, String label, String key,
            int which, boolean active) {
        if (which == 3) {
            WamReminderStore.remove(this, key);
            WamReminderService.refresh(this);
            Toast.makeText(this, "Напоминание остановлено", Toast.LENGTH_SHORT).show();
            return;
        }
        int[] durations = {15, 30, 60};
        int duration = durations[which];
        WamReminder reminder = new WamReminder();
        reminder.cityId = this.cityConfig.getId();
        reminder.stopType = this.stop.getStopId().getType();
        reminder.stopId = this.stop.getStopId().getId();
        reminder.stopName = this.stop.getName();
        reminder.routeType = route.getType();
        reminder.routeId = route.getId();
        reminder.routeLabel = label;
        reminder.forecastUrl = this.cityConfig.getStationForecastUrl(this.stop.getStopId());
        reminder.durationMinutes = duration;
        reminder.expiresAt = System.currentTimeMillis() + duration * 60000L;
        if (!WamPermissions.hasNotifications(this)) {
            pendingReminder = reminder;
            WamPermissions.requestNotifications(this, REQUEST_REMINDER_NOTIFICATIONS);
            return;
        }
        enableReminder(reminder);
    }

    private void enableReminder(WamReminder reminder) {
        WamReminderStore.put(this, reminder);
        WamReminderService.start(this);
        String message = "Напоминание о маршруте " + reminder.routeLabel + " включено на "
                + reminder.durationMinutes + " минут";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        this.mSwipeLayout.announceForAccessibility(message);
    }

    public class GetVehicles extends AsyncTask<String, Void, ArrayList<ArrayList<Transport>>> {
        private int count;
        private boolean loadFailed;
        private boolean noInternet;
        private boolean fromCache;
        private boolean staleExpired;
        private long cacheTime;

        private GetVehicles() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ArrayList<ArrayList<Transport>> doInBackground(String... strArr) {
            NewStop newStop;
            TreeMap treeMap = new TreeMap();
            try {
                String response;
                try {
                    response = HtmlHelper.getResponse(new URL(ForecastActivity.this.cityConfig.getStationForecastUrl(ForecastActivity.this.stop.getStopId())));
                    if (response == null || response.trim().length() == 0) {
                        throw new java.io.IOException("empty forecast response");
                    }
                } catch (Throwable networkError) {
                    ForecastCache.Entry cached = ForecastCache.load(ForecastActivity.this,
                            ForecastActivity.this.cityConfig.getId(), ForecastActivity.this.stop.getStopId());
                    if (cached == null) {
                        if (networkError instanceof UnknownHostException) {
                            this.noInternet = true;
                        } else {
                            this.loadFailed = true;
                        }
                        return new ArrayList<>();
                    }
                    response = cached.body;
                    this.cacheTime = cached.savedAt;
                    this.noInternet = true;
                    ForecastActivity.this.mCalendar = GregorianCalendar.getInstance();
                    ForecastActivity.this.mCalendar.setTimeInMillis(cached.savedAt);
                    if (System.currentTimeMillis() - cached.savedAt > CACHE_MAX_AGE_MS) {
                        this.staleExpired = true;
                        return new ArrayList<>();
                    }
                    this.fromCache = true;
                }
                if (!this.staleExpired) {
                    if (this.fromCache) {
                        ForecastActivity.this.mCalendar = GregorianCalendar.getInstance();
                        ForecastActivity.this.mCalendar.setTimeInMillis(this.cacheTime);
                    } else {
                        ForecastActivity.this.mCalendar = GregorianCalendar.getInstance();
                    }
                }
                HashSet hashSet = new HashSet();
                JSONArray jSONArray = new JSONArray(response);
                if (!this.fromCache) {
                    ForecastCache.save(ForecastActivity.this, ForecastActivity.this.cityConfig.getId(),
                            ForecastActivity.this.stop.getStopId(), response);
                }
                HashMap hashMap = new HashMap();
                for (int i = 0; i < jSONArray.length(); i++) {
                    JSONObject jSONObject = jSONArray.getJSONObject(i);
                    int i2 = jSONObject.getInt("arrt");
                    String string = jSONObject.getString("lastst");
                    int i3 = jSONObject.getInt("rid");
                    hashSet.add(Integer.valueOf(i3));
                    String string2 = jSONObject.getString("vehid");
                    String string3 = jSONObject.getString("rtype");
                    NewRoute vehicleRoute = ForecastActivity.this.cityDB.getRoute(i3, string3);
                    Transport transport = new Transport(i2, vehicleRoute, string2, string,
                            Storage.getTransportColor(ForecastActivity.this, string3));
                    String direction = jSONObject.optString("where", "").trim();
                    if (direction.length() == 0 && vehicleRoute != null) {
                        NewStop lastStation = ForecastActivity.this.cityDB.getLastStation(vehicleRoute);
                        if (lastStation != null && lastStation.getName() != null) {
                            String last = lastStation.getName().trim();
                            if (last.length() > 0 && (ForecastActivity.this.stop == null
                                    || !last.equals(ForecastActivity.this.stop.getName()))) {
                                direction = last;
                            }
                        }
                    }
                    transport.addDirection(direction);
                    if (i2 <= 30 && (newStop = ForecastActivity.this.stop) != null) {
                        transport.stop = newStop.getName();
                    }
                    hashMap.put(string2, transport);
                }
                Iterator<NewRoute> it = ForecastActivity.this.cityDB.getMergedRoutesListForStop(ForecastActivity.this.stop.getStopId()).getRoutes().iterator();
                while (it.hasNext()) {
                    hashSet.add(Integer.valueOf(it.next().getId()));
                }
                ArrayList arrayList = new ArrayList();
                try {
                    if (hashSet.size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    Iterator it2 = hashSet.iterator();
                    while (it2.hasNext()) {
                        sb.append((Integer) it2.next());
                        sb.append('-');
                        sb.append(ForecastActivity.this.stop.getStopId().getType());
                        sb.append(',');
                    }
                    JSONObject jSONObject2 = new JSONObject(HtmlHelper.getResponse(new URL(ForecastActivity.this.cityConfig.getVehicleMarkersUrl(sb.substring(0, sb.length() - 1)))));
                    if (jSONObject2.has("anims")) {
                        JSONArray jSONArray2 = jSONObject2.getJSONArray("anims");
                        for (int i4 = 0; i4 < jSONArray2.length(); i4++) {
                            JSONObject jSONObject3 = jSONArray2.getJSONObject(i4);
                            String string4 = jSONObject3.getString("id");
                            int i5 = jSONObject3.getInt("lon");
                            int i6 = jSONObject3.getInt("lat");
                            int i7 = jSONObject3.getInt("rid");
                            String string5 = jSONObject3.getString("gos_num");
                            String string6 = jSONObject3.getString("rtype");
                            int i8 = jSONObject3.getInt("dir");
                            if (hashMap.containsKey(string4)) {
                                Transport transport2 = (Transport) hashMap.get(string4);
                                transport2.addGosNum(string5);
                                transport2.addCoords(i5, i6);
                                transport2.addDirectory(i8);
                                arrayList.add(transport2);
                            } else {
                                Transport transport3 = new Transport(ForecastActivity.this.cityDB.getRoute(i7, string6), i5, i6, string5);
                                transport3.vehicleId = string4;
                                transport3.addDirectory(i8);
                                arrayList.add(transport3);
                            }
                        }
                    }
                    }
                } catch (Throwable ignored) {
                }
                ArrayList arrayList2 = new ArrayList(hashMap.values());
                Collections.sort(arrayList2, new Comparator() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$GetVehicles$skVa7uCN2ftwI7IDaXalwRgzF3o
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        int compare;
                        compare = Integer.compare(((Transport) obj).getTime(), ((Transport) obj2).getTime());
                        return compare;
                    }
                });
                Iterator it3 = arrayList2.iterator();
                while (it3.hasNext()) {
                    Transport transport4 = (Transport) it3.next();
                    if (treeMap.containsKey(transport4.getUniqStr())) {
                        ((ArrayList) treeMap.get(transport4.getUniqStr())).add(transport4);
                    } else {
                        ArrayList arrayList3 = new ArrayList();
                        arrayList3.add(transport4);
                        treeMap.put(transport4.getUniqStr(), arrayList3);
                    }
                }
                ForecastActivity.this.transportForMap = arrayList;
            } catch (Exception e) {
                e.printStackTrace();
                this.loadFailed = true;
            }
            TreeSet treeSet = new TreeSet(new ListComparator(treeMap));
            treeSet.addAll(treeMap.values());
            return new ArrayList<>(treeSet);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ArrayList<ArrayList<Transport>> arrayList) {
            ArrayList arrayList2 = null;
            this.count = arrayList.size();
            if (ForecastActivity.this.progressIsShow) {
                ForecastActivity.this.progressIsShow = false;
            }
            if (ForecastActivity.this.mSwipeLayout.isRefreshing()) {
                ForecastActivity.this.mSwipeLayout.setRefreshing(false);
            }
            String time = new SimpleDateFormat("HH:mm:ss", Locale.US)
                    .format(ForecastActivity.this.mCalendar.getTime());
            String cachedTime = new SimpleDateFormat("dd.MM HH:mm", Locale.US)
                    .format(ForecastActivity.this.mCalendar.getTime());
            String staleMessage = "Нет сети. Показан сохранённый прогноз на " + cachedTime;
            String expiredMessage = "Данные устарели. Нужен интернет для свежего прогноза.";
            if (this.staleExpired) {
                // Устаревшие минуты не показываем; статус виден в баннере.
                ForecastActivity.this.mNoTransport.setVisibility(8);
            } else if (this.noInternet && !this.fromCache) {
                Toast.makeText(ForecastActivity.this, "Отсутствует подключение к интернету", 1).show();
                ForecastActivity.this.mNoTransport.setVisibility(0);
                ForecastActivity.this.mNoTransport.setText("Нет сети. Сохранённого прогноза нет. Подключитесь к интернету и обновите.");
            } else if (this.loadFailed) {
                ForecastActivity.this.mNoTransport.setVisibility(0);
                ForecastActivity.this.mNoTransport.setText("Не удалось загрузить прогноз. Потяните список вниз, чтобы повторить.");
            } else if (arrayList.size() == 0) {
                ForecastActivity.this.mNoTransport.setVisibility(0);
                ForecastActivity.this.mNoTransport.setText(this.fromCache
                        ? "Нет сети. В сохранённом прогнозе транспорта нет."
                        : ForecastActivity.this.getString(R.string.no_transport_message, new Object[]{ForecastActivity.this.cityConfig.getUrl()}));
            } else if (this.fromCache) {
                // Статус выводится отдельной строкой над списком, чтобы его
                // было легко найти и чтобы он не перекрывал элементы прогноза.
                ForecastActivity.this.mNoTransport.setVisibility(8);
            } else {
                ForecastActivity.this.mNoTransport.setVisibility(8);
            }
            if (this.staleExpired) {
                ForecastActivity.this.mOfflineBanner.setText(expiredMessage);
                ForecastActivity.this.mOfflineBanner.setVisibility(0);
            } else if (this.fromCache) {
                ForecastActivity.this.mOfflineBanner.setText(staleMessage);
                ForecastActivity.this.mOfflineBanner.setVisibility(0);
            } else if (this.noInternet) {
                ForecastActivity.this.mOfflineBanner.setText("Нет сети. Сохранённого прогноза нет");
                ForecastActivity.this.mOfflineBanner.setVisibility(0);
            } else {
                ForecastActivity.this.mOfflineBanner.setVisibility(8);
            }
            if (ForecastActivity.this.mAdapter == null) {
                ForecastActivity.this.mAdapter = new ForecastListAdapter(arrayList, new ForecastListAdapter.ViewHolder.RecyclerItemClicks() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$ForecastActivity$GetVehicles$_3Tj7JvDzdTGu1PlobLfNi5m1QY
                    @Override // com.noillicedert.bus_unofficial_client.recycler.ForecastListAdapter.ViewHolder.RecyclerItemClicks
                    public final void onItemClick(NewRoute newRoute) {
                        ForecastActivity.GetVehicles.this.lambda$onPostExecute$1(newRoute);
                    }

                    @Override
                    public void onReminderClick(NewRoute newRoute) {
                        ForecastActivity.this.showReminderDialog(newRoute);
                    }
                }, ForecastActivity.this, WamSettings.isNightNow(ForecastActivity.this));
                ForecastActivity.this.mRecyclerView.setAdapter(ForecastActivity.this.mAdapter);
            } else {
                Parcelable onSaveInstanceState = ForecastActivity.this.mRecyclerView.getLayoutManager().onSaveInstanceState();
                ForecastListAdapter forecastListAdapter = ForecastActivity.this.mAdapter;
                arrayList2 = forecastListAdapter.getDataset();
                WamA11yFocus.Focus focused = WamA11yFocus.capture(ForecastActivity.this.mRecyclerView);
                forecastListAdapter.updateData(arrayList);
                ForecastActivity.this.mRecyclerView.getLayoutManager().onRestoreInstanceState(onSaveInstanceState);
                WamA11yFocus.restore(ForecastActivity.this.mRecyclerView, focused);
            }
            if (!this.fromCache && !this.staleExpired && !this.noInternet && !this.loadFailed) {
                String etaMessage = WamEta.announceChanges(ForecastActivity.this.mSwipeLayout,
                        ForecastActivity.this.announcementSpeech(), arrayList2, arrayList);
                if (etaMessage != null) {
                    StopWatchService.updateAnnouncement(etaMessage);
                }
            }
            if (this.staleExpired) {
                ForecastActivity.this.mLastUpdate.setText("Сохранённый прогноз устарел (на " + cachedTime + ")");
            } else if (this.fromCache) {
                ForecastActivity.this.mLastUpdate.setText("Сохранённый прогноз на " + cachedTime + " (нет сети)");
            } else {
                ForecastActivity.this.lastCacheAnnouncedAt = -1L;
                ForecastActivity.this.mLastUpdate.setText(
                        ForecastActivity.this.getString(R.string.last_update, new Object[]{time}));
            }
            ForecastActivity forecastActivity = ForecastActivity.this;
            boolean manualAnnounce = forecastActivity.wamAnnounceResult;
            if (manualAnnounce) {
                forecastActivity.wamAnnounceResult = false;
            }
            if (this.staleExpired) {
                if (manualAnnounce || this.cacheTime != ForecastActivity.this.lastCacheAnnouncedAt) {
                    ForecastActivity.this.lastCacheAnnouncedAt = this.cacheTime;
                    ForecastActivity.this.mSwipeLayout.announceForAccessibility(expiredMessage);
                }
            } else if (this.fromCache) {
                if (manualAnnounce || this.cacheTime != ForecastActivity.this.lastCacheAnnouncedAt) {
                    ForecastActivity.this.lastCacheAnnouncedAt = this.cacheTime;
                    ForecastActivity.this.mSwipeLayout.announceForAccessibility(staleMessage);
                }
            } else if (manualAnnounce) {
                StringBuilder sb = new StringBuilder();
                if (this.noInternet) {
                    sb.append("Нет сети. Сохранённого прогноза нет");
                } else if (this.loadFailed) {
                    sb.append("Не удалось загрузить прогноз");
                } else if (this.count == 0) {
                    sb.append("Транспорта нет");
                } else {
                    sb.append("Обновлено, маршрутов: ");
                    sb.append(this.count);
                }
                ForecastActivity.this.mSwipeLayout.announceForAccessibility(sb.toString());
            }
            if (ForecastActivity.this.mapFragment != null) {
                ForecastActivity.this.mapFragment.clearRoutesCoordinates();
                ForecastActivity.this.mapFragment.clearVehicles();
                ForecastActivity.this.mapFragment.setVehicles(ForecastActivity.this.transportForMap);
                ForecastActivity.this.mBottomSheetBehavior.setState(5);
                ForecastActivity.this.mapFragment.setStopPosition(ForecastActivity.this.stop.getCoord());
            }
            ForecastActivity.this.getVehiclesTask = null;
        }

        public /* synthetic */ void lambda$onPostExecute$1(NewRoute newRoute) {
            if (newRoute.getNum().equals("Неизвестный")) {
                Intent intent = new Intent(ForecastActivity.this, UnknownRouteActivity.class);
                intent.putExtra("routeId", newRoute.getId());
                intent.putExtra("routeType", newRoute.getIntType());
                ForecastActivity.this.startActivity(intent);
                return;
            }
            TransportLocationActivity.start(ForecastActivity.this, newRoute.getRouteId(), true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class ListComparator implements Comparator<ArrayList<Transport>> {
        TreeMap<String, ArrayList<Transport>> base;

        ListComparator(TreeMap<String, ArrayList<Transport>> treeMap) {
            this.base = treeMap;
        }

        @Override // java.util.Comparator
        public int compare(ArrayList<Transport> arrayList, ArrayList<Transport> arrayList2) {
            if (ForecastActivity.this.filter != null) {
                boolean isFilterContainsRoute = isFilterContainsRoute(ForecastActivity.this.filter, arrayList);
                boolean isFilterContainsRoute2 = isFilterContainsRoute(ForecastActivity.this.filter, arrayList2);
                if (isFilterContainsRoute && isFilterContainsRoute2) {
                    return compareTime(arrayList, arrayList2);
                }
                if (isFilterContainsRoute) {
                    return -1;
                }
                if (isFilterContainsRoute2) {
                    return 1;
                }
                return compareTime(arrayList, arrayList2);
            }
            return compareTime(arrayList, arrayList2);
        }

        private int compareTime(ArrayList<Transport> arrayList, ArrayList<Transport> arrayList2) {
            int time = arrayList.get(0).getTime();
            int time2 = arrayList2.get(0).getTime();
            if (time == time2) {
                time--;
            }
            return Integer.compare(time, time2);
        }

        private boolean isFilterContainsRoute(RoutesList routesList, ArrayList<Transport> arrayList) {
            Transport transport = arrayList.get(0);
            Iterator<NewRoute> it = routesList.iterator();
            while (it.hasNext()) {
                NewRoute next = it.next();
                if (next.getNum().equals(transport.route.getNum()) && next.getType().equals(transport.route.getType())) {
                    return true;
                }
            }
            return false;
        }
    }

    private class LoadRouteTask extends AsyncTask<Void, Void, RoutePath> {
        private final NewStop destination;
        private final NewRoute route;

        LoadRouteTask(NewStop destination, NewRoute route) {
            this.destination = destination;
            this.route = route;
        }

        @Override
        protected void onPreExecute() {
            if (mSwipeLayout != null) {
                mSwipeLayout.announceForAccessibility("Загружаю маршрут " + routeLabel(route));
            }
            Toast.makeText(ForecastActivity.this, "Загружаю маршрут…", Toast.LENGTH_SHORT).show();
        }

        @Override
        protected RoutePath doInBackground(Void... values) {
            try {
                return RoutePath.load(ForecastActivity.this, cityConfig, cityDB,
                        route.getRouteId(), destination);
            } catch (Throwable ignored) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(RoutePath path) {
            if (path != null && path.stops.size() >= 2) {
                launchTripService(destination, route, path);
            } else {
                if (mSwipeLayout != null) {
                    mSwipeLayout.announceForAccessibility(
                            "Не удалось загрузить маршрут. Буду следить за расстоянием до цели.");
                }
                Toast.makeText(ForecastActivity.this,
                        "Маршрут недоступен. Слежу за расстоянием до цели.",
                        Toast.LENGTH_LONG).show();
                launchTripService(destination, null, null);
            }
        }
    }
}
