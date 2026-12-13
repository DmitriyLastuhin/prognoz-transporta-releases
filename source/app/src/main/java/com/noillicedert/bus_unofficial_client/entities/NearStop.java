package com.noillicedert.bus_unofficial_client.entities;
/* loaded from: classes.dex */
public class NearStop implements Comparable<NearStop> {
    private int distance;
    private boolean isFavorite;
    private NewStop stop;

    public NearStop(int i, NewStop newStop, boolean z) {
        this.distance = i;
        this.stop = newStop;
        this.isFavorite = z;
    }

    public int getDistance() {
        return this.distance;
    }

    public NewStop getStop() {
        return this.stop;
    }

    public boolean isFavorite() {
        return this.isFavorite;
    }

    @Override // java.lang.Comparable
    public int compareTo(NearStop nearStop) {
        return Integer.valueOf(this.distance).compareTo(Integer.valueOf(nearStop.getDistance()));
    }
}
