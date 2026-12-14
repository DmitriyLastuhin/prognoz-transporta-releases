package com.noillicedert.bus_unofficial_client.trip;

import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;

/**
 * Вариант поездки: прямой маршрут или маршрут с одной пересадкой.
 */
public final class Journey {
    public final NewStop destination;
    public final NewRoute firstRoute;
    public final NewRoute secondRoute;
    public final RoutePath firstPath;
    public final RoutePath secondPath;
    public final String transferKey;
    public final String transferName;
    public final int totalStops;

    public Journey(NewStop destination, NewRoute firstRoute, RoutePath firstPath,
                   NewRoute secondRoute, RoutePath secondPath,
                   String transferKey, String transferName, int totalStops) {
        this.destination = destination;
        this.firstRoute = firstRoute;
        this.firstPath = firstPath;
        this.secondRoute = secondRoute;
        this.secondPath = secondPath;
        this.transferKey = transferKey;
        this.transferName = transferName;
        this.totalStops = totalStops;
    }

    public boolean hasTransfer() {
        return secondPath != null && transferName != null;
    }

    public String label() {
        String first = routeLabel(firstRoute);
        if (!hasTransfer()) {
            return first + " — без пересадки";
        }
        return first + " → " + routeLabel(secondRoute) + ", пересадка: «"
                + transferName + "»";
    }

    private static String routeLabel(NewRoute route) {
        if (route == null) {
            return "Маршрут";
        }
        String type = route.getType();
        String num = route.getNum();
        String name = route.getName();
        String label = (type == null ? "" : type) + " " + (num == null ? "" : num);
        if (name != null && name.trim().length() > 0 && !"Неизвестный".equals(name)) {
            label = label + " — " + name;
        }
        return label.trim();
    }
}
