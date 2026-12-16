package com.noillicedert.bus_unofficial_client;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.util.GeoPoint;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Границы городов из OpenStreetMap.
 *
 * Нужны для спорных остановок на стыке городов: одна и та же остановка
 * может встречаться в базах обоих городов, а по координатам относится
 * только к одному. Данные © OpenStreetMap contributors (ODbL).
 */
public final class CityBounds {

    private static Map<String, List<double[][][]>> boundaries;

    private CityBounds() {
    }

    /**
     * @return имя города, к которому относится точка, или null, если
     * границы нет и определить нельзя.
     */
    public static String cityForPoint(Context context, String firstName, String secondName,
                                      GeoPoint point, GeoPoint firstCenter, GeoPoint secondCenter) {
        if (point == null) {
            return null;
        }
        if (secondName == null || secondName.length() == 0) {
            return firstName;
        }
        boolean first = contains(context, firstName, point);
        boolean second = contains(context, secondName, point);
        if (first && !second) {
            return firstName;
        }
        if (second && !first) {
            return secondName;
        }
        if (first && second) {
            return nearerCenter(point, firstName, secondName, firstCenter, secondCenter);
        }
        double firstDistance = boundaryDistance(context, firstName, point);
        double secondDistance = boundaryDistance(context, secondName, point);
        if (firstDistance < secondDistance) {
            return firstName;
        }
        if (secondDistance < firstDistance) {
            return secondName;
        }
        return nearerCenter(point, firstName, secondName, firstCenter, secondCenter);
    }

    public static boolean hasBoundary(Context context, String cityName) {
        return cityName != null && load(context).containsKey(cityName);
    }

    /** Лежит ли точка внутри границы города. */
    public static boolean isPointInCity(Context context, String cityName, GeoPoint point) {
        return point != null && contains(context, cityName, point);
    }

    private static String nearerCenter(GeoPoint point, String firstName, String secondName,
                                       GeoPoint firstCenter, GeoPoint secondCenter) {
        if (firstCenter == null) {
            return secondName;
        }
        if (secondCenter == null) {
            return firstName;
        }
        float[] result = new float[1];
        android.location.Location.distanceBetween(point.getLatitude(), point.getLongitude(),
                firstCenter.getLatitude(), firstCenter.getLongitude(), result);
        float first = result[0];
        android.location.Location.distanceBetween(point.getLatitude(), point.getLongitude(),
                secondCenter.getLatitude(), secondCenter.getLongitude(), result);
        return first <= result[0] ? firstName : secondName;
    }

    private static synchronized boolean contains(Context context, String cityName, GeoPoint point) {
        List<double[][][]> polygons = load(context).get(cityName);
        if (polygons == null) {
            return false;
        }
        double lat = point.getLatitude();
        double lng = point.getLongitude();
        for (int p = 0; p < polygons.size(); p++) {
            double[][][] polygon = polygons.get(p);
            if (polygon.length == 0 || !insideRing(polygon[0], lat, lng)) {
                continue;
            }
            boolean inHole = false;
            for (int r = 1; r < polygon.length; r++) {
                if (insideRing(polygon[r], lat, lng)) {
                    inHole = true;
                    break;
                }
            }
            if (!inHole) {
                return true;
            }
        }
        return false;
    }

    private static synchronized double boundaryDistance(Context context, String cityName, GeoPoint point) {
        List<double[][][]> polygons = load(context).get(cityName);
        if (polygons == null) {
            return Double.MAX_VALUE;
        }
        double best = Double.MAX_VALUE;
        double lat = point.getLatitude();
        double lng = point.getLongitude();
        double latScale = 111320.0d;
        double lngScale = 111320.0d * Math.cos(Math.toRadians(lat));
        for (int p = 0; p < polygons.size(); p++) {
            for (int r = 0; r < polygons.get(p).length; r++) {
                double[][] ring = polygons.get(p)[r];
                for (int i = 0; i < ring.length; i++) {
                    double[] a = ring[i];
                    double[] b = ring[(i + 1) % ring.length];
                    double distance = segmentDistanceMeters(lat, lng, a, b, latScale, lngScale);
                    if (distance < best) {
                        best = distance;
                    }
                }
            }
        }
        return best;
    }

    private static double segmentDistanceMeters(double lat, double lng, double[] a, double[] b,
                                                double latScale, double lngScale) {
        double ax = (a[1] - lng) * lngScale;
        double ay = (a[0] - lat) * latScale;
        double bx = (b[1] - lng) * lngScale;
        double by = (b[0] - lat) * latScale;
        double dx = bx - ax;
        double dy = by - ay;
        if (dx == 0.0d && dy == 0.0d) {
            return Math.sqrt(ax * ax + ay * ay);
        }
        double t = -(ax * dx + ay * dy) / (dx * dx + dy * dy);
        t = Math.max(0.0d, Math.min(1.0d, t));
        double x = ax + t * dx;
        double y = ay + t * dy;
        return Math.sqrt(x * x + y * y);
    }

    private static boolean insideRing(double[][] ring, double lat, double lng) {
        boolean inside = false;
        for (int i = 0, j = ring.length - 1; i < ring.length; j = i++) {
            double yi = ring[i][0];
            double xi = ring[i][1];
            double yj = ring[j][0];
            double xj = ring[j][1];
            if (((yi > lat) != (yj > lat))
                    && (lng < (xj - xi) * (lat - yi) / (yj - yi) + xi)) {
                inside = !inside;
            }
        }
        return inside;
    }

    private static synchronized Map<String, List<double[][][]>> load(Context context) {
        if (boundaries != null) {
            return boundaries;
        }
        Map<String, List<double[][][]>> result = new HashMap<>();
        try {
            InputStream input = context.getResources().openRawResource(R.raw.city_bounds);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            input.close();
            JSONObject root = new JSONObject(output.toString("UTF-8"));
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String city = keys.next();
                JSONArray polygonsJson = root.getJSONArray(city);
                List<double[][][]> polygons = new ArrayList<>();
                for (int p = 0; p < polygonsJson.length(); p++) {
                    JSONArray ringsJson = polygonsJson.getJSONArray(p);
                    double[][][] rings = new double[ringsJson.length()][][];
                    for (int r = 0; r < ringsJson.length(); r++) {
                        JSONArray pointsJson = ringsJson.getJSONArray(r);
                        double[][] points = new double[pointsJson.length()][2];
                        for (int i = 0; i < pointsJson.length(); i++) {
                            JSONArray pair = pointsJson.getJSONArray(i);
                            points[i][0] = pair.getDouble(0);
                            points[i][1] = pair.getDouble(1);
                        }
                        rings[r] = points;
                    }
                    polygons.add(rings);
                }
                result.put(city, polygons);
            }
        } catch (Throwable ignored) {
        }
        boundaries = result;
        return boundaries;
    }
}
