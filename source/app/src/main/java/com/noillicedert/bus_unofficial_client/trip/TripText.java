package com.noillicedert.bus_unofficial_client.trip;

/**
 * Тексты, которые слышит пассажир.
 *
 * Отдельный класс, чтобы формулировки были в одном месте и чтобы их можно
 * было проверить без Android. Расстояния округляются до 50 метров: точность
 * GPS всё равно не выше, а «через двести тридцать семь метров» звучит хуже.
 */
public final class TripText {

    private TripText() {
    }

    /**
     * Приближение к остановке.
     *
     * @param withDistance false — просто «приближаемся к остановке», без цифры.
     */
    public static String approach(String name, int distanceMeters, boolean withDistance) {
        String stop = quote(name);
        if (!withDistance) {
            return "Приближаемся к остановке " + stop + ".";
        }
        int distance = roundTo50(distanceMeters);
        if (distance < 50) {
            return "Остановка " + stop + ".";
        }
        return "Через " + distance + " метров остановка " + stop + ".";
    }

    /** Остановка прямо сейчас, рядом. */
    public static String arrive(String name) {
        return "Остановка " + quote(name) + ".";
    }

    /** Остановка осталась позади. */
    public static String passed(String name) {
        return "Проехали остановку " + quote(name) + ".";
    }

    /** Ближайшая остановка по запросу «Следующая». */
    public static String nextStop(String name, int distanceMeters) {
        if (name == null || name.trim().length() == 0) {
            return "Следующая остановка пока не определена.";
        }
        String stop = quote(name);
        if (distanceMeters <= 0) {
            return "Следующая остановка " + stop + ".";
        }
        int distance = roundTo50(distanceMeters);
        if (distance < 50) {
            return "Следующая остановка " + stop + ".";
        }
        return "Следующая остановка " + stop + ", примерно через " + distance + " метров.";
    }

    /** Текст для уведомления: без кавычек, короче. */
    public static String shortName(String name) {
        return name == null ? "" : name.trim();
    }

    private static int roundTo50(int meters) {
        int rounded = Math.round(meters / 50.0f) * 50;
        return Math.max(50, rounded);
    }

    private static String quote(String name) {
        String text = name == null ? "" : name.trim();
        return "«" + text + "»";
    }
}
