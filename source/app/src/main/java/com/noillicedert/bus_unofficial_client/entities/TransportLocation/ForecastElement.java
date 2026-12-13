package com.noillicedert.bus_unofficial_client.entities.TransportLocation;

import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.TransportInfo;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class ForecastElement implements TransportLocationElement {
    private boolean isVehicleHere;
    private NewStop stop;
    private ArrayList<TransportInfo> transportsInfo = new ArrayList<>();

    @Override // com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationElement
    public int getType() {
        return 1;
    }

    public ForecastElement(NewStop newStop, TransportInfo transportInfo, boolean z) {
        this.stop = newStop;
        this.isVehicleHere = z;
        this.transportsInfo.add(transportInfo);
    }

    public NewStop getStop() {
        return this.stop;
    }

    public ArrayList<TransportInfo> getTransportsInfo() {
        return this.transportsInfo;
    }

    public void addTransportsInfo(TransportInfo transportInfo) {
        this.transportsInfo.add(transportInfo);
    }
}
