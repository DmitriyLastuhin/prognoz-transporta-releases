package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;

import com.noillicedert.bus_unofficial_client.utils.WamRouteTypes;
/* loaded from: classes.dex */
public class RouteId implements Parcelable {
    public static final Parcelable.Creator<RouteId> CREATOR = new Parcelable.Creator<RouteId>() { // from class: com.noillicedert.bus_unofficial_client.entities.RouteId.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RouteId createFromParcel(Parcel parcel) {
            return new RouteId(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RouteId[] newArray(int i) {
            return new RouteId[i];
        }
    };
    private int id;
    private int type;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public RouteId(int i, String str) {
        this.id = i;
        this.type = parseType(str);
    }

    public RouteId(int i, int i2) {
        this.id = i;
        this.type = i2;
    }

    protected RouteId(Parcel parcel) {
        this.id = parcel.readInt();
        this.type = parcel.readInt();
    }

    public int getId() {
        return this.id;
    }

    public int getIntType() {
        return this.type;
    }

    public String getStringType() {
        if (this.type == 1) {
            return "А";
        }
        if (this.type == 2) {
            return "М";
        }
        if (this.type == 4) {
            return "Т";
        }
        if (this.type == 8) {
            return "Тр";
        }
        return null;
    }

    public static int parseType(String str) {
        try {
            return WamRouteTypes.resolve(str);
        } catch (Throwable ignored) {
        }
        if (str.endsWith("р")) {
            return 8;
        }
        if (str.endsWith("Т")) {
            return 4;
        }
        if (str.endsWith("А")) {
            return 1;
        }
        return str.endsWith("М") ? 2 : 8;
    }

    public int getSimpleType() {
        return this.type == 8 ? 1 : 0;
    }

    public boolean equals(int i, String str) {
        return i == this.id && parseType(str) == this.type;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        RouteId routeId = (RouteId) obj;
        return this.id == routeId.id && this.type == routeId.type;
    }

    public int hashCode() {
        return (this.id * 31) + this.type;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.id);
        parcel.writeInt(this.type);
    }
}
