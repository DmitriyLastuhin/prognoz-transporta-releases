package com.noillicedert.bus_unofficial_client.entities;

import java.util.ArrayList;
import java.util.Iterator;
/* loaded from: classes.dex */
public class MergedRoutesList {
    private ArrayList<RoutesList> emptyRoutesLists = new ArrayList<>();
    private ArrayList<NewRoute> routes = new ArrayList<>();

    public void addRoutesList(RoutesList routesList) {
        this.emptyRoutesLists.add(routesList);
    }

    public boolean containsRoutesList(long j) {
        Iterator<RoutesList> it = this.emptyRoutesLists.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == j) {
                return true;
            }
        }
        return false;
    }

    public long getRlIdAtIndex(int i) {
        return this.emptyRoutesLists.get(i).getId();
    }

    public int routesListCount() {
        return this.emptyRoutesLists.size();
    }

    public ArrayList<NewRoute> getRoutes() {
        return this.routes;
    }

    public void add(NewRoute newRoute) {
        this.routes.add(newRoute);
    }
}
