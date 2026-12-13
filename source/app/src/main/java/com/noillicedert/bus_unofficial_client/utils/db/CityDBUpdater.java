package com.noillicedert.bus_unofficial_client.utils.db;

import android.content.Context;
import android.util.Log;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.FavoriteStopLine;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RlForFavStopLine;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RouteInRLLine;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RoutesListLine;
import com.noillicedert.bus_unofficial_client.utils.WamRouteTypes;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
/* loaded from: classes.dex */
public class CityDBUpdater {
    private CityDatabaseHelper cityDB;
    private Context context;
    private GlobalDatabaseHelper globalDB;
    private DBSavingListener listener;

    /* loaded from: classes.dex */
    public interface DBSavingListener {
        void onCityInserted();

        void onError(String str);

        void onRouteSaveStarted(int i);

        void onRouteSaved(int i);

        void onSaveFinished(String str);

        void onStopSaveStarted(int i);

        void onStopSaved(int i);
    }

    public CityDBUpdater(Context context, DBSavingListener dBSavingListener) {
        this.globalDB = new GlobalDatabaseHelper(context);
        this.context = context;
        this.listener = dBSavingListener;
    }

    public void saveInfo(NewCity newCity, String str, String str2, String str3) {
        if (!isItStopsArray(str)) {
            this.listener.onError("Не удалось получить остановки");
        } else if (!isItRoutesArray(str2)) {
            this.listener.onError("Не удалось получить маршруты");
        } else {
            WamRouteTypes.save(this.context, newCity.getId(), newCity.getRouteTypes());
            this.globalDB.insertCity(newCity);
            this.listener.onCityInserted();
            this.cityDB = CityDatabaseHelper.getInstance(this.context, newCity.getId());
            saveStops(str);
            saveRoutes(str2);
            if (str3 != null) {
                this.cityDB.insertFavoritesStops(parseFavoriteStops(str3));
                this.cityDB.cleanUpFavoriteStops();
            }
            this.listener.onSaveFinished(newCity.getId());
        }
    }

    public void updateCityData(NewCity newCity, String str, String str2) {
        if (!isItStopsArray(str)) {
            this.listener.onError("Не удалось получить остановки");
        } else if (!isItRoutesArray(str2)) {
            this.listener.onError("Не удалось получить маршруты");
        } else {
            WamRouteTypes.save(this.context, newCity.getId(), newCity.getRouteTypes());
            this.cityDB = CityDatabaseHelper.getInstance(this.context, newCity.getId());
            ArrayList<FavoriteStopLine> favStationContent = this.cityDB.favStationContent();
            ArrayList<RoutesListLine> routesListContent = this.cityDB.routesListContent();
            ArrayList<RouteInRLLine> routeInRLContent = this.cityDB.routeInRLContent();
            ArrayList<RlForFavStopLine> rlForFavsContent = this.cityDB.rlForFavsContent();
            this.cityDB.clearAllTables();
            try {
                saveStopsWithExceptions(str);
                saveRoutesWithException(str2);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            this.cityDB.insertFavoritesStops(favStationContent);
            this.cityDB.insertRoutesLists(routesListContent);
            this.cityDB.insertRoutesInRL(routeInRLContent);
            this.cityDB.insertRlForFavStop(rlForFavsContent);
            this.cityDB.cleanUpFavoriteStops();
            this.cityDB.cleanUpRoutesInLists();
            this.cityDB.cleanUpRlForStops();
            this.listener.onSaveFinished(newCity.getId());
        }
    }

    private ArrayList<FavoriteStopLine> parseFavoriteStops(String str) {
        String[] split = str.split(";");
        ArrayList<FavoriteStopLine> arrayList = new ArrayList<>();
        int i = 1;
        for (int i2 = 0; i2 < split.length; i2++) {
            if (split[i2].contains(":")) {
                String[] split2 = split[i2].split(":");
                FavoriteStopLine favoriteStopLine = new FavoriteStopLine();
                favoriteStopLine.type = split2[0];
                favoriteStopLine.id = Integer.parseInt(split2[1]);
                favoriteStopLine.orderNum = i;
                favoriteStopLine.filter = 0L;
                arrayList.add(favoriteStopLine);
                i++;
            }
        }
        return arrayList;
    }

    private boolean isItStopsArray(String str) {
        try {
            return CityDatabaseHelper.isItStation(new JSONArray(str).getJSONObject(0));
        } catch (JSONException e) {
            Log.e("CityDBUpdater", "Not stop array", e);
            return false;
        }
    }

    private boolean isItRoutesArray(String str) {
        try {
            return CityDatabaseHelper.isItRoute(new JSONArray(str).getJSONObject(0));
        } catch (JSONException e) {
            Log.e("CityDBUpdater", "Not route array", e);
            return false;
        }
    }

    private void saveStopsWithExceptions(String str) throws JSONException {
        JSONArray jSONArray = new JSONArray(str);
        this.listener.onStopSaveStarted(jSONArray.length());
        this.cityDB.optimizedStationsInsert(jSONArray, new CityDatabaseHelper.ProgressListener() { // from class: com.noillicedert.bus_unofficial_client.utils.db.-$$Lambda$CityDBUpdater$aI01IqrQKqOrof22W5LlqTBaf2k
            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper.ProgressListener
            public final void onProgress(int i) {
                CityDBUpdater.this.listener.onStopSaved(i);
            }
        });
    }

    private void saveRoutesWithException(String str) throws JSONException {
        JSONArray jSONArray = new JSONArray(str);
        this.listener.onRouteSaveStarted(jSONArray.length());
        this.cityDB.optimizedRoutesInsert(jSONArray, new CityDatabaseHelper.ProgressListener() { // from class: com.noillicedert.bus_unofficial_client.utils.db.-$$Lambda$CityDBUpdater$l6TDgZ1PGnt_D9BGjUc_FRmxKIo
            @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper.ProgressListener
            public final void onProgress(int i) {
                CityDBUpdater.this.listener.onRouteSaved(i);
            }
        });
    }

    private void saveStops(String str) {
        try {
            JSONArray jSONArray = new JSONArray(str);
            this.listener.onStopSaveStarted(jSONArray.length());
            this.cityDB.optimizedStationsInsert(jSONArray, new CityDatabaseHelper.ProgressListener() { // from class: com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.1
                @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper.ProgressListener
                public void onProgress(int i) {
                    CityDBUpdater.this.listener.onStopSaved(i);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void saveRoutes(String str) {
        try {
            JSONArray jSONArray = new JSONArray(str);
            this.listener.onRouteSaveStarted(jSONArray.length());
            this.cityDB.optimizedRoutesInsert(jSONArray, new CityDatabaseHelper.ProgressListener() { // from class: com.noillicedert.bus_unofficial_client.utils.db.CityDBUpdater.2
                @Override // com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper.ProgressListener
                public void onProgress(int i) {
                    CityDBUpdater.this.listener.onRouteSaved(i);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
