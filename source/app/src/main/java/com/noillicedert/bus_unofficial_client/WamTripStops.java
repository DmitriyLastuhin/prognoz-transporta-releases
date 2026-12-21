package com.noillicedert.bus_unofficial_client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Оставшиеся остановки конкретного рейса из ответа getVehicleForecasts.php.
 *
 * Сервер присылает остановки этого рейса и время до прибытия каждой (arrt,
 * секунды). Порядок ответа может идти от конечной к ближайшей, поэтому
 * показываем остановки по возрастанию arrt. Геометрия маршрута и локальная
 * база здесь не используются: список и его порядок взяты из ответа сервера.
 */
public final class WamTripStops {
    public static final String TITLE = "Следующие остановки этого рейса";

    private WamTripStops() {
    }

    /** Одна оставшаяся остановка рейса. */
    public static final class Stop {
        public final int arrtSeconds;
        public final String name;
        public final String description;
        final int sourceIndex;

        Stop(int arrtSeconds, String name, String description, int sourceIndex) {
            this.arrtSeconds = arrtSeconds;
            this.name = name;
            this.description = description;
            this.sourceIndex = sourceIndex;
        }
    }

    /**
     * Разбирает ответ сервера и возвращает оставшиеся остановки от ближайшей
     * к конечной. Отрицательное время означает уже пройденную остановку.
     */
    public static List<Stop> parse(String response) throws JSONException {
        List<Stop> stops = new ArrayList<>();
        if (response == null) {
            throw new JSONException("Пустой ответ сервера");
        }
        JSONArray array = new JSONArray(response);
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            int arrt = item.optInt("arrt", -1);
            if (arrt < 0) {
                continue;
            }
            String name = clean(item.optString("stname", ""));
            if (name.length() == 0) {
                name = "Остановка без названия";
            }
            String description = clean(item.optString("stdescr", ""));
            stops.add(new Stop(arrt, name, description, i));
        }
        Collections.sort(stops, new Comparator<Stop>() {
            @Override
            public int compare(Stop left, Stop right) {
                int byTime = Integer.compare(left.arrtSeconds, right.arrtSeconds);
                if (byTime != 0) {
                    return byTime;
                }
                // При равном времени сервер перечисляет остановки в обратном
                // порядке следования; сохраняем этот порядок для стабильности.
                return Integer.compare(right.sourceIndex, left.sourceIndex);
            }
        });
        return stops;
    }

    /** Время до остановки для экрана и TalkBack. */
    public static String arrivalText(int seconds) {
        if (seconds <= 30) {
            return "подъезжает";
        }
        int minutes = (seconds + 59) / 60;
        return "через " + minutes + " " + minuteWord(minutes);
    }

    /** Подпись места остановки в списке. */
    public static String rowLabel(int index, int count) {
        if (count == 1) {
            return "Следующая и конечная";
        }
        if (index == 0) {
            return "Следующая";
        }
        if (index == count - 1) {
            return "Конечная";
        }
        return "Остановка " + (index + 1) + " из " + count;
    }

    /** Полное и уникальное описание строки для TalkBack. */
    public static String rowDescription(int index, int count, Stop stop) {
        if (stop == null) {
            return "";
        }
        String role;
        if (count == 1) {
            role = "Следующая и конечная остановка";
        } else if (index == 0) {
            role = "Следующая остановка";
        } else if (index == count - 1) {
            role = "Конечная остановка";
        } else {
            role = "Остановка " + (index + 1) + " из " + count;
        }
        return role + ": " + stop.name + ", " + arrivalText(stop.arrtSeconds) + ".";
    }

    /** Краткая сводка над списком: сколько остановок осталось и конечная. */
    public static String summary(List<Stop> stops) {
        if (stops == null || stops.isEmpty()) {
            return "";
        }
        return "Осталось остановок: " + stops.size() + ". Конечная — "
                + stops.get(stops.size() - 1).name + ".";
    }

    /**
     * Название рейса для заголовка экрана: «троллейбус 5, борт 1234».
     */
    public static String tripTitle(String routeName, String board) {
        String route = clean(routeName);
        String number = clean(board);
        if (route.length() == 0) {
            route = "рейс";
        }
        return number.length() == 0 ? route : route + ", борт " + number;
    }

    private static String minuteWord(int minutes) {
        int last = minutes % 10;
        int tens = minutes % 100;
        if (last == 1 && tens != 11) {
            return "минуту";
        }
        if (last >= 2 && last <= 4 && (tens < 12 || tens > 14)) {
            return "минуты";
        }
        return "минут";
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
