package com.noillicedert.bus_unofficial_client.recycler;

import androidx.recyclerview.widget.DiffUtil;
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class FavoriteStopDiffCallback extends DiffUtil.Callback {
    private ArrayList<FavoriteStop> newDataSet;
    private ArrayList<FavoriteStop> oldDataSet;

    /* JADX INFO: Access modifiers changed from: package-private */
    public FavoriteStopDiffCallback(ArrayList<FavoriteStop> arrayList, ArrayList<FavoriteStop> arrayList2) {
        this.oldDataSet = arrayList;
        this.newDataSet = arrayList2;
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getOldListSize() {
        return this.oldDataSet.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public int getNewListSize() {
        return this.newDataSet.size();
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areItemsTheSame(int i, int i2) {
        return this.newDataSet.get(i2).getStopId().equals(this.oldDataSet.get(i).getStopId());
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areContentsTheSame(int i, int i2) {
        FavoriteStop favoriteStop = this.newDataSet.get(i2);
        FavoriteStop favoriteStop2 = this.oldDataSet.get(i);
        return favoriteStop.getNameToDisplay().equals(favoriteStop2.getNameToDisplay()) && favoriteStop.getDescriptionToDisplay().equals(favoriteStop2.getDescriptionToDisplay());
    }
}
