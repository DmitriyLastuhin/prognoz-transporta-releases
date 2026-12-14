package com.noillicedert.bus_unofficial_client.entities;

import android.os.Parcel;
import android.os.Parcelable;
/* loaded from: classes.dex */
public class NewRoute implements Parcelable {
    public static final Parcelable.Creator<NewRoute> CREATOR = new Parcelable.Creator<NewRoute>() { // from class: com.noillicedert.bus_unofficial_client.entities.NewRoute.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewRoute createFromParcel(Parcel parcel) {
            return new NewRoute(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewRoute[] newArray(int i) {
            return new NewRoute[i];
        }
    };
    protected int fromStId;
    protected RouteId id;
    protected String name;
    protected String num;
    protected int toStId;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public NewRoute(int i, String str, String str2, String str3, int i2, int i3) {
        this.id = new RouteId(i, str);
        this.name = str2;
        this.num = str3;
        this.fromStId = i2;
        this.toStId = i3;
    }

    protected NewRoute(Parcel parcel) {
        this.id = (RouteId) parcel.readParcelable(RouteId.class.getClassLoader());
        this.name = parcel.readString();
        this.num = parcel.readString();
        this.fromStId = parcel.readInt();
        this.toStId = parcel.readInt();
    }

    public int getId() {
        return this.id.getId();
    }

    public RouteId getRouteId() {
        return this.id;
    }

    public String getType() {
        return this.id.getStringType();
    }

    public String getNum() {
        return this.num;
    }

    public String getName() {
        return this.name;
    }

    public int getFromStId() {
        return this.fromStId;
    }

    public int getToStId() {
        return this.toStId;
    }

    public int getIntType() {
        return this.id.getIntType();
    }

    public boolean isFirstOrLastStop(int i) {
        return this.fromStId == i || this.toStId == i;
    }

    public static NewRoute emptyRoute(int i, String str) {
        return new NewRoute(i, str, "Неизвестный", "Неизвестный", 0, 0);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeParcelable(this.id, i);
        parcel.writeString(this.name);
        parcel.writeString(this.num);
        parcel.writeInt(this.fromStId);
        parcel.writeInt(this.toStId);
    }
}
