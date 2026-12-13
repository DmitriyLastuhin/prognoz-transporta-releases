package com.noillicedert.bus_unofficial_client.recycler;

import androidx.recyclerview.widget.DiffUtil;
import com.noillicedert.bus_unofficial_client.entities.NearStop;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class NearestStopDiffCallback extends DiffUtil.Callback {
    private ArrayList<NearStop> newData;
    private ArrayList<NearStop> oldData;

    /* JADX INFO: Access modifiers changed from: package-private */
    public NearestStopDiffCallback(ArrayList<NearStop> arrayList, ArrayList<NearStop> arrayList2) {
        this.oldData = arrayList;
        this.newData = arrayList2;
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
    public boolean areItemsTheSame(int i, int i2) {
        return this.oldData.get(i).getStop().getStopId().equals(this.newData.get(i2).getStop().getStopId());
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areContentsTheSame(int i, int i2) {
        NearStop nearStop = this.oldData.get(i);
        NearStop nearStop2 = this.newData.get(i2);
        return nearStop.getDistance() == nearStop2.getDistance() && nearStop.isFavorite() == nearStop2.isFavorite();
    }
}
