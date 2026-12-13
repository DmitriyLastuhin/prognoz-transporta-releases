package com.noillicedert.bus_unofficial_client.entities;

import java.util.Collections;
import java.util.Map;

/* loaded from: classes.dex */
public class NewCity {
    protected boolean hasMobile;
    protected String id;
    protected String info;
    protected int lat;
    protected int lng;
    protected String name;
    protected Map<String, Integer> routeTypes = Collections.emptyMap();
    protected CityUrl urls;

    public NewCity(String str, String str2, int i, int i2) {
        this.id = str;
        this.info = str2;
        this.lat = i;
        this.lng = i2;
    }

    public NewCity(String str, String str2, String str3, int i, int i2) {
        this(str, str3, i, i2);
        this.name = str2;
    }

    public String getId() {
        return this.id;
    }

    public void setUrl(String str, boolean z) {
        this.urls = new CityUrl(this.name, str, z);
    }

    public Map<String, Integer> getRouteTypes() {
        return this.routeTypes;
    }

    public void setRouteTypes(Map<String, Integer> map) {
        this.routeTypes = map == null ? Collections.<String, Integer>emptyMap() : map;
    }

    public String getName() {
        return this.name;
    }

    public int getLat() {
        return this.lat;
    }

    public int getLng() {
        return this.lng;
    }

    public void setName(String str) {
        this.name = str;
    }

    public boolean isHasMobile() {
        return this.hasMobile;
    }

    public String getUrl() {
        return this.urls.getUrl();
    }

    public boolean isSecured() {
        return this.urls.isSecure();
    }

    public String securedString() {
        return this.urls.isSecure() ? "secure" : "";
    }

    public String getStationForecastUrl(StopId stopId) {
        return this.urls.getStationForecastUrl(this.id, stopId);
    }

    public String getVehicleMarkersUrl(String str) {
        return this.urls.getVehicleMarkersUrl(this.id, str, 0);
    }

    public String getVehicleMarkersUrl(String str, int i) {
        return this.urls.getVehicleMarkersUrl(this.id, str, i);
    }

    public String getVehicleForecastUrl(String str, String str2) {
        return this.urls.getVehicleForecast(this.id, str, str2);
    }

    public String getStationsUrl() {
        return this.urls.getStationsUrl(this.id);
    }

    public String getRoutesUrl() {
        return this.urls.getRoutesUrl(this.id);
    }

    public String getConfigUrl() {
        return this.urls.getConfigUrl();
    }

    public String getRouteNodesUrl(RouteId routeId) {
        return this.urls.getRouteNodesUrl(this.id, routeId);
    }

    public void setHasMobile(boolean z) {
        this.hasMobile = z;
    }
}
