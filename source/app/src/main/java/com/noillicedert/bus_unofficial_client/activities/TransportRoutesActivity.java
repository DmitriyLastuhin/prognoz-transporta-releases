package com.noillicedert.bus_unofficial_client.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.activities.TransportRoutesActivity;
import com.noillicedert.bus_unofficial_client.entities.TransportRouteItem;
import com.noillicedert.bus_unofficial_client.fragments.TransportRoutesFragment;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.Callable;
/* loaded from: classes.dex */
public class TransportRoutesActivity extends WamLowVisionActivity {
    private TabModel model;

    /* loaded from: classes.dex */
    public static class TabModel extends ViewModel {
        public ArrayList<Tab> tabs;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_transport_routes);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar1));
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
            supportActionBar.setTitle(R.string.routes);
        }
        long longExtra = getIntent().getLongExtra("filter", -1L);
        this.model = (TabModel) ViewModelProviders.of(this).get(TabModel.class);
        fetchStops(longExtra);
    }

    public static void startAllRoutes(Context context) {
        startRoutesList(context, -1L);
    }

    public static void startRoutesList(Context context, long j) {
        Intent intent = new Intent(context, TransportRoutesActivity.class);
        intent.putExtra("filter", j);
        context.startActivity(intent);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        finish();
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class OurViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Bundle> mBundles;
        private final List<String> mFragmentTitles;

        OurViewPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
            this.mBundles = new ArrayList();
            this.mFragmentTitles = new ArrayList();
        }

        void addFragment(Bundle bundle, String str) {
            this.mBundles.add(bundle);
            this.mFragmentTitles.add(str);
        }

        @Override // androidx.fragment.app.FragmentPagerAdapter
        public Fragment getItem(int i) {
            TransportRoutesFragment transportRoutesFragment = new TransportRoutesFragment();
            transportRoutesFragment.setArguments(this.mBundles.get(i));
            return transportRoutesFragment;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return this.mBundles.size();
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int i) {
            return this.mFragmentTitles.get(i);
        }
    }

    private void fetchStops(final long j) {
        Single.fromCallable(new Callable() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$TransportRoutesActivity$C8O8fvT3ORfdnQV-JJz6c12C_go
            @Override // java.util.concurrent.Callable
            public final Object call() throws Exception {
                return TransportRoutesActivity.lambda$fetchStops$1(TransportRoutesActivity.this, j);
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$TransportRoutesActivity$rl0yzLMn7oof1Kd8lG2ePU1onXw
            @Override // io.reactivex.functions.Consumer
            public final void accept(Object obj) throws Exception {
                TransportRoutesActivity.lambda$fetchStops$2(TransportRoutesActivity.this, (ArrayList) obj);
            }
        });
    }

    public static /* synthetic */ ArrayList lambda$fetchStops$1(final TransportRoutesActivity transportRoutesActivity, long j) throws Exception {
        TabModel tabModel = transportRoutesActivity.model;
        if (tabModel.tabs == null) {
            RoutesByTypesLists routesByTypesLists = new RoutesByTypesLists(CityDatabaseHelper.getInstance(transportRoutesActivity, GlobalDatabaseHelper.getCurrentCityId(transportRoutesActivity)).getRoutesWithStations(j), new Comparator() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$TransportRoutesActivity$siIgX9u8_2uT6yF6JWbEPRl-UQA
                @Override // java.util.Comparator
                public final int compare(Object obj, Object obj2) {
                    return TransportRoutesActivity.lambda$null$0(transportRoutesActivity, (Integer) obj, (Integer) obj2);
                }
            });
            ArrayList<Tab> arrayList = new ArrayList<>();
            Iterator<Integer> it = routesByTypesLists.routeTypes().iterator();
            while (it.hasNext()) {
                ArrayList<TransportRouteItem> routesByType = routesByTypesLists.getRoutesByType(it.next().intValue());
                Bundle bundle = new Bundle();
                bundle.putParcelableArrayList("data", routesByType);
                arrayList.add(new Tab(Storage.getRouteNameOfType(transportRoutesActivity, routesByType.get(0).routeType, false), bundle));
            }
            tabModel.tabs = arrayList;
        }
        return tabModel.tabs;
    }

    public static /* synthetic */ int lambda$null$0(TransportRoutesActivity transportRoutesActivity, Integer num, Integer num2) {
        Context applicationContext = transportRoutesActivity.getApplicationContext();
        return Storage.getRouteNameOfType(applicationContext, num.intValue(), true).compareTo(Storage.getRouteNameOfType(applicationContext, num2.intValue(), true));
    }

    public static /* synthetic */ void lambda$fetchStops$2(TransportRoutesActivity transportRoutesActivity, ArrayList arrayList) throws Exception {
        transportRoutesActivity.findViewById(R.id.sliding_tabs).setVisibility(0);
        transportRoutesActivity.findViewById(R.id.progressBar).setVisibility(8);
        ViewPager viewPager = (ViewPager) transportRoutesActivity.findViewById(R.id.view_pager);
        int size = arrayList.size();
        OurViewPagerAdapter ourViewPagerAdapter = new OurViewPagerAdapter(transportRoutesActivity.getSupportFragmentManager());
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            Tab tab = (Tab) it.next();
            ourViewPagerAdapter.addFragment(tab.routes, tab.name);
        }
        viewPager.setAdapter(ourViewPagerAdapter);
        TabLayout tabLayout = (TabLayout) transportRoutesActivity.findViewById(R.id.sliding_tabs);
        tabLayout.setupWithViewPager(viewPager);
        tabLayout.setTabGravity(0);
        tabLayout.setTabMode(0);
        tabLayout.announceForAccessibility(size != 0 ? "Маршруты загружены" : "Маршрутов не найдено");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class Tab {
        String name;
        Bundle routes;

        Tab(String str, Bundle bundle) {
            this.name = str;
            this.routes = bundle;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class RoutesByTypesLists {
        private TreeSet<Integer> keys;
        private SparseArray<ArrayList<TransportRouteItem>> lists = new SparseArray<>();
        private Comparator<String> routerNumComparator = Storage.getRouteNumComparator();

        RoutesByTypesLists(ArrayList<TransportRouteItem> arrayList, Comparator<Integer> comparator) {
            this.keys = new TreeSet<>(comparator);
            Iterator<TransportRouteItem> it = arrayList.iterator();
            while (it.hasNext()) {
                TransportRouteItem next = it.next();
                int i = next.routeType;
                ArrayList<TransportRouteItem> arrayList2 = this.lists.get(i);
                if (arrayList2 == null) {
                    arrayList2 = new ArrayList<>();
                    this.lists.put(i, arrayList2);
                }
                arrayList2.add(next);
            }
            for (int i2 = 0; i2 < this.lists.size(); i2++) {
                this.keys.add(Integer.valueOf(this.lists.keyAt(i2)));
                ArrayList<TransportRouteItem> valueAt = this.lists.valueAt(i2);
                TreeSet treeSet = new TreeSet(new Comparator() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$TransportRoutesActivity$RoutesByTypesLists$Kt8mAKVN1brw1HOQTN6tuIur0rE
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return TransportRoutesActivity.RoutesByTypesLists.lambda$new$0(TransportRoutesActivity.RoutesByTypesLists.this, (TransportRouteItem) obj, (TransportRouteItem) obj2);
                    }
                });
                treeSet.addAll(valueAt);
                valueAt.clear();
                valueAt.addAll(treeSet);
            }
        }

        public static /* synthetic */ int lambda$new$0(RoutesByTypesLists routesByTypesLists, TransportRouteItem transportRouteItem, TransportRouteItem transportRouteItem2) {
            int compare = Integer.compare(transportRouteItem.routeType, transportRouteItem2.routeType);
            return compare == 0 ? routesByTypesLists.routerNumComparator.compare(transportRouteItem.routeNum, transportRouteItem2.routeNum) : compare;
        }

        TreeSet<Integer> routeTypes() {
            return this.keys;
        }

        ArrayList<TransportRouteItem> getRoutesByType(int i) {
            return this.lists.get(i);
        }
    }
}
