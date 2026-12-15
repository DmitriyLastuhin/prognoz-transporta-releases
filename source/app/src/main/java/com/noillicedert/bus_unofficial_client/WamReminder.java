package com.noillicedert.bus_unofficial_client;

/** Одно фоновое напоминание о маршруте на остановке. */
public final class WamReminder {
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

    public String key() {
        return cityId + ":" + stopType + ":" + stopId + ":" + routeType + ":" + routeId;
    }
}
