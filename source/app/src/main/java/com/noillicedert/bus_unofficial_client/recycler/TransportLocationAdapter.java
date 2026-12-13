package com.noillicedert.bus_unofficial_client.recycler;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.constraintlayout.widget.Group;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamRowA11y;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.entities.TransportInfo;import com.noillicedert.bus_unofficial_client.entities.TransportLocation.DownloadElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.ForecastDownloadElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.ForecastElement;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationArray;
import com.noillicedert.bus_unofficial_client.entities.TransportLocation.TransportLocationElement;
import com.noillicedert.bus_unofficial_client.recycler.TransportLocationAdapter;
import java.util.Iterator;
import java.util.TreeMap;
/* loaded from: classes.dex */
public class TransportLocationAdapter extends RecyclerView.Adapter<TransportLocationAdapter.ViewHolder> {
    private ViewHolder.RecyclerItemClicks mClicks;
    private TransportLocationArray mData;

    public TransportLocationAdapter(TransportLocationArray transportLocationArray, ViewHolder.RecyclerItemClicks recyclerItemClicks) {
        this.mData = transportLocationArray;
        this.mClicks = recyclerItemClicks;
        setHasStableIds(true);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        TransportLocationElement element = this.mData.getElement(i);
        if (element.getType() == 1) {
            return stopId(((ForecastElement) element).getStop().getStopId());
        }
        if (element.getType() == 3) {
            return stopId(((ForecastDownloadElement) element).getForecastElement().getStop().getStopId());
        }
        if (element.getType() == 2) {
            return 0x200000000L ^ ((DownloadElement) element).getStopName().hashCode();
        }
        return RecyclerView.NO_ID;
    }

    private static long stopId(StopId stopId) {
        return (((long) stopId.getIntType()) << 32) ^ (stopId.getId() & 0xffffffffL);
    }

    public void forecastLoaded(String str, TreeMap<Integer, NewStop> treeMap) {
        TransportLocationArray copy = this.mData.copy();
        copy.addForecastToList(str, treeMap);
        changeDataSet(copy);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_transport_location, viewGroup, false), this.mClicks);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        TransportLocationElement element = this.mData.getElement(i);
        if (element.getType() == 2) {
            bindDownloadElementInfo(viewHolder, (DownloadElement) element);
            viewHolder.vehicleStr.setVisibility(8);
            viewHolder.progressBar.setVisibility(4);
        } else if (element.getType() == 1) {
            bindForecastElementInfo(viewHolder, null, (ForecastElement) element);
            viewHolder.progressBar.setVisibility(4);
            viewHolder.forecastButton.setVisibility(4);
            viewHolder.vehicleStr.setVisibility(0);
        } else if (element.getType() == 3) {
            ForecastDownloadElement forecastDownloadElement = (ForecastDownloadElement) element;
            DownloadElement downloadElement = forecastDownloadElement.getDownloadElement();
            ForecastElement forecastElement = forecastDownloadElement.getForecastElement();
            bindDownloadElementInfo(viewHolder, downloadElement);
            bindForecastElementInfo(viewHolder, downloadElement, forecastElement);
            viewHolder.progressBar.setVisibility(4);
            viewHolder.vehicleStr.setVisibility(0);
        }
        WamRowA11y.apply(viewHolder.itemView);
    }

    private void bindForecastElementInfo(ViewHolder viewHolder, DownloadElement downloadElement, ForecastElement forecastElement) {
        NewStop stop = forecastElement.getStop();
        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        if (downloadElement != null) {
            sb.append(downloadElement.getGosNums());
            sb.append("\n");
            sb2.append("Сейчас\n");
        }
        Iterator<TransportInfo> it = forecastElement.getTransportsInfo().iterator();
        while (it.hasNext()) {
            TransportInfo next = it.next();
            sb.append(next.gosNum);
            sb.append('\n');
            sb2.append("Через ");
            sb2.append(next.time);
            sb2.append(" мин.\n");
        }
        viewHolder.stopId = stop.getStopId();
        viewHolder.nameTv.setText(stop.getName());
        viewHolder.descriptionTv.setText(stop.getDescr());
        viewHolder.gosMumTv.setText(sb.toString().trim());
        viewHolder.timeTv.setText(sb2.toString().trim());
    }

    private void bindDownloadElementInfo(ViewHolder viewHolder, DownloadElement downloadElement) {
        viewHolder.nameTv.setText(downloadElement.getStopName());
        viewHolder.vehId = downloadElement.getVehicleId(0);
        viewHolder.descriptionTv.setText(downloadElement.getGosNums());
        viewHolder.stopId = null;
        if (downloadElement.isLoaded()) {
            viewHolder.progressBar.setVisibility(4);
            viewHolder.forecastButton.setVisibility(4);
            viewHolder.progressBar.setVisibility(4);
            return;
        }
        viewHolder.forecastButton.setVisibility(0);
        viewHolder.progressBar.setVisibility(4);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mData.size();
    }

    public void changeDataSet(TransportLocationArray transportLocationArray) {
        DiffUtil.DiffResult calculateDiff = DiffUtil.calculateDiff(new RouteForecastDiffCallback(this.mData, transportLocationArray));
        this.mData = transportLocationArray;
        calculateDiff.dispatchUpdatesTo(this);
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView descriptionTv;
        ImageView forecastButton;
        TextView gosMumTv;
        RecyclerItemClicks mClicks;
        TextView nameTv;
        ProgressBar progressBar;
        StopId stopId;
        TextView timeTv;
        String vehId;
        Group vehicleStr;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onDownloadButtonClicked(String str);

            void onItemClick(StopId stopId);
        }

        public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.nameTv = (TextView) view.findViewById(R.id.stop_name);
            this.descriptionTv = (TextView) view.findViewById(R.id.stop_description);
            this.gosMumTv = (TextView) view.findViewById(R.id.stop_gos_num);
            this.timeTv = (TextView) view.findViewById(R.id.stop_time);
            ImageView imageView = (ImageView) view.findViewById(R.id.imageButton);
            this.forecastButton = imageView;
            imageView.setContentDescription("Показать прогноз");
            this.progressBar = (ProgressBar) view.findViewById(R.id.progressBar);
            this.vehicleStr = (Group) view.findViewById(R.id.veh_str);
            this.mClicks = recyclerItemClicks;
            this.forecastButton.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$TransportLocationAdapter$ViewHolder$tVDHF9PJDDVdpaTSS3P4uyArhaw
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    TransportLocationAdapter.ViewHolder.lambda$new$0(TransportLocationAdapter.ViewHolder.this, view2);
                }
            });
            view.setOnClickListener(this);
        }

        public static /* synthetic */ void lambda$new$0(ViewHolder viewHolder, View view) {
            viewHolder.forecastButton.setVisibility(4);
            viewHolder.progressBar.setVisibility(0);
            viewHolder.mClicks.onDownloadButtonClicked(viewHolder.vehId);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (this.stopId != null) {
                this.mClicks.onItemClick(this.stopId);
            }
        }
    }
}
