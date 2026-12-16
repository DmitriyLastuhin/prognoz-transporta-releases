package com.noillicedert.bus_unofficial_client.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.Callable;
/* loaded from: classes.dex */
public class FavoriteStopsFragment extends Fragment {
    private FavoritesAdapter mAdapter;
    private CityDatabaseHelper mDatabase;
    private OnFragmentInteractionListener mListener;
    private RecyclerView mRecycler;
    private TextView noStops;

    /* loaded from: classes.dex */
    public interface OnFragmentInteractionListener {
        void onMultiSelectionChanged(int i);

        void onMultiSelectionFinished();

        void onStopRename(StopId stopId);

        void onStopSelected(StopId stopId);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        FrameLayout frameLayout = (FrameLayout) layoutInflater.inflate(R.layout.fragment_favorite_stops, viewGroup, false);
        this.mRecycler = (RecyclerView) frameLayout.findViewById(R.id.recycler);
        this.noStops = (TextView) frameLayout.findViewById(R.id.no_stops);
        Context context = this.mRecycler.getContext();
        this.mRecycler.setHasFixedSize(true);
        this.mRecycler.setLayoutManager(new LinearLayoutManager(context));
        this.mRecycler.addItemDecoration(new DividerItemDecoration(context, 1));
        this.mRecycler.setItemAnimator(new DefaultItemAnimator());
        this.mDatabase = CityDatabaseHelper.getInstance(context, GlobalDatabaseHelper.getCurrentCityId(context));
        return frameLayout;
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
    public void onResume() {
        super.onResume();
        if (getUserVisibleHint()) {
            startFetchStop();
        }
    }

    public void finishMultiSelection() {
        this.mAdapter.clearSelection();
    }

    public void moveItemsUp() {
        this.mAdapter.moveItemsUp();
    }

    public void moveItemsDown() {
        this.mAdapter.moveItemsDown();
    }

    public void deleteItems() {
        this.mAdapter.deleteSelectedItems();
    }

    public void commitChanges(CityDatabaseHelper cityDatabaseHelper) {
        ArrayList<FavoriteStop> favoriteStations = cityDatabaseHelper.getFavoriteStations();
        ArrayList<FavoriteStop> dataset = this.mAdapter.getDataset();
        SparseIntArray[] indexFavStops = indexFavStops(dataset);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator<FavoriteStop> it = favoriteStations.iterator();
        while (it.hasNext()) {
            FavoriteStop next = it.next();
            StopId stopId = next.getStopId();
            int i = indexFavStops[stopId.getIntType()].get(stopId.getId(), -1);
            if (i == -1) {
                arrayList.add(next);
            } else if (i != next.getOrderNum()) {
                next.setOrderNum(i);
                arrayList2.add(next);
            }
        }
        Iterator it2 = arrayList.iterator();
        while (it2.hasNext()) {
            cityDatabaseHelper.deleteFavoriteStop((FavoriteStop) it2.next());
        }
        Iterator it3 = arrayList2.iterator();
        while (it3.hasNext()) {
            cityDatabaseHelper.changeOrderNum((FavoriteStop) it3.next());
        }
        if (dataset.size() == 0) {
            this.noStops.setVisibility(0);
        } else {
            this.noStops.setVisibility(8);
        }
    }

    private void startFetchStop() {
        Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$FavoriteStopsFragment$nJcTrauMuNTa9lN7PX0wdYzRt0o
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                ArrayList favoriteStations;
                favoriteStations = FavoriteStopsFragment.this.mDatabase.getFavoriteStations();
                return favoriteStations;
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$FavoriteStopsFragment$DPyvqZWXnhkI7hCPVt9oET13Lks
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                FavoriteStopsFragment.lambda$startFetchStop$1(FavoriteStopsFragment.this, (ArrayList) obj);
            }
        });
    }

    public static /* synthetic */ void lambda$startFetchStop$1(FavoriteStopsFragment favoriteStopsFragment, ArrayList arrayList) throws Exception {
        if (arrayList.size() == 0) {
            favoriteStopsFragment.noStops.setVisibility(0);
            favoriteStopsFragment.mRecycler.setVisibility(8);
            return;
        }
        favoriteStopsFragment.noStops.setVisibility(8);
        favoriteStopsFragment.mRecycler.setVisibility(0);
        if (favoriteStopsFragment.mAdapter == null) {
            favoriteStopsFragment.mAdapter = favoriteStopsFragment.getAdapter(arrayList);
            favoriteStopsFragment.mRecycler.setAdapter(favoriteStopsFragment.mAdapter);
            return;
        }
        favoriteStopsFragment.mAdapter.updateDataset(arrayList);
    }

    private FavoritesAdapter getAdapter(ArrayList<FavoriteStop> arrayList) {
        return new FavoritesAdapter(arrayList, new FavoritesAdapter.OnAdapterListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.FavoriteStopsFragment.1
            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.OnAdapterListener
            public void onStopSelected(StopId stopId) {
                FavoriteStopsFragment.this.mListener.onStopSelected(stopId);
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.OnAdapterListener
            public void onStopRename(StopId stopId) {
                FavoriteStopsFragment.this.mListener.onStopRename(stopId);
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.OnAdapterListener
            public void onStopDelete(StopId stopId) {
                FavoriteStopsFragment.this.deleteFavorite(stopId);
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.OnAdapterListener
            public void onSelectionChanged(int i) {
                if (i > 0) {
                    FavoriteStopsFragment.this.mListener.onMultiSelectionChanged(i);
                } else {
                    FavoriteStopsFragment.this.mListener.onMultiSelectionFinished();
                }
            }
        });
    }

    private void deleteFavorite(StopId stopId) {
        try {
            FavoriteStop favorite = this.mDatabase.getFavoriteStation(stopId);
            if (favorite != null) {
                String name = favorite.getNameToDisplay();
                this.mDatabase.deleteFavoriteStop(favorite);
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Остановка " + name + " удалена из избранного", Toast.LENGTH_SHORT).show();
                }
            }
            startFetchStop();
        } catch (Throwable ignored) {
        }
    }

    private SparseIntArray[] indexFavStops(ArrayList<FavoriteStop> arrayList) {
        int i = 0;
        SparseIntArray[] sparseIntArrayArr = {new SparseIntArray(), new SparseIntArray()};
        while (i < arrayList.size()) {
            StopId stopId = arrayList.get(i).getStopId();
            i++;
            sparseIntArrayArr[stopId.getIntType()].append(stopId.getId(), i);
        }
        return sparseIntArrayArr;
    }

    public void cityChanged(String str) {
        this.mDatabase = CityDatabaseHelper.getInstance(getContext(), str);
    }
}
