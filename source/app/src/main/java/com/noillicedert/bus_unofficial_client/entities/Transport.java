package com.noillicedert.bus_unofficial_client.entities;

import android.content.Context;
import com.noillicedert.bus_unofficial_client.R;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class Transport {
    public int color;
    public int dir;
    public String gosNum;
    /** Идентификатор машины из API (vehid) — стабильный ключ для объявлений. */
    public String vehicleId;
    /** Направление/куда следует машина (поле where из API), если пришло. */
    public String direction;
    /** Последняя пройденная остановка (поле lastst из API), как её прислал сервер. */
    public String lastStop;
    private double lat;
    private double lon;
    public String min;
    public NewRoute route;
    public String stop;
    public int time;
    public int wamArrAt;

    public String wamText(Context context) {
        if (this.time < 0) {
            return "";
        }
        int currentTimeMillis = this.wamArrAt - ((int) (System.currentTimeMillis() / 1000));
        return currentTimeMillis > 30 ? context.getString(R.string.arrive_item_title, String.valueOf((currentTimeMillis + 59) / 60)) : "подъезжает";
    }

    public Transport(int i, NewRoute newRoute, String str, String str2, int i2) {
        this.min = "";
        this.gosNum = "";
        this.vehicleId = str == null ? "" : str;
        this.direction = "";
        this.lastStop = str2 == null ? "" : str2.trim();
        this.time = -1;
        this.wamArrAt = 0;
        if (i >= 0) {
            this.wamArrAt = (int) ((System.currentTimeMillis() / 1000) + i);
            int i3 = i <= 30 ? 0 : (i + 59) / 60;
            this.time = i3;
            this.min = String.valueOf(i3);
        }
        this.route = newRoute;
        this.stop = str2;
        this.color = i2;
    }

    public Transport(NewRoute newRoute, int i, int i2, String str) {
        this.min = "";
        this.gosNum = "";
        this.vehicleId = "";
        this.direction = "";
        this.lastStop = "";
        this.time = -1;
        this.gosNum = str;
        this.route = newRoute;
        addCoords(i, i2);
    }

    public int getTime() {
        return this.time;
    }

    public void addGosNum(String str) {
        this.gosNum = str;
    }

    public void addCoords(int i, int i2) {
        double d = i;
        Double.isNaN(d);
        this.lon = d / 1000000.0d;
        double d2 = i2;
        Double.isNaN(d2);
        this.lat = d2 / 1000000.0d;
    }

    public GeoPoint getCoords() {
        return new GeoPoint(this.lat, this.lon);
    }

    public boolean isFut() {
        return this.time != -1;
    }

    public String getUniqStr() {
        return this.route.getType() + this.route.id.getId();
    }

    public void addDirection(String str) {
        this.direction = str == null ? "" : str.trim();
    }

    /** Ключ конкретной машины: по нему не повторяем объявление. */
    public String getVehicleKey() {
        String id = this.vehicleId == null ? "" : this.vehicleId.trim();
        if (id.length() > 0) {
            return id;
        }
        String board = this.gosNum == null ? "" : this.gosNum.trim();
        return getUniqStr() + ":" + board + ":" + this.wamArrAt;
    }

    /** Бортовой/государственный номер для озвучки (может быть пустым). */
    public String getBoardNumber() {
        return this.gosNum == null ? "" : this.gosNum.trim();
    }

    public String toString() {
        return this.stop.equals("") ? String.format("%s ", this.gosNum) : String.format(" %s    %s  \n %s", this.min, this.gosNum, this.stop);
    }

    public void addDirectory(int i) {
        this.dir = i;
    }
}
