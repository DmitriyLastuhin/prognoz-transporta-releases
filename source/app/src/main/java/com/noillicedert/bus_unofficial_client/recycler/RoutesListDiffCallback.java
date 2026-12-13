package com.noillicedert.bus_unofficial_client.recycler;

import androidx.recyclerview.widget.DiffUtil;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import java.util.ArrayList;
import kotlin.jvm.internal.Intrinsics;
/* compiled from: RoutesListDiffCallback.kt */
/* loaded from: classes.dex */
public final class RoutesListDiffCallback extends DiffUtil.Callback {
    private final ArrayList<RoutesList> newData;
    private final ArrayList<RoutesList> oldData;

    public RoutesListDiffCallback(ArrayList<RoutesList> oldData, ArrayList<RoutesList> newData) {
        Intrinsics.checkParameterIsNotNull(oldData, "oldData");
        Intrinsics.checkParameterIsNotNull(newData, "newData");
        this.oldData = oldData;
        this.newData = newData;
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areItemsTheSame(int i, int i2) {
        RoutesList routesList = this.oldData.get(i);
        Intrinsics.checkExpressionValueIsNotNull(routesList, "oldData[oldItemPosition]");
        long id = routesList.getId();
        RoutesList routesList2 = this.newData.get(i2);
        Intrinsics.checkExpressionValueIsNotNull(routesList2, "newData[newItemPosition]");
        return id == routesList2.getId();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getOldListSize() {
        return this.oldData.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getNewListSize() {
        return this.newData.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areContentsTheSame(int i, int i2) {
        RoutesList o = this.oldData.get(i);
        RoutesList n = this.newData.get(i2);
        Intrinsics.checkExpressionValueIsNotNull(o, "o");
        String name = o.getName();
        Intrinsics.checkExpressionValueIsNotNull(n, "n");
        return Intrinsics.areEqual(name, n.getName()) && Intrinsics.areEqual(o.getDescription(), n.getDescription());
    }
}
