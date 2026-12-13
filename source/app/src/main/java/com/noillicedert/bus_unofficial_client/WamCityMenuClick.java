package com.noillicedert.bus_unofficial_client;

import android.view.MenuItem;
import com.noillicedert.bus_unofficial_client.activities.HomeActivity;
/* loaded from: classes.dex */
public final class WamCityMenuClick implements MenuItem.OnMenuItemClickListener {
    private final HomeActivity activity;

    public WamCityMenuClick(HomeActivity homeActivity) {
        this.activity = homeActivity;
    }

    @Override // android.view.MenuItem.OnMenuItemClickListener
    public boolean onMenuItemClick(MenuItem menuItem) {
        HomeActivity homeActivity = this.activity;
        if (homeActivity != null) {
            homeActivity.showCityPicker();
            return true;
        }
        return true;
    }
}
