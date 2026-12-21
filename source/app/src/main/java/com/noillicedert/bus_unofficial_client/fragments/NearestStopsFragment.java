package com.noillicedert.bus_unofficial_client.fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.location.Location;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.Group;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yFocus;
import com.noillicedert.bus_unofficial_client.WamNearby;
import com.noillicedert.bus_unofficial_client.WamPermissions;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.recycler.NearestAdapter;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.BackpressureStrategy;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class NearestStopsFragment extends Fragment implements NearestAdapter.ViewHolder.RecyclerItemClicks {
    private CityDatabaseHelper cityDB;
    private Button mButton;
    private boolean mDenied;
    private boolean mDeniedPermanently;
    private Group mDescriptionGroup;
    private Disposable mDisposable;
    private FusedLocationProviderClient mFusedLocationClient;
    private ImageView mImage;
    private OnFragmentInteractionListener mListener;
    private LocationCallback mLocationCallback;
    private boolean mLocationDisabled;
    private NearestAdapter mNearestAdapter;
    private RecyclerView mRecycler;
    private TextView mText;
    private PublishSubject<Location> publishSubject;

    /* loaded from: classes.dex */
    public interface OnFragmentInteractionListener {
        void onAskPermission();

        void showAppSettings();

        void stopAddedToFav(NewStop newStop);

        void stopClicked(NewStop newStop);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        View view = getView();
        if (view != null) {
            this.mFusedLocationClient = LocationServices.getFusedLocationProviderClient(view.getContext());
            this.mLocationCallback = new LocationCallback() { // from class: com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment.1
                @Override // com.google.android.gms.location.LocationCallback
                public void onLocationResult(LocationResult locationResult) {
                    if (locationResult == null) {
                        return;
                    }
                    for (Location location : locationResult.getLocations()) {
                        NearestStopsFragment.this.onLocationUpdate(location);
                    }
                }
            };
            this.publishSubject = PublishSubject.create();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLocationUpdate(Location location) {
        this.publishSubject.onNext(location);
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 5) {
            if (i2 == -1) {
                this.mLocationDisabled = false;
                startLocationUpdates();
            } else if (i2 == 0) {
                this.mLocationDisabled = true;
                showLocationDisabled();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.fragment_recycler, viewGroup, false);
        this.mRecycler = (RecyclerView) inflate.findViewById(R.id.recycler);
        Context context = this.mRecycler.getContext();
        this.mRecycler.setHasFixedSize(true);
        this.mRecycler.setLayoutManager(new LinearLayoutManager(context));
        this.mRecycler.addItemDecoration(new DividerItemDecoration(context, 1));
        // Расстояния и порядок остановок обновляются автоматически, но
        // аниматор RecyclerView при изменении строки подменяет ViewHolder.
        // Вместе с ним пропадает фокус TalkBack с кнопки избранного. Без
        // аниматора строка переиспользуется, поэтому фокус остаётся на месте.
        this.mRecycler.setItemAnimator(null);
        this.mDescriptionGroup = (Group) inflate.findViewById(R.id.icon_desc_group);
        this.mButton = (Button) inflate.findViewById(R.id.btn_request);
        this.mImage = (ImageView) inflate.findViewById(R.id.iv_icon);
        this.mText = (TextView) inflate.findViewById(R.id.tv_info);
        return inflate;
    }

    public void permissionGranted() {
        this.mDenied = false;
        this.mDeniedPermanently = false;
        startLocationUpdates();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            this.mListener = (OnFragmentInteractionListener) context;
            return;
        }
        throw new RuntimeException(context.toString() + " must implement OnFragmentInteractionListener");
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.mListener = null;
    }

    @Override // androidx.fragment.app.Fragment
    public void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        startLocationUpdates();
    }

    private void startLocationUpdates() {
        if (this.mDenied) {
            if (this.mDeniedPermanently) {
                showPermanentlyDenied();
            } else {
                showDenied();
            }
        }
        if (this.mLocationDisabled) {
            return;
        }
        if (WamPermissions.hasLocation(getContext())) {
            this.mDenied = false;
            this.mDeniedPermanently = false;
            checkIsLocationEnabled();
        } else if (this.mListener == null || this.mDenied) {
        } else {
            this.mListener.onAskPermission();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    @SuppressLint({"MissingPermission"})
    public void checkIsLocationEnabled() {
        Task<LocationSettingsResponse> checkLocationSettings = LocationServices.getSettingsClient(getActivity()).checkLocationSettings(new LocationSettingsRequest.Builder().addLocationRequest(getLocationRequest()).setAlwaysShow(true).build());
        checkLocationSettings.addOnSuccessListener(new OnSuccessListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$-YLah0HqZr7VyIVcM1JAmtcvjqU
            @Override // com.google.android.gms.tasks.OnSuccessListener
            public final void onSuccess(Object obj) {
                NearestStopsFragment.lambda$checkIsLocationEnabled$1(NearestStopsFragment.this, (LocationSettingsResponse) obj);
            }
        });
        checkLocationSettings.addOnFailureListener(new OnFailureListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$1cYM_SzAdoIt3Osdpa8jBzhxVHY
            @Override // com.google.android.gms.tasks.OnFailureListener
            public final void onFailure(Exception exc) {
                NearestStopsFragment.lambda$checkIsLocationEnabled$2(NearestStopsFragment.this, exc);
            }
        });
    }

    public static /* synthetic */ void lambda$checkIsLocationEnabled$1(final NearestStopsFragment nearestStopsFragment, LocationSettingsResponse locationSettingsResponse) {
        if (locationSettingsResponse.getLocationSettingsStates().isLocationUsable()) {
            nearestStopsFragment.showLocationLoad();
            nearestStopsFragment.subscribeToLocationUpdates(nearestStopsFragment.getActivity());
            nearestStopsFragment.mFusedLocationClient.requestLocationUpdates(nearestStopsFragment.getLocationRequest(), nearestStopsFragment.mLocationCallback, null);
            nearestStopsFragment.mFusedLocationClient.getLastLocation().addOnSuccessListener(new OnSuccessListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$otcSby0r0oHOnbOaJAksCJP8asA
                @Override // com.google.android.gms.tasks.OnSuccessListener
                public final void onSuccess(Object obj) {
                    NearestStopsFragment.lambda$null$0(nearestStopsFragment, (Location) obj);
                }
            });
            return;
        }
        nearestStopsFragment.showLocationDisabled();
    }

    public static /* synthetic */ void lambda$null$0(NearestStopsFragment nearestStopsFragment, Location location) {
        if (location != null) {
            nearestStopsFragment.onLocationUpdate(location);
        }
    }

    public static /* synthetic */ void lambda$checkIsLocationEnabled$2(NearestStopsFragment nearestStopsFragment, Exception exc) {
        if (exc instanceof ResolvableApiException) {
            try {
                ((ResolvableApiException) exc).startResolutionForResult(nearestStopsFragment.getActivity(), 5);
            } catch (IntentSender.SendIntentException unused) {
            }
        }
    }

    private LocationRequest getLocationRequest() {
        LocationRequest create = LocationRequest.create();
        create.setPriority(100);
        create.setInterval(10000L);
        return create;
    }

    private void showDenied() {
        this.mDescriptionGroup.setVisibility(0);
        this.mButton.setVisibility(0);
        this.mRecycler.setVisibility(8);
        this.mImage.setImageResource(R.drawable.ic_location_off_100px);
        this.mText.setText("Для поиска ближайших остановок, необходимо разрешить приложению доступ к местоположению");
        this.mButton.setText("Разрешить доступ");
        this.mButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$Qrg9KmhOEaWRX-Y0cjtrNpKBKJo
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NearestStopsFragment.lambda$showDenied$3(NearestStopsFragment.this, view);
            }
        });
    }

    public static /* synthetic */ void lambda$showDenied$3(NearestStopsFragment nearestStopsFragment, View view) {
        if (nearestStopsFragment.mListener != null) {
            nearestStopsFragment.mListener.onAskPermission();
        }
    }

    private void showPermanentlyDenied() {
        this.mDescriptionGroup.setVisibility(0);
        this.mButton.setVisibility(0);
        this.mRecycler.setVisibility(8);
        this.mImage.setImageResource(R.drawable.ic_location_off_100px);
        this.mText.setText("Приложению был запрещен доступ к местоположению. Для поиска ближайших остановок, необходимо предоставить доступ в настройках");
        this.mButton.setText("Открыть настройки приложения");
        this.mButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$4SSyJvCS9efMrHXlrwxMp3Xo1sY
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NearestStopsFragment.lambda$showPermanentlyDenied$4(NearestStopsFragment.this, view);
            }
        });
    }

    public static /* synthetic */ void lambda$showPermanentlyDenied$4(NearestStopsFragment nearestStopsFragment, View view) {
        if (nearestStopsFragment.mListener != null) {
            nearestStopsFragment.mListener.showAppSettings();
        }
    }

    private void showLocationDisabled() {
        this.mDescriptionGroup.setVisibility(0);
        this.mButton.setVisibility(0);
        this.mRecycler.setVisibility(8);
        this.mImage.setImageResource(R.drawable.ic_location_off_100px);
        this.mText.setText("Службы геолокации отключены");
        this.mButton.setText("Включить геолокацию");
        this.mButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$7zY4Dm3-RgkfiOZBtMtyhdov2Bc
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NearestStopsFragment.this.checkIsLocationEnabled();
            }
        });
    }

    private void showLocationLoad() {
        this.mDescriptionGroup.setVisibility(0);
        this.mButton.setVisibility(8);
        this.mRecycler.setVisibility(8);
        this.mImage.setImageResource(R.drawable.ic_location_on_100px);
        this.mText.setText(R.string.near_stop_search);
    }

    private void stopLocationUpdates() {
        this.mFusedLocationClient.removeLocationUpdates(this.mLocationCallback);
        if (this.mDisposable != null) {
            this.mDisposable.dispose();
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.NearestAdapter.ViewHolder.RecyclerItemClicks
    public void onViewClick(View view, NewStop newStop) {
        this.mListener.stopClicked(newStop);
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.NearestAdapter.ViewHolder.RecyclerItemClicks
    public void onAddToFavorites(NewStop newStop) {
        this.mListener.stopAddedToFav(newStop);
    }

    public void permissionDenied() {
        this.mDenied = true;
        this.mDeniedPermanently = !shouldShowRequestPermissionRationale("android.permission.ACCESS_FINE_LOCATION")
                && !shouldShowRequestPermissionRationale("android.permission.ACCESS_COARSE_LOCATION");
    }

    public void onLocationSettingsChanged() {
        checkIsLocationEnabled();
    }

    private void subscribeToLocationUpdates(final Context context) {
        if (this.mDisposable != null) {
            this.mDisposable.dispose();
        }
        this.mDisposable = this.publishSubject.toFlowable(BackpressureStrategy.DROP).observeOn(Schedulers.io()).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$hSVpZ2PL3cel1EJWLXj37qKut1o
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return NearestStopsFragment.lambda$subscribeToLocationUpdates$6(NearestStopsFragment.this, context, (Location) obj);
            }
        }).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$NearestStopsFragment$ymLg555tvDGRdyvx_DjpuA_JPwY
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                NearestStopsFragment.lambda$subscribeToLocationUpdates$7(NearestStopsFragment.this, (ArrayList) obj);
            }
        });
    }

    public static /* synthetic */ ArrayList lambda$subscribeToLocationUpdates$6(NearestStopsFragment nearestStopsFragment, Context context, Location location) throws Exception {
        if (nearestStopsFragment.cityDB == null) {
            nearestStopsFragment.cityDB = CityDatabaseHelper.getInstance(context, GlobalDatabaseHelper.getCurrentCityId(context));
        }
        if (location != null) {
            return nearestStopsFragment.cityDB.getNearestStations(location, 1000);
        }
        return new ArrayList();
    }

    public static /* synthetic */ void lambda$subscribeToLocationUpdates$7(NearestStopsFragment nearestStopsFragment, ArrayList arrayList) throws Exception {
        WamNearby.maybeOpenNearest(nearestStopsFragment, arrayList);
        if (nearestStopsFragment.mNearestAdapter == null) {
            nearestStopsFragment.mNearestAdapter = new NearestAdapter(arrayList, nearestStopsFragment, nearestStopsFragment.getContext());
            nearestStopsFragment.mRecycler.setAdapter(nearestStopsFragment.mNearestAdapter);
        } else {
            Parcelable onSaveInstanceState = nearestStopsFragment.mRecycler.getLayoutManager().onSaveInstanceState();
            WamA11yFocus.Focus focused = WamA11yFocus.capture(nearestStopsFragment.mRecycler);
            nearestStopsFragment.mNearestAdapter.changeData(arrayList);
            nearestStopsFragment.mRecycler.getLayoutManager().onRestoreInstanceState(onSaveInstanceState);
            WamA11yFocus.restore(nearestStopsFragment.mRecycler, focused);
        }
        if (arrayList.size() == 0) {
            nearestStopsFragment.mDescriptionGroup.setVisibility(0);
            nearestStopsFragment.mImage.setImageResource(R.drawable.ic_location_on_100px);
            nearestStopsFragment.mRecycler.setVisibility(8);
            nearestStopsFragment.mText.setText("Остановки в радиусе 1 км не найдены. Поиск…");
        } else {
            nearestStopsFragment.mDescriptionGroup.setVisibility(8);
            nearestStopsFragment.mRecycler.setVisibility(0);
        }
        nearestStopsFragment.mButton.setVisibility(8);
    }
}
