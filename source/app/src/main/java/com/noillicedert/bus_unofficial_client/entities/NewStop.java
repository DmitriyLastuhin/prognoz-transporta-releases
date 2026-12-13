package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class NewStop implements Parcelable {
    public static final Parcelable.Creator<NewStop> CREATOR = new Parcelable.Creator<NewStop>() { // from class: com.noillicedert.bus_unofficial_client.entities.NewStop.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewStop createFromParcel(Parcel parcel) {
            return new NewStop(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewStop[] newArray(int i) {
            return new NewStop[i];
        }
    };
    protected String descr;
    protected StopId id;
    protected int lat;
    protected int lng;
    protected String name;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public NewStop(int i, String str, String str2, String str3, int i2, int i3) {
        this.id = new StopId(i, str);
        this.name = str2;
        this.descr = str3;
        this.lat = i2;
        this.lng = i3;
    }

    public NewStop(NewStop newStop) {
        this.id = newStop.getStopId();
        this.name = newStop.getName();
        this.descr = newStop.getDescr();
        this.lat = newStop.getCoord().getLatitudeE6();
        this.lng = newStop.getCoord().getLongitudeE6();
    }

    protected NewStop(Parcel parcel) {
        this.name = parcel.readString();
        this.descr = parcel.readString();
        this.lat = parcel.readInt();
        this.lng = parcel.readInt();
        this.id = (StopId) parcel.readParcelable(StopId.class.getClassLoader());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.name);
        parcel.writeString(this.descr);
        parcel.writeInt(this.lat);
        parcel.writeInt(this.lng);
        parcel.writeParcelable(this.id, i);
    }

    @Deprecated
    public int getId() {
        return this.id.getId();
    }

    public StopId getStopId() {
        return this.id;
    }

    @Deprecated
    public String getType() {
        return this.id.getType();
    }

    public String getName() {
        String str = this.name;
        return str == null ? "" : str;
    }

    public String getDescr() {
        return this.descr;
    }

    public GeoPoint getCoord() {
        return new GeoPoint(this.lat, this.lng);
    }
}
