package com.noillicedert.bus_unofficial_client.trip;

/**
 * Остановка в том виде, в каком она нужна режиму объявления остановок.
 *
 * Класс намеренно не зависит от Android: движок объявлений проверяется
 * обычным запуском на компьютере, без устройства и эмулятора.
 */
public final class TripStop {

    /** Устойчивый ключ остановки: тип и id из базы города. */
    public final String key;
    /** Название так, как его надо произнести. */
    public final String name;
    /** Широта в градусах. */
    public final double lat;
    /** Долгота в градусах. */
    public final double lon;

    public TripStop(String key, String name, double lat, double lon) {
        this.key = key == null ? "" : key;
        this.name = name == null ? "" : name.trim();
        this.lat = lat;
        this.lon = lon;
    }

    @Override
    public String toString() {
        return name + " (" + lat + ", " + lon + ")";
    }
}
