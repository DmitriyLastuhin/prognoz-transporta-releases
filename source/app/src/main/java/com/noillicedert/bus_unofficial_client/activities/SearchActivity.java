package com.noillicedert.bus_unofficial_client.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SectionIndexer;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.CityBounds;
import com.noillicedert.bus_unofficial_client.GuestCityPrefs;
import com.noillicedert.bus_unofficial_client.WamA11yActions;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamDebug;
import com.noillicedert.bus_unofficial_client.activities.SearchActivity;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.utils.CityDownloader;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.TreeSet;
import kotlin.Pair;
import kotlin.TypeCastException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import org.jetbrains.anko.AnkoAsyncContext;
import org.jetbrains.anko.AsyncKt;
import org.osmdroid.util.GeoPoint;
/* compiled from: SearchActivity.kt */
/* loaded from: classes.dex */
public final class SearchActivity extends WamLowVisionActivity {
    public static final Companion Companion = new Companion(null);
    private static final Function1<View, Unit> mStopEntryListener = new Function1<View, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$Companion$mStopEntryListener$1
        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(View view) {
            invoke2(view);
            return Unit.INSTANCE;
        }

        /* renamed from: invoke  reason: avoid collision after fix types in other method */
        public final void invoke2(View v) {
            Intrinsics.checkParameterIsNotNull(v, "v");
            Object tag = v.getTag();
            if (tag == null) {
                throw new TypeCastException("null cannot be cast to non-null type com.noillicedert.bus_unofficial_client.activities.SearchActivity.StopViewHolder");
            }
            SearchActivity.StopViewHolder stopViewHolder = (SearchActivity.StopViewHolder) tag;
            Context context = v.getContext();
            if (context == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.app.Activity");
            }
            String cityId = stopViewHolder.getCityId();
            ForecastActivity.startActivityForResult((Activity) context,
                    stopViewHolder.getStop$app_release().getStopId(), 1, cityId);
        }
    };
    private CityDatabaseHelper cityDB;
    private StopAdapter mListAdapter;
    private ListView mListView;
    private SearchModel mModel;
    private ProgressBar mProgressBar;
    private boolean mRefreshStarted;
    private SearchView mSearchView;
    private Button mNearbyButton;
    private FusedLocationProviderClient mLocationClient;
    private Location mCurrentLocation;
    private LocationCallback mOneShotLocationCallback;
    private boolean mNearbyMode;
    private String currentCityId;
    private String currentCityName;
    private String secondCityId;
    private String secondCityName;
    private ArrayList<NewStop> secondStops;
    private GeoPoint currentCityCenter;
    private GeoPoint secondCityCenter;
    private static final int REQUEST_LOCATION = 125;

    /* compiled from: SearchActivity.kt */
    /* loaded from: classes.dex */
    public interface StopAdapterListener {
        void onFavStopAdd(NewStop newStop);

        void onFavStopDelete(NewStop newStop);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class StopsRefreshObserver implements Observer<CityDownloader.ProgressInfo> {
        public StopsRefreshObserver() {
        }

        @Override // io.reactivex.Observer
        public void onComplete() {
            SearchActivity.this.onStopsRefreshed();
        }

        @Override // io.reactivex.Observer
        public void onError(Throwable th) {
            SearchActivity.this.onStopsRefreshFailed(th);
        }

        @Override // io.reactivex.Observer
        public void onNext(CityDownloader.ProgressInfo progressInfo) {
        }

        @Override // io.reactivex.Observer
        public void onSubscribe(Disposable disposable) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onStopsRefreshFailed(Throwable th) {
        this.mRefreshStarted = false;
        StringBuilder sb = new StringBuilder();
        sb.append("Ошибка загрузки остановок: ");
        if (th != null) {
            sb.append(th.getMessage());
        }
        Toast.makeText(this, sb.toString(), 0).show();
        announce(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onStopsRefreshed() {
        try {
            CityDatabaseHelper cityDatabaseHelper = this.cityDB;
            if (cityDatabaseHelper == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cityDB");
            }
            ArrayList<NewStop> allStations = cityDatabaseHelper.getAllStations();
            if (allStations == null) {
                allStations = new ArrayList<>();
            }
            SearchModel searchModel = this.mModel;
            if (searchModel == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            searchModel.setStops(allStations);
            doMySearch(true);
            if (allStations.size() > 0) {
                return;
            }
            String message = "Остановки не загружены: сервер города не ответил списком остановок";
            Toast.makeText(this, message, 1).show();
            announce(message);
        } catch (Throwable th) {
            WamDebug.toast(this, WamDebug.describe(th));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void refreshStopsIfEmpty() {
        SearchModel searchModel;
        ArrayList<NewStop> stops;
        if (this.mRefreshStarted || (searchModel = this.mModel) == null) {
            return;
        }
        if (searchModel.isStopInitialized() || (stops = searchModel.getStops()) == null || stops.size() <= 0) {
            this.mRefreshStarted = true;
            NewCity cityInfo = new GlobalDatabaseHelper(this).getCityInfo(GlobalDatabaseHelper.getCurrentCityId(this));
            if (cityInfo == null) {
                this.mRefreshStarted = false;
                String message = "Город не выбран — откройте главный экран и выберите город";
                Toast.makeText(this, message, 1).show();
                announce(message);
                return;
            }
            Toast.makeText(this, "Загрузка остановок…", 0).show();
            announce("Загрузка остановок");
            CityDownloader.reactiveUpdate(getApplicationContext(), cityInfo.getName(), cityInfo.getUrl(), cityInfo.isSecured()).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new StopsRefreshObserver());
        }
    }

    public static final void start(Context context) {
        Companion.start(context);
    }

    public static final /* synthetic */ CityDatabaseHelper access$getCityDB$p(SearchActivity searchActivity) {
        CityDatabaseHelper cityDatabaseHelper = searchActivity.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        return cityDatabaseHelper;
    }

    public static final /* synthetic */ StopAdapter access$getMListAdapter$p(SearchActivity searchActivity) {
        StopAdapter stopAdapter = searchActivity.mListAdapter;
        if (stopAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mListAdapter");
        }
        return stopAdapter;
    }

    public static final /* synthetic */ SearchModel access$getMModel$p(SearchActivity searchActivity) {
        SearchModel searchModel = searchActivity.mModel;
        if (searchModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mModel");
        }
        return searchModel;
    }

    public static final /* synthetic */ ProgressBar access$getMProgressBar$p(SearchActivity searchActivity) {
        ProgressBar progressBar = searchActivity.mProgressBar;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mProgressBar");
        }
        return progressBar;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_search);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
            supportActionBar.setTitle(R.string.search);
        }
        View findViewById = findViewById(R.id.search_list);
        ListView listView = (ListView) findViewById;
        listView.setFastScrollAlwaysVisible(true);
        listView.setFastScrollEnabled(true);
        listView.setDivider(null);
        Intrinsics.checkExpressionValueIsNotNull(findViewById, "findViewById<ListView>(R… divider = null\n        }");
        this.mListView = listView;
        View findViewById2 = findViewById(R.id.progressBar);
        Intrinsics.checkExpressionValueIsNotNull(findViewById2, "findViewById(R.id.progressBar)");
        this.mProgressBar = (ProgressBar) findViewById2;
        this.mNearbyButton = (Button) findViewById(R.id.nearby_button);
        if (this.mNearbyButton != null) {
            this.mNearbyButton.setAllCaps(false);
            updateNearbyButton();
            this.mNearbyButton.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    toggleNearby();
                }
            });
        }
        ViewModel viewModel = ViewModelProviders.of(this).get(SearchModel.class);
        Intrinsics.checkExpressionValueIsNotNull(viewModel, "ViewModelProviders.of(th…(SearchModel::class.java)");
        this.mModel = (SearchModel) viewModel;
        SearchActivity searchActivity = this;
        CityDatabaseHelper cityDatabaseHelper = CityDatabaseHelper.getInstance(searchActivity, GlobalDatabaseHelper.getCurrentCityId(searchActivity));
        Intrinsics.checkExpressionValueIsNotNull(cityDatabaseHelper, "CityDatabaseHelper.getIn…r.getCurrentCityId(this))");
        this.cityDB = cityDatabaseHelper;
        this.currentCityId = GlobalDatabaseHelper.getCurrentCityId(this);
        GlobalDatabaseHelper globalDatabase = new GlobalDatabaseHelper(this);
        NewCity currentCity = globalDatabase.getCityInfo(this.currentCityId);
        this.currentCityName = currentCity == null ? "" : currentCity.getName();
        this.currentCityCenter = globalDatabase.getCityCenter(this.currentCityId);
        String guestCity = GuestCityPrefs.getGuest(this);
        String primaryCity = GuestCityPrefs.getPrimary(this);
        String otherCity = guestCity.length() == 0 ? ""
                : (guestCity.equals(this.currentCityId) ? primaryCity : guestCity);
        if (otherCity != null && otherCity.length() > 0
                && !otherCity.equals(this.currentCityId)
                && globalDatabase.isCityInDB(otherCity)
                && GuestCityPrefs.isCombinedSearchEnabled(this)) {
            NewCity otherInfo = globalDatabase.getCityInfo(otherCity);
            this.secondCityId = otherCity;
            this.secondCityName = otherInfo == null ? "" : otherInfo.getName();
            this.secondCityCenter = globalDatabase.getCityCenter(otherCity);
        }
        AsyncKt.doAsync$default(this, null, new Function1<AnkoAsyncContext<SearchActivity>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onCreate$3
            /* JADX INFO: Access modifiers changed from: package-private */

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<SearchActivity> ankoAsyncContext) {
                invoke2(ankoAsyncContext);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke  reason: avoid collision after fix types in other method */
            public final void invoke2(AnkoAsyncContext<SearchActivity> receiver) {
                Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                if (!SearchActivity.access$getMModel$p(SearchActivity.this).isStopInitialized()) {
                    SearchActivity.SearchModel access$getMModel$p = SearchActivity.access$getMModel$p(SearchActivity.this);
                    ArrayList<NewStop> allStations = SearchActivity.access$getCityDB$p(SearchActivity.this).getAllStations();
                    Intrinsics.checkExpressionValueIsNotNull(allStations, "cityDB.allStations");
                    access$getMModel$p.setStops(allStations);
                }
                if (!SearchActivity.access$getMModel$p(SearchActivity.this).isFavInitialized()) {
                    SearchActivity.SearchModel access$getMModel$p2 = SearchActivity.access$getMModel$p(SearchActivity.this);
                    ArrayList<FavoriteStop> favoriteStations = SearchActivity.access$getCityDB$p(SearchActivity.this).getFavoriteStations();
                    Intrinsics.checkExpressionValueIsNotNull(favoriteStations, "cityDB.favoriteStations");
                    access$getMModel$p2.setFavorites(favoriteStations);
                }
                AsyncKt.uiThread(receiver, new Function1<SearchActivity, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onCreate$3.1

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(SearchActivity searchActivity2) {
                        invoke2(searchActivity2);
                        return Unit.INSTANCE;
                    }

                    /* renamed from: invoke  reason: avoid collision after fix types in other method */
                    public final void invoke2(SearchActivity it) {
                        Intrinsics.checkParameterIsNotNull(it, "it");
                        SearchActivity.access$getMProgressBar$p(SearchActivity.this).setVisibility(8);
                        SearchActivity searchActivity2 = SearchActivity.this;
                        searchActivity2.doMySearch();
                        searchActivity2.refreshStopsIfEmpty();
                    }
                });
            }
        }, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 1) {
            AsyncKt.doAsync$default(this, null, new Function1<AnkoAsyncContext<SearchActivity>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onActivityResult$1
                /* JADX INFO: Access modifiers changed from: package-private */

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<SearchActivity> ankoAsyncContext) {
                    invoke2(ankoAsyncContext);
                    return Unit.INSTANCE;
                }

                /* renamed from: invoke  reason: avoid collision after fix types in other method */
                public final void invoke2(AnkoAsyncContext<SearchActivity> receiver) {
                    Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                    SearchActivity.SearchModel access$getMModel$p = SearchActivity.access$getMModel$p(SearchActivity.this);
                    ArrayList<FavoriteStop> favoriteStations = SearchActivity.access$getCityDB$p(SearchActivity.this).getFavoriteStations();
                    Intrinsics.checkExpressionValueIsNotNull(favoriteStations, "cityDB.favoriteStations");
                    access$getMModel$p.setFavorites(favoriteStations);
                    AsyncKt.uiThread(receiver, new Function1<SearchActivity, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onActivityResult$1.1

                        @Override // kotlin.jvm.functions.Function1
                        public /* bridge */ /* synthetic */ Unit invoke(SearchActivity searchActivity) {
                            invoke2(searchActivity);
                            return Unit.INSTANCE;
                        }

                        /* renamed from: invoke  reason: avoid collision after fix types in other method */
                        public final void invoke2(SearchActivity it) {
                            SearchActivity.StopAdapter stopAdapter;
                            Intrinsics.checkParameterIsNotNull(it, "it");
                            stopAdapter = SearchActivity.this.mListAdapter;
                            if (stopAdapter != null) {
                                SearchActivity.access$getMListAdapter$p(SearchActivity.this).updateFavorites$app_release(SearchActivity.access$getMModel$p(SearchActivity.this).getFavorites());
                                SearchActivity.access$getMListAdapter$p(SearchActivity.this).notifyDataSetChanged();
                            }
                        }
                    });
                }
            }, 1, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        stopLocationUpdates();
        super.onDestroy();
        SearchModel searchModel = this.mModel;
        if (searchModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mModel");
        }
        ListView listView = this.mListView;
        if (listView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mListView");
        }
        searchModel.setListViewPosition(listView.onSaveInstanceState());
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final SparseArray<String> createSections(ArrayList<NewStop> arrayList) {
        SparseArray<String> sparseArray = new SparseArray<>();
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        objectRef.element = "";
        for (Pair pair : SequencesKt.toList(SequencesKt.filter(SequencesKt.mapIndexed(CollectionsKt.asSequence(arrayList), new Function2<Integer, NewStop, Pair<? extends Integer, ? extends String>>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$createSections$1
            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Pair<? extends Integer, ? extends String> invoke(Integer num, NewStop newStop) {
                return invoke(num.intValue(), newStop);
            }

            public final Pair<Integer, String> invoke(int i, NewStop newStop) {
                Intrinsics.checkParameterIsNotNull(newStop, "newStop");
                Integer valueOf = Integer.valueOf(i);
                String name = newStop.getName();
                Intrinsics.checkExpressionValueIsNotNull(name, "newStop.name");
                if (name != null) {
                    String upperCase = name.toUpperCase();
                    Intrinsics.checkExpressionValueIsNotNull(upperCase, "(this as java.lang.String).toUpperCase()");
                    if (upperCase.length() <= 0) {
                        upperCase = "?";
                    }
                    if (upperCase != null) {
                        String substring = upperCase.substring(0, 1);
                        Intrinsics.checkExpressionValueIsNotNull(substring, "(this as java.lang.Strin…ing(startIndex, endIndex)");
                        return new Pair<>(valueOf, substring);
                    }
                    throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
                }
                throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
            }
        }), new Function1<Pair<? extends Integer, ? extends String>, Boolean>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$createSections$2
            /* JADX INFO: Access modifiers changed from: package-private */

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Boolean invoke(Pair<? extends Integer, ? extends String> pair2) {
                return Boolean.valueOf(invoke2((Pair<Integer, String>) pair2));
            }

            /* JADX WARN: Type inference failed for: r3v3, types: [T, java.lang.String] */
            /* renamed from: invoke  reason: avoid collision after fix types in other method */
            public final boolean invoke2(Pair<Integer, String> section) {
                Intrinsics.checkParameterIsNotNull(section, "section");
                boolean areEqual = Intrinsics.areEqual((String) objectRef.element, section.getSecond());
                if (!areEqual) {
                    objectRef.element = section.getSecond();
                }
                return !areEqual;
            }
        }))) {
            sparseArray.put(((Number) pair.getFirst()).intValue(), (String) pair.getSecond());
        }
        return sparseArray;
    }

    private static String plural(int number, String one, String few, String many) {
        int lastTwo = number % 100;
        int last = number % 10;
        if (last == 1 && lastTwo != 11) {
            return one;
        }
        if (last >= 2 && last <= 4 && (lastTwo < 12 || lastTwo > 14)) {
            return few;
        }
        return many;
    }

    private static String formatDistance(int meters) {
        if (meters < 1000) {
            return meters + " " + plural(meters, "метр", "метра", "метров");
        }
        double km = meters / 1000.0;
        String value = String.format(Locale.US, "%.1f", km);
        if (value.endsWith(".0")) {
            value = value.substring(0, value.length() - 2);
        }
        value = value.replace('.', ',');
        String unit = value.indexOf(',') >= 0
                ? "километра"
                : plural((int) Math.round(km), "километр", "километра", "километров");
        return value + " " + unit;
    }

    private void announce(String message) {
        try {
            this.mListView.announceForAccessibility(message);
        } catch (Throwable ignored) {
        }
    }

    private void announceResults(boolean announce, boolean nearby) {
        if (!announce || this.mListAdapter == null) {
            return;
        }
        int count = this.mListAdapter.getCount();
        String message;
        if (count == 0) {
            message = "Ничего не найдено";
        } else {
            message = "Найдено " + count + " " + plural(count, "остановка", "остановки", "остановок");
            if (nearby) {
                Object firstItem = this.mListAdapter.getItem(0);
                if (firstItem instanceof NewStop && this.mCurrentLocation != null) {
                    NewStop first = (NewStop) firstItem;
                    GeoPoint point = first.getCoord();
                    float[] result = new float[1];
                    Location.distanceBetween(this.mCurrentLocation.getLatitude(),
                            this.mCurrentLocation.getLongitude(),
                            point.getLatitude(), point.getLongitude(), result);
                    message = message + ". Ближайшая — " + first.getName() + ", "
                            + formatDistance(Math.round(result[0]));
                }
            }
        }
        announce(message);
    }

    private void updateNearbyButton() {
        if (this.mNearbyButton == null) {
            return;
        }
        this.mNearbyButton.setText(this.mNearbyMode ? "Весь список" : "Рядом со мной");
        this.mNearbyButton.setContentDescription(this.mNearbyMode
                ? "Показать остановки по алфавиту"
                : "Показать остановки рядом со мной по расстоянию");
    }

    private void toggleNearby() {
        if (this.mNearbyMode) {
            stopLocationUpdates();
            this.mNearbyMode = false;
            updateNearbyButton();
            doMySearch(true);
            Toast.makeText(this, "Снова по алфавиту", 0).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION);
            return;
        }
        enableNearby();
    }

    @SuppressLint("MissingPermission")
    private void enableNearby() {
        this.mNearbyMode = true;
        updateNearbyButton();
        Toast.makeText(this, "Определяю местоположение…", 0).show();
        announce("Определяю местоположение");
        this.mLocationClient = LocationServices.getFusedLocationProviderClient(this);
        this.mLocationClient.getLastLocation()
                .addOnSuccessListener(new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            applyLocation(location);
                        } else {
                            requestOneLocation();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        nearbyFailed();
                    }
                });
    }

    @SuppressLint("MissingPermission")
    private void requestOneLocation() {
        if (this.mLocationClient == null) {
            nearbyFailed();
            return;
        }
        LocationRequest request = LocationRequest.create();
        request.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        request.setNumUpdates(1);
        request.setInterval(0L);
        this.mOneShotLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                Location location = result == null ? null : result.getLastLocation();
                stopLocationUpdates();
                if (location != null) {
                    applyLocation(location);
                } else {
                    nearbyFailed();
                }
            }
        };
        this.mLocationClient.requestLocationUpdates(request, this.mOneShotLocationCallback,
                Looper.getMainLooper());
    }

    private void applyLocation(Location location) {
        this.mCurrentLocation = location;
        this.mNearbyMode = true;
        updateNearbyButton();
        doMySearch(true);
        Toast.makeText(this, "Список отсортирован по расстоянию", 0).show();
    }

    private void nearbyFailed() {
        this.mNearbyMode = false;
        updateNearbyButton();
        Toast.makeText(this, "Не удалось определить местоположение", 1).show();
        announce("Не удалось определить местоположение");
    }

    private void stopLocationUpdates() {
        if (this.mLocationClient != null && this.mOneShotLocationCallback != null) {
            this.mLocationClient.removeLocationUpdates(this.mOneShotLocationCallback);
            this.mOneShotLocationCallback = null;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableNearby();
            } else {
                this.mNearbyMode = false;
                updateNearbyButton();
                String message = "Разрешение на геолокацию не выдано";
                Toast.makeText(this, message, 1).show();
                announce(message);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void doMySearch() {
        doMySearch(false);
    }

    private void doMySearch(boolean announce) {
        try {
            SearchModel searchModel = this.mModel;
            if (searchModel == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            ArrayList<NewStop> allStationsLike = getCombinedStationsLike(searchModel.getLastSearchQuery());
            final boolean nearby = this.mNearbyMode && this.mCurrentLocation != null;
            final HashMap<StopId, Integer> distances = new HashMap<>();
            if (nearby) {
                for (NewStop stop : allStationsLike) {
                    GeoPoint point = stop.getCoord();
                    float[] result = new float[1];
                    Location.distanceBetween(this.mCurrentLocation.getLatitude(),
                            this.mCurrentLocation.getLongitude(),
                            point.getLatitude(), point.getLongitude(), result);
                    int distance = Math.round(result[0]);
                    distances.put(stop.getStopId(), distance);
                    if (stop instanceof SearchStop) {
                        ((SearchStop) stop).distance = distance;
                    }
                }
                CollectionsKt.sortWith(allStationsLike, new Comparator<NewStop>() {
                    @Override
                    public int compare(NewStop lhs, NewStop rhs) {
                        int l = lhs instanceof SearchStop ? ((SearchStop) lhs).distance : Integer.MAX_VALUE;
                        int r = rhs instanceof SearchStop ? ((SearchStop) rhs).distance : Integer.MAX_VALUE;
                        return Integer.compare(l, r);
                    }
                });
            } else {
                CollectionsKt.sortWith(allStationsLike, new Comparator<NewStop>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$doMySearch$1
                    @Override // java.util.Comparator
                    public final int compare(NewStop lhs, NewStop rhs) {
                        Intrinsics.checkExpressionValueIsNotNull(lhs, "lhs");
                        String name = lhs.getName();
                        Intrinsics.checkExpressionValueIsNotNull(name, "lhs.name");
                        if (name != null) {
                            String upperCase = name.toUpperCase();
                            Intrinsics.checkExpressionValueIsNotNull(upperCase, "(this as java.lang.String).toUpperCase()");
                            Intrinsics.checkExpressionValueIsNotNull(rhs, "rhs");
                            String name2 = rhs.getName();
                            Intrinsics.checkExpressionValueIsNotNull(name2, "rhs.name");
                            if (name2 != null) {
                                String upperCase2 = name2.toUpperCase();
                                Intrinsics.checkExpressionValueIsNotNull(upperCase2, "(this as java.lang.String).toUpperCase()");
                                return upperCase.compareTo(upperCase2);
                            }
                            throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
                        }
                        throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
                    }
                });
            }
            ArrayList<NewStop> arrayList = new ArrayList<>(allStationsLike);
            SparseArray<String> createSections;
            if (nearby) {
                createSections = new SparseArray<>();
                createSections.put(0, "");
            } else {
                createSections = createSections(arrayList);
            }
            SearchModel searchModel2 = this.mModel;
            if (searchModel2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            this.mListAdapter = new StopAdapter(this, arrayList, createSections,
                    searchModel2.getFavorites(), distances, new StopAdapterListener() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$doMySearch$2
                @Override // com.noillicedert.bus_unofficial_client.activities.SearchActivity.StopAdapterListener
                public void onFavStopDelete(NewStop stop) {
                    Intrinsics.checkParameterIsNotNull(stop, "stop");
                    String cityId = stop instanceof SearchStop
                            ? ((SearchStop) stop).cityId : SearchActivity.this.currentCityId;
                    CityDatabaseHelper.removeFavoriteStop(SearchActivity.this, cityId, stop);
                }

                @Override // com.noillicedert.bus_unofficial_client.activities.SearchActivity.StopAdapterListener
                public void onFavStopAdd(NewStop stop) {
                    Intrinsics.checkParameterIsNotNull(stop, "stop");
                    String cityId = stop instanceof SearchStop
                            ? ((SearchStop) stop).cityId : SearchActivity.this.currentCityId;
                    CityDatabaseHelper.addFavoriteStop(SearchActivity.this, cityId, stop);
                }
            });
            ListView listView = this.mListView;
            if (listView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mListView");
            }
            StopAdapter stopAdapter = this.mListAdapter;
            if (stopAdapter == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mListAdapter");
            }
            listView.setAdapter((ListAdapter) stopAdapter);
            SearchModel searchModel3 = this.mModel;
            if (searchModel3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            if (!nearby && Intrinsics.areEqual(searchModel3.getLastSearchQuery(), "")) {
                ListView listView2 = this.mListView;
                if (listView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mListView");
                }
                listView2.setFastScrollEnabled(true);
                ListView listView3 = this.mListView;
                if (listView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mListView");
                }
                listView3.setFastScrollAlwaysVisible(true);
            } else {
                ListView listView4 = this.mListView;
                if (listView4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mListView");
                }
                listView4.setFastScrollEnabled(false);
                ListView listView5 = this.mListView;
                if (listView5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mListView");
                }
                listView5.setFastScrollAlwaysVisible(false);
            }
            SearchModel searchModel4 = this.mModel;
            if (searchModel4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            if (searchModel4.getListViewPosition() != null) {
                ListView listView6 = this.mListView;
                if (listView6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mListView");
                }
                SearchModel searchModel5 = this.mModel;
                if (searchModel5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mModel");
                }
                listView6.onRestoreInstanceState(searchModel5.getListViewPosition());
                SearchModel searchModel6 = this.mModel;
                if (searchModel6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mModel");
                }
                searchModel6.setListViewPosition(null);
            }
            announceResults(announce, nearby);
        } catch (Throwable th) {
            WamDebug.toast(this, WamDebug.describe(th));
        }
    }

    private final ArrayList<NewStop> getAllStationsLike(String str) {
        SearchModel searchModel = this.mModel;
        if (searchModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mModel");
        }
        return filterStops(searchModel.getStops(), str);
    }

    /** Остановки обоих городов: текущего и второго из пары «основной — гостевой». */
    private ArrayList<NewStop> getCombinedStationsLike(String query) {
        java.util.LinkedHashMap<String, ArrayList<SearchStop>> grouped = new java.util.LinkedHashMap<>();
        ArrayList<NewStop> current = getAllStationsLike(query);
        for (int i = 0; i < current.size(); i++) {
            addCombinedHit(grouped, current.get(i), this.currentCityId);
        }
        if (this.secondCityId != null && this.secondCityId.length() > 0) {
            if (this.secondStops == null) {
                this.secondStops = loadSecondCityStops();
            }
            ArrayList<NewStop> second = filterStops(this.secondStops, query);
            for (int i = 0; i < second.size(); i++) {
                addCombinedHit(grouped, second.get(i), this.secondCityId);
            }
        }
        ArrayList<NewStop> result = new ArrayList<>();
        for (ArrayList<SearchStop> group : grouped.values()) {
            result.addAll(group);
        }
        return result;
    }

    private void addCombinedHit(java.util.LinkedHashMap<String, ArrayList<SearchStop>> grouped,
                                NewStop stop, String sourceCityId) {
        if (stop == null || stop.getCoord() == null) {
            return;
        }
        String displayCityId = displayCityId(stop);
        String displayCityName = displayCityId.equals(this.currentCityId)
                ? this.currentCityName : this.secondCityName;
        String nameKey = stop.getName().trim().toUpperCase()
                .replace(" Ш.", " ШОССЕ")
                .replace(" ПР-Т", " ПРОСПЕКТ")
                .replace(" ПР.", " ПРОСПЕКТ")
                .replace(" УЛ.", " УЛИЦА");
        ArrayList<SearchStop> sameName = grouped.get(nameKey);
        if (sameName == null) {
            sameName = new ArrayList<>();
            grouped.put(nameKey, sameName);
        }
        SearchStop candidate = new SearchStop(stop, sourceCityId, displayCityName);
        for (int i = 0; i < sameName.size(); i++) {
            SearchStop existing = sameName.get(i);
            if (distanceBetween(stop.getCoord(), existing.getCoord()) < 30.0f) {
                if (sourceCityId.equals(displayCityId)
                        && !existing.cityId.equals(displayCityId)) {
                    sameName.set(i, candidate);
                }
                return;
            }
        }
        sameName.add(candidate);
    }

    /**
     * В данных bus62 у Новочебоксарска есть остановки, которые физически
     * находятся в Чебоксарах. Город остановки определяем по ближайшему
     * центру города, а не по тому, в чьей базе она встретилась.
     */
    private String displayCityId(NewStop stop) {
        if (this.secondCityId == null || this.secondCityCenter == null
                || this.currentCityCenter == null) {
            return this.currentCityId;
        }
        GeoPoint point = stop.getCoord();
        String byBounds = CityBounds.cityForPoint(this, this.currentCityName,
                this.secondCityName, point, this.currentCityCenter, this.secondCityCenter);
        if (byBounds != null) {
            return byBounds.equals(this.secondCityName) ? this.secondCityId : this.currentCityId;
        }
        float toCurrent = distanceBetween(point, this.currentCityCenter);
        float toSecond = distanceBetween(point, this.secondCityCenter);
        return toCurrent <= toSecond ? this.currentCityId : this.secondCityId;
    }

    private static float distanceBetween(GeoPoint first, GeoPoint second) {
        float[] result = new float[1];
        Location.distanceBetween(first.getLatitude(), first.getLongitude(),
                second.getLatitude(), second.getLongitude(), result);
        return result[0];
    }

    private ArrayList<NewStop> filterStops(ArrayList<NewStop> source, String query) {
        ArrayList<NewStop> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        String needle = query == null ? "" : query.toUpperCase();
        for (int i = 0; i < source.size(); i++) {
            NewStop stop = source.get(i);
            if (stop == null || stop.getName() == null || stop.getName().trim().length() == 0) {
                continue;
            }
            if (needle.length() == 0 || stop.getName().toUpperCase().contains(needle)) {
                result.add(stop);
            }
        }
        return result;
    }

    private ArrayList<NewStop> loadSecondCityStops() {
        ArrayList<NewStop> result = new ArrayList<>();
        if (this.secondCityId == null || this.secondCityId.length() == 0) {
            return result;
        }
        try {
            CityDatabaseHelper helper = CityDatabaseHelper.getInstance(this, this.secondCityId);
            ArrayList<NewStop> stops = helper.getAllStations();
            if (stops != null) {
                result.addAll(stops);
            }
        } catch (Throwable error) {
            WamDebug.toast(this, WamDebug.describe(error));
        } finally {
            CityDatabaseHelper.getInstance(this, this.currentCityId);
        }
        return result;
    }
    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        Intrinsics.checkParameterIsNotNull(item, "item");
        finish();
        return super.onOptionsItemSelected(item);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkParameterIsNotNull(menu, "menu");
        getMenuInflater().inflate(R.menu.search, menu);
        Object systemService = getSystemService("search");
        if (systemService == null) {
            throw new TypeCastException("null cannot be cast to non-null type android.app.SearchManager");
        }
        final SearchManager searchManager = (SearchManager) systemService;
        MenuItem findItem = menu.findItem(R.id.action_search);
        Intrinsics.checkExpressionValueIsNotNull(findItem, "menu.findItem(R.id.action_search)");
        View actionView = findItem.getActionView();
        if (actionView == null) {
            throw new TypeCastException("null cannot be cast to non-null type androidx.appcompat.widget.SearchView");
        }
        this.mSearchView = (SearchView) actionView;
        SearchView searchView = this.mSearchView;
        if (searchView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mSearchView");
        }
        searchView.setSearchableInfo(searchManager.getSearchableInfo(getComponentName()));
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint("Введите остановку");
        View searchText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        if (searchText != null) {
            final int minHeight = Math.round(48.0f * getResources().getDisplayMetrics().density);
            searchText.setMinimumHeight(minHeight);
            searchView.post(new Runnable() {
                @Override
                public void run() {
                    View field = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
                    if (field == null) {
                        return;
                    }
                    field.setMinimumHeight(minHeight);
                    ViewGroup.LayoutParams params = field.getLayoutParams();
                    if (params != null) {
                        params.height = ViewGroup.LayoutParams.MATCH_PARENT;
                        if (params instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                            margins.topMargin = 0;
                            margins.bottomMargin = 0;
                        }
                        field.setLayoutParams(params);
                    }
                    if (field instanceof TextView) {
                        ((TextView) field).setGravity(android.view.Gravity.CENTER_VERTICAL);
                    }
                }
            });
        }
        SearchModel searchModel = this.mModel;
        if (searchModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mModel");
        }
        if (!Intrinsics.areEqual(searchModel.getLastSearchQuery(), "")) {
            SearchModel searchModel2 = this.mModel;
            if (searchModel2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mModel");
            }
            searchView.setQuery(searchModel2.getLastSearchQuery(), false);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onCreateOptionsMenu$$inlined$with$lambda$1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String s) {
                Intrinsics.checkParameterIsNotNull(s, "s");
                SearchActivity.access$getMModel$p(SearchActivity.this).setLastSearchQuery(s);
                SearchActivity.this.doMySearch(true);
                return false;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String s) {
                Intrinsics.checkParameterIsNotNull(s, "s");
                SearchActivity.access$getMModel$p(SearchActivity.this).setLastSearchQuery(s);
                SearchActivity.this.doMySearch();
                return false;
            }
        });
        searchView.setOnCloseListener(new SearchView.OnCloseListener() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$onCreateOptionsMenu$$inlined$with$lambda$2
            @Override // androidx.appcompat.widget.SearchView.OnCloseListener
            public final boolean onClose() {
                SearchActivity.access$getMModel$p(SearchActivity.this).setLastSearchQuery("");
                SearchActivity.this.doMySearch(true);
                return false;
            }
        });
        return super.onCreateOptionsMenu(menu);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: SearchActivity.kt */
    /* loaded from: classes.dex */
    public final class StopAdapter extends BaseAdapter implements SectionIndexer {
        private final ArrayList<NewStop> mDataset;
        private final View.OnClickListener mFavIconListener;
        private final TreeSet<NewStop> mFavorites;
        private final java.util.HashSet<String> mFavoriteKeys = new java.util.HashSet<>();
        private final SparseArray<String> mSections;
        private final HashMap<StopId, Integer> mDistances;
        final /* synthetic */ SearchActivity this$0;

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        public StopAdapter(SearchActivity searchActivity, ArrayList<NewStop> mDataset, SparseArray<String> mSections, ArrayList<FavoriteStop> favoriteStops, HashMap<StopId, Integer> distances, final StopAdapterListener mListener) {
            Intrinsics.checkParameterIsNotNull(mDataset, "mDataset");
            Intrinsics.checkParameterIsNotNull(mSections, "mSections");
            Intrinsics.checkParameterIsNotNull(favoriteStops, "favoriteStops");
            Intrinsics.checkParameterIsNotNull(mListener, "mListener");
            this.this$0 = searchActivity;
            this.mDataset = mDataset;
            this.mSections = mSections;
            this.mDistances = distances;
            this.mFavorites = new TreeSet<>(new Comparator<NewStop>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$StopAdapter$mFavorites$1
                @Override // java.util.Comparator
                public final int compare(NewStop o1, NewStop o2) {
                    Intrinsics.checkExpressionValueIsNotNull(o1, "o1");
                    StopId left = o1.getStopId();
                    Intrinsics.checkExpressionValueIsNotNull(o2, "o2");
                    StopId right = o2.getStopId();
                    Intrinsics.checkExpressionValueIsNotNull(left, "left");
                    int intType = left.getIntType();
                    Intrinsics.checkExpressionValueIsNotNull(right, "right");
                    int intType2 = intType - right.getIntType();
                    return intType2 == 0 ? left.getId() - right.getId() : intType2;
                }
            });
            this.mFavIconListener = new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$StopAdapter$mFavIconListener$1
                @Override // android.view.View.OnClickListener
                public final void onClick(View it) {
                    TreeSet treeSet;
                    TreeSet treeSet2;
                    Intrinsics.checkExpressionValueIsNotNull(it, "it");
                    Object tag = it.getTag();
                    if (tag == null) {
                        throw new TypeCastException("null cannot be cast to non-null type com.noillicedert.bus_unofficial_client.activities.SearchActivity.StopViewHolder");
                    }
                    SearchActivity.StopViewHolder stopViewHolder = (SearchActivity.StopViewHolder) tag;
                    Context context = it.getContext();
                    NewStop stop$app_release = stopViewHolder.getStop$app_release();
                    if (stopViewHolder.getFavorite$app_release()) {
                        mListener.onFavStopDelete(stop$app_release);
                        SearchActivity.StopAdapter.this.mFavoriteKeys.remove(
                                favoriteKey(stopViewHolder.getCityId(), stop$app_release));
                        ImageView favIcon$app_release = stopViewHolder.getFavIcon$app_release();
                        favIcon$app_release.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.all_staroutlined_24dp));
                        stopViewHolder.setFavorite$app_release(false);
                        String label = favoriteLabel(stop$app_release,
                                stopViewHolder.favoriteContext, false);
                        favIcon$app_release.setContentDescription(label);
                        if (favIcon$app_release.getParent() instanceof View) {
                            WamA11yActions.setFavoriteAction(
                                    (View) favIcon$app_release.getParent(),
                                    favIcon$app_release, label);
                        }
                        Toast.makeText(context, context.getString(R.string.fav_stop_deleted, stop$app_release.getName()), 0).show();
                        treeSet2 = SearchActivity.StopAdapter.this.mFavorites;
                        treeSet2.remove(stop$app_release);
                        return;
                    }
                    mListener.onFavStopAdd(stop$app_release);
                    SearchActivity.StopAdapter.this.mFavoriteKeys.add(
                            favoriteKey(stopViewHolder.getCityId(), stop$app_release));
                    ImageView favIcon$app_release2 = stopViewHolder.getFavIcon$app_release();
                    favIcon$app_release2.setImageDrawable(Storage.getColoredDrawable(context, R.drawable.all_starfilled_24dp, R.color.favorite));
                    stopViewHolder.setFavorite$app_release(true);
                    String label = favoriteLabel(stop$app_release,
                            stopViewHolder.favoriteContext, true);
                    favIcon$app_release2.setContentDescription(label);
                    if (favIcon$app_release2.getParent() instanceof View) {
                        WamA11yActions.setFavoriteAction(
                                (View) favIcon$app_release2.getParent(),
                                favIcon$app_release2, label);
                    }
                    Toast.makeText(context, context.getString(R.string.fav_stop_added, stop$app_release.getName()), 0).show();
                    treeSet = SearchActivity.StopAdapter.this.mFavorites;
                    treeSet.add(stop$app_release);
                }
            };
            this.mFavorites.addAll(favoriteStops);
            rebuildFavoriteKeys(favoriteStops);
        }

        private static String favoriteKey(String cityId, NewStop stop) {
            return cityId + ":" + stop.getId() + ":" + stop.getType();
        }

        private String favoriteLabel(NewStop stop, String context, boolean favorite) {
            StringBuilder sb = new StringBuilder(favorite
                    ? "Убрать остановку " : "Добавить остановку ");
            sb.append(stop.getName());
            String contextTrim = context == null ? "" : context.trim();
            if (contextTrim.length() > 0) {
                sb.append(", ").append(contextTrim);
            }
            sb.append(favorite ? " из избранного" : " в избранное");
            return sb.toString();
        }

        private void rebuildFavoriteKeys(ArrayList<FavoriteStop> favoriteStops) {
            this.mFavoriteKeys.clear();
            if (favoriteStops != null) {
                for (int i = 0; i < favoriteStops.size(); i++) {
                    this.mFavoriteKeys.add(favoriteKey(this.this$0.currentCityId, favoriteStops.get(i)));
                }
            }
            if (this.this$0.secondCityId != null) {
                this.mFavoriteKeys.addAll(CityDatabaseHelper.getFavoriteKeys(
                        this.this$0, this.this$0.secondCityId));
            }
        }

        public final void updateFavorites$app_release(ArrayList<FavoriteStop> favoriteStops) {
            Intrinsics.checkParameterIsNotNull(favoriteStops, "favoriteStops");
            this.mFavorites.clear();
            this.mFavorites.addAll(favoriteStops);
            rebuildFavoriteKeys(favoriteStops);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.mDataset.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            if (i < 0 || i >= this.mDataset.size()) {
                return null;
            }
            return this.mDataset.get(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, final ViewGroup parent) {
            Intrinsics.checkParameterIsNotNull(parent, "parent");
            Function1<NewStop, View> function1 = new Function1<NewStop, View>() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$StopAdapter$getView$1
                /* JADX INFO: Access modifiers changed from: package-private */
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */

                /* JADX WARN: Multi-variable type inference failed */
                /* JADX WARN: Type inference failed for: r1v13, types: [com.noillicedert.bus_unofficial_client.activities.SearchActivity$sam$android_view_View_OnClickListener$0] */
                @Override // kotlin.jvm.functions.Function1
                @SuppressLint({"ViewHolder"})
                public final View invoke(NewStop stop) {
                    final Function1<View, Unit> function12;
                    View.OnClickListener onClickListener;
                    Intrinsics.checkParameterIsNotNull(stop, "stop");
                    Object systemService = SearchActivity.StopAdapter.this.this$0.getSystemService("layout_inflater");
                    if (systemService == null) {
                        throw new TypeCastException("null cannot be cast to non-null type android.view.LayoutInflater");
                    }
                    View nonNullConvertView = ((LayoutInflater) systemService).inflate(R.layout.list_item_search, parent, false);
                    View findViewById = nonNullConvertView.findViewById(R.id.item_name);
                    Intrinsics.checkExpressionValueIsNotNull(findViewById, "nonNullConvertView.findViewById(R.id.item_name)");
                    TextView textView = (TextView) findViewById;
                    View findViewById2 = nonNullConvertView.findViewById(R.id.item_description);
                    Intrinsics.checkExpressionValueIsNotNull(findViewById2, "nonNullConvertView.findV…Id(R.id.item_description)");
                    TextView textView2 = (TextView) findViewById2;
                    View findViewById3 = nonNullConvertView.findViewById(R.id.header_letter);
                    Intrinsics.checkExpressionValueIsNotNull(findViewById3, "nonNullConvertView.findV…wById(R.id.header_letter)");
                    TextView textView3 = (TextView) findViewById3;
                    View findViewById4 = nonNullConvertView.findViewById(R.id.favicon);
                    Intrinsics.checkExpressionValueIsNotNull(findViewById4, "nonNullConvertView.findViewById(R.id.favicon)");
                    SearchActivity.StopViewHolder stopViewHolder = new SearchActivity.StopViewHolder(textView, textView2, textView3, (ImageView) findViewById4, stop);
                    if (stop instanceof SearchStop) {
                        stopViewHolder.setCityId(((SearchStop) stop).cityId);
                    }
                    function12 = SearchActivity.mStopEntryListener;
                    if (function12 != null) {
                        nonNullConvertView.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.SearchActivity$sam$android_view_View_OnClickListener$0
                            @Override // android.view.View.OnClickListener
                            public final /* synthetic */ void onClick(View view2) {
                                Intrinsics.checkExpressionValueIsNotNull(function12.invoke(view2), "invoke(...)");
                            }
                        });
                    }
                    ImageView favIcon$app_release = stopViewHolder.getFavIcon$app_release();
                    onClickListener = SearchActivity.StopAdapter.this.mFavIconListener;
                    favIcon$app_release.setOnClickListener(onClickListener);
                    stopViewHolder.getFavIcon$app_release().setTag(stopViewHolder);
                    Intrinsics.checkExpressionValueIsNotNull(nonNullConvertView, "nonNullConvertView");
                    nonNullConvertView.setTag(stopViewHolder);
                    return nonNullConvertView;
                }
            };
            NewStop stop = this.mDataset.get(i);
            if (view == null) {
                Intrinsics.checkExpressionValueIsNotNull(stop, "stop");
                view = function1.invoke(stop);
            }
            Object tag = view.getTag();
            if (tag == null) {
                throw new TypeCastException("null cannot be cast to non-null type com.noillicedert.bus_unofficial_client.activities.SearchActivity.StopViewHolder");
            }
            StopViewHolder stopViewHolder = (StopViewHolder) tag;
            Context context = view.getContext();
            TextView name$app_release = stopViewHolder.getName$app_release();
            Intrinsics.checkExpressionValueIsNotNull(stop, "stop");
            name$app_release.setText(stop.getName());
            stopViewHolder.setStop$app_release(stop);
            SearchStop hit = stop instanceof SearchStop ? (SearchStop) stop : null;
            String cityId = hit == null ? this.this$0.currentCityId : hit.cityId;
            stopViewHolder.setCityId(cityId);
            String cityName = hit == null ? this.this$0.currentCityName : hit.cityName;
            TextView headerLetter$app_release = stopViewHolder.getHeaderLetter$app_release();
            String str = this.mSections.get(i);
            if (str == null) {
                str = "";
            }
            headerLetter$app_release.setText(str);
            if (this.mFavoriteKeys.contains(favoriteKey(cityId, stop))) {
                if (!stopViewHolder.getFavorite$app_release()) {
                    stopViewHolder.getFavIcon$app_release().setImageDrawable(Storage.getColoredDrawable(context, R.drawable.all_starfilled_24dp, R.color.favorite));
                }
                stopViewHolder.setFavorite$app_release(true);
            } else {
                if (stopViewHolder.getFavorite$app_release()) {
                    stopViewHolder.getFavIcon$app_release().setImageDrawable(ContextCompat.getDrawable(context, R.drawable.all_staroutlined_24dp));
                }
                stopViewHolder.setFavorite$app_release(false);
            }
            StopId stopId = stop.getStopId();
            Intrinsics.checkExpressionValueIsNotNull(stopId, "stop.stopId");
            String descr = stop.getDescr() == null ? "" : stop.getDescr();
            if (hit != null && this.this$0.mNearbyMode && hit.distance >= 0) {
                String distance = SearchActivity.formatDistance(hit.distance);
                descr = descr.length() == 0 ? distance : distance + " · " + descr;
            }
            if (this.this$0.secondCityId != null) {
                String city = cityName == null ? "" : cityName;
                descr = descr.length() == 0 ? city : city + " · " + descr;
            }
            stopViewHolder.favoriteContext = descr;
            String favoriteLabel = favoriteLabel(stop, descr,
                    stopViewHolder.getFavorite$app_release());
            stopViewHolder.getFavIcon$app_release().setContentDescription(favoriteLabel);
            WamA11yActions.setFavoriteAction(view, stopViewHolder.getFavIcon$app_release(), favoriteLabel);
            if (stopId.getIntType() == 1) {
                SpannableString spannableString = new SpannableString(" (Тр)  " + descr);
                if (WamLowVision.isEnabled(context)) {
                    spannableString.setSpan(new BackgroundColorSpan(WamLowVision.accentColor(context)), 0, 6, 33);
                    spannableString.setSpan(new ForegroundColorSpan(WamLowVision.accentTextColor(context)), 0, 6, 33);
                } else {
                    spannableString.setSpan(new BackgroundColorSpan(ContextCompat.getColor(context, R.color.accent)), 0, 6, 33);
                    spannableString.setSpan(new ForegroundColorSpan(WamLowVision.BLACK), 0, 6, 33);
                }
                stopViewHolder.getDescription$app_release().setText(spannableString);
            } else {
                stopViewHolder.getDescription$app_release().setText(descr);
            }
            return view;
        }

        @Override // android.widget.SectionIndexer
        public Object[] getSections() {
            Object[] objArr = new Object[this.mSections.size()];
            int length = objArr.length;
            for (int i = 0; i < length; i++) {
                objArr[i] = this.mSections.valueAt(i);
            }
            return objArr;
        }

        @Override // android.widget.SectionIndexer
        public int getPositionForSection(int i) {
            return this.mSections.keyAt(i);
        }

        @Override // android.widget.SectionIndexer
        public int getSectionForPosition(int i) {
            int size = this.mSections.size() - 1;
            for (int i2 = 0; i2 < size; i2++) {
                if (i >= this.mSections.keyAt(i2) && i < this.mSections.keyAt(i2 + 1)) {
                    return i2;
                }
            }
            if (i >= this.mSections.keyAt(this.mSections.size() - 1)) {
                return this.mSections.size() - 1;
            }
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* compiled from: SearchActivity.kt */
    /* loaded from: classes.dex */
    public static final class StopViewHolder {
        private TextView description;
        private ImageView favIcon;
        private boolean favorite;
        private TextView headerLetter;
        private TextView name;
        private String cityId;
        private NewStop stop;
        String favoriteContext = "";

        public StopViewHolder(TextView name, TextView description, TextView headerLetter, ImageView favIcon, NewStop stop) {
            Intrinsics.checkParameterIsNotNull(name, "name");
            Intrinsics.checkParameterIsNotNull(description, "description");
            Intrinsics.checkParameterIsNotNull(headerLetter, "headerLetter");
            Intrinsics.checkParameterIsNotNull(favIcon, "favIcon");
            Intrinsics.checkParameterIsNotNull(stop, "stop");
            this.name = name;
            this.description = description;
            this.headerLetter = headerLetter;
            this.favIcon = favIcon;
            this.stop = stop;
        }

        public final TextView getDescription$app_release() {
            return this.description;
        }

        public final ImageView getFavIcon$app_release() {
            return this.favIcon;
        }

        public final TextView getHeaderLetter$app_release() {
            return this.headerLetter;
        }

        public final TextView getName$app_release() {
            return this.name;
        }

        public final NewStop getStop$app_release() {
            return this.stop;
        }

        public final void setStop$app_release(NewStop newStop) {
            Intrinsics.checkParameterIsNotNull(newStop, "<set-?>");
            this.stop = newStop;
        }

        public final String getCityId() {
            return this.cityId;
        }

        public final void setCityId(String cityId) {
            this.cityId = cityId;
        }

        public final boolean getFavorite$app_release() {
            return this.favorite;
        }

        public final void setFavorite$app_release(boolean z) {
            this.favorite = z;
        }
    }

    /* compiled from: SearchActivity.kt */
    /* loaded from: classes.dex */
    public static final class SearchModel extends ViewModel {
        public ArrayList<FavoriteStop> favorites;
        private String lastSearchQuery = "";
        private Parcelable listViewPosition;
        public ArrayList<NewStop> stops;

        public final ArrayList<NewStop> getStops() {
            ArrayList<NewStop> arrayList = this.stops;
            if (arrayList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("stops");
            }
            return arrayList;
        }

        public final void setStops(ArrayList<NewStop> arrayList) {
            Intrinsics.checkParameterIsNotNull(arrayList, "<set-?>");
            this.stops = arrayList;
        }

        public final ArrayList<FavoriteStop> getFavorites() {
            ArrayList<FavoriteStop> arrayList = this.favorites;
            if (arrayList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("favorites");
            }
            return arrayList;
        }

        public final void setFavorites(ArrayList<FavoriteStop> arrayList) {
            Intrinsics.checkParameterIsNotNull(arrayList, "<set-?>");
            this.favorites = arrayList;
        }

        public final String getLastSearchQuery() {
            return this.lastSearchQuery;
        }

        public final void setLastSearchQuery(String str) {
            Intrinsics.checkParameterIsNotNull(str, "<set-?>");
            this.lastSearchQuery = str;
        }

        public final Parcelable getListViewPosition() {
            return this.listViewPosition;
        }

        public final void setListViewPosition(Parcelable parcelable) {
            this.listViewPosition = parcelable;
        }

        public final boolean isFavInitialized() {
            return this.favorites != null;
        }

        public final boolean isStopInitialized() {
            return this.stops != null;
        }
    }

    /* compiled from: SearchActivity.kt */
    /* loaded from: classes.dex */
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public final void start(Context context) {
            Intrinsics.checkParameterIsNotNull(context, "context");
            context.startActivity(new Intent(context, SearchActivity.class));
        }
    }
}
