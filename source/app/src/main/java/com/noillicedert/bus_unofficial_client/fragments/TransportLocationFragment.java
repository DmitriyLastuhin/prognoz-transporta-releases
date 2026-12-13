package com.noillicedert.bus_unofficial_client.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.common.util.Strings;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yFocus;
import com.noillicedert.bus_unofficial_client.WamMiddleA11y;
import com.noillicedert.bus_unofficial_client.WamNearbyA11y;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.NoInternetException;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.DownloadElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationArray;
import com.noillicedert.bus_unofficial_client.fragments.TransportLocationFragment;
import com.noillicedert.bus_unofficial_client.recycler.TransportLocationAdapter;
import com.noillicedert.bus_unofficial_client.utils.FakeGosNumGenerator;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import com.noillicedert.bus_unofficial_client.utils.PreferenceStorage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.BackpressureStrategy;
import io.reactivex.Observable;
import io.reactivex.ObservableSource;
import io.reactivex.Single;
import io.reactivex.SingleObserver;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.json.JSONArray;
import org.json.JSONObject;
/* loaded from: classes.dex */
public class TransportLocationFragment extends Fragment implements TransportLocationAdapter.ViewHolder.RecyclerItemClicks {
    private TransportLocationAdapter adapter;
    private NewCity cityConfig;
    private CityDatabaseHelper cityDB;
    private ChipGroup mChips;
    private OnTransportLocationListener mListener;
    private int mRefreshInterval;
    private HashMap<Integer, NewStop> mStopCache;
    private TextView noTransport;
    private RecyclerView recyclerView;
    private NewRoute route;
    private Disposable vehicleDisposable;
    private GosNumbersArray vehicleNumbers;

    /* loaded from: classes.dex */
    public interface OnTransportLocationListener {
        void onItemClick(StopId stopId);

        void showOnMap(RouteId routeId);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$null$11(DialogInterface dialogInterface, int i) {
    }

    private void wamAnnounceMiddle() {
        View view = getView();
        if (view == null) {
            return;
        }
        WamMiddleA11y.announce(view, this.noTransport);
    }

    private void wamLabelNearby(View view) {
        NewRoute newRoute;
        if (view == null || (newRoute = this.route) == null) {
            return;
        }
        WamNearbyA11y.label(view, this.mChips, newRoute.getIntType(), newRoute.getNum(), this.noTransport, hasGeneratedNumbers());
    }

    private void wamMiddle(View view) {
        NewRoute newRoute;
        if (view == null || (newRoute = this.route) == null) {
            return;
        }
        WamMiddleA11y.update(view, this.mChips, newRoute.getIntType(), newRoute.getNum(), this.noTransport, this.recyclerView, hasGeneratedNumbers());
    }

    public static TransportLocationFragment newInstance(NewRoute newRoute) {
        Bundle bundle = new Bundle();
        bundle.putParcelable("route", newRoute);
        TransportLocationFragment transportLocationFragment = new TransportLocationFragment();
        transportLocationFragment.setArguments(bundle);
        return transportLocationFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Bundle arguments = getArguments();
        if (arguments != null) {
            this.route = (NewRoute) arguments.getParcelable("route");
        }
        Context context = getContext();
        this.cityDB = CityDatabaseHelper.getInstance(context, GlobalDatabaseHelper.getCurrentCityId(context));
        this.cityConfig = new GlobalDatabaseHelper(context).getCityInfo(GlobalDatabaseHelper.getCurrentCityId(context));
        this.mStopCache = new HashMap<>();
        this.vehicleNumbers = new GosNumbersArray();
        this.mRefreshInterval = PreferenceStorage.getAutoUpdateInterval(context);
        setRetainInstance(true);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        ConstraintLayout constraintLayout = (ConstraintLayout) layoutInflater.inflate(R.layout.fragment_transport_location, viewGroup, false);
        this.recyclerView = (RecyclerView) constraintLayout.findViewById(R.id.recycler);
        this.noTransport = (TextView) constraintLayout.findViewById(R.id.no_transport);
        Context context = this.recyclerView.getContext();
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(context));
        this.recyclerView.addItemDecoration(new DividerItemDecoration(context, 1));
        this.recyclerView.setItemAnimator(new DefaultItemAnimator());
        if (this.adapter != null) {
            this.recyclerView.setAdapter(this.adapter);
        }
        setHasOptionsMenu(true);
        this.mChips = (ChipGroup) constraintLayout.findViewById(R.id.chip_group);
        updateChips();
        wamLabelNearby(constraintLayout);
        wamMiddle(constraintLayout);
        return constraintLayout;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnTransportLocationListener) {
            this.mListener = (OnTransportLocationListener) context;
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
        disableRefresh();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (getUserVisibleHint()) {
            refresh();
        }
        wamMiddle(getView());
        if (getUserVisibleHint()) {
            wamAnnounceMiddle();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void setUserVisibleHint(boolean z) {
        super.setUserVisibleHint(z);
        if (z && isResumed()) {
            refresh();
            wamMiddle(getView());
            wamAnnounceMiddle();
            return;
        }
        disableRefresh();
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_transport_location, menu);
        MenuTintUtils.tintAllIcons(menu);
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.TransportLocationAdapter.ViewHolder.RecyclerItemClicks
    public void onItemClick(StopId stopId) {
        OnTransportLocationListener onTransportLocationListener = this.mListener;
        if (onTransportLocationListener != null) {
            onTransportLocationListener.onItemClick(stopId);
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.TransportLocationAdapter.ViewHolder.RecyclerItemClicks
    public void onDownloadButtonClicked(String str) {
        NewRoute newRoute = this.route;
        if (newRoute != null) {
            onDownloadForecast(str, newRoute.getRouteId().getSimpleType());
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_map) {
            if (this.mListener != null) {
                this.mListener.showOnMap(this.route.getRouteId());
                return false;
            }
            return false;
        } else if (itemId != R.id.action_refresh) {
            return false;
        } else {
            disableRefresh();
            refresh();
            return false;
        }
    }

    private void refresh() {
        loadTransport(this.route, this.cityConfig);
    }

    private void disableRefresh() {
        if (this.vehicleDisposable != null) {
            this.vehicleDisposable.dispose();
        }
    }

    public void changeDataSet(TransportLocationArray transportLocationArray) {
        if (transportLocationArray == null || transportLocationArray.size() == 0) {
            showMessage(R.string.transport_location_empty_result);
        } else {
            this.recyclerView.setVisibility(0);
            this.noTransport.setVisibility(8);
            if (this.adapter == null) {
                this.adapter = new TransportLocationAdapter(transportLocationArray, this);
                this.recyclerView.setAdapter(this.adapter);
            } else {
                WamA11yFocus.Focus focused = WamA11yFocus.capture(this.recyclerView);
                this.adapter.changeDataSet(transportLocationArray);
                WamA11yFocus.restore(this.recyclerView, focused);
            }
        }
        wamMiddle(getView());
    }

    public void loadFailed() {
        showMessage(R.string.response_timeout);
    }

    public void noInternetConnection() {
        Context context;
        TextView textView = this.noTransport;
        if (textView == null || (context = textView.getContext()) == null) {
            return;
        }
        String str = "Сервер";
        NewCity newCity = this.cityConfig;
        if (newCity != null) {
            try {
                String url = newCity.getUrl();
                if (url != null) {
                    str = url;
                }
            } catch (Throwable unused) {
            }
        }
        showMessage(context.getString(R.string.no_internet_connection, str));
    }

    public void showMessage(int i) {
        Context context;
        TextView textView = this.noTransport;
        if (textView == null || (context = textView.getContext()) == null) {
            return;
        }
        showMessage(context.getString(i));
    }

    public void showMessage(String str) {
        TextView textView = this.noTransport;
        if (textView != null) {
            textView.setText(str);
            TextView textView2 = this.noTransport;
            if (textView2 != null) {
                textView2.setVisibility(0);
                RecyclerView recyclerView = this.recyclerView;
                if (recyclerView != null) {
                    recyclerView.setVisibility(4);
                }
            }
        }
    }

    public void forecastLoaded(String str, TreeMap<Integer, NewStop> treeMap) {
        TransportLocationAdapter transportLocationAdapter = this.adapter;
        if (transportLocationAdapter != null) {
            transportLocationAdapter.forecastLoaded(str, treeMap);
        }
    }

    private void loadTransport(final NewRoute newRoute, final NewCity newCity) {
        if (newRoute == null) {
            showMessage(R.string.transport_location_empty_result);
        } else if (newCity != null) {
            this.vehicleDisposable = getLastStopId(newRoute).toObservable().repeatWhen(new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$ZsOSyktwI8_rC4tvu5znbNgGvHs
                @Override // io.reactivex.functions.Function
                public final Object apply(Object obj) throws Exception {
                    return TransportLocationFragment.lambda$loadTransport$0(TransportLocationFragment.this, (Observable) obj);
                }
            }).toFlowable(BackpressureStrategy.DROP).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$i-hvAOLY9gAfnQb8BzisuLymDd4
                @Override // io.reactivex.functions.Function
                public final Object apply(Object obj) throws Exception {
                    return TransportLocationFragment.lambda$loadTransport$3(TransportLocationFragment.this, newCity, newRoute, (StopId) obj);
                }
            }).timeout(30L, TimeUnit.SECONDS).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$VY4iFrD08wSIU4SpzsWQy0Zd0rY
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    TransportLocationFragment.lambda$loadTransport$4(TransportLocationFragment.this, (TransportLocationArray) obj);
                }
            }, new Consumer() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$ZY6_9G4tB5ivEYWjyGHkdkfmLhw
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) throws Exception {
                    TransportLocationFragment.lambda$loadTransport$5(TransportLocationFragment.this, (Throwable) obj);
                }
            });
        } else {
            noInternetConnection();
        }
    }

    public static /* synthetic */ ObservableSource lambda$loadTransport$0(TransportLocationFragment transportLocationFragment, Observable observable) throws Exception {
        return WamSettings.isAutoRefresh(transportLocationFragment.getContext()) ? observable.delay(transportLocationFragment.mRefreshInterval, TimeUnit.SECONDS) : Observable.empty();
    }

    public static /* synthetic */ TransportLocationArray lambda$loadTransport$3(TransportLocationFragment transportLocationFragment, NewCity newCity, NewRoute newRoute, StopId stopId) throws Exception {
        int i;
        ArrayList<DownloadElement> blockingGet = transportLocationFragment.getVehicles(new URL(newCity.getStationForecastUrl(stopId)), newRoute.getRouteId()).blockingGet();
        ArrayList<String> arrayList = new ArrayList<>();
        Iterator<DownloadElement> it = blockingGet.iterator();
        while (true) {
            i = 0;
            if (!it.hasNext()) {
                break;
            }
            DownloadElement next = it.next();
            while (i < next.vehiclesCount()) {
                arrayList.add(next.getVehicleId(i));
                i++;
            }
        }
        GosNumbersArray blockingGet2 = transportLocationFragment.getGosNumbersForVehicles(arrayList, newRoute.getRouteId()).blockingGet();
        Iterator<DownloadElement> it2 = blockingGet.iterator();
        while (it2.hasNext()) {
            DownloadElement next2 = it2.next();
            for (int i2 = 0; i2 < next2.vehiclesCount(); i2++) {
                VehicleNum num = blockingGet2.getNum(next2.getVehicleId(i2));
                if (num != null) {
                    next2.updateGosNum(i2, num.number);
                }
            }
        }
        Collections.sort(blockingGet, new Comparator() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$H00jpykB9GLEnFwt9ayLRfjujyQ
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compare;
                compare = Integer.compare(((DownloadElement) obj2).getArrivalTime(), ((DownloadElement) obj).getArrivalTime());
                return compare;
            }
        });
        HashSet<String> vehiclesForForecast = transportLocationFragment.vehicleNumbers.getVehiclesForForecast();
        final TransportLocationArray transportLocationArray = new TransportLocationArray(blockingGet);
        if (vehiclesForForecast.size() > 0) {
            final ArrayList arrayList2 = new ArrayList(vehiclesForForecast);
            ObservableSource[] observableSourceArr = new ObservableSource[vehiclesForForecast.size()];
            while (i < arrayList2.size()) {
                observableSourceArr[i] = transportLocationFragment.loadForecast((String) arrayList2.get(i), newRoute.getRouteId().getSimpleType()).toObservable();
                i++;
            }
            Observable.combineLatest(observableSourceArr, new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$YhCj8QsO5e44xdISEv1DJ04BIVY
                @Override // io.reactivex.functions.Function
                public final Object apply(Object obj) throws Exception {
                    return TransportLocationFragment.lambda$null$2(arrayList2, transportLocationArray, (Object[]) obj);
                }
            }).blockingFirst();
        }
        return transportLocationArray;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$null$2(ArrayList arrayList, TransportLocationArray transportLocationArray, Object[] objArr) throws Exception {
        for (int i = 0; i < arrayList.size(); i++) {
            transportLocationArray.addForecastToList((String) arrayList.get(i), (TreeMap) objArr[i]);
        }
        return "";
    }

    public static /* synthetic */ void lambda$loadTransport$4(TransportLocationFragment transportLocationFragment, TransportLocationArray transportLocationArray) throws Exception {
        if (transportLocationFragment.hasGeneratedNumbers()) {
            transportLocationFragment.showSnackBarForAutoGen();
        }
        transportLocationFragment.changeDataSet(transportLocationArray);
        transportLocationFragment.updateChips();
    }

    public static /* synthetic */ void lambda$loadTransport$5(TransportLocationFragment transportLocationFragment, Throwable th) throws Exception {
        if (th instanceof TimeoutException) {
            transportLocationFragment.loadFailed();
        } else if ((th instanceof NoInternetException) || (th.getCause() instanceof NoInternetException)) {
            transportLocationFragment.noInternetConnection();
        }
    }

    private boolean hasGeneratedNumbers() {
        ArrayList<VehicleNum> vehiclesOnRoute;
        GosNumbersArray gosNumbersArray = this.vehicleNumbers;
        if (gosNumbersArray == null || (vehiclesOnRoute = gosNumbersArray.getVehiclesOnRoute()) == null) {
            return false;
        }
        Iterator<VehicleNum> it = vehiclesOnRoute.iterator();
        while (it.hasNext()) {
            VehicleNum next = it.next();
            if (next != null && next.fake) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChips() {
        Context context = getContext();
        if (context == null) {
            return;
        }
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(context, (int) com.google.android.material.R.style.Theme_MaterialComponents_NoActionBar);
        ChipGroup chipGroup = this.mChips;
        if (chipGroup != null) {
            chipGroup.removeAllViews();
            HashSet<String> vehiclesForForecast = this.vehicleNumbers.getVehiclesForForecast();
            Iterator<VehicleNum> it = this.vehicleNumbers.getVehiclesOnRoute().iterator();
            while (it.hasNext()) {
                final VehicleNum next = it.next();
                Chip chip = new Chip(contextThemeWrapper);
                this.mChips.addView(chip);
                chip.setText(next.number);
                chip.setCheckable(true);
                chip.setChecked(vehiclesForForecast.contains(next.id));
                chip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$EFCsQxB-HF5SrIi2twB6R0GW4U0
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                        TransportLocationFragment.lambda$updateChips$6(TransportLocationFragment.this, next, compoundButton, z);
                    }
                });
            }
            this.mChips.setVisibility(this.vehicleNumbers.hasVehiclesForForecast() ? 0 : 8);
            View view = getView();
            wamLabelNearby(view);
            wamMiddle(view);
            if (this.vehicleNumbers.hasVehiclesForForecast()) {
                WamMiddleA11y.post(view);
            }
        }
    }

    public static /* synthetic */ void lambda$updateChips$6(TransportLocationFragment transportLocationFragment, VehicleNum vehicleNum, CompoundButton compoundButton, boolean z) {
        if (z) {
            transportLocationFragment.vehicleNumbers.addIdToForecast(vehicleNum.id);
        } else {
            transportLocationFragment.vehicleNumbers.deleteIdFromForecast(vehicleNum.id);
        }
        transportLocationFragment.mChips.setVisibility(transportLocationFragment.vehicleNumbers.hasVehiclesForForecast() ? 0 : 8);
        transportLocationFragment.disableRefresh();
        transportLocationFragment.loadTransport(transportLocationFragment.route, transportLocationFragment.cityConfig);
    }

    private Single<StopId> getLastStopId(final NewRoute newRoute) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$Bo6iJeebrZTbisualdQ3sQZiRCo
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                StopId stopId;
                stopId = TransportLocationFragment.this.cityDB.getLastStation(newRoute).getStopId();
                return stopId;
            }
        });
    }

    private Single<ArrayList<DownloadElement>> getVehicles(final URL url, final RouteId routeId) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$A3uAg0F6-4WWjCXsTidraf66JK4
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return TransportLocationFragment.lambda$getVehicles$8(url, routeId);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ ArrayList lambda$getVehicles$8(URL url, RouteId routeId) throws Exception {
        String response = HtmlHelper.getResponse(url);
        if (response.equals("")) {
            return new ArrayList();
        }
        JSONArray jSONArray = new JSONArray(response);
        HashMap hashMap = new HashMap();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            if (routeId.equals(jSONObject.getInt("rid"), jSONObject.getString("rtype"))) {
                int i2 = jSONObject.getInt("arrt");
                String string = jSONObject.getString("vehid");
                String string2 = jSONObject.getString("lastst");
                DownloadElement downloadElement = new DownloadElement(string, null, i2, string2);
                if (hashMap.containsKey(string2)) {
                    ((DownloadElement) hashMap.get(string2)).addVehicleId(string, null, i2);
                } else {
                    hashMap.put(string2, downloadElement);
                }
            }
        }
        return new ArrayList(hashMap.values());
    }

    private Single<GosNumbersArray> getGosNumbersForVehicles(final ArrayList<String> arrayList, final RouteId routeId) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$taetp1erD55DIxgoOgS2BpAi0O0
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return TransportLocationFragment.lambda$getGosNumbersForVehicles$9(TransportLocationFragment.this, arrayList, routeId);
            }
        }).doOnSuccess(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$_0VFBW2Im2bBoPxEZ3LNFC3IetA
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                TransportLocationFragment.GosNumbersArray gosNumbersArray = (TransportLocationFragment.GosNumbersArray) obj;
                TransportLocationFragment.this.vehicleNumbers.setIdsOnRoute(arrayList);
            }
        });
    }

    public static /* synthetic */ GosNumbersArray lambda$getGosNumbersForVehicles$9(TransportLocationFragment transportLocationFragment, ArrayList arrayList, RouteId routeId) throws Exception {
        if (transportLocationFragment.vehicleNumbers.containsAll(arrayList)) {
            return transportLocationFragment.vehicleNumbers;
        }
        JSONArray jSONArray = new JSONObject(HtmlHelper.getResponse(new URL(transportLocationFragment.cityConfig.getVehicleMarkersUrl(routeId.getId() + "-" + routeId.getSimpleType())))).getJSONArray("anims");
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            transportLocationFragment.vehicleNumbers.add(new VehicleNum(jSONObject.getString("id"), jSONObject.getString("gos_num")));
        }
        return transportLocationFragment.vehicleNumbers;
    }

    public void onDownloadForecast(final String str, int i) {
        loadForecast(str, i).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<TreeMap<Integer, NewStop>>() { // from class: com.noillicedert.bus_unofficial_client.fragments.TransportLocationFragment.1
            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(TreeMap<Integer, NewStop> treeMap) {
                TransportLocationFragment.this.forecastLoaded(str, treeMap);
                TransportLocationFragment.this.vehicleNumbers.addIdToForecast(str);
                TransportLocationFragment.this.updateChips();
            }
        });
    }

    private void showSnackBarForAutoGen() {
        final View view = getView();
        if (view == null) {
            return;
        }
        Snackbar.make(view, "Номера некоторых машин были сгенерированы автоматически", -1).setAction("Подробнее", new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$TvTEtKrGW6Omo1Y6qTmNHgc8EBs
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                TransportLocationFragment.lambda$showSnackBarForAutoGen$12(view, view2);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$showSnackBarForAutoGen$12(View view, View view2) {
        AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext());
        builder.setMessage("Для машин с отметкой '(Без номера)' нет сведений о государственном номере, поэтому он был сгенерирован программой автоматически.\nДанный номер остаётся неизменным после перезапуска программы и при просмотре на других устройствах.");
        builder.setPositiveButton("Ок", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$_t0WQBn_RY8MCJYq4uMc5MLoYiw
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TransportLocationFragment.lambda$null$11(dialogInterface, i);
            }
        });
        builder.create().show();
    }

    private Single<TreeMap<Integer, NewStop>> loadForecast(final String str, final int i) {
        return Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$L6H0RcL4Rm49Ar7eGR6VPT3HcBM
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return TransportLocationFragment.lambda$loadForecast$13(TransportLocationFragment.this, str, i);
            }
        }).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$GGsZafZcH64AnyTOsmNuMQ4rUAE
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return new JSONArray((String) obj);
            }
        }).map(new Function() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportLocationFragment$vuyZeUVNNxgbbe47wwCpkzWqRBI
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) throws Exception {
                return TransportLocationFragment.lambda$loadForecast$14(TransportLocationFragment.this, (JSONArray) obj);
            }
        });
    }

    public static /* synthetic */ String lambda$loadForecast$13(TransportLocationFragment transportLocationFragment, String str, int i) throws Exception {
        String response = HtmlHelper.getResponse(new URL(transportLocationFragment.cityConfig.getVehicleForecastUrl(str, String.valueOf(i))));
        if (Strings.isEmptyOrWhitespace(response)) {
            throw new IOException();
        }
        return response;
    }

    public static /* synthetic */ TreeMap lambda$loadForecast$14(TransportLocationFragment transportLocationFragment, JSONArray jSONArray) throws Exception {
        TreeMap treeMap = new TreeMap();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            treeMap.put(Integer.valueOf(jSONObject.getInt("arrt")), transportLocationFragment.getStop(Integer.parseInt(jSONObject.getString("stid"))));
        }
        return treeMap;
    }

    private NewStop getStop(int i) {
        if (this.mStopCache.containsKey(Integer.valueOf(i))) {
            return this.mStopCache.get(Integer.valueOf(i));
        }
        NewStop station = this.cityDB.getStation(i, this.route.getRouteId().getSimpleType());
        this.mStopCache.put(Integer.valueOf(i), station);
        return station;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class GosNumbersArray {
        private HashMap<String, VehicleNum> mNums = new HashMap<>();
        private HashSet<String> idsOnRoute = new HashSet<>();
        private HashSet<String> idsForForecast = new HashSet<>();

        GosNumbersArray() {
        }

        public void add(VehicleNum vehicleNum) {
            this.mNums.put(vehicleNum.id, vehicleNum);
        }

        boolean containsAll(ArrayList<String> arrayList) {
            Iterator<String> it = arrayList.iterator();
            while (it.hasNext()) {
                if (!this.mNums.containsKey(it.next())) {
                    return false;
                }
            }
            return true;
        }

        public VehicleNum getNum(String str) {
            return this.mNums.get(str);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void setIdsOnRoute(ArrayList<String> arrayList) {
            this.idsOnRoute.clear();
            this.idsOnRoute.addAll(arrayList);
            this.idsForForecast.retainAll(arrayList);
        }

        HashSet<String> getVehiclesForForecast() {
            return this.idsForForecast;
        }

        ArrayList<VehicleNum> getVehiclesOnRoute() {
            ArrayList<VehicleNum> arrayList = new ArrayList<>();
            Iterator<String> it = this.idsOnRoute.iterator();
            while (it.hasNext()) {
                arrayList.add(this.mNums.get(it.next()));
            }
            return arrayList;
        }

        boolean hasVehiclesForForecast() {
            return !this.idsForForecast.isEmpty();
        }

        void addIdToForecast(String str) {
            this.idsForForecast.add(str);
        }

        void deleteIdFromForecast(String str) {
            this.idsForForecast.remove(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class VehicleNum {
        boolean fake;
        String id;
        String number;

        VehicleNum(String str, String str2) {
            this.id = str;
            this.number = str2;
            this.fake = false;
            if (str2.isEmpty()) {
                this.number = FakeGosNumGenerator.generateNumber(str);
                this.fake = true;
            }
        }
    }
}
