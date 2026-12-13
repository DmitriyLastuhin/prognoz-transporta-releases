package com.noillicedert.bus_unofficial_client.entities.TransportLocation;

import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.TransportInfo;
import java.util.ArrayList;
import java.util.TreeMap;
/* loaded from: classes.dex */
public class TransportLocationArray {
    private ArrayList<TransportLocationElement> elements;

    public TransportLocationArray(ArrayList<DownloadElement> arrayList) {
        this.elements = new ArrayList<>();
        this.elements.addAll(arrayList);
    }

    private TransportLocationArray(ArrayList<TransportLocationElement> arrayList, int i) {
        this.elements = arrayList;
    }

    public ArrayChanges addForecastToList(String str, TreeMap<Integer, NewStop> treeMap) {
        DownloadElement downloadElement;
        ArrayChanges arrayChanges = new ArrayChanges();
        int foundDownLoadElement = foundDownLoadElement(str);
        arrayChanges.updated.add(Integer.valueOf(foundDownLoadElement));
        TransportLocationElement transportLocationElement = this.elements.get(foundDownLoadElement);
        if (transportLocationElement.getType() == 2) {
            downloadElement = (DownloadElement) transportLocationElement;
        } else {
            downloadElement = ((ForecastDownloadElement) transportLocationElement).getDownloadElement();
        }
        String gosNum = downloadElement.getGosNum(str);
        downloadElement.setLoaded(true);
        int size = this.elements.size() - 1;
        for (Integer num : treeMap.descendingKeySet()) {
            NewStop newStop = treeMap.get(num);
            TransportInfo transportInfo = new TransportInfo(gosNum, num.intValue() / 60);
            if (isSameStopInElement(newStop, size)) {
                insertArrivingInfo(transportInfo, newStop, size);
                arrayChanges.updated.add(Integer.valueOf(size));
                size--;
            } else {
                ForecastElement forecastElement = new ForecastElement(newStop, transportInfo, false);
                int i = size + 1;
                this.elements.add(i, forecastElement);
                arrayChanges.addInserted(i);
            }
        }
        return arrayChanges;
    }

    private boolean isSameStopInElement(NewStop newStop, int i) {
        if (i < 0 || i >= this.elements.size()) {
            return false;
        }
        TransportLocationElement transportLocationElement = this.elements.get(i);
        if (transportLocationElement.getType() == 1) {
            return ((ForecastElement) transportLocationElement).getStop().getStopId().getId() == newStop.getStopId().getId();
        } else if (transportLocationElement.getType() == 3) {
            return ((ForecastDownloadElement) transportLocationElement).getForecastElement().getStop().getStopId().getId() == newStop.getStopId().getId();
        } else if (transportLocationElement.getType() == 2) {
            return ((DownloadElement) transportLocationElement).getStopName().equals(newStop.getName());
        } else {
            return false;
        }
    }

    private void insertArrivingInfo(TransportInfo transportInfo, NewStop newStop, int i) {
        TransportLocationElement transportLocationElement = this.elements.get(i);
        if (transportLocationElement.getType() == 1) {
            ((ForecastElement) transportLocationElement).addTransportsInfo(transportInfo);
        } else if (transportLocationElement.getType() == 3) {
            ((ForecastDownloadElement) transportLocationElement).getForecastElement().addTransportsInfo(transportInfo);
        } else if (transportLocationElement.getType() == 2) {
            this.elements.add(i, new ForecastDownloadElement((DownloadElement) this.elements.remove(i), new ForecastElement(newStop, transportInfo, true)));
        }
    }

    private int foundDownLoadElement(String str) {
        for (int i = 0; i < this.elements.size(); i++) {
            TransportLocationElement transportLocationElement = this.elements.get(i);
            if (transportLocationElement.getType() == 2) {
                if (((DownloadElement) transportLocationElement).hasVehId(str)) {
                    return i;
                }
            } else if (transportLocationElement.getType() == 3 && ((ForecastDownloadElement) transportLocationElement).getDownloadElement().hasVehId(str)) {
                return i;
            }
        }
        return 0;
    }

    public TransportLocationArray copy() {
        return new TransportLocationArray(new ArrayList(this.elements), 0);
    }

    public TransportLocationElement getElement(int i) {
        return this.elements.get(i);
    }

    public int size() {
        return this.elements.size();
    }
}
