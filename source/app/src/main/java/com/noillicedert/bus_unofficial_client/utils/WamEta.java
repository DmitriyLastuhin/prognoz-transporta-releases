package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;

import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.recycler.WamForecastA11y;
import com.noillicedert.bus_unofficial_client.trip.WamTripSpeech;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;

/**
 * Объявляет изменения у остановки: машины, которые подъехали, и машины,
 * которые уехали. Каждая машина объявляется отдельно по vehid и один раз.
 *
 * «Подъезжает: троллейбус 5, борт 1234, направление Иваново — первый.»
 * «Уехал: троллейбус 5, борт 1234.»
 */
public class WamEta {

    public static String announceChanges(View view, WamTripSpeech speech,
            ArrayList oldData, ArrayList newData) {
        if (view == null || newData == null) {
            return null;
        }
        HashSet<String> oldApproaching = new HashSet<>();
        collectApproachingKeys(oldData, oldApproaching);
        HashSet<String> newKeys = new HashSet<>();
        collectAllKeys(newData, newKeys);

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
                if (oldApproaching.contains(key) || !seen.add(key)) {
                    continue;
                }
                fresh.add(transport);
            }
        }

        ArrayList<Transport> departed = new ArrayList<>();
        collectDeparted(oldData, newKeys, departed);

        sortByArrival(fresh);
        sortByArrival(departed);

        StringBuilder message = new StringBuilder();
        StringBuilder arrivals = new StringBuilder();
        boolean hasArrivals = false;
        if (!fresh.isEmpty() && appendFresh(arrivals, fresh)) {
            message.append(arrivals);
            hasArrivals = true;
        }
        StringBuilder departedPart = new StringBuilder();
        if (!departed.isEmpty() && appendDeparted(departedPart, departed)) {
            if (message.length() > 0) {
                message.append(" ");
            }
            message.append(departedPart);
        }
        if (message.length() == 0) {
            return null;
        }
        message.append(".");
        Log.i("WamEta", message.toString());
        if (speech != null && !speech.isFailed()) {
            speech.speak(message.toString());
        } else {
            view.announceForAccessibility(message.toString());
        }
        vibrate(view, hasArrivals);
        return message.toString();
    }

    private static boolean appendFresh(StringBuilder message, ArrayList<Transport> fresh) {
        message.append("Подъезжает: ");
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
            appendVehicle(message, transport);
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
        return announced > 0;
    }

    private static boolean appendDeparted(StringBuilder message, ArrayList<Transport> departed) {
        message.append(departed.size() == 1 ? "Уехал: " : "Уехали: ");
        boolean multiple = departed.size() > 1;
        int announced = 0;
        for (int i = 0; i < departed.size() && announced < 3; i++) {
            Transport transport = departed.get(i);
            String route = routeText(transport);
            if (route.length() == 0) {
                continue;
            }
            if (announced > 0) {
                message.append("; ");
            }
            message.append(route);
            appendVehicle(message, transport);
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
        return announced > 0;
    }

    private static void appendVehicle(StringBuilder message, Transport transport) {
        String board = transport.getBoardNumber();
        if (board.length() > 0) {
            message.append(", борт ").append(board);
        }
        String direction = transport.direction == null ? "" : transport.direction.trim();
        if (direction.length() > 0) {
            message.append(", направление ").append(direction);
        }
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

    private static void collectAllKeys(ArrayList data, HashSet<String> keys) {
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
                if (vehicleObject instanceof Transport) {
                    keys.add(((Transport) vehicleObject).getVehicleKey());
                }
            }
        }
    }

    private static void collectDeparted(ArrayList oldData, HashSet<String> newKeys,
            ArrayList<Transport> departed) {
        if (oldData == null) {
            return;
        }
        HashSet<String> seen = new HashSet<>();
        Iterator groups = oldData.iterator();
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
                if (!newKeys.contains(key) && seen.add(key)) {
                    departed.add(transport);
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

    private static void vibrate(View view, boolean arriving) {
        try {
            Context context = view.getContext();
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }
            // Подъезжающая машина важнее уехавшей: при ней вибрация сильнее.
            // Если в одном объявлении есть и подъезжающие, и уехавшие, берём
            // сильный вариант.
            long[] pattern = arriving
                    ? new long[]{0L, 250L, 100L, 250L}
                    : new long[]{0L, 120L, 80L, 120L};
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (Throwable ignored) {
        }
    }
}
