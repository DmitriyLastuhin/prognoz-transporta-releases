package com.noillicedert.bus_unofficial_client.utils;

import android.util.Log;
import android.view.View;

import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.recycler.WamForecastA11y;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;

/**
 * Объявляет машины, которые подъезжают к остановке.
 *
 * Раньше объявление было одно на маршрут («Подъезжает: троллейбус 5»), и если
 * к остановке шли две машины одного маршрута, вторая терялась. Теперь
 * объявляется каждая машина отдельно:
 *
 * «Подъезжает: троллейбус 5, борт 1234, направление Иваново — первый;
 *  троллейбус 5, борт 5678 — следующий.»
 *
 * Машины сравниваются по vehid, поэтому одна и та же не объявляется повторно
 * при каждом обновлении прогноза.
 */
public class WamEta {

    public static void announceArrivals(View view, ArrayList oldData, ArrayList newData) {
        if (view == null || newData == null) {
            return;
        }
        HashSet<String> announcedBefore = new HashSet<>();
        collectApproachingKeys(oldData, announcedBefore);

        ArrayList<Transport> fresh = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        Iterator groups = newData.iterator();
        while (groups.hasNext()) {
            Object groupObject = groups.next();
            if (!(groupObject instanceof ArrayList)) {
                continue;
            }
            Iterator vehicles = ((ArrayList) groupObject).iterator();
            while (vehicles.hasNext()) {
                Object vehicleObject = vehicles.next();
                if (!(vehicleObject instanceof Transport)) {
                    continue;
                }
                Transport transport = (Transport) vehicleObject;
                if (transport.getTime() != 0) {
                    continue;
                }
                String key = transport.getVehicleKey();
                if (announcedBefore.contains(key) || !seen.add(key)) {
                    continue;
                }
                fresh.add(transport);
            }
        }
        if (fresh.isEmpty()) {
            return;
        }
        sortByArrival(fresh);

        StringBuilder message = new StringBuilder("Подъезжает: ");
        boolean multiple = fresh.size() > 1;
        int announced = 0;
        for (int i = 0; i < fresh.size() && announced < 3; i++) {
            Transport transport = fresh.get(i);
            String route = routeText(transport);
            if (route.length() == 0) {
                continue;
            }
            if (announced > 0) {
                message.append("; ");
            }
            message.append(route);
            String board = transport.getBoardNumber();
            if (board.length() > 0) {
                message.append(", борт ").append(board);
            }
            String direction = transport.direction == null ? "" : transport.direction.trim();
            if (direction.length() > 0) {
                message.append(", направление ").append(direction);
            }
            if (multiple) {
                if (announced == 0) {
                    message.append(" — первый");
                } else if (announced == 1) {
                    message.append(" — следующий");
                } else {
                    message.append(" — ").append(announced + 1).append("-й");
                }
            }
            announced++;
        }
        if (announced == 0) {
            return;
        }
        message.append(".");
        Log.i("WamEta", message.toString());
        view.announceForAccessibility(message.toString());
    }

    private static void collectApproachingKeys(ArrayList data, HashSet<String> keys) {
        if (data == null) {
            return;
        }
        Iterator groups = data.iterator();
        while (groups.hasNext()) {
            Object groupObject = groups.next();
            if (!(groupObject instanceof ArrayList)) {
                continue;
            }
            Iterator vehicles = ((ArrayList) groupObject).iterator();
            while (vehicles.hasNext()) {
                Object vehicleObject = vehicles.next();
                if (!(vehicleObject instanceof Transport)) {
                    continue;
                }
                Transport transport = (Transport) vehicleObject;
                if (transport.getTime() == 0) {
                    keys.add(transport.getVehicleKey());
                }
            }
        }
    }

    private static void sortByArrival(ArrayList<Transport> transports) {
        Collections.sort(transports, new Comparator<Transport>() {
            @Override
            public int compare(Transport first, Transport second) {
                int byTime = Integer.compare(first.wamArrAt, second.wamArrAt);
                if (byTime != 0) {
                    return byTime;
                }
                return Integer.compare(first.route.getId(), second.route.getId());
            }
        });
    }

    private static String routeText(Transport transport) {
        if (transport == null || transport.route == null) {
            return "";
        }
        String route = WamForecastA11y.routeOf(
                transport.route.getType() + "-" + transport.route.getNum());
        return route == null ? "" : route;
    }
}
