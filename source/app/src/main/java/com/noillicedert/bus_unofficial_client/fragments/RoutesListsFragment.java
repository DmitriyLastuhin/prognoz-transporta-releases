package com.noillicedert.bus_unofficial_client.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity;
import com.noillicedert.bus_unofficial_client.activities.TransportMapLocationActivity;
import com.noillicedert.bus_unofficial_client.activities.TransportRoutesActivity;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.recycler.RoutesListsAdapter;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.anko.AnkoAsyncContext;
import org.jetbrains.anko.AsyncKt;
/* compiled from: RoutesListsFragment.kt */
/* loaded from: classes.dex */
public final class RoutesListsFragment extends Fragment implements RoutesListsAdapter.ViewHolder.RecyclerItemClicks {
    private CityDatabaseHelper cityDB;
    private RoutesListsAdapter mAdapter;
    private ArrayList<RoutesList> mLists;
    private ProgressBar mProgress;
    private RecyclerView mRecycler;
    private TextView noLists;

    public static final /* synthetic */ CityDatabaseHelper access$getCityDB$p(RoutesListsFragment routesListsFragment) {
        CityDatabaseHelper cityDatabaseHelper = routesListsFragment.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        return cityDatabaseHelper;
    }

    public static final /* synthetic */ RoutesListsAdapter access$getMAdapter$p(RoutesListsFragment routesListsFragment) {
        RoutesListsAdapter routesListsAdapter = routesListsFragment.mAdapter;
        if (routesListsAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mAdapter");
        }
        return routesListsAdapter;
    }

    public static final /* synthetic */ ArrayList access$getMLists$p(RoutesListsFragment routesListsFragment) {
        ArrayList<RoutesList> arrayList = routesListsFragment.mLists;
        if (arrayList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mLists");
        }
        return arrayList;
    }

    public static final /* synthetic */ ProgressBar access$getMProgress$p(RoutesListsFragment routesListsFragment) {
        ProgressBar progressBar = routesListsFragment.mProgress;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mProgress");
        }
        return progressBar;
    }

    public static final /* synthetic */ RecyclerView access$getMRecycler$p(RoutesListsFragment routesListsFragment) {
        RecyclerView recyclerView = routesListsFragment.mRecycler;
        if (recyclerView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mRecycler");
        }
        return recyclerView;
    }

    public static final /* synthetic */ TextView access$getNoLists$p(RoutesListsFragment routesListsFragment) {
        TextView textView = routesListsFragment.noLists;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("noLists");
        }
        return textView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        loadLists();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void loadLists() {
        AsyncKt.doAsync$default(this, null, new Function1<AnkoAsyncContext<RoutesListsFragment>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.fragments.RoutesListsFragment$loadLists$1
            /* JADX INFO: Access modifiers changed from: package-private */

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<RoutesListsFragment> ankoAsyncContext) {
                invoke2(ankoAsyncContext);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke  reason: avoid collision after fix types in other method */
            public final void invoke2(AnkoAsyncContext<RoutesListsFragment> receiver) {
                Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                RoutesListsFragment routesListsFragment = RoutesListsFragment.this;
                ArrayList<RoutesList> routesTypesAmountInRList = RoutesListsFragment.access$getCityDB$p(RoutesListsFragment.this).getRoutesTypesAmountInRList();
                Intrinsics.checkExpressionValueIsNotNull(routesTypesAmountInRList, "cityDB.routesTypesAmountInRList");
                routesListsFragment.mLists = routesTypesAmountInRList;
                AsyncKt.uiThread(receiver, new Function1<RoutesListsFragment, Unit>() { // from class: com.noillicedert.bus_unofficial_client.fragments.RoutesListsFragment$loadLists$1.1

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(RoutesListsFragment routesListsFragment2) {
                        invoke2(routesListsFragment2);
                        return Unit.INSTANCE;
                    }

                    /* renamed from: invoke  reason: avoid collision after fix types in other method */
                    public final void invoke2(RoutesListsFragment it) {
                        RoutesListsAdapter routesListsAdapter;
                        Intrinsics.checkParameterIsNotNull(it, "it");
                        routesListsAdapter = RoutesListsFragment.this.mAdapter;
                        if (routesListsAdapter == null) {
                            RoutesListsFragment.this.mAdapter = new RoutesListsAdapter(RoutesListsFragment.access$getMLists$p(RoutesListsFragment.this), RoutesListsFragment.this);
                            RoutesListsFragment.access$getMRecycler$p(RoutesListsFragment.this).setAdapter(RoutesListsFragment.access$getMAdapter$p(RoutesListsFragment.this));
                            RoutesListsFragment.access$getMProgress$p(RoutesListsFragment.this).setVisibility(8);
                        }
                        if (RoutesListsFragment.access$getMLists$p(RoutesListsFragment.this).size() == 0) {
                            RoutesListsFragment.access$getNoLists$p(RoutesListsFragment.this).setVisibility(0);
                            RoutesListsFragment.access$getMRecycler$p(RoutesListsFragment.this).setVisibility(8);
                        } else {
                            RoutesListsFragment.access$getNoLists$p(RoutesListsFragment.this).setVisibility(8);
                            RoutesListsFragment.access$getMRecycler$p(RoutesListsFragment.this).setVisibility(0);
                        }
                        RoutesListsFragment.access$getMAdapter$p(RoutesListsFragment.this).setDataset(RoutesListsFragment.access$getMLists$p(RoutesListsFragment.this));
                    }
                });
            }
        }, 1, null);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkParameterIsNotNull(inflater, "inflater");
        View layout = inflater.inflate(R.layout.fragment_routes_lists, viewGroup, false);
        Intrinsics.checkExpressionValueIsNotNull(layout, "layout");
        Context context = layout.getContext();
        View findViewById = layout.findViewById(R.id.no_lists);
        Intrinsics.checkExpressionValueIsNotNull(findViewById, "layout.findViewById(R.id.no_lists)");
        this.noLists = (TextView) findViewById;
        CityDatabaseHelper cityDatabaseHelper = CityDatabaseHelper.getInstance(context, GlobalDatabaseHelper.getCurrentCityId(context));
        Intrinsics.checkExpressionValueIsNotNull(cityDatabaseHelper, "CityDatabaseHelper.getIn…etCurrentCityId(context))");
        this.cityDB = cityDatabaseHelper;
        View findViewById2 = layout.findViewById(R.id.progressBar);
        Intrinsics.checkExpressionValueIsNotNull(findViewById2, "layout.findViewById(R.id.progressBar)");
        this.mProgress = (ProgressBar) findViewById2;
        View findViewById3 = layout.findViewById(R.id.recycler);
        RecyclerView recyclerView = (RecyclerView) findViewById3;
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.addItemDecoration(new DividerItemDecoration(context, 1));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        Intrinsics.checkExpressionValueIsNotNull(findViewById3, "layout.findViewById<Recy…tItemAnimator()\n        }");
        this.mRecycler = recyclerView;
        return layout;
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.RoutesListsAdapter.ViewHolder.RecyclerItemClicks
    public void onItemClick(RoutesList routesList) {
        Intrinsics.checkParameterIsNotNull(routesList, "routesList");
        TransportMapLocationActivity.start(getContext(), routesList.getId());
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.RoutesListsAdapter.ViewHolder.RecyclerItemClicks
    public void onShowInfo(RoutesList routesList) {
        Intrinsics.checkParameterIsNotNull(routesList, "routesList");
        Context context = getContext();
        if (context != null) {
            CityDatabaseHelper cityDatabaseHelper = this.cityDB;
            if (cityDatabaseHelper == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cityDB");
            }
            if (!cityDatabaseHelper.isRoutesListEmpty(routesList.getId())) {
                TransportRoutesActivity.startRoutesList(context, routesList.getId());
            } else {
                Toast.makeText(context, (int) R.string.empty_routes_list, 0).show();
            }
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.RoutesListsAdapter.ViewHolder.RecyclerItemClicks
    public void onEdit(RoutesList routesList) {
        Intrinsics.checkParameterIsNotNull(routesList, "routesList");
        Context context = getContext();
        if (context != null) {
            EditRoutesListActivity.Companion.showActivity(context, routesList.getId(), false);
        }
    }

    @Override // com.noillicedert.bus_unofficial_client.recycler.RoutesListsAdapter.ViewHolder.RecyclerItemClicks
    public void onDelete(final RoutesList routesList) {
        Intrinsics.checkParameterIsNotNull(routesList, "routesList");
        Context context = getContext();
        if (context != null) {
            AlertDialog.Builder title = new AlertDialog.Builder(context).setTitle("Удаление списка маршрутов");
            title.setMessage("Список маршрутов " + routesList.getName() + " будет удалён").setPositiveButton("Удалить", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.RoutesListsFragment$onDelete$1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    RoutesListsFragment.access$getCityDB$p(RoutesListsFragment.this).deleteRoutesList(routesList.getId());
                    RoutesListsFragment.this.loadLists();
                }
            }).setNegativeButton("Отмена", new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.RoutesListsFragment$onDelete$2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                }
            }).show();
        }
    }
}
