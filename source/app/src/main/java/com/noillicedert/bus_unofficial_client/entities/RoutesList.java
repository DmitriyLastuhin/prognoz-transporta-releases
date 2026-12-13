package com.noillicedert.bus_unofficial_client.entities;

import java.util.ArrayList;
import java.util.Iterator;
/* loaded from: classes.dex */
public class RoutesList extends ArrayList<NewRoute> {
    private String description;
    private long id;
    private String name;

    public RoutesList(long j, String str) {
        this.id = j;
        this.name = str;
    }

    public String getDescription() {
        return this.description;
    }

    public long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public void setDescription(String str) {
        this.description = str;
    }

    public boolean contains(NewRoute newRoute) {
        Iterator<NewRoute> it = iterator();
        while (it.hasNext()) {
            NewRoute next = it.next();
            if (next.getIntType() == newRoute.getIntType() && next.getNum().equals(newRoute.getNum())) {
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return obj != null && getClass() == obj.getClass() && super.equals(obj) && this.id == ((RoutesList) obj).id;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        return (super.hashCode() * 31) + ((int) (this.id ^ (this.id >>> 32)));
    }
}
