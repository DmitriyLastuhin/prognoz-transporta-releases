package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import com.noillicedert.bus_unofficial_client.entities.NearStop;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.fragments.NearestStopsFragment;
import java.util.ArrayList;
/* loaded from: classes.dex */
public final class WamNearby {
    private static long sLaunchAt;
    private static boolean sOpened;

    private WamNearby() {
    }

    public static void maybeOpenNearest(NearestStopsFragment nearestStopsFragment, ArrayList arrayList) {
        Object obj;
        NewStop stop;
        try {
            if (sOpened || !withinLaunchWindow() || nearestStopsFragment == null || !nearestStopsFragment.isAdded() || arrayList == null || arrayList.size() <= 0 || (obj = arrayList.get(0)) == null || (stop = ((NearStop) obj).getStop()) == null) {
                return;
            }
            sOpened = true;
            nearestStopsFragment.onViewClick(null, stop);
        } catch (Throwable th) {
        }
    }

    public static void onCreate(Activity activity, Bundle bundle) {
        if (bundle == null) {
            sOpened = false;
            sLaunchAt = SystemClock.elapsedRealtime();
        }
    }

    private static boolean withinLaunchWindow() {
        return SystemClock.elapsedRealtime() - sLaunchAt < 60000;
    }
}
