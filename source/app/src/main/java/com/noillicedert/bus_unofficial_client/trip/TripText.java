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

    /** Приближение к выбранной цели. */
    public static String destinationApproach(String name, int distanceMeters) {
        int distance = roundTo50(distanceMeters);
        return "До цели " + quote(name) + " примерно " + distance + " метров.";
    }

    /** Цель уже близко. */
    public static String destinationNear(String name, int distanceMeters) {
        int distance = roundTo50(distanceMeters);
        return "Цель " + quote(name) + " рядом, примерно " + distance + " метров.";
    }

    /** Пассажир доехал до выбранной остановки. */
    public static String destinationArrived(String name) {
        return "Вы приехали: " + quote(name) + ".";
    }

    /** Ответ на кнопку «Следующая» в поездке до цели. */
    public static String destinationNext(String name, int distanceMeters) {
        if (name == null || name.trim().length() == 0) {
            return "Цель поездки пока не выбрана.";
        }
        if (distanceMeters <= 0) {
            return "До цели " + quote(name) + " расстояние пока не определено.";
        }
        if (distanceMeters <= 60) {
            return destinationArrived(name);
        }
        if (distanceMeters <= 150) {
            return destinationNear(name, distanceMeters);
        }
        return destinationApproach(name, distanceMeters);
    }

    /** Подсказка по числу оставшихся остановок. */
    public static String remainingStops(int remaining, String destinationName) {
        String destination = quote(destinationName);
        if (remaining <= 0) {
            return "Вы приехали: " + destination + ".";
        }
        if (remaining == 1) {
            return "Следующая — ваша: " + destination + ".";
        }
        if (remaining == 2) {
            return "Через две остановки выходить: " + destination + ".";
        }
        if (remaining == 3) {
            return "Через три остановки выходить: " + destination + ".";
        }
        if (remaining == 4) {
            return "Через четыре остановки выходить: " + destination + ".";
        }
        if (remaining == 5) {
            return "Через пять остановок выходить: " + destination + ".";
        }
        return "До цели " + destination + " примерно " + remaining + " остановок.";
    }

    /** Подсказка по числу оставшихся остановок до пересадки. */
    public static String remainingStopsToTransfer(int remaining, String transferName) {
        String transfer = quote(transferName);
        if (remaining <= 0) {
            return "Пересадка: " + transfer + ".";
        }
        if (remaining == 1) {
            return "Следующая — ваша пересадка: " + transfer + ".";
        }
        if (remaining == 2) {
            return "Через две остановки выходить на пересадку: " + transfer + ".";
        }
        if (remaining == 3) {
            return "Через три остановки выходить на пересадку: " + transfer + ".";
        }
        if (remaining == 4) {
            return "Через четыре остановки выходить на пересадку: " + transfer + ".";
        }
        if (remaining == 5) {
            return "Через пять остановок выходить на пересадку: " + transfer + ".";
        }
        return "До пересадки " + transfer + " примерно " + remaining + " остановок.";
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
