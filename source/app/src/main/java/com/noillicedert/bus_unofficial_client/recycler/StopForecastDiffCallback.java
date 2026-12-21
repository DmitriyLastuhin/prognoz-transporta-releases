package com.noillicedert.bus_unofficial_client.recycler;

import androidx.recyclerview.widget.DiffUtil;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import java.util.ArrayList;
/* loaded from: classes.dex */
class StopForecastDiffCallback extends DiffUtil.Callback {
    private ArrayList<ArrayList<Transport>> newDataSet;
    private ArrayList<ArrayList<Transport>> oldDataSet;

    /* JADX INFO: Access modifiers changed from: package-private */
    public StopForecastDiffCallback(ArrayList<ArrayList<Transport>> arrayList, ArrayList<ArrayList<Transport>> arrayList2) {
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
        // Один и тот же элемент списка — это маршрут, а не конкретное время
        // прибытия. Иначе каждое обновление прогноза (время уменьшилось)
        // считалось удалением и вставкой, и TalkBack терял фокус.
        Transport first = this.oldDataSet.get(i).get(0);
        Transport second = this.newDataSet.get(i2).get(0);
        return first.getUniqStr().equals(second.getUniqStr());
    }

    private boolean isTransportsSame(Transport transport, Transport transport2) {
        if (transport == null || transport2 == null) {
            return false;
        }
        return transport.getUniqStr().equals(transport2.getUniqStr())
                && transport.time == transport2.time
                && transport.getBoardNumber().equals(transport2.getBoardNumber())
                && safe(transport.stop).equals(safe(transport2.stop))
                && safe(transport.lastStop).equals(safe(transport2.lastStop))
                && (transport.direction == null ? "" : transport.direction)
                .equals(transport2.direction == null ? "" : transport2.direction);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    @Override // androidx.recyclerview.widget.DiffUtil.Callback
    public boolean areContentsTheSame(int i, int i2) {
        int size = this.oldDataSet.get(i).size();
        if (size == this.newDataSet.get(i2).size()) {
            ArrayList<Transport> arrayList = this.oldDataSet.get(i);
            ArrayList<Transport> arrayList2 = this.newDataSet.get(i2);
            for (int i3 = 0; i3 < size; i3++) {
                if (!isTransportsSame(arrayList.get(i3), arrayList2.get(i3))) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
