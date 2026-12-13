package com.noillicedert.bus_unofficial_client.utils.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.utils.PreferenceStorage;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class GlobalDatabaseHelper extends SQLiteOpenHelper {
    private static String cityIdCache;

    public GlobalDatabaseHelper(Context context) {
        super(context, "global_db", (SQLiteDatabase.CursorFactory) null, 1);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE cities(id TEXT PRIMARY KEY, name TEXT, url TEXT, lat INTEGER, lng INTEGER, mobile INTEGER, info TEXT, last_update TEXT)");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS cities");
        onCreate(sQLiteDatabase);
    }

    public ArrayList<NewCity> getAllCities() {
        ArrayList<NewCity> result = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery("SELECT id FROM cities", null);
        ArrayList<String> ids = new ArrayList<>();
        while (cursor.moveToNext()) {
            ids.add(cursor.getString(0));
        }
        cursor.close();
        for (int i = 0; i < ids.size(); i++) {
            NewCity city = getCityInfo(ids.get(i));
            if (city != null) {
                result.add(city);
            }
        }
        return result;
    }

    public NewCity getCityInfo(String str) {
        boolean z = true;
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM cities WHERE id=?", new String[]{str});
        NewCity newCity = null;
        try {
            if (rawQuery.getCount() > 0) {
                rawQuery.moveToFirst();
                NewCity newCity2 = new NewCity(rawQuery.getString(rawQuery.getColumnIndex("id")), rawQuery.getString(rawQuery.getColumnIndex("name")), "", rawQuery.getInt(rawQuery.getColumnIndex("lat")), rawQuery.getInt(rawQuery.getColumnIndex("lng")));
                if (rawQuery.getColumnIndex("mobile") != 1) {
                    z = false;
                }
                newCity2.setHasMobile(z);
                newCity2.setUrl(rawQuery.getString(rawQuery.getColumnIndex("url")), rawQuery.getString(rawQuery.getColumnIndex("info")).contains("secure"));
                newCity = newCity2;
            }
            if (rawQuery != null) {
                rawQuery.close();
            }
            return newCity;
        } catch (Throwable th) {
            try {
                throw th;
            } catch (Throwable th2) {
                if (rawQuery != null) {
                    if (th != null) {
                        try {
                            rawQuery.close();
                        } catch (Throwable unused) {
                        }
                    } else {
                        rawQuery.close();
                    }
                }
                throw th2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public long insertCity(NewCity newCity) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", newCity.getId());
        contentValues.put("name", newCity.getName());
        contentValues.put("lat", Integer.valueOf(newCity.getLat()));
        contentValues.put("lng", Integer.valueOf(newCity.getLng()));
        contentValues.put("info", newCity.securedString());
        contentValues.put("mobile", Integer.valueOf(newCity.isHasMobile() ? 1 : 0));
        contentValues.put("url", newCity.getUrl());
        contentValues.put("last_update", getDateTime());
        return getWritableDatabase().insert("cities", null, contentValues);
    }

    private String getDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    public static String getCurrentCityId(Context context) {
        if (cityIdCache == null) {
            cityIdCache = PreferenceStorage.getCurrentCity(context);
        }
        return cityIdCache;
    }

    public static void setCurrentCityId(Context context, String str) {
        PreferenceStorage.setCurrentCity(context, str);
        cityIdCache = str;
    }

    public GeoPoint getCityCenter(String str) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT lat, lng FROM cities WHERE id=?", new String[]{str});
        GeoPoint geoPoint = rawQuery.moveToFirst() ? new GeoPoint(rawQuery.getInt(0), rawQuery.getInt(1)) : null;
        rawQuery.close();
        return geoPoint;
    }

    public boolean isCityExist(String str) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM cities WHERE name=?", new String[]{str});
        boolean moveToFirst = rawQuery.moveToFirst();
        rawQuery.close();
        return moveToFirst;
    }

    public boolean isCityInDB(String str) {
        if (str == null) {
            return false;
        }
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT * FROM cities WHERE id=?", new String[]{str});
        boolean moveToFirst = rawQuery.moveToFirst();
        rawQuery.close();
        return moveToFirst;
    }

    public String getCityIdByName(String str) {
        Cursor rawQuery = getReadableDatabase().rawQuery("SELECT id FROM cities WHERE name=?", new String[]{str});
        String string = rawQuery.moveToFirst() ? rawQuery.getString(rawQuery.getColumnIndex("id")) : null;
        rawQuery.close();
        return string;
    }

    public void updateUrl(String str, String str2, boolean z) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("url", str2);
        contentValues.put("info", z ? "secure" : "");
        getWritableDatabase().update("cities", contentValues, "id=?", new String[]{str});
    }

    public void deleteCity(String cityId) {
        if (cityId == null) {
            return;
        }
        getWritableDatabase().delete("cities", "id=?", new String[]{cityId});
    }
}
