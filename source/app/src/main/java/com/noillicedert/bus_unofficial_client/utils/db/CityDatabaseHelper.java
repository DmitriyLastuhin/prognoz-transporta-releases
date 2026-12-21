package com.noillicedert.bus_unofficial_client.utils.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.location.Location;
import android.text.TextUtils;
import android.util.Log;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.MergedRoutesList;
import com.noillicedert.bus_unofficial_client.entities.NearStop;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.entities.TransportRouteItem;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.WamRouteTypes;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.FavoriteStopLine;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RlForFavStopLine;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RouteInRLLine;
import java.io.File;
import com.noillicedert.bus_unofficial_client.utils.db.DTO.RoutesListLine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class CityDatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper";
    private static String mCityId;
    private static CityDatabaseHelper mInstance;
    private final Context context;

    /* loaded from: classes.dex */
    public interface ProgressListener {
        void onProgress(int i);
    }

    public static synchronized CityDatabaseHelper getInstance(Context context, String str) {
        CityDatabaseHelper cityDatabaseHelper;
        synchronized (CityDatabaseHelper.class) {
            if (mInstance == null || !str.equals(mCityId)) {
                mCityId = str;
                mInstance = new CityDatabaseHelper(context.getApplicationContext(), str);
            }
            cityDatabaseHelper = mInstance;
        }
        return cityDatabaseHelper;
    }

    public static synchronized void closeInstance() {
        try {
            if (mInstance != null) {
                mInstance.close();
            }
        } catch (Throwable ignored) {
        }
        mInstance = null;
        mCityId = null;
    }

    /** Удаляет базу остановок, избранное и списки конкретного города. */
    public static void deleteCityData(Context context, String cityId) {
        if (cityId == null || cityId.length() == 0) {
            return;
        }
        closeInstance();
        try {
            context.deleteDatabase(cityId + "bus_db");
        } catch (Throwable ignored) {
        }
        WamRouteTypes.remove(context, cityId);
    }

    private CityDatabaseHelper(Context context, String str) {
        super(context, str + "bus_db", (SQLiteDatabase.CursorFactory) null, 3);
        this.context = context;
        WamRouteTypes.load(context, str);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE routes(id INTEGER, type TEXT, name TEXT, num TEXT, coords TEXT DEFAULT NULL, fromstid INTEGER, tostid INTEGER, PRIMARY KEY (id,type) )");
        sQLiteDatabase.execSQL("CREATE TABLE stations(id INTEGER, type TEXT, name TEXT, descr TEXT,lat INTEGER, lng INTEGER, PRIMARY KEY (id,type) )");
        sQLiteDatabase.execSQL("CREATE TABLE routeslists(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, order_num INTEGER, name TEXT)");
        sQLiteDatabase.execSQL("CREATE TABLE routesinlists(r_id INTEGER, r_type TEXT, rl_id INTEGER, UNIQUE(r_id, r_type, rl_id) ON CONFLICT REPLACE )");
        sQLiteDatabase.execSQL("CREATE TABLE favstations(st_id INTEGER, st_type TEXT, filter_id INTEGER DEFAULT NULL, order_num INTEGER, new_name TEXT DEFAULT NULL, new_description TEXT DEFAULT NULL,  PRIMARY KEY(st_id,st_type), FOREIGN KEY(st_id,st_type) REFERENCES stations(id,type) )");
        sQLiteDatabase.execSQL("CREATE TABLE listsforfavs(st_id INTEGER, st_type TEXT, rl_id INTEGER, UNIQUE(st_id, st_type, rl_id) ON CONFLICT REPLACE )");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        String str = TAG;
        Log.e(str, "Updating table from " + i + " to " + i2);
        while (i < i2) {
            try {
                i++;
                String format = String.format("from_%d_to_%d.sql", Integer.valueOf(i), Integer.valueOf(i));
                String str2 = TAG;
                Log.d(str2, "Looking for migration file: " + format);
                readAndExecuteSQLScript(sQLiteDatabase, this.context, format);
            } catch (Exception e) {
                Log.e(TAG, "Exception running upgrade script:", e);
                return;
            }
        }
    }

    public void optimizedRoutesInsert(JSONArray jSONArray, ProgressListener progressListener) throws JSONException {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO routes (id, type, name, num, fromstid, tostid) VALUES (?, ?, ?, ?, ?, ?)");
        writableDatabase.beginTransaction();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            String string = jSONObject.getString("type");
            if (string.length() > 0) {
                compileStatement.bindLong(1, jSONObject.getInt("id"));
                compileStatement.bindString(2, string);
                compileStatement.bindString(3, jSONObject.getString("name"));
                compileStatement.bindString(4, jSONObject.getString("num"));
                compileStatement.bindLong(5, jSONObject.getInt("fromstid"));
                compileStatement.bindLong(6, jSONObject.getInt("tostid"));
                compileStatement.executeInsert();
            }
            if (i != 0 && i % 20 == 0) {
                writableDatabase.setTransactionSuccessful();
                writableDatabase.endTransaction();
                writableDatabase.beginTransaction();
            }
            progressListener.onProgress(i);
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    /**
     * Обновляет только маршруты, не трогая остановки, избранное и списки.
     * Новые маршруты добавляются, существующие обновляются, исчезнувшие
     * удаляются, а ссылки на них вычищаются из списков.
     */
    public int refreshRoutes(JSONArray jSONArray) throws JSONException {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        HashSet<String> incoming = new HashSet<>();
        SQLiteStatement insert = writableDatabase.compileStatement(
                "INSERT OR IGNORE INTO routes (id, type, name, num, fromstid, tostid) VALUES (?, ?, ?, ?, ?, ?)");
        SQLiteStatement update = writableDatabase.compileStatement(
                "UPDATE routes SET name=?, num=?, fromstid=?, tostid=? WHERE id=? AND type=?");
        writableDatabase.beginTransaction();
        try {
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject route = jSONArray.getJSONObject(i);
                if (!isItRoute(route)) {
                    continue;
                }
                int id = route.getInt("id");
                String type = route.getString("type");
                if (type.length() == 0) {
                    continue;
                }
                incoming.add(id + "|" + type);
                insert.bindLong(1, id);
                insert.bindString(2, type);
                insert.bindString(3, route.getString("name"));
                insert.bindString(4, route.getString("num"));
                insert.bindLong(5, route.getInt("fromstid"));
                insert.bindLong(6, route.getInt("tostid"));
                insert.executeInsert();
                update.bindString(1, route.getString("name"));
                update.bindString(2, route.getString("num"));
                update.bindLong(3, route.getInt("fromstid"));
                update.bindLong(4, route.getInt("tostid"));
                update.bindLong(5, id);
                update.bindString(6, type);
                update.executeUpdateDelete();
            }
            ArrayList<String[]> stale = new ArrayList<>();
            Cursor cursor = writableDatabase.rawQuery("SELECT id, type FROM routes", null);
            while (cursor.moveToNext()) {
                String key = cursor.getInt(0) + "|" + cursor.getString(1);
                if (!incoming.contains(key)) {
                    stale.add(new String[]{String.valueOf(cursor.getInt(0)), cursor.getString(1)});
                }
            }
            cursor.close();
            for (String[] row : stale) {
                writableDatabase.delete("routes", "id=? AND type=?", row);
            }
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
        cleanUpRoutesInLists();
        cleanUpRlForStops();
        return incoming.size();
    }

    public static boolean isItRoute(JSONObject jSONObject) {
        try {
            jSONObject.getInt("id");
            jSONObject.getString("type");
            jSONObject.getString("name");
            jSONObject.getString("num");
            jSONObject.getInt("fromstid");
            jSONObject.getInt("tostid");
            return true;
        } catch (JSONException unused) {
            return false;
        }
    }

    public void optimizedStationsInsert(JSONArray jSONArray, ProgressListener progressListener) throws JSONException {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO stations (id, type, name, descr, lat, lng) VALUES (?, ?, ?, ?, ?, ?)");
        writableDatabase.beginTransaction();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject jSONObject = jSONArray.getJSONObject(i);
            compileStatement.bindLong(1, jSONObject.getInt("id"));
            compileStatement.bindString(2, jSONObject.getString("type"));
            compileStatement.bindString(3, jSONObject.getString("name"));
            compileStatement.bindString(4, jSONObject.getString("descr"));
            compileStatement.bindLong(5, jSONObject.getInt("lat"));
            compileStatement.bindLong(6, jSONObject.getInt("lng"));
            compileStatement.executeInsert();
            if (i != 0 && i % 20 == 0) {
                writableDatabase.setTransactionSuccessful();
                writableDatabase.endTransaction();
                writableDatabase.beginTransaction();
            }
            progressListener.onProgress(i);
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    public static boolean isItStation(JSONObject jSONObject) {
        try {
            jSONObject.getInt("id");
            jSONObject.getString("type");
            jSONObject.getString("name");
            jSONObject.getString("descr");
            jSONObject.getInt("lat");
            jSONObject.getInt("lng");
            return true;
        } catch (JSONException unused) {
            return false;
        }
    }

    private NewStop cursorToNewStop(Cursor cursor) {
        return new NewStop(cursor.getInt(cursor.getColumnIndex("id")), cursor.getString(cursor.getColumnIndex("type")), cursor.getString(cursor.getColumnIndex("name")), cursor.getString(cursor.getColumnIndex("descr")), cursor.getInt(cursor.getColumnIndex("lat")), cursor.getInt(cursor.getColumnIndex("lng")));
    }

    private NewRoute cursorToNewRoute(Cursor cursor) {
        return new NewRoute(cursor.getInt(cursor.getColumnIndex("id")), cursor.getString(cursor.getColumnIndex("type")), cursor.getString(cursor.getColumnIndex("name")), cursor.getString(cursor.getColumnIndex("num")), cursor.getInt(cursor.getColumnIndex("fromstid")), cursor.getInt(cursor.getColumnIndex("tostid")));
    }

    public ArrayList<NewStop> getAllStations() {
        ArrayList<NewStop> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM stations", null);
        if (rawQuery.moveToFirst()) {
            do {
                arrayList.add(cursorToNewStop(rawQuery));
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public ArrayList<NewRoute> getAllRoutes() {
        ArrayList<NewRoute> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routes", null);
        if (rawQuery.moveToFirst()) {
            do {
                arrayList.add(cursorToNewRoute(rawQuery));
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public long insertFavoriteStop(NewStop newStop) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT COALESCE(MAX(order_num),0) FROM favstations", null);
        rawQuery.moveToFirst();
        int i = rawQuery.getInt(0);
        rawQuery.close();
        ContentValues contentValues = new ContentValues();
        contentValues.put("st_id", Integer.valueOf(newStop.getId()));
        contentValues.put("st_type", newStop.getType());
        contentValues.put("order_num", Integer.valueOf(i + 1));
        return getWritableDatabase().insert("favstations", null, contentValues);
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x00ff  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public ArrayList<RoutesList> getRoutesTypesAmountInRList() {
        Iterator<RoutesList> it;
        StringBuilder sb;
        ArrayList<RoutesList> arrayList = new ArrayList<>();
        HashMap hashMap = new HashMap();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT routeslists.id, name, r_type, COUNT(r_id) AS count FROM routeslists LEFT JOIN routesinlists ON id=rl_id GROUP BY rl_id, name, r_type ORDER BY name", null);
        if (rawQuery.moveToFirst()) {
            do {
                long j = rawQuery.getLong(rawQuery.getColumnIndex("id"));
                if (hashMap.containsKey(Long.valueOf(j))) {
                    sb = (StringBuilder) hashMap.get(Long.valueOf(j));
                } else {
                    StringBuilder sb2 = new StringBuilder();
                    hashMap.put(Long.valueOf(j), sb2);
                    arrayList.add(new RoutesList(j, rawQuery.getString(rawQuery.getColumnIndex("name"))));
                    sb = sb2;
                }
                int i = rawQuery.getInt(rawQuery.getColumnIndex("count"));
                String string = rawQuery.getString(rawQuery.getColumnIndex("r_type"));
                if (string != null) {
                    String lowerCase = Storage.getRouteTypeNameForNum(this.context, Storage.getRouteIntType(string), i).toLowerCase();
                    sb.append(i);
                    sb.append(" ");
                    sb.append(lowerCase);
                    sb.append(", ");
                }
            } while (rawQuery.moveToNext());
            rawQuery.close();
            it = arrayList.iterator();
            while (it.hasNext()) {
                RoutesList next = it.next();
                StringBuilder sb3 = (StringBuilder) hashMap.get(Long.valueOf(next.getId()));
                if (sb3.length() != 0) {
                    next.setDescription(sb3.delete(sb3.length() - 2, sb3.length()).toString());
                } else {
                    next.setDescription("Маршруты отсутствуют");
                }
            }
            return arrayList;
        }
        rawQuery.close();
        it = arrayList.iterator();
        while (it.hasNext()) {
        }
        return arrayList;
    }

    public RoutesList getRoutesList(long j) {
        RoutesList routesList;
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT routes.id,type,routes.name,num,fromstid,tostid,routeslists.name AS rlname,routeslists.id AS rl_id FROM (routeslists LEFT JOIN routesinlists ON routesinlists.rl_id=routeslists.id) LEFT JOIN routes ON routesinlists.r_id=routes.id AND routesinlists.r_type=routes.type WHERE routeslists.id=?", new String[]{j + ""});
        if (rawQuery.moveToFirst()) {
            routesList = new RoutesList(rawQuery.getLong(rawQuery.getColumnIndex("rl_id")), rawQuery.getString(rawQuery.getColumnIndex("rlname")));
            do {
                if (rawQuery.getString(rawQuery.getColumnIndex("type")) != null) {
                    routesList.add(cursorToNewRoute(rawQuery));
                }
            } while (rawQuery.moveToNext());
        } else {
            routesList = null;
        }
        rawQuery.close();
        return routesList;
    }

    public RoutesList getFullRoutesList(long j) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT id, name FROM routeslists WHERE id=?", new String[]{j + ""});
        RoutesList routesList = rawQuery.moveToFirst() ? new RoutesList(rawQuery.getLong(rawQuery.getColumnIndex("id")), rawQuery.getString(rawQuery.getColumnIndex("name"))) : null;
        rawQuery.close();
        if (routesList != null) {
            Cursor rawQuery2 = getReadableDatabase().rawQuery("SELECT routes.id,type,routes.name,num,fromstid,tostid FROM routes WHERE (type||num) IN ( SELECT type||num FROM (routeslists LEFT JOIN routesinlists ON routesinlists.rl_id=routeslists.id) LEFT JOIN routes ON routesinlists.r_id=routes.id AND routesinlists.r_type=routes.type WHERE routeslists.id=?)", new String[]{j + ""});
            if (rawQuery2.moveToFirst()) {
                do {
                    if (rawQuery2.getString(rawQuery2.getColumnIndex("type")) != null) {
                        routesList.add(cursorToNewRoute(rawQuery2));
                    }
                } while (rawQuery2.moveToNext());
                rawQuery2.close();
            } else {
                rawQuery2.close();
            }
        }
        return routesList;
    }

    public long insertRoutesList(String str) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT COALESCE(MAX(order_num),0) FROM routeslists", null);
        rawQuery.moveToFirst();
        int i = rawQuery.getInt(0);
        rawQuery.close();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", str);
        contentValues.put("order_num", Integer.valueOf(i + 1));
        return getWritableDatabase().insert("routeslists", null, contentValues);
    }

    public void optimizedRoutesToRLInsert(long j, ArrayList<NewRoute> arrayList) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO routesinlists (rl_id, r_id, r_type) VALUES (?, ?, ?)");
        writableDatabase.beginTransaction();
        Iterator<NewRoute> it = arrayList.iterator();
        while (it.hasNext()) {
            NewRoute next = it.next();
            compileStatement.bindLong(1, j);
            compileStatement.bindLong(2, next.getRouteId().getId());
            compileStatement.bindString(3, next.getRouteId().getStringType());
            compileStatement.executeInsert();
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    public boolean isRoutesListEmpty(long j) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routesinlists WHERE rl_id=?", new String[]{j + ""});
        boolean moveToFirst = rawQuery.moveToFirst() ^ true;
        rawQuery.close();
        return moveToFirst;
    }

    public int deleteRoutesFromRoutesList(long j, String str, ArrayList<NewRoute> arrayList) {
        if (arrayList == null || arrayList.size() == 0) {
            return -1;
        }
        StringBuilder sb = new StringBuilder("rl_id");
        sb.append("=? AND ");
        sb.append("r_type");
        sb.append("=? AND ");
        sb.append("r_id");
        sb.append(" IN (");
        ArrayList arrayList2 = new ArrayList(arrayList.size() + 2);
        arrayList2.add(j + "");
        arrayList2.add(str + "");
        Iterator<NewRoute> it = arrayList.iterator();
        while (it.hasNext()) {
            sb.append("?,");
            arrayList2.add(it.next().getId() + "");
        }
        StringBuilder deleteCharAt = sb.deleteCharAt(sb.length() - 1);
        deleteCharAt.append(")");
        return getWritableDatabase().delete("routesinlists", deleteCharAt.toString(), (String[]) arrayList2.toArray(new String[arrayList2.size()]));
    }

    public void updateRoutesList(RoutesList routesList) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", routesList.getName());
        getWritableDatabase().update("routeslists", contentValues, "id=?", new String[]{routesList.getId() + ""});
    }

    public boolean deleteRoutesList(long j) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete("routesinlists", "rl_id=?", new String[]{j + ""});
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        StringBuilder sb = new StringBuilder();
        sb.append(j);
        sb.append("");
        return writableDatabase2.delete("routeslists", "id=?", new String[]{sb.toString()}) > 0;
    }

    public void bindRoutesListToFavoriteStop(StopId stopId, long j) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("st_id", Integer.valueOf(stopId.getId()));
        contentValues.put("st_type", stopId.getType());
        contentValues.put("rl_id", Long.valueOf(j));
        getWritableDatabase().insert("listsforfavs", null, contentValues);
    }

    public void unbindRoutesListFromFavoriteStop(StopId stopId, long j) {
        getWritableDatabase().delete("listsforfavs", "st_id=? AND st_type=? AND rl_id=?", new String[]{String.valueOf(stopId.getId()), stopId.getType(), String.valueOf(j)});
    }

    /* JADX WARN: Removed duplicated region for block: B:8:0x0053  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public MergedRoutesList getMergedRoutesListForStop(StopId stopId) {
        MergedRoutesList mergedRoutesList = new MergedRoutesList();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT rl_id FROM listsforfavs WHERE st_id=? AND st_type=?", new String[]{stopId.getId() + "", stopId.getType()});
        if (rawQuery.moveToFirst()) {
            do {
                mergedRoutesList.addRoutesList(new RoutesList(rawQuery.getLong(0), null));
            } while (rawQuery.moveToNext());
            rawQuery.close();
            if (mergedRoutesList.routesListCount() > 0) {
                String[] strArr = new String[mergedRoutesList.routesListCount()];
                strArr[0] = String.valueOf(mergedRoutesList.getRlIdAtIndex(0));
                StringBuilder sb = new StringBuilder("?");
                for (int i = 1; i < mergedRoutesList.routesListCount(); i++) {
                    sb.append(",?");
                    strArr[i] = String.valueOf(mergedRoutesList.getRlIdAtIndex(i));
                }
                Cursor rawQuery2 = getReadableDatabase().rawQuery("SELECT routes.id,type,routes.name,num,fromstid,tostid FROM routes WHERE (type||num) IN ( SELECT type||num FROM (routeslists LEFT JOIN routesinlists ON routesinlists.rl_id=routeslists.id) LEFT JOIN routes ON routesinlists.r_id=routes.id AND routesinlists.r_type=routes.type WHERE routeslists.id IN(" + sb.toString() + "))", strArr);
                if (rawQuery2.moveToFirst()) {
                    do {
                        if (rawQuery2.getString(rawQuery2.getColumnIndex("type")) != null) {
                            mergedRoutesList.add(cursorToNewRoute(rawQuery2));
                        }
                    } while (rawQuery2.moveToNext());
                    rawQuery2.close();
                } else {
                    rawQuery2.close();
                }
            }
            return mergedRoutesList;
        }
        rawQuery.close();
        if (mergedRoutesList.routesListCount() > 0) {
        }
        return mergedRoutesList;
    }

    public void bindFilterToFavoriteStop(StopId stopId, long j) {
        ContentValues contentValues = new ContentValues();
        if (j >= 0) {
            contentValues.put("filter_id", Long.valueOf(j));
        } else {
            contentValues.put("filter_id", (String) null);
        }
        boolean equals = stopId.getType().equals("Тр");
        getWritableDatabase().update("favstations", contentValues, "st_id=? AND st_type=?", new String[]{stopId.getId() + "", (equals ? 1 : 0) + ""});
    }

    public boolean deleteFavoriteStop(NewStop newStop) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        StringBuilder sb = new StringBuilder();
        sb.append(newStop.getId());
        sb.append("");
        return writableDatabase.delete("favstations", "st_id=? AND st_type=?", new String[]{sb.toString(), newStop.getType()}) > 0;
    }

    public boolean isFavoriteStop(NewStop newStop) {
        SQLiteDatabase readableDatabase = getReadableDatabase();
        Cursor rawQuery = readableDatabase.rawQuery("SELECT * FROM favstations WHERE st_id=? AND st_type=?", new String[]{newStop.getId() + "", newStop.getType()});
        boolean z = rawQuery.getCount() > 0;
        rawQuery.close();
        return z;
    }

    /** Проверка избранного в конкретном городе без переключения текущего города. */
    public static boolean isFavoriteStop(Context context, String cityId, NewStop stop) {
        SQLiteDatabase database = openCityDatabase(context, cityId, false);
        if (database == null) {
            return false;
        }
        Cursor cursor = null;
        try {
            cursor = database.rawQuery("SELECT 1 FROM favstations WHERE st_id=? AND st_type=?",
                    new String[]{String.valueOf(stop.getId()), stop.getType()});
            return cursor.moveToFirst();
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            database.close();
        }
    }

    public static boolean addFavoriteStop(Context context, String cityId, NewStop stop) {
        SQLiteDatabase database = openCityDatabase(context, cityId, true);
        if (database == null) {
            return false;
        }
        Cursor cursor = null;
        try {
            cursor = database.rawQuery("SELECT COALESCE(MAX(order_num),0) FROM favstations", null);
            int order = cursor.moveToFirst() ? cursor.getInt(0) : 0;
            cursor.close();
            cursor = null;
            ContentValues values = new ContentValues();
            values.put("st_id", stop.getId());
            values.put("st_type", stop.getType());
            values.put("order_num", order + 1);
            return database.insert("favstations", null, values) != -1;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            database.close();
        }
    }

    public static boolean removeFavoriteStop(Context context, String cityId, NewStop stop) {
        SQLiteDatabase database = openCityDatabase(context, cityId, true);
        if (database == null) {
            return false;
        }
        try {
            return database.delete("favstations", "st_id=? AND st_type=?",
                    new String[]{String.valueOf(stop.getId()), stop.getType()}) > 0;
        } catch (Throwable ignored) {
            return false;
        } finally {
            database.close();
        }
    }

    private static SQLiteDatabase openCityDatabase(Context context, String cityId, boolean writable) {
        try {
            File file = context.getDatabasePath(cityId + "bus_db");
            if (!file.exists()) {
                return null;
            }
            return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                    writable ? SQLiteDatabase.OPEN_READWRITE : SQLiteDatabase.OPEN_READONLY);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Ключи избранных остановок города: id:type. */
    public static java.util.HashSet<String> getFavoriteKeys(Context context, String cityId) {
        java.util.HashSet<String> result = new java.util.HashSet<>();
        SQLiteDatabase database = openCityDatabase(context, cityId, false);
        if (database == null) {
            return result;
        }
        Cursor cursor = null;
        try {
            cursor = database.rawQuery("SELECT st_id, st_type FROM favstations", null);
            while (cursor.moveToNext()) {
                result.add(cursor.getString(0) + ":" + cursor.getString(1));
            }
        } catch (Throwable ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            database.close();
        }
        return result;
    }

    public ArrayList<FavoriteStop> getFavoriteStations() {
        ArrayList<FavoriteStop> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT stations.*, order_num, filter_id, new_name, new_description FROM stations INNER JOIN favstations ON stations.id=favstations.st_id AND stations.type=favstations.st_type ORDER BY order_num", null);
        if (rawQuery.moveToFirst()) {
            do {
                arrayList.add(new FavoriteStop(cursorToNewStop(rawQuery), new RoutesList(rawQuery.getLong(rawQuery.getColumnIndex("filter_id")), ""), rawQuery.getInt(rawQuery.getColumnIndex("order_num")), !rawQuery.isNull(rawQuery.getColumnIndex("new_name")) ? rawQuery.getString(rawQuery.getColumnIndex("new_name")) : null, !rawQuery.isNull(rawQuery.getColumnIndex("new_description")) ? rawQuery.getString(rawQuery.getColumnIndex("new_description")) : null));
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public ArrayList<NearStop> getNearestStations(Location location, int i) {
        ArrayList<NearStop> arrayList = new ArrayList<>();
        if (location != null) {
            GeoPoint geoPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
            Cursor rawQuery = getReadableDatabase().rawQuery("SELECT stations.*, st_id FROM stations LEFT JOIN favstations ON id=st_id AND type=st_type", null);
            if (rawQuery.moveToFirst()) {
                do {
                    NewStop cursorToNewStop = cursorToNewStop(rawQuery);
                    int distanceToAsDouble = (int) cursorToNewStop.getCoord().distanceToAsDouble(geoPoint);
                    if (distanceToAsDouble < i) {
                        arrayList.add(new NearStop(distanceToAsDouble, cursorToNewStop, !rawQuery.isNull(rawQuery.getColumnIndex("st_id"))));
                    }
                } while (rawQuery.moveToNext());
                rawQuery.close();
            } else {
                rawQuery.close();
            }
        }
        Collections.sort(arrayList);
        return arrayList;
    }

    public NewStop getFirstStation(NewRoute newRoute) {
        return getStopByIdAndRouteType(newRoute.getFromStId(), newRoute.getIntType());
    }

    public NewStop getLastStation(NewRoute newRoute) {
        return getStopByIdAndRouteType(newRoute.getToStId(), newRoute.getIntType());
    }

    public ArrayList<TransportRouteItem> getRoutesWithStations(long j) {
        Cursor rawQuery;
        ArrayList<TransportRouteItem> arrayList = new ArrayList<>();
        if (j >= 0) {
            rawQuery = getReadableDatabase().rawQuery(getRoutesQueryWithFilter("aliasRouteId", "aliasRouteType", "aliasRouteNum", "aliasFromName", "aliasLastName"), new String[]{String.valueOf(j)});
        } else {
            rawQuery = getReadableDatabase().rawQuery(getRoutesQuery("aliasRouteId", "aliasRouteType", "aliasRouteNum", "aliasFromName", "aliasLastName"), null);
        }
        while (rawQuery.moveToNext()) {
            arrayList.add(new TransportRouteItem(rawQuery.getInt(rawQuery.getColumnIndex("aliasRouteId")), RouteId.parseType(rawQuery.getString(rawQuery.getColumnIndex("aliasRouteType"))), rawQuery.getString(rawQuery.getColumnIndex("aliasRouteNum")), rawQuery.getString(rawQuery.getColumnIndex("aliasFromName")), rawQuery.getString(rawQuery.getColumnIndex("aliasLastName"))));
        }
        rawQuery.close();
        return arrayList;
    }

    private String getRoutesQuery(String str, String str2, String str3, String str4, String str5) {
        return "SELECT routes.id as " + str + ", routes.type as " + str2 + ", routes.num as " + str3 + ", fs.name as " + str4 + ", ls.name as " + str5 + " FROM (routes INNER JOIN stations AS fs ON routes.fromstid = fs.id) INNER JOIN stations as ls ON routes.tostid = ls.id WHERE (routes.type = 'Тр' AND fs.type = 1 AND ls.type = 1) OR (NOT(routes.type = 'Тр') AND fs.type = 0 AND ls.type = 0 )";
    }

    private String getRoutesQueryWithFilter(String str, String str2, String str3, String str4, String str5) {
        return "SELECT routes.id as " + str + ", routes.type as " + str2 + ", routes.num as " + str3 + ", fs.name as " + str4 + ", ls.name as " + str5 + " FROM ((routes INNER JOIN stations AS fs ON routes.fromstid = fs.id) INNER JOIN stations as ls ON routes.tostid = ls.id) INNER JOIN routesinlists ON (routesinlists.r_id=routes.id AND routesinlists.r_type=routes.type) WHERE routesinlists.rl_id=? AND ((routes.type = 'Тр' AND fs.type = 1 AND ls.type = 1) OR (NOT(routes.type = 'Тр') AND fs.type = 0 AND ls.type = 0 ))";
    }

    private NewStop getStopByIdAndRouteType(int i, int i2) {
        if (i2 == 8) {
            return getStation(i, 1);
        }
        return getStation(i, 0);
    }

    public NewStop getStation(int i, int i2) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM stations WHERE id=? AND type=?", new String[]{i + "", i2 + ""});
        rawQuery.moveToFirst();
        NewStop cursorToNewStop = cursorToNewStop(rawQuery);
        rawQuery.close();
        return cursorToNewStop;
    }

    public FavoriteStop getFavoriteStation(StopId stopId) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT stations.id, stations.type, stations.name, descr, lat, lng, filter_id, new_name, new_description FROM favstations INNER JOIN stations ON id=st_id AND type=st_type WHERE id=? AND type=?", new String[]{stopId.getId() + "", stopId.getIntType() + ""});
        rawQuery.moveToFirst();
        NewStop cursorToNewStop = cursorToNewStop(rawQuery);
        String string = !rawQuery.isNull(rawQuery.getColumnIndex("new_name")) ? rawQuery.getString(rawQuery.getColumnIndex("new_name")) : null;
        String string2 = !rawQuery.isNull(rawQuery.getColumnIndex("new_description")) ? rawQuery.getString(rawQuery.getColumnIndex("new_description")) : null;
        RoutesList routesList = rawQuery.isNull(rawQuery.getColumnIndex("filter_id")) ? null : getRoutesList(rawQuery.getLong(rawQuery.getColumnIndex("filter_id")));
        rawQuery.close();
        return new FavoriteStop(cursorToNewStop, routesList, string, string2);
    }

    public NewRoute getRoute(int i, String str) {
        NewRoute emptyRoute = null;
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routes WHERE id=? AND type=?", new String[]{i + "", str});
        if (rawQuery.moveToFirst()) {
            emptyRoute = cursorToNewRoute(rawQuery);
        }
        rawQuery.close();
        if (emptyRoute != null) {
            return emptyRoute;
        }
        // Если сервер вернёт обозначение типа иначе, чем в сохранённом
        // списке маршрутов (например, «Тр» вместо «Т»), точный запрос по паре
        // id и type не найдёт существующий маршрут, и прогноз покажет
        // «Неизвестный». Ищем по одному id и сверяем смысл типа.
        rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routes WHERE id=?", new String[]{i + ""});
        RouteId routeId = new RouteId(i, str);
        NewRoute only = null;
        int count = 0;
        while (rawQuery.moveToNext()) {
            count++;
            NewRoute candidate = cursorToNewRoute(rawQuery);
            if (count == 1) {
                only = candidate;
            }
            if (candidate.getIntType() == routeId.getIntType()) {
                emptyRoute = candidate;
                break;
            }
        }
        rawQuery.close();
        if (emptyRoute == null && count == 1) {
            emptyRoute = only;
        }
        if (emptyRoute != null) {
            return emptyRoute;
        }
        Log.w(TAG, "Маршрут не найден: id=" + i + ", type=" + str);
        return NewRoute.emptyRoute(i, str);
    }

    public ArrayList<NewRoute> getAllRoutesWithNum(NewRoute newRoute) {
        return getAllRoutesWithNum(newRoute.getType(), newRoute.getNum());
    }

    public ArrayList<NewRoute> getAllRoutesWithNum(String str, String str2) {
        ArrayList<NewRoute> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routes WHERE type=? AND num=?", new String[]{str, str2});
        if (rawQuery.moveToFirst()) {
            do {
                arrayList.add(cursorToNewRoute(rawQuery));
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public NewRoute getRoute(RouteId routeId) {
        return getRoute(routeId.getId(), routeId.getStringType());
    }

    public String getCoords(RouteId routeId) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT coords FROM routes WHERE type=? AND id=?", new String[]{routeId.getStringType(), routeId.getId() + ""});
        rawQuery.moveToFirst();
        String string = rawQuery.getString(rawQuery.getColumnIndex("coords"));
        rawQuery.close();
        if (string != null || string.startsWith("[")) {
            return null;
        }
        return string;
    }

    public void insertRouteCoordinates(RouteId routeId, String str) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("coords", str);
        getWritableDatabase().update("routes", contentValues, "id=? AND type=?", new String[]{routeId.getId() + "", routeId.getStringType()});
    }

    public void changeOrderNum(FavoriteStop favoriteStop) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("order_num", Integer.valueOf(favoriteStop.getOrderNum()));
        getWritableDatabase().update("favstations", contentValues, "st_id=? AND st_type=?", new String[]{favoriteStop.getStopId().getId() + "", favoriteStop.getStopId().getType()});
    }

    public ArrayList<FavoriteStopLine> favStationContent() {
        ArrayList<FavoriteStopLine> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM favstations", null);
        if (rawQuery.moveToFirst()) {
            do {
                FavoriteStopLine favoriteStopLine = new FavoriteStopLine();
                favoriteStopLine.id = rawQuery.getInt(rawQuery.getColumnIndex("st_id"));
                favoriteStopLine.type = rawQuery.getString(rawQuery.getColumnIndex("st_type"));
                favoriteStopLine.orderNum = rawQuery.getInt(rawQuery.getColumnIndex("order_num"));
                favoriteStopLine.filter = rawQuery.getLong(rawQuery.getColumnIndex("filter_id"));
                favoriteStopLine.newName = rawQuery.isNull(rawQuery.getColumnIndex("new_name")) ? null : rawQuery.getString(rawQuery.getColumnIndex("new_name"));
                favoriteStopLine.newDescription = rawQuery.isNull(rawQuery.getColumnIndex("new_description")) ? null : rawQuery.getString(rawQuery.getColumnIndex("new_description"));
                arrayList.add(favoriteStopLine);
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public ArrayList<RoutesListLine> routesListContent() {
        ArrayList<RoutesListLine> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routeslists", null);
        if (rawQuery.moveToFirst()) {
            do {
                RoutesListLine routesListLine = new RoutesListLine();
                routesListLine.id = rawQuery.getLong(rawQuery.getColumnIndex("id"));
                routesListLine.orderNum = rawQuery.getInt(rawQuery.getColumnIndex("order_num"));
                routesListLine.name = rawQuery.getString(rawQuery.getColumnIndex("name"));
                arrayList.add(routesListLine);
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public ArrayList<RouteInRLLine> routeInRLContent() {
        ArrayList<RouteInRLLine> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM routesinlists", null);
        if (rawQuery.moveToFirst()) {
            do {
                RouteInRLLine routeInRLLine = new RouteInRLLine();
                routeInRLLine.rId = rawQuery.getInt(rawQuery.getColumnIndex("r_id"));
                routeInRLLine.rType = rawQuery.getString(rawQuery.getColumnIndex("r_type"));
                routeInRLLine.rlId = rawQuery.getLong(rawQuery.getColumnIndex("rl_id"));
                arrayList.add(routeInRLLine);
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public ArrayList<RlForFavStopLine> rlForFavsContent() {
        ArrayList<RlForFavStopLine> arrayList = new ArrayList<>();
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM listsforfavs", null);
        if (rawQuery.moveToFirst()) {
            do {
                RlForFavStopLine rlForFavStopLine = new RlForFavStopLine();
                rlForFavStopLine.rlId = rawQuery.getLong(rawQuery.getColumnIndex("rl_id"));
                rlForFavStopLine.stId = rawQuery.getInt(rawQuery.getColumnIndex("st_id"));
                rlForFavStopLine.stType = rawQuery.getString(rawQuery.getColumnIndex("st_type"));
                arrayList.add(rlForFavStopLine);
            } while (rawQuery.moveToNext());
            rawQuery.close();
            return arrayList;
        }
        rawQuery.close();
        return arrayList;
    }

    public void clearAllTables() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.delete("listsforfavs", null, null);
        writableDatabase.delete("favstations", null, null);
        writableDatabase.delete("routesinlists", null, null);
        writableDatabase.delete("routeslists", null, null);
        writableDatabase.delete("routes", null, null);
        writableDatabase.delete("stations", null, null);
        writableDatabase.close();
    }

    public void insertFavoritesStops(ArrayList<FavoriteStopLine> arrayList) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO favstations(st_id, st_type, filter_id,order_num, new_name, new_description) VALUES(?, ?, ?, ?, ?, ?)");
        writableDatabase.beginTransaction();
        Iterator<FavoriteStopLine> it = arrayList.iterator();
        while (it.hasNext()) {
            FavoriteStopLine next = it.next();
            compileStatement.bindLong(1, next.id);
            compileStatement.bindString(2, next.type);
            if (next.filter == 0) {
                compileStatement.bindNull(3);
            } else {
                compileStatement.bindLong(3, next.filter);
            }
            compileStatement.bindLong(4, next.orderNum);
            if (next.newName == null) {
                compileStatement.bindNull(5);
            } else {
                compileStatement.bindString(5, next.newName);
            }
            if (next.newDescription == null) {
                compileStatement.bindNull(6);
            } else {
                compileStatement.bindString(6, next.newDescription);
            }
            compileStatement.executeInsert();
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    public void insertRoutesLists(ArrayList<RoutesListLine> arrayList) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO routeslists(id, order_num, name) VALUES(?, ?, ?)");
        writableDatabase.beginTransaction();
        Iterator<RoutesListLine> it = arrayList.iterator();
        while (it.hasNext()) {
            RoutesListLine next = it.next();
            compileStatement.bindLong(1, next.id);
            compileStatement.bindLong(2, next.orderNum);
            compileStatement.bindString(3, next.name);
            compileStatement.executeInsert();
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    public void insertRoutesInRL(ArrayList<RouteInRLLine> arrayList) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO routesinlists(r_id, r_type, rl_id) VALUES(?, ?, ?)");
        writableDatabase.beginTransaction();
        Iterator<RouteInRLLine> it = arrayList.iterator();
        while (it.hasNext()) {
            RouteInRLLine next = it.next();
            compileStatement.bindLong(1, next.rId);
            compileStatement.bindString(2, next.rType);
            compileStatement.bindLong(3, next.rlId);
            compileStatement.executeInsert();
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
    }

    public void insertRlForFavStop(ArrayList<RlForFavStopLine> arrayList) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        SQLiteStatement compileStatement = writableDatabase.compileStatement("INSERT INTO listsforfavs(st_id, st_type, rl_id) VALUES(?, ?, ?)");
        writableDatabase.beginTransaction();
        Iterator<RlForFavStopLine> it = arrayList.iterator();
        while (it.hasNext()) {
            RlForFavStopLine next = it.next();
            compileStatement.bindLong(1, next.stId);
            compileStatement.bindString(2, next.stType);
            compileStatement.bindLong(3, next.rlId);
            compileStatement.executeInsert();
        }
        writableDatabase.setTransactionSuccessful();
        writableDatabase.endTransaction();
        writableDatabase.close();
        Log.i(TAG, "Routes lists for stops inserted");
    }

    public int cleanUpFavoriteStops() {
        return getWritableDatabase().delete("favstations", "(st_id||st_type) NOT IN (SELECT (id||type) FROM stations)", null);
    }

    public int cleanUpRoutesInLists() {
        return getWritableDatabase().delete("routesinlists", "(r_id||r_type) NOT IN (SELECT (id||type) FROM routes)", null);
    }

    public int cleanUpRlForStops() {
        return getWritableDatabase().delete("listsforfavs", "(st_id||st_type) NOT IN (SELECT (id||type) FROM stations)", null);
    }

    public void renameFavoriteStation(FavoriteStop favoriteStop) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("new_name", favoriteStop.getNewName());
        contentValues.put("new_description", favoriteStop.getNewDescription());
        boolean equals = favoriteStop.getStopId().getType().equals("Тр");
        getWritableDatabase().update("favstations", contentValues, "st_id=? AND st_type=?", new String[]{favoriteStop.getStopId().getId() + "", (equals ? 1 : 0) + ""});
    }

    private void readAndExecuteSQLScript(SQLiteDatabase sQLiteDatabase, Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            Log.d(TAG, "SQL script file name is empty");
            return;
        }
        Log.d(TAG, "Script found. Executing...");
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(context.getAssets().open(str)));
            executeSQLScript(sQLiteDatabase, bufferedReader);
        } catch (IOException e) {
            Log.e(TAG, "IOException:", e);
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException e) {
                    Log.e(TAG, "IOException:", e);
                }
            }
        }
    }

    private void executeSQLScript(SQLiteDatabase sQLiteDatabase, BufferedReader bufferedReader) throws IOException {
        StringBuilder sb = new StringBuilder();
        while (true) {
            String readLine = bufferedReader.readLine();
            if (readLine == null) {
                return;
            }
            sb.append(readLine);
            sb.append("\n");
            if (readLine.endsWith(";")) {
                sQLiteDatabase.execSQL(sb.toString());
                sb = new StringBuilder();
            }
        }
    }
}
