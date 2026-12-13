package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.view.View;
import java.lang.ref.WeakReference;
/* loaded from: classes.dex */
public final class WamUpdateButton implements View.OnClickListener {
    private final WeakReference<Activity> activity;

    public WamUpdateButton(Activity activity) {
        this.activity = new WeakReference<>(activity);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        WamUpdater.setAnchor(view);
        Activity activity = this.activity == null ? null : this.activity.get();
        if (activity != null && !activity.isFinishing()) {
            WamUpdater.checkNow(activity);
        }
    }
}
