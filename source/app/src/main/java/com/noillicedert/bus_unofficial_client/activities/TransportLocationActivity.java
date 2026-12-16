package com.noillicedert.bus_unofficial_client.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.fragments.TransportLocationFragment;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
import java.util.Locale;
/* loaded from: classes.dex */
public class TransportLocationActivity extends WamLowVisionActivity implements TransportLocationFragment.OnTransportLocationListener {
    private CityDatabaseHelper cityDB;
    private ViewPager mViewPager;
    private ArrayList<NewRoute> routes;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        String str;
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_transport_location);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        this.cityDB = CityDatabaseHelper.getInstance(this, GlobalDatabaseHelper.getCurrentCityId(this));
        Intent intent = getIntent();
        final RouteId routeId = new RouteId(intent.getIntExtra("routeId", 1), intent.getIntExtra("routeType", 1));
        NewRoute route = this.cityDB.getRoute(routeId);
        this.routes = this.cityDB.getAllRoutesWithNum(route);
        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(getSupportFragmentManager());
        this.mViewPager = (ViewPager) findViewById(R.id.container);
        this.mViewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabLayout = (TabLayout) findViewById(R.id.tabs);
        tabLayout.setupWithViewPager(this.mViewPager);
        tabLayout.setTabGravity(0);
        tabLayout.setTabMode(0);
        ActionBar supportActionBar = getSupportActionBar();
        try {
            str = Storage.getRouteLongName(this, route);
        } catch (Throwable unused) {
            str = null;
        }
        if (supportActionBar != null) {
            supportActionBar.setTitle(str);
        }
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        new Handler().postDelayed(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.activities.-$$Lambda$TransportLocationActivity$vUAvav8VTRzbObQxNrQQO6eEmCQ
            @Override // java.lang.Runnable
            public final void run() {
                TransportLocationActivity.this.showCurrentDirection(routeId);
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCurrentDirection(RouteId routeId) {
        for (int i = 0; i < this.routes.size(); i++) {
            if (this.routes.get(i).getId() == routeId.getId()) {
                try {
                    this.mViewPager.setCurrentItem(i, true);
                    getIntent().putExtra("navigate", false);
                    return;
                } catch (IndexOutOfBoundsException unused) {
                    return;
                }
            }
        }
    }

    public static void start(Context context, RouteId routeId, boolean z) {
        Intent intent = new Intent(context, TransportLocationActivity.class);
        intent.putExtra("routeId", routeId.getId());
        intent.putExtra("routeType", routeId.getIntType());
        intent.putExtra("navigate", z);
        context.startActivity(intent);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportLocationFragment.OnTransportLocationListener
    public void onItemClick(StopId stopId) {
        ForecastActivity.startActivity(this, stopId);
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportLocationFragment.OnTransportLocationListener
    public void showOnMap(RouteId routeId) {
        TransportMapLocationActivity.start(this, routeId);
    }

    /* loaded from: classes.dex */
    public class SectionsPagerAdapter extends FragmentPagerAdapter {
        SectionsPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
        }

        @Override // androidx.fragment.app.FragmentPagerAdapter
        public TransportLocationFragment getItem(int i) {
            return TransportLocationFragment.newInstance((NewRoute) TransportLocationActivity.this.routes.get(i));
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return TransportLocationActivity.this.routes.size();
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public CharSequence getPageTitle(int i) {
            if (TransportLocationActivity.this.routes.size() > i) {
                try {
                    NewRoute newRoute = (NewRoute) TransportLocationActivity.this.routes.get(i);
                    return String.format(Locale.US, "%s-%s", TransportLocationActivity.this.cityDB.getFirstStation(newRoute).getName(), TransportLocationActivity.this.cityDB.getLastStation(newRoute).getName());
                } catch (Throwable unused) {
                    return null;
                }
            }
            return null;
        }
    }
}
