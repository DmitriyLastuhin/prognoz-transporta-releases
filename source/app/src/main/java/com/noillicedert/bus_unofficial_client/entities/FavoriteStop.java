package com.noillicedert.bus_unofficial_client.entities;
/* loaded from: classes.dex */
public class FavoriteStop extends NewStop {
    private RoutesList filter;
    private String newDescription;
    private String newName;
    private int orderNum;

    public FavoriteStop(NewStop newStop, RoutesList routesList, String str, String str2) {
        super(newStop);
        this.filter = routesList;
        this.newName = str;
        this.newDescription = str2;
    }

    public FavoriteStop(NewStop newStop, RoutesList routesList, int i, String str, String str2) {
        this(newStop, routesList, str, str2);
        this.orderNum = i;
    }

    public RoutesList getFilter() {
        return this.filter;
    }

    public int getOrderNum() {
        return this.orderNum;
    }

    public void setOrderNum(int i) {
        this.orderNum = i;
    }

    public String getNewName() {
        return this.newName;
    }

    public boolean isNewNameExists() {
        return this.newName != null;
    }

    public String getNewDescription() {
        return this.newDescription;
    }

    public boolean isNewDescriptionExists() {
        return this.newDescription != null;
    }

    public void setNewName(String str) {
        this.newName = str;
    }

    public void setNewDescription(String str) {
        this.newDescription = str;
    }

    public String getNameToDisplay() {
        return isNewNameExists() ? getNewName() : getName();
    }

    public String getDescriptionToDisplay() {
        return isNewDescriptionExists() ? getNewDescription() : getDescr();
    }
}
