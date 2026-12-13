package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import com.noillicedert.bus_unofficial_client.activities.HomeActivity;
/* loaded from: classes.dex */
public final class WamCityWiring {
    private WamCityWiring() {
    }

    public static void fix(Activity activity) {
        try {
            if (activity instanceof HomeActivity) {
                ((HomeActivity) activity).wamSetupCityButton();
            }
        } catch (Throwable th) {
        }
    }
}
