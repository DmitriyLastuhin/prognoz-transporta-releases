package com.noillicedert.bus_unofficial_client.trip;

import android.content.Context;
import android.location.Location;

import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.utils.HtmlHelper;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Подбор маршрута до цели: прямой вариант или вариант с одной пересадкой.
 *
 * Маршруты-кандидаты для второго плеча берутся из прогноза конечной остановки,
 * для первого — из прогноза ближайшей к пассажиру остановки. Порядок остановок
 * каждого маршрута восстанавливается по геометрии.
 */
public final class JourneyPlanner {

    private static final double DEPARTURE_MAX_METERS = 700.0d;
    private static final int MAX_JOURNEYS = 6;

    private JourneyPlanner() {
    }

    public static ArrayList<Journey> find(Context context, NewCity city,
                                          CityDatabaseHelper database, NewStop destination,
                                          ArrayList<NewRoute> destinationRoutes, Location current) {
        ArrayList<Journey> result = new ArrayList<>();
        if (context == null || city == null || database == null || destination == null
                || destinationRoutes == null || current == null) {
            return result;
        }
        double lat = current.getLatitude();
        double lon = current.getLongitude();
        try {
            ArrayList<NewStop> allStops = database.getAllStations();
            HashMap<String, NewRoute> destinationByKey = new LinkedHashMap<>();
            for (int i = 0; i < destinationRoutes.size(); i++) {
                NewRoute route = destinationRoutes.get(i);
                if (route != null) {
                    destinationByKey.put(routeKey(route), route);
                }
            }
            HashMap<String, RoutePath> destinationPaths = new HashMap<>();
            for (NewRoute route : destinationByKey.values()) {
                RoutePath path = RoutePath.load(context, city, database,
                        route.getRouteId(), destination);
                if (path != null) {
                    destinationPaths.put(routeKey(route), path);
                }
            }

            // Прямые маршруты: текущая позиция уже находится на линии и до цели
            // осталось неотрицательное число остановок.
            for (NewRoute route : destinationByKey.values()) {
                RoutePath path = destinationPaths.get(routeKey(route));
                if (path == null) {
                    continue;
                }
                int remaining = path.remainingStops(lat, lon);
                if (remaining >= 0) {
                    result.add(new Journey(destination, route, path, null, null,
                            null, null, remaining));
                }
            }
            if (!result.isEmpty()) {
                Collections.sort(result, new Comparator<Journey>() {
                    @Override
                    public int compare(Journey first, Journey second) {
                        return Integer.compare(first.totalStops, second.totalStops);
                    }
                });
                return result;
            }

            NewStop departure = nearestStop(allStops, lat, lon);
            if (departure == null) {
                return result;
            }
            ArrayList<NewRoute> departureRoutes = departureRoutes(context, city, database, departure);
            HashMap<String, RoutePath> departurePaths = new HashMap<>();
            for (int i = 0; i < departureRoutes.size(); i++) {
                NewRoute route = departureRoutes.get(i);
                RoutePath path = RoutePath.loadAny(context, city, database, route.getRouteId());
                if (path != null && path.nearestStopIndex(lat, lon) >= 0) {
                    departurePaths.put(routeKey(route), path);
                }
            }

            ArrayList<Journey> transfers = new ArrayList<>();
            HashMap<String, Journey> unique = new HashMap<>();
            for (NewRoute firstRoute : departureRoutes) {
                RoutePath firstPath = departurePaths.get(routeKey(firstRoute));
                if (firstPath == null) {
                    continue;
                }
                int currentIndex = firstPath.nearestStopIndex(lat, lon);
                if (currentIndex < 0) {
                    continue;
                }
                for (NewRoute secondRoute : destinationByKey.values()) {
                    RoutePath secondPath = destinationPaths.get(routeKey(secondRoute));
                    if (secondPath == null || routeKey(firstRoute).equals(routeKey(secondRoute))) {
                        continue;
                    }
                    for (int secondIndex = 0; secondIndex < secondPath.stops.size(); secondIndex++) {
                        if (secondIndex >= secondPath.destinationIndex) {
                            break;
                        }
                        TripStop transfer = secondPath.stops.get(secondIndex);
                        if (transfer.key.equals(secondPath.destinationKey)) {
                            continue;
                        }
                        int firstIndex = firstPath.stopIndex(transfer.key);
                        if (firstIndex <= currentIndex) {
                            continue;
                        }
                        RoutePath firstWithTransfer = firstPath.withDestination(transfer.key);
                        if (firstWithTransfer == null) {
                            continue;
                        }
                        int total = (firstIndex - currentIndex)
                                + (secondPath.destinationIndex - secondIndex);
                        String uniqueKey = routeKey(firstRoute) + "|" + routeKey(secondRoute)
                                + "|" + transfer.key;
                        if (unique.containsKey(uniqueKey)) {
                            continue;
                        }
                        Journey journey = new Journey(destination, firstRoute, firstWithTransfer,
                                secondRoute, secondPath, transfer.key, transfer.name, total);
                        unique.put(uniqueKey, journey);
                        transfers.add(journey);
                    }
                }
            }
            Collections.sort(transfers, new Comparator<Journey>() {
                @Override
                public int compare(Journey first, Journey second) {
                    return Integer.compare(first.totalStops, second.totalStops);
                }
            });
            for (int i = 0; i < transfers.size() && i < MAX_JOURNEYS; i++) {
                result.add(transfers.get(i));
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static NewStop nearestStop(ArrayList<NewStop> stops, double lat, double lon) {
        NewStop result = null;
        double nearest = DEPARTURE_MAX_METERS;
        for (int i = 0; i < stops.size(); i++) {
            NewStop stop = stops.get(i);
            if (stop == null) {
                continue;
            }
            double distance = distanceMeters(lat, lon,
                    stop.getCoord().getLatitudeE6() / 1000000.0d,
                    stop.getCoord().getLongitudeE6() / 1000000.0d);
            if (distance <= nearest) {
                nearest = distance;
                result = stop;
            }
        }
        return result;
    }

    private static ArrayList<NewRoute> departureRoutes(Context context, NewCity city,
                                                       CityDatabaseHelper database,
                                                       NewStop departure) {
        ArrayList<NewRoute> result = new ArrayList<>();
        try {
            String response = HtmlHelper.getResponse(
                    new URL(city.getStationForecastUrl(departure.getStopId())));
            if (response == null || response.trim().length() == 0) {
                return result;
            }
            JSONArray array = new JSONArray(response);
            LinkedHashMap<String, NewRoute> routes = new LinkedHashMap<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                int routeId = item.optInt("rid", -1);
                String routeType = item.optString("rtype", "");
                if (routeId < 0 || routeType.length() == 0) {
                    continue;
                }
                NewRoute route = database.getRoute(routeId, routeType);
                if (route == null || "Неизвестный".equals(route.getNum())) {
                    continue;
                }
                String key = routeKey(route);
                if (!routes.containsKey(key)) {
                    routes.put(key, route);
                }
            }
            result.addAll(routes.values());
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static String routeKey(NewRoute route) {
        return route.getType() + "|" + route.getId();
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
}
