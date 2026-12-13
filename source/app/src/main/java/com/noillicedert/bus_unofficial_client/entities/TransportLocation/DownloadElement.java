package com.noillicedert.bus_unofficial_client.entities.TransportLocation;

import java.util.ArrayList;
/* loaded from: classes.dex */
public class DownloadElement implements TransportLocationElement {
    private boolean loaded;
    private String stopName;
    private ArrayList<String> vehicleIds = new ArrayList<>();
    private ArrayList<String> gosNums = new ArrayList<>();
    private ArrayList<Integer> arrivalTimes = new ArrayList<>();

    @Override // com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationElement
    public int getType() {
        return 2;
    }

    public DownloadElement(String str, String str2, int i, String str3) {
        this.vehicleIds.add(str);
        this.gosNums.add(str2);
        this.arrivalTimes.add(Integer.valueOf(i));
        this.stopName = str3;
        this.loaded = false;
    }

    public int vehiclesCount() {
        return this.vehicleIds.size();
    }

    public void addVehicleId(String str, String str2, int i) {
        this.vehicleIds.add(str);
        this.gosNums.add(str2);
        this.arrivalTimes.add(Integer.valueOf(i));
    }

    public String getVehicleId(int i) {
        return this.vehicleIds.get(i);
    }

    public boolean hasVehId(String str) {
        return this.vehicleIds.contains(str);
    }

    public String getGosNum(String str) {
        for (int i = 0; i < this.vehicleIds.size(); i++) {
            if (this.vehicleIds.get(i).equals(str)) {
                return this.gosNums.get(i);
            }
        }
        return "";
    }

    public int getArrivalTime() {
        return this.arrivalTimes.get(0).intValue();
    }

    public void updateGosNum(int i, String str) {
        this.gosNums.set(i, str);
    }

    public String getStopName() {
        return this.stopName;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public void setLoaded(boolean z) {
        this.loaded = z;
    }

    public String getGosNums() {
        if (this.gosNums.get(0) == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(this.gosNums.get(0));
        for (int i = 1; i < this.gosNums.size(); i++) {
            sb.append(", ");
            sb.append(this.gosNums.get(i));
        }
        return sb.toString();
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return this.stopName.equals(((DownloadElement) obj).stopName);
    }

    public int hashCode() {
        return this.stopName.hashCode();
    }
}
