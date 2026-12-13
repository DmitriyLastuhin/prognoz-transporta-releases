package com.noillicedert.bus_unofficial_client.recycler;

import androidx.recyclerview.widget.DiffUtil;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.DownloadElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.ForecastDownloadElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.ForecastElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationArray;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationElement;
/* loaded from: classes.dex */
public class RouteForecastDiffCallback extends DiffUtil.Callback {
    private TransportLocationArray newSet;
    private TransportLocationArray oldSet;

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areContentsTheSame(int i, int i2) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public RouteForecastDiffCallback(TransportLocationArray transportLocationArray, TransportLocationArray transportLocationArray2) {
        this.oldSet = transportLocationArray;
        this.newSet = transportLocationArray2;
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getOldListSize() {
        return this.oldSet.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getNewListSize() {
        return this.newSet.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areItemsTheSame(int i, int i2) {
        TransportLocationElement element = this.oldSet.getElement(i);
        TransportLocationElement element2 = this.newSet.getElement(i2);
        if (element.getType() != element2.getType()) {
            return false;
        }
        if (element.getType() == 1) {
            return areForecastsTheSame((ForecastElement) element, (ForecastElement) element2);
        }
        if (element.getType() == 2) {
            return areDownloadsTheSame((DownloadElement) element, (DownloadElement) element2);
        }
        if (element.getType() == 3) {
            return areForecastDownloadsTheSame((ForecastDownloadElement) element, (ForecastDownloadElement) element2);
        }
        return false;
    }

    private boolean areForecastDownloadsTheSame(ForecastDownloadElement forecastDownloadElement, ForecastDownloadElement forecastDownloadElement2) {
        return areForecastsTheSame(forecastDownloadElement.getForecastElement(), forecastDownloadElement2.getForecastElement());
    }

    private boolean areDownloadsTheSame(DownloadElement downloadElement, DownloadElement downloadElement2) {
        return downloadElement.getStopName().equals(downloadElement2.getStopName());
    }

    private boolean areForecastsTheSame(ForecastElement forecastElement, ForecastElement forecastElement2) {
        return forecastElement.getStop().getStopId().equals(forecastElement2.getStop().getStopId());
    }
}
