package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Arrays;
/* loaded from: classes.dex */
public class StopId implements Parcelable {
    public static final Parcelable.Creator<StopId> CREATOR = new Parcelable.Creator<StopId>() { // from class: com.noillicedert.bus_unofficial_client.entities.StopId.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StopId createFromParcel(Parcel parcel) {
            return new StopId(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StopId[] newArray(int i) {
            return new StopId[i];
        }
    };
    private int id;
    private String type;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public StopId(int i, String str) {
        this.id = i;
        this.type = str;
    }

    protected StopId(Parcel parcel) {
        this.id = parcel.readInt();
        this.type = parcel.readString();
    }

    public int getId() {
        return this.id;
    }

    public String getType() {
        return this.type;
    }

    public int getIntType() {
        return this.type.equals("1") ? 1 : 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.id);
        parcel.writeString(this.type);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        StopId stopId = (StopId) obj;
        return this.id == stopId.id && this.type.equals(stopId.type);
    }

    public int hashCode() {
        return Arrays.hashCode(new Object[]{Integer.valueOf(this.id), this.type});
    }
}
