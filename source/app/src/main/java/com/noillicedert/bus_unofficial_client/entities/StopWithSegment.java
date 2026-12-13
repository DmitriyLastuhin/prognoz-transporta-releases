package com.noillicedert.bus_unofficial_client.entities;

import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class StopWithSegment {
    private GeoPoint begin;
    private double distance;
    private GeoPoint end;
    private NewStop stop;

    public StopWithSegment(NewStop newStop, GeoPoint geoPoint, GeoPoint geoPoint2, double d) {
        this.stop = newStop;
        this.begin = geoPoint;
        this.end = geoPoint2;
        this.distance = d;
    }

    public NewStop getStop() {
        return this.stop;
    }

    public boolean isLeft() {
        return ((this.end.getLongitude() - this.begin.getLongitude()) * (this.stop.getCoord().getLatitude() - this.begin.getLatitude())) - ((this.end.getLatitude() - this.begin.getLatitude()) * (this.stop.getCoord().getLongitude() - this.begin.getLongitude())) <= 1.0E-9d;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        StopWithSegment stopWithSegment = (StopWithSegment) obj;
        return this.stop != null ? this.stop.equals(stopWithSegment.stop) : stopWithSegment.stop == null;
    }

    public boolean isWorseThan(StopWithSegment stopWithSegment) {
        return this.distance > stopWithSegment.distance;
    }

    public int hashCode() {
        if (this.stop != null) {
            return this.stop.hashCode();
        }
        return 0;
    }
}
