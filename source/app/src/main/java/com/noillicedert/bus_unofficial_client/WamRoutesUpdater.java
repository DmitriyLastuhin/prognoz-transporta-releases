package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.util.Log;

import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.WamRouteTypes;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;

import org.json.JSONArray;

import java.net.URL;

/**
 * Обновляет только список маршрутов текущего города.
 *
 * Остановки, избранное и списки маршрутов не пересоздаются: маршруты
 * добавляются/обновляются, исчезнувшие удаляются, ссылки на них вычищаются.
 */
public final class WamRoutesUpdater {

    private WamRoutesUpdater() {
    }

    public static boolean update(Context context) {
        try {
            String cityId = GlobalDatabaseHelper.getCurrentCityId(context);
            NewCity city = new GlobalDatabaseHelper(context).getCityInfo(cityId);
            if (city == null) {
                return false;
            }
            WamRouteTypes.load(context, cityId);
            if (WamRouteTypes.isEmpty()) {
                try {
                    String config = HtmlHelper.getResponse(new URL(city.getConfigUrl()));
                    WamRouteTypes.save(context, cityId, WamRouteTypes.parseConfig(config));
                } catch (Throwable ignored) {
                }
            }
            String response = HtmlHelper.getResponse(new URL(city.getRoutesUrl()));
            JSONArray routes = new JSONArray(response);
            if (routes.length() == 0) {
                return false;
            }
            CityDatabaseHelper database = CityDatabaseHelper.getInstance(context, cityId);
            int count = database.refreshRoutes(routes);
            Log.i("WamRoutesUpdater", "город " + cityId + ", маршрутов " + count);
            return true;
        } catch (Throwable th) {
            Log.w("WamRoutesUpdater", "не удалось обновить маршруты", th);
            return false;
        }
    }
}
