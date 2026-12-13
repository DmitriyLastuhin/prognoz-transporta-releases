package com.noillicedert.bus_unofficial_client.utils;

import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class DistanceCalculator {
    static double sqr(double d) {
        return d * d;
    }

    public static double pointToSegment(GeoPoint geoPoint, GeoPoint geoPoint2, GeoPoint geoPoint3) {
        DoublePoint projection = projection(new DoublePoint(geoPoint), new DoublePoint(geoPoint2), new DoublePoint(geoPoint3));
        return geoPoint.distanceToAsDouble(new GeoPoint(projection.y, projection.x));
    }

    static double dist2(DoublePoint doublePoint, DoublePoint doublePoint2) {
        return sqr(doublePoint.x - doublePoint2.x) + sqr(doublePoint.y - doublePoint2.y);
    }

    static DoublePoint projection(DoublePoint doublePoint, DoublePoint doublePoint2, DoublePoint doublePoint3) {
        double dist2 = dist2(doublePoint2, doublePoint3);
        if (dist2 == 0.0d) {
            return doublePoint2;
        }
        double d = (((doublePoint.x - doublePoint2.x) * (doublePoint3.x - doublePoint2.x)) + ((doublePoint.y - doublePoint2.y) * (doublePoint3.y - doublePoint2.y))) / dist2;
        return d < 0.0d ? doublePoint2 : d > 1.0d ? doublePoint3 : new DoublePoint(doublePoint2.x + ((doublePoint3.x - doublePoint2.x) * d), doublePoint2.y + (d * (doublePoint3.y - doublePoint2.y)));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static class DoublePoint {
        public double x;
        public double y;

        public DoublePoint(GeoPoint geoPoint) {
            this.x = geoPoint.getLongitude();
            this.y = geoPoint.getLatitude();
        }

        public DoublePoint(double d, double d2) {
            this.x = d;
            this.y = d2;
        }
    }
}
