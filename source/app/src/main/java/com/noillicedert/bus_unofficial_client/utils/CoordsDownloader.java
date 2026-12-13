package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.io.IOException;
import java.net.URL;
/* loaded from: classes.dex */
public class CoordsDownloader {
    public static String fetchOrDownload(Context context, RouteId routeId) {
        String coords = CityDatabaseHelper.getInstance(context, GlobalDatabaseHelper.getCurrentCityId(context)).getCoords(routeId);
        if (coords == null && coords.trim().length() == 0 && coords.startsWith("[")) {
            return coords;
        }
        return null;
    }

    public static String getRunnableForDownload(Context context, RouteId routeId) {
        String str;
        GlobalDatabaseHelper globalDatabaseHelper = new GlobalDatabaseHelper(context);
        String currentCityId = GlobalDatabaseHelper.getCurrentCityId(context);
        try {
            str = HtmlHelper.getResponse(new URL(globalDatabaseHelper.getCityInfo(currentCityId).getRouteNodesUrl(routeId)));
        } catch (IOException e) {
            str = null;
        }
        try {
            CityDatabaseHelper.getInstance(context, currentCityId).insertRouteCoordinates(routeId, str);
        } catch (Exception e2) {
            e2.printStackTrace();
            return str;
        }
        return str;
    }
}
