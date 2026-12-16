package com.noillicedert.bus_unofficial_client.activities;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamPermissions;
import com.noillicedert.bus_unofficial_client.WamInsets;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamMapA11y;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.entities.TransportMarkerInfo;
import com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.anko.AnkoAsyncContext;
import org.jetbrains.anko.AsyncKt;
import org.osmdroid.util.GeoPoint;
/* compiled from: MapActivity.kt */
/* loaded from: classes.dex */
public final class MapActivity extends WamLowVisionActivity implements GoogleApiClient.ConnectionCallbacks, TransportMapFragment.OnFragmentInteractionListener {
    public static final Companion Companion = new Companion(null);
    private CityDatabaseHelper cityDB;
    private FloatingActionButton fabIn;
    private FloatingActionButton fabLocation;
    private FloatingActionButton fabOut;
    private FrameLayout frameLayout;
    private View.OnClickListener locationButtonListener;
    private BottomSheetBehavior<?> mBottomSheetBehavior;
    private boolean mClusterAddNeeded = true;
    private GoogleApiClient mGoogleApiClient;
    private ProgressBar mProgress;
    private TransportMapFragment mapFragment;
    private MapModel mapModel;
    private TextView sDescription;
    private ImageView sFavorite;
    private TextView sName;

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(TransportMarkerInfo transportMarkerInfo, Transport transport, NewRoute newRoute) {
        int minutesLast;
        String str = null;
        NewRoute newRoute2 = newRoute;
        if (newRoute2 == null) {
            if (transportMarkerInfo != null) {
                newRoute2 = transportMarkerInfo.getRoute();
            } else if (transport != null) {
                newRoute2 = transport.route;
            }
        }
        if (newRoute2 != null) {
            final NewRoute newRouteFinal = newRoute2;
            String str2 = "Маршрут " + newRoute2.getNum();
            StringBuilder sb = new StringBuilder();
            if (transport != null) {
                str = transport.gosNum;
            } else if (transportMarkerInfo != null) {
                str = transportMarkerInfo.getGosNum();
            }
            if (str != null) {
                sb.append("Гос. номер: ");
                sb.append(str);
            }
            if (transport != null) {
                String str3 = transport.stop;
                if (str3 != null) {
                    if (sb.length() != 0) {
                        sb.append(" · ");
                    }
                    sb.append(str3);
                }
                String str4 = transport.min;
                if (str4 != null) {
                    if (sb.length() != 0) {
                        sb.append(" · ");
                    }
                    sb.append("через ");
                    sb.append(str4);
                    sb.append(" мин");
                }
            } else if (transportMarkerInfo != null && (minutesLast = transportMarkerInfo.minutesLast()) > 0) {
                if (sb.length() != 0) {
                    sb.append(" · ");
                }
                sb.append("обновлено ");
                sb.append(minutesLast);
                sb.append(" мин назад");
            }
            if (sb.length() == 0) {
                sb.append("На карте");
            }
            String sb2 = sb.toString();
            TextView textView = this.sName;
            if (textView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sName");
            }
            textView.setText(str2);
            TextView textView2 = this.sDescription;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sDescription");
            }
            textView2.setText(sb2);
            BottomSheetBehavior<?> bottomSheetBehavior = this.mBottomSheetBehavior;
            if (bottomSheetBehavior == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
            }
            bottomSheetBehavior.setState(4);
            ImageView imageView = this.sFavorite;
            if (imageView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sFavorite");
            }
            imageView.setImageDrawable(Storage.getThemedDrawable(this, R.drawable.all_forecast_24dp));
            imageView.setContentDescription("Все рейсы маршрута " + newRoute2.getNum());
            imageView.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$wamVehicleRoute$1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    RouteId routeId;
                    MapActivity mapActivity = MapActivity.this;
                    NewRoute newRoute3 = newRouteFinal;
                    if (mapActivity == null || newRoute3 == null || (routeId = newRoute3.getRouteId()) == null) {
                        return;
                    }
                    TransportLocationActivity.start(mapActivity, routeId, false);
                }
            });
            FloatingActionButton floatingActionButton = this.fabLocation;
            if (floatingActionButton == null) {
                Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
            }
            floatingActionButton.setImageResource(R.drawable.all_location_24dp);
            floatingActionButton.setContentDescription("Показать транспорт на карте");
            GeoPoint geoPoint = null;
            if (transportMarkerInfo != null) {
                geoPoint = transportMarkerInfo.getPosition();
            } else if (transport != null) {
                geoPoint = transport.getCoords();
            }
            final GeoPoint geoPointFinal = geoPoint;
            floatingActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$wamVehicleCenter$1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    GeoPoint geoPoint2;
                    TransportMapFragment access$getMapFragment$p;
                    MapActivity mapActivity = MapActivity.this;
                    if (mapActivity == null || (geoPoint2 = geoPointFinal) == null || (access$getMapFragment$p = MapActivity.access$getMapFragment$p(mapActivity)) == null) {
                        return;
                    }
                    access$getMapFragment$p.setCenter(geoPoint2);
                }
            });
        }
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnectionSuspended(int i) {
    }

    public static final /* synthetic */ CityDatabaseHelper access$getCityDB$p(MapActivity mapActivity) {
        CityDatabaseHelper cityDatabaseHelper = mapActivity.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        return cityDatabaseHelper;
    }

    public static final /* synthetic */ FloatingActionButton access$getFabIn$p(MapActivity mapActivity) {
        FloatingActionButton floatingActionButton = mapActivity.fabIn;
        if (floatingActionButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabIn");
        }
        return floatingActionButton;
    }

    public static final /* synthetic */ FloatingActionButton access$getFabLocation$p(MapActivity mapActivity) {
        FloatingActionButton floatingActionButton = mapActivity.fabLocation;
        if (floatingActionButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
        }
        return floatingActionButton;
    }

    public static final /* synthetic */ FloatingActionButton access$getFabOut$p(MapActivity mapActivity) {
        FloatingActionButton floatingActionButton = mapActivity.fabOut;
        if (floatingActionButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabOut");
        }
        return floatingActionButton;
    }

    public static final /* synthetic */ FrameLayout access$getFrameLayout$p(MapActivity mapActivity) {
        FrameLayout frameLayout = mapActivity.frameLayout;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("frameLayout");
        }
        return frameLayout;
    }

    public static final /* synthetic */ ProgressBar access$getMProgress$p(MapActivity mapActivity) {
        ProgressBar progressBar = mapActivity.mProgress;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mProgress");
        }
        return progressBar;
    }

    public static final /* synthetic */ TransportMapFragment access$getMapFragment$p(MapActivity mapActivity) {
        TransportMapFragment transportMapFragment = mapActivity.mapFragment;
        if (transportMapFragment == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mapFragment");
        }
        return transportMapFragment;
    }

    public static final /* synthetic */ MapModel access$getMapModel$p(MapActivity mapActivity) {
        MapModel mapModel = mapActivity.mapModel;
        if (mapModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mapModel");
        }
        return mapModel;
    }

    public static final /* synthetic */ ImageView access$getSFavorite$p(MapActivity mapActivity) {
        ImageView imageView = mapActivity.sFavorite;
        if (imageView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sFavorite");
        }
        return imageView;
    }

    /* compiled from: MapActivity.kt */
    /* loaded from: classes.dex */
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_map);
        MapActivity mapActivity = this;
        CityDatabaseHelper cityDatabaseHelper = CityDatabaseHelper.getInstance(mapActivity, GlobalDatabaseHelper.getCurrentCityId(mapActivity));
        Intrinsics.checkExpressionValueIsNotNull(cityDatabaseHelper, "CityDatabaseHelper.getIn…r.getCurrentCityId(this))");
        this.cityDB = cityDatabaseHelper;
        this.mapFragment = new TransportMapFragment();
        FragmentTransaction beginTransaction = getSupportFragmentManager().beginTransaction();
        TransportMapFragment transportMapFragment = this.mapFragment;
        if (transportMapFragment == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mapFragment");
        }
        beginTransaction.replace(R.id.layout_of_map_view, transportMapFragment);
        beginTransaction.commit();
        TransportMapFragment transportMapFragment2 = this.mapFragment;
        if (transportMapFragment2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mapFragment");
        }
        transportMapFragment2.setCenter(new GlobalDatabaseHelper(mapActivity).getCityCenter(GlobalDatabaseHelper.getCurrentCityId(mapActivity)));
        View findViewById = findViewById(R.id.layout_of_map_view);
        Intrinsics.checkExpressionValueIsNotNull(findViewById, "findViewById(R.id.layout_of_map_view)");
        this.frameLayout = (FrameLayout) findViewById;
        View findViewById2 = findViewById(R.id.fab_zoom_in);
        FloatingActionButton floatingActionButton = (FloatingActionButton) findViewById2;
        floatingActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$onCreate$$inlined$apply$lambda$1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MapActivity.access$getMapFragment$p(MapActivity.this).zoomIn();
            }
        });
        Intrinsics.checkExpressionValueIsNotNull(findViewById2, "findViewById<FloatingAct…ment.zoomIn() }\n        }");
        this.fabIn = floatingActionButton;
        View findViewById3 = findViewById(R.id.fab_zoom_out);
        FloatingActionButton floatingActionButton2 = (FloatingActionButton) findViewById3;
        floatingActionButton2.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$onCreate$$inlined$apply$lambda$2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MapActivity.access$getMapFragment$p(MapActivity.this).zoomOut();
            }
        });
        Intrinsics.checkExpressionValueIsNotNull(findViewById3, "findViewById<FloatingAct…ent.zoomOut() }\n        }");
        this.fabOut = floatingActionButton2;
        RelativeLayout relativeLayout = (RelativeLayout) findViewById(R.id.container);
        if (WamLowVision.isEnabled(this)) {
            int extra = (int) (24.0f * getResources().getDisplayMetrics().density + 0.5f);
            relativeLayout.setPadding(relativeLayout.getPaddingLeft(), relativeLayout.getPaddingTop(),
                    relativeLayout.getPaddingRight(), relativeLayout.getPaddingBottom() + extra);
        }
        WamInsets.padBottom(relativeLayout);
        BottomSheetBehavior<?> from = BottomSheetBehavior.from(relativeLayout);
        from.setState(5);
        from.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$onCreate$$inlined$apply$lambda$3
            @Override // com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
            public void onSlide(View bottomSheet, float f) {
                Intrinsics.checkParameterIsNotNull(bottomSheet, "bottomSheet");
            }

            @Override // com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
            public void onStateChanged(View bottomSheet, int i) {
                ActionBar supportActionBar;
                Intrinsics.checkParameterIsNotNull(bottomSheet, "bottomSheet");
                if (i == 5) {
                    MapActivity.this.resetLocationFab();
                    ActionBar supportActionBar2 = MapActivity.this.getSupportActionBar();
                    if (supportActionBar2 != null) {
                        supportActionBar2.setHomeAsUpIndicator(0);
                    }
                }
                if ((i == 3 || i == 4) && (supportActionBar = MapActivity.this.getSupportActionBar()) != null) {
                    supportActionBar.setHomeAsUpIndicator(Storage.getColoredDrawable(MapActivity.this, R.drawable.all_close_24dp, R.color.icons));
                }
            }
        });
        Intrinsics.checkExpressionValueIsNotNull(from, "BottomSheetBehavior.from…\n            })\n        }");
        this.mBottomSheetBehavior = from;
        View findViewById4 = findViewById(R.id.progressBar);
        Intrinsics.checkExpressionValueIsNotNull(findViewById4, "findViewById(R.id.progressBar)");
        this.mProgress = (ProgressBar) findViewById4;
        View findViewById5 = relativeLayout.findViewById(R.id.stop_name);
        Intrinsics.checkExpressionValueIsNotNull(findViewById5, "bottomView.findViewById(R.id.stop_name)");
        this.sName = (TextView) findViewById5;
        View findViewById6 = relativeLayout.findViewById(R.id.stop_description);
        Intrinsics.checkExpressionValueIsNotNull(findViewById6, "bottomView.findViewById(R.id.stop_description)");
        this.sDescription = (TextView) findViewById6;
        View findViewById7 = relativeLayout.findViewById(R.id.stop_favorite);
        Intrinsics.checkExpressionValueIsNotNull(findViewById7, "bottomView.findViewById(R.id.stop_favorite)");
        ImageView imageView = (ImageView) findViewById7;
        this.sFavorite = imageView;
        imageView.setContentDescription("Добавить остановку в избранное");
        View findViewById8 = findViewById(R.id.fab_location);
        FloatingActionButton floatingActionButton3 = (FloatingActionButton) findViewById8;
        floatingActionButton3.setOnClickListener(this.locationButtonListener);
        Intrinsics.checkExpressionValueIsNotNull(findViewById8, "findViewById<FloatingAct…ButtonListener)\n        }");
        this.fabLocation = floatingActionButton3;
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setTitle(R.string.map);
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        this.locationButtonListener = getLocationButtonListener();
        ViewModel viewModel = ViewModelProviders.of(this).get(MapModel.class);
        Intrinsics.checkExpressionValueIsNotNull(viewModel, "ViewModelProviders.of(th…get(MapModel::class.java)");
        this.mapModel = (MapModel) viewModel;
        WamMapA11y.install(this);
    }

    private final View.OnClickListener getLocationButtonListener() {
        return new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$getLocationButtonListener$1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GoogleApiClient googleApiClient;
                if (WamPermissions.hasLocation(MapActivity.this)) {
                    MapActivity.this.mGoogleApiClient = new GoogleApiClient.Builder(MapActivity.this).addConnectionCallbacks(MapActivity.this).addOnConnectionFailedListener(new GoogleApiClient.OnConnectionFailedListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$getLocationButtonListener$1.1
                        @Override // com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
                        public final void onConnectionFailed(ConnectionResult connectionResult) {
                            Intrinsics.checkParameterIsNotNull(connectionResult, "<anonymous parameter 0>");
                        }
                    }).addApi(LocationServices.API).build();
                    googleApiClient = MapActivity.this.mGoogleApiClient;
                    if (googleApiClient == null) {
                        Intrinsics.throwNpe();
                    }
                    googleApiClient.connect();
                    return;
                }
                WamPermissions.requestLocation(MapActivity.this, 124);
            }
        };
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        Intrinsics.checkParameterIsNotNull(item, "item");
        BottomSheetBehavior<?> bottomSheetBehavior = this.mBottomSheetBehavior;
        if (bottomSheetBehavior == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
        }
        if (bottomSheetBehavior.getState() == 5) {
            finish();
        } else {
            BottomSheetBehavior<?> bottomSheetBehavior2 = this.mBottomSheetBehavior;
            if (bottomSheetBehavior2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
            }
            bottomSheetBehavior2.setState(5);
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        BottomSheetBehavior<?> bottomSheetBehavior = this.mBottomSheetBehavior;
        if (bottomSheetBehavior == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
        }
        if (bottomSheetBehavior.getState() != 5) {
            BottomSheetBehavior<?> bottomSheetBehavior2 = this.mBottomSheetBehavior;
            if (bottomSheetBehavior2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
            }
            bottomSheetBehavior2.setState(5);
            return;
        }
        super.onBackPressed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void resetLocationFab() {
        FloatingActionButton floatingActionButton = this.fabLocation;
        if (floatingActionButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
        }
        floatingActionButton.setImageResource(R.drawable.all_location_24dp);
        FloatingActionButton floatingActionButton2 = this.fabLocation;
        if (floatingActionButton2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
        }
        floatingActionButton2.setOnClickListener(this.locationButtonListener);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        AsyncKt.doAsync$default(this, null, new Function1<AnkoAsyncContext<MapActivity>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$onResume$1
            /* JADX INFO: Access modifiers changed from: package-private */

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<MapActivity> ankoAsyncContext) {
                invoke2(ankoAsyncContext);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke  reason: avoid collision after fix types in other method */
            public final void invoke2(AnkoAsyncContext<MapActivity> receiver) {
                Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                if (MapActivity.access$getMapModel$p(MapActivity.this).getStops() == null) {
                    MapActivity.access$getMapModel$p(MapActivity.this).setStops(MapActivity.access$getCityDB$p(MapActivity.this).getAllStations());
                }
                AsyncKt.uiThread(receiver, new Function1<MapActivity, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$onResume$1.1

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(MapActivity mapActivity) {
                        invoke2(mapActivity);
                        return Unit.INSTANCE;
                    }

                    /* renamed from: invoke  reason: avoid collision after fix types in other method */
                    public final void invoke2(MapActivity it) {
                        boolean z;
                        Intrinsics.checkParameterIsNotNull(it, "it");
                        z = MapActivity.this.mClusterAddNeeded;
                        if (z) {
                            MapActivity.access$getMapFragment$p(MapActivity.this).addClusteredStops(MapActivity.access$getMapModel$p(MapActivity.this).getStops());
                            MapActivity.access$getFrameLayout$p(MapActivity.this).setVisibility(0);
                            MapActivity.access$getFabIn$p(MapActivity.this).show();
                            MapActivity.access$getFabOut$p(MapActivity.this).show();
                            MapActivity.access$getFabLocation$p(MapActivity.this).show();
                            MapActivity.access$getMProgress$p(MapActivity.this).setVisibility(8);
                            MapActivity.this.mClusterAddNeeded = false;
                        }
                    }
                });
            }
        }, 1, null);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity, androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback
    public void onRequestPermissionsResult(int i, String[] permissions, int[] grantResults) {
        Intrinsics.checkParameterIsNotNull(permissions, "permissions");
        Intrinsics.checkParameterIsNotNull(grantResults, "grantResults");
        switch (i) {
            case 123:
                if (grantResults[0] != 0) {
                    Toast.makeText(this, "Нет доступа к накопителю", 0).show();
                    return;
                }
                Intent intent = getIntent();
                finish();
                startActivity(intent);
                return;
            case 124:
                if (!WamPermissions.hasLocation(this)) {
                    Toast.makeText(this, "Нет доступа к местоположению", 0).show();
                    return;
                }
                getLocationButtonListener().onClick(null);
                return;
            default:
                super.onRequestPermissionsResult(i, permissions, grantResults);
                return;
        }
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnected(Bundle bundle) {
        Location lastLocation = LocationServices.FusedLocationApi.getLastLocation(this.mGoogleApiClient);
        if (lastLocation != null) {
            TransportMapFragment transportMapFragment = this.mapFragment;
            if (transportMapFragment == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mapFragment");
            }
            transportMapFragment.drawUserLocation(lastLocation);
        }
        GoogleApiClient googleApiClient = this.mGoogleApiClient;
        if (googleApiClient == null) {
            Intrinsics.throwNpe();
        }
        googleApiClient.disconnect();
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(final NewStop stop) {
        Intrinsics.checkParameterIsNotNull(stop, "stop");
        TextView textView = this.sName;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sName");
        }
        textView.setText(stop.getName());
        TextView textView2 = this.sDescription;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sDescription");
        }
        textView2.setText(stop.getDescr());
        BottomSheetBehavior<?> bottomSheetBehavior = this.mBottomSheetBehavior;
        if (bottomSheetBehavior == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mBottomSheetBehavior");
        }
        bottomSheetBehavior.setState(4);
        CityDatabaseHelper cityDatabaseHelper = this.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        if (cityDatabaseHelper.isFavoriteStop(stop)) {
            ImageView imageView = this.sFavorite;
            if (imageView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sFavorite");
            }
            imageView.setImageDrawable(Storage.getColoredDrawable(this, R.drawable.all_starfilled_24dp, R.color.favorite));
            imageView.setContentDescription("Убрать остановку " + stop.getName() + " из избранного");
        } else {
            ImageView imageView2 = this.sFavorite;
            if (imageView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sFavorite");
            }
            imageView2.setImageDrawable(Storage.getThemedDrawable(this, R.drawable.all_staroutlined_24dp));
            imageView2.setContentDescription("Добавить остановку " + stop.getName() + " в избранное");
        }
        ImageView imageView3 = this.sFavorite;
        if (imageView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sFavorite");
        }
        imageView3.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$markerClicked$1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                if (MapActivity.access$getCityDB$p(MapActivity.this).isFavoriteStop(stop)) {
                    MapActivity.access$getCityDB$p(MapActivity.this).deleteFavoriteStop(stop);
                    ImageView access$getSFavorite$p = MapActivity.access$getSFavorite$p(MapActivity.this);
                    access$getSFavorite$p.setImageDrawable(Storage.getThemedDrawable(MapActivity.this, R.drawable.all_staroutlined_24dp));
                    access$getSFavorite$p.setContentDescription("Добавить остановку " + stop.getName() + " в избранное");
                    return;
                }
                MapActivity.access$getCityDB$p(MapActivity.this).insertFavoriteStop(stop);
                ImageView access$getSFavorite$p2 = MapActivity.access$getSFavorite$p(MapActivity.this);
                access$getSFavorite$p2.setImageDrawable(Storage.getColoredDrawable(MapActivity.this, R.drawable.all_starfilled_24dp, R.color.favorite));
                access$getSFavorite$p2.setContentDescription("Убрать остановку " + stop.getName() + " из избранного");
            }
        });
        FloatingActionButton floatingActionButton = this.fabLocation;
        if (floatingActionButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
        }
        floatingActionButton.setImageResource(R.drawable.all_forecast_24dp);
        FloatingActionButton floatingActionButton2 = this.fabLocation;
        if (floatingActionButton2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("fabLocation");
        }
        floatingActionButton2.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.MapActivity$markerClicked$2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ForecastActivity.startActivity(MapActivity.this, stop.getStopId());
            }
        });
    }

    /* compiled from: MapActivity.kt */
    /* loaded from: classes.dex */
    public static final class MapModel extends ViewModel {
        private ArrayList<NewStop> stops;

        public final ArrayList<NewStop> getStops() {
            return this.stops;
        }

        public final void setStops(ArrayList<NewStop> arrayList) {
            this.stops = arrayList;
        }
    }
}
