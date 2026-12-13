package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;
/* loaded from: classes.dex */
public class TransportRouteItem implements Parcelable {
    public static final Parcelable.Creator<TransportRouteItem> CREATOR = new Parcelable.Creator<TransportRouteItem>() { // from class: com.noillicedert.bus_unofficial_client.entities.TransportRouteItem.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TransportRouteItem createFromParcel(Parcel parcel) {
            return new TransportRouteItem(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TransportRouteItem[] newArray(int i) {
            return new TransportRouteItem[i];
        }
    };
    public String first;
    public int routeId;
    public String routeNum;
    public int routeType;
    public String second;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public TransportRouteItem(int i, int i2, String str, String str2, String str3) {
        this.routeId = i;
        this.routeType = i2;
        this.routeNum = str;
        this.first = str2;
        this.second = str3;
    }

    protected TransportRouteItem(Parcel parcel) {
        this.first = parcel.readString();
        this.second = parcel.readString();
        this.routeId = parcel.readInt();
        this.routeType = parcel.readInt();
        this.routeNum = parcel.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.first);
        parcel.writeString(this.second);
        parcel.writeInt(this.routeId);
        parcel.writeInt(this.routeType);
        parcel.writeString(this.routeNum);
    }
}
