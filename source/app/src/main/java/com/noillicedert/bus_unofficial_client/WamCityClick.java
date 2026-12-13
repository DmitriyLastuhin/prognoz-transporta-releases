package com.noillicedert.bus_unofficial_client;

import android.view.View;
import com.noillicedert.bus_unofficial_client.activities.HomeActivity;
/* loaded from: classes.dex */
public final class WamCityClick implements View.OnClickListener {
    private final HomeActivity activity;

    public WamCityClick(HomeActivity homeActivity) {
        this.activity = homeActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        HomeActivity homeActivity = this.activity;
        if (homeActivity != null) {
            homeActivity.showCityPicker();
        }
    }
}
