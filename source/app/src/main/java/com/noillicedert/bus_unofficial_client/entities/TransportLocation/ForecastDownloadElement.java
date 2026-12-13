package com.noillicedert.bus_unofficial_client.entities.TransportLocation;
/* loaded from: classes.dex */
public class ForecastDownloadElement implements TransportLocationElement {
    private DownloadElement downloadElement;
    private ForecastElement forecastElement;

    @Override // com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationElement
    public int getType() {
        return 3;
    }

    public ForecastDownloadElement(DownloadElement downloadElement, ForecastElement forecastElement) {
        this.downloadElement = downloadElement;
        this.forecastElement = forecastElement;
    }

    public DownloadElement getDownloadElement() {
        return this.downloadElement;
    }

    public ForecastElement getForecastElement() {
        return this.forecastElement;
    }
}
