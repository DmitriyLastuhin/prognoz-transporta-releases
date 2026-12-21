package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Соответствие обозначений маршрутов городу.
 *
 * В разных городах одна и та же буква означает разный транспорт: «Т» или «Тр»
 * могут быть как трамваем, так и троллейбусом, а троллейбус также бывает «Тб».
 * Поэтому тип маршрута определяется по config.js города, а не по жёсткой
 * таблице на все города.
 */
public final class WamRouteTypes {

    private static final String PREFS = "wam_route_types";
    private static final Pattern ROUTE_TYPE = Pattern.compile(
            "RouteType\\(\\s*\\d+\\s*,\\s*'([^']*)'\\s*,[^)]*?'(bus|troll|tram|marsh)'\\s*\\)",
            Pattern.DOTALL);

    private static Map<String, Integer> current = Collections.emptyMap();

    private WamRouteTypes() {
    }

    public static Map<String, Integer> parseConfig(String config) {
        Map<String, Integer> result = new HashMap<>();
        if (config == null) {
            return result;
        }
        Matcher matcher = ROUTE_TYPE.matcher(withoutCommentedLines(config));
        while (matcher.find()) {
            String letter = matcher.group(1).trim();
            if (letter.length() == 0) {
                continue;
            }
            String kind = matcher.group(2);
            if ("bus".equals(kind)) {
                result.put(letter, 1);
            } else if ("marsh".equals(kind)) {
                result.put(letter, 2);
            } else if ("troll".equals(kind)) {
                result.put(letter, 4);
            } else if ("tram".equals(kind)) {
                result.put(letter, 8);
            }
        }
        return result;
    }

    /**
     * Убирает целиком закомментированные строки config.js.
     *
     * В конфигах городов нередко остаются закомментированные старые
     * обозначения RouteType. Регулярное выражение иначе читает их как
     * действующие и может переопределить настоящий тип, например «Тр».
     */
    private static String withoutCommentedLines(String config) {
        StringBuilder out = new StringBuilder(config.length());
        boolean blockComment = false;
        String[] lines = config.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();
            if (blockComment) {
                if (trimmed.contains("*/")) {
                    blockComment = false;
                }
                out.append('\n');
                continue;
            }
            if (trimmed.startsWith("/*")) {
                if (!trimmed.contains("*/")) {
                    blockComment = true;
                }
                out.append('\n');
                continue;
            }
            if (trimmed.startsWith("//")) {
                out.append('\n');
                continue;
            }
            out.append(lines[i]).append('\n');
        }
        return out.toString();
    }

    public static void save(Context context, String cityId, Map<String, Integer> map) {        if (map == null || map.isEmpty()) {
            return;
        }
        current = new HashMap<>(map);
        try {
            StringBuilder value = new StringBuilder();
            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                if (value.length() > 0) {
                    value.append(';');
                }
                value.append(entry.getKey()).append('=').append(entry.getValue());
            }
            prefs(context).edit().putString(cityId, value.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void load(Context context, String cityId) {        try {
            String value = prefs(context).getString(cityId, "");
            if (value == null || value.length() == 0) {
                current = Collections.emptyMap();
                return;
            }
            Map<String, Integer> map = new HashMap<>();
            for (String part : value.split(";")) {
                int separator = part.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                try {
                    map.put(part.substring(0, separator), Integer.parseInt(part.substring(separator + 1)));
                } catch (NumberFormatException ignored) {
                }
            }
            current = map;
        } catch (Throwable ignored) {
            current = Collections.emptyMap();
        }
    }

    public static void remove(Context context, String cityId) {
        try {
            prefs(context).edit().remove(cityId).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isEmpty() {
        return current.isEmpty();
    }

    /**
     * Тип транспорта: 1 — автобус, 2 — маршрутка, 4 — троллейбус, 8 — трамвай.
     */
    public static int resolve(String rawType) {
        if (rawType == null) {
            return 1;
        }
        String type = rawType.trim();
        if (type.length() == 0) {
            return 1;
        }
        Integer exact = current.get(type);
        if (exact != null) {
            return exact;
        }
        String best = null;
        for (String letter : current.keySet()) {
            if (type.startsWith(letter) && (best == null || letter.length() > best.length())) {
                best = letter;
            }
        }
        if (best != null) {
            Integer kind = current.get(best);
            if (kind != null) {
                return kind;
            }
        }
        // Если config.js ещё не загружен: только однозначные обозначения.
        // Буквы «Т» и «Тр» зависят от города, поэтому в первую очередь
        // должны браться из config.js конкретного города.
        if (type.startsWith("Тм")) {
            return 8;
        }
        if (type.startsWith("Тб")) {
            return 4;
        }
        if (type.startsWith("Тр")) {
            return 8;
        }
        if (type.startsWith("Т")) {
            return 4;
        }
        if (type.startsWith("А")) {
            return 1;
        }
        if (type.startsWith("М")) {
            return 2;
        }
        return 8;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }
}
