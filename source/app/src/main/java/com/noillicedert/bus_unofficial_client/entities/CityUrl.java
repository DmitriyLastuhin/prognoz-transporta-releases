package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;
import java.net.IDN;
import java.util.Locale;
/* loaded from: classes.dex */
public class CityUrl implements Parcelable {
    public static final Parcelable.Creator<CityUrl> CREATOR = new Parcelable.Creator<CityUrl>() { // from class: com.noillicedert.bus_unofficial_client.entities.CityUrl.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public CityUrl createFromParcel(Parcel parcel) {
            return new CityUrl(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public CityUrl[] newArray(int i) {
            return new CityUrl[i];
        }
    };
    private String name;
    private String protocolLetter;
    private String url;

    private String patchUrl(String str, String str2) {
        return str2;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public CityUrl(String str, String str2, boolean z) {
        this.name = str;
        this.url = IDN.toASCII(str2);
        if (z) {
            this.protocolLetter = "s";
        } else {
            this.protocolLetter = "";
        }
    }

    private CityUrl(Parcel parcel) {
        this.name = parcel.readString();
        this.url = parcel.readString();
        this.protocolLetter = parcel.readString();
    }

    public String getName() {
        return this.name;
    }

    public boolean isSecure() {
        return "s".equals(this.protocolLetter);
    }

    public String getUrl() {
        return IDN.toUnicode(this.url);
    }

    public String getConfigUrl() {
        return String.format("http%s://%s/config.js", this.protocolLetter, this.url);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getStationForecastUrl(String str, StopId stopId) {
        return patchUrl(str, String.format(Locale.US, "http%s://%s/php/getStationForecasts.php?sid=%d&type=%s&city=%s", this.protocolLetter, this.url, Integer.valueOf(stopId.getId()), stopId.getType(), str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getVehicleMarkersUrl(String str, String str2, int i) {
        return patchUrl(str, String.format(Locale.US, "http%s://%s/php/getVehiclesMarkers.php?rids=%s&lat0=0&lng0=0&lat1=90&lng1=180&curk=%d&city=%s&info=01234&", this.protocolLetter, this.url, str2, Integer.valueOf(i), str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getVehicleForecast(String str, String str2, String str3) {
        return patchUrl(str, String.format(Locale.US, "http%s://%s/php/getVehicleForecasts.php?vid=%s&type=%s&city=%s&info=01234&", this.protocolLetter, this.url, str2, str3, str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getStationsUrl(String str) {
        return patchUrl(str, String.format("http%s://%s/php/getStations.php?city=%s&info=01234&", this.protocolLetter, this.url, str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getRoutesUrl(String str) {
        return patchUrl(str, String.format("http%s://%s/php/getRoutes.php?city=%s&info=01234&", this.protocolLetter, this.url, str));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getRouteNodesUrl(String str, RouteId routeId) {
        return patchUrl(str, String.format(Locale.US, "http%s://%s/php/getRouteNodes.php?city=%s&type=%s&rid=%s&info=01234&", this.protocolLetter, this.url, str, String.valueOf(routeId.getSimpleType()), Integer.valueOf(routeId.getId())));
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.name);
        parcel.writeString(this.url);
        parcel.writeString(this.protocolLetter);
    }
}
