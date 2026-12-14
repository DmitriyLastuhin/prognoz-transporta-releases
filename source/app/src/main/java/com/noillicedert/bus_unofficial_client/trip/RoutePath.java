package com.noillicedert.bus_unofficial_client.trip;

import android.content.Context;

import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

/**
 * Порядок остановок выбранного маршрута.
 *
 * В локальной базе хранятся только начальная и конечная остановки маршрута,
 * поэтому полный порядок восстанавливается по геометрии линии маршрута:
 * каждая остановка города проецируется на ломаную маршрута и остаётся та,
 * которая расположена достаточно близко к линии. Это позволяет считать
 * оставшиеся остановки и не выдавать приблизительный счёт за точный.
 */
public final class RoutePath {

    /** Допустимое расстояние от остановки до линии маршрута. */
    private static final double MAX_STOP_DISTANCE_METERS = 120.0d;
    /** Остановки с одинаковым названием ближе этого расстояния считаются одной. */
    private static final double DEDUPE_DISTANCE_METERS = 150.0d;

    public final ArrayList<TripStop> stops;
    public final String destinationKey;
    public final int destinationIndex;

    public RoutePath(ArrayList<TripStop> stops, String destinationKey, int destinationIndex) {
        this.stops = stops;
        this.destinationKey = destinationKey;
        this.destinationIndex = destinationIndex;
    }

    /** Загружает порядок остановок маршрута без привязки к конечной цели. */
    public static RoutePath loadAny(Context context, NewCity city, CityDatabaseHelper database,
                                    RouteId routeId) {
        return load(context, city, database, routeId, null);
    }

    public RoutePath withDestination(String key) {
        int index = stopIndex(key);
        if (index < 0) {
            return null;
        }
        return new RoutePath(stops, key, index);
    }

    public int stopIndex(String key) {
        if (stops == null || key == null) {
            return -1;
        }
        for (int i = 0; i < stops.size(); i++) {
            if (key.equals(stops.get(i).key)) {
                return i;
            }
        }
        return -1;
    }

    public int nearestStopIndex(double lat, double lon) {
        if (stops == null || stops.isEmpty()) {
            return -1;
        }
        int result = -1;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < stops.size(); i++) {
            TripStop stop = stops.get(i);
            double distance = distanceMeters(lat, lon, stop.lat, stop.lon);
            if (distance < nearest) {
                nearest = distance;
                result = i;
            }
        }
        return nearest <= 250.0d ? result : -1;
    }

    /**
     * Сколько остановок осталось от текущей позиции до цели.
     * Возвращает -1, если пассажир не рядом с линией маршрута или цель
     * уже позади по направлению движения.
     */
    public int remainingStops(double lat, double lon) {
        if (stops == null || stops.isEmpty() || destinationIndex < 0) {
            return -1;
        }
        int currentIndex = -1;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < stops.size(); i++) {
            TripStop stop = stops.get(i);
            double distance = distanceMeters(lat, lon, stop.lat, stop.lon);
            if (distance < nearest) {
                nearest = distance;
                currentIndex = i;
            }
        }
        if (currentIndex < 0 || nearest > 250.0d || currentIndex > destinationIndex) {
            return -1;
        }
        return destinationIndex - currentIndex;
    }

    public static RoutePath load(Context context, NewCity city, CityDatabaseHelper database,
                                 RouteId routeId, NewStop destination) {
        if (context == null || city == null || database == null || routeId == null) {
            return null;
        }
        try {
            String url = city.getRouteNodesUrl(routeId);
            if (url.startsWith("http://")) {
                url = "https://" + url.substring("http://".length());
            }
            String response = HtmlHelper.getResponse(new URL(url));
            if (response == null || response.trim().length() == 0) {
                return null;
            }
            JSONArray nodes = new JSONArray(response);
            if (nodes.length() < 2) {
                return null;
            }
            double[] lats = new double[nodes.length()];
            double[] lons = new double[nodes.length()];
            for (int i = 0; i < nodes.length(); i++) {
                JSONObject node = nodes.getJSONObject(i);
                lats[i] = node.getInt("lat") / 1000000.0d;
                lons[i] = node.getInt("lng") / 1000000.0d;
            }

            ArrayList<NewStop> allStops = database.getAllStations();
            HashMap<String, Candidate> candidates = new HashMap<>();
            for (int i = 0; i < allStops.size(); i++) {
                NewStop stop = allStops.get(i);
                if (stop == null || stop.getName() == null || stop.getName().trim().length() == 0) {
                    continue;
                }
                double lat = stop.getCoord().getLatitudeE6() / 1000000.0d;
                double lon = stop.getCoord().getLongitudeE6() / 1000000.0d;
                Projection projection = project(lats, lons, lat, lon);
                if (projection.distanceMeters > MAX_STOP_DISTANCE_METERS) {
                    continue;
                }
                String key = stop.getStopId().getType() + ":" + stop.getStopId().getId();
                Candidate existing = candidates.get(key);
                if (existing == null || projection.distanceMeters < existing.distanceMeters) {
                    candidates.put(key, new Candidate(stop, key, projection.alongMeters,
                            projection.distanceMeters));
                }
            }
            if (candidates.isEmpty()) {
                return null;
            }

            ArrayList<Candidate> list = new ArrayList<>(candidates.values());
            Collections.sort(list, new Comparator<Candidate>() {
                @Override
                public int compare(Candidate first, Candidate second) {
                    return Double.compare(first.alongMeters, second.alongMeters);
                }
            });

            ArrayList<TripStop> ordered = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                Candidate candidate = list.get(i);
                if (candidate.stop.getName() == null
                        || candidate.stop.getName().trim().length() == 0) {
                    continue;
                }
                boolean duplicate = false;
                for (int j = ordered.size() - 1; j >= 0; j--) {
                    TripStop previous = ordered.get(j);
                    double distance = distanceMeters(previous.lat, previous.lon,
                            candidate.stop.getCoord().getLatitudeE6() / 1000000.0d,
                            candidate.stop.getCoord().getLongitudeE6() / 1000000.0d);
                    if (distance > DEDUPE_DISTANCE_METERS * 3.0d) {
                        break;
                    }
                    if (previous.name.equalsIgnoreCase(candidate.stop.getName().trim())) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    ordered.add(new TripStop(candidate.key, candidate.stop.getName(),
                            candidate.stop.getCoord().getLatitudeE6() / 1000000.0d,
                            candidate.stop.getCoord().getLongitudeE6() / 1000000.0d));
                }
            }

            String destinationKey = null;
            int destinationIndex = -1;
            if (destination != null) {
                destinationKey = destination.getStopId().getType() + ":"
                        + destination.getStopId().getId();
                for (int i = 0; i < ordered.size(); i++) {
                    if (destinationKey.equals(ordered.get(i).key)) {
                        destinationIndex = i;
                        break;
                    }
                }
                if (destinationIndex < 0) {
                    // Остановка могла быть отброшена как дубль платформы на другой
                    // стороне улицы. Ищем ближайшую остановку с тем же названием.
                    double destinationLat = destination.getCoord().getLatitudeE6() / 1000000.0d;
                    double destinationLon = destination.getCoord().getLongitudeE6() / 1000000.0d;
                    double best = Double.MAX_VALUE;
                    for (int i = 0; i < ordered.size(); i++) {
                        TripStop stop = ordered.get(i);
                        if (!stop.name.equalsIgnoreCase(destination.getName().trim())) {
                            continue;
                        }
                        double distance = distanceMeters(destinationLat, destinationLon,
                                stop.lat, stop.lon);
                        if (distance < best) {
                            best = distance;
                            destinationIndex = i;
                            destinationKey = stop.key;
                        }
                    }
                }
                if (destinationIndex < 0) {
                    return null;
                }
            }
            return new RoutePath(ordered, destinationKey, destinationIndex);
        } catch (Throwable error) {
            return null;
        }
    }

    private static Projection project(double[] lats, double[] lons, double lat, double lon) {
        // Для города достаточно локальной равнопромежуточной проекции:
        // ошибка на нескольких километрах не влияет на выбор ближайшей точки.
        double baseLat = Math.toRadians(lats[0]);
        double metersPerLat = 111320.0d;
        double metersPerLon = 111320.0d * Math.cos(baseLat);
        double x = (lon - lons[0]) * metersPerLon;
        double y = (lat - lats[0]) * metersPerLat;
        double bestDistance = Double.MAX_VALUE;
        double bestAlong = 0.0d;
        double along = 0.0d;
        for (int i = 0; i < lats.length - 1; i++) {
            double x1 = (lons[i] - lons[0]) * metersPerLon;
            double y1 = (lats[i] - lats[0]) * metersPerLat;
            double x2 = (lons[i + 1] - lons[0]) * metersPerLon;
            double y2 = (lats[i + 1] - lats[0]) * metersPerLat;
            double dx = x2 - x1;
            double dy = y2 - y1;
            double lengthSquared = dx * dx + dy * dy;
            double segmentLength = Math.sqrt(lengthSquared);
            double t = lengthSquared <= 0.0d ? 0.0d
                    : ((x - x1) * dx + (y - y1) * dy) / lengthSquared;
            if (t < 0.0d) {
                t = 0.0d;
            } else if (t > 1.0d) {
                t = 1.0d;
            }
            double px = x1 + t * dx;
            double py = y1 + t * dy;
            double distance = Math.hypot(x - px, y - py);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestAlong = along + segmentLength * t;
            }
            along += segmentLength;
        }
        return new Projection(bestDistance, bestAlong);
    }

    private static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371000.0d;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0d) * Math.sin(dLat / 2.0d)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0d) * Math.sin(dLon / 2.0d);
        return earthRadius * 2.0d * Math.atan2(Math.sqrt(a), Math.sqrt(1.0d - a));
    }

    private static final class Candidate {
        final NewStop stop;
        final String key;
        final double alongMeters;
        final double distanceMeters;

        Candidate(NewStop stop, String key, double alongMeters, double distanceMeters) {
            this.stop = stop;
            this.key = key;
            this.alongMeters = alongMeters;
            this.distanceMeters = distanceMeters;
        }
    }

    private static final class Projection {
        final double distanceMeters;
        final double alongMeters;

        Projection(double distanceMeters, double alongMeters) {
            this.distanceMeters = distanceMeters;
            this.alongMeters = alongMeters;
        }
    }
}
