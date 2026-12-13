package com.noillicedert.bus_unofficial_client.entities;

import java.util.Calendar;
import java.util.Date;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class TransportMarkerInfo {
    private int color;
    private int directionAngle;
    private String gosNum;
    private Date lastTime;
    private GeoPoint position;
    private NewRoute route;
    private String vehId;

    public TransportMarkerInfo(String str, GeoPoint geoPoint, int i, NewRoute newRoute, int i2, String str2, Date date) {
        this.gosNum = str;
        this.position = geoPoint;
        this.directionAngle = i;
        this.route = newRoute;
        this.color = i2;
        this.vehId = str2;
        this.lastTime = date;
    }

    public String getGosNum() {
        return this.gosNum;
    }

    public GeoPoint getPosition() {
        return this.position;
    }

    public int getDirectionAngle() {
        return this.directionAngle;
    }

    public NewRoute getRoute() {
        return this.route;
    }

    public String getVehId() {
        return this.vehId;
    }

    public static long currentTime() {
        Calendar calendar = Calendar.getInstance();
        return calendar.getTimeInMillis() - (calendar.get(15) + calendar.get(16));
    }

    public boolean isExpired(long j) {
        return j - this.lastTime.getTime() > 360000;
    }

    public int minutesLast() {
        return (int) ((currentTime() - this.lastTime.getTime()) / 60000);
    }
}
