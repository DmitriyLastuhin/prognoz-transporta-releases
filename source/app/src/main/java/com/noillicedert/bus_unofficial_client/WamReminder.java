package com.noillicedert.bus_unofficial_client;

/** Одно фоновое напоминание о маршруте на остановке. */
public final class WamReminder {
    /** Обычное напоминание: выбранное время сообщать о движении машины. */
    public static final int MODE_DURATION = 0;
    /** Однократно сообщить, когда до прибытия останется не больше порога. */
    public static final int MODE_ARRIVAL = 1;

    public String cityId;
    public String stopType;
    public int stopId;
    public String stopName;
    public String routeType;
    public int routeId;
    public String routeLabel;
    public String forecastUrl;
    public long expiresAt;
    public int durationMinutes;
    public int mode = MODE_DURATION;
    /** Порог в минутах для режима {@link #MODE_ARRIVAL}. */
    public int thresholdMinutes;

    public String key() {
        return cityId + ":" + stopType + ":" + stopId + ":" + routeType + ":" + routeId;
    }
}
