package com.noillicedert.bus_unofficial_client.recycler;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamTripStops;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Список оставшихся остановок выбранного рейса. Каждая строка — один
 * доступный для TalkBack элемент с полным описанием.
 */
public class TripStopAdapter extends RecyclerView.Adapter<TripStopAdapter.Holder> {
    private List<WamTripStops.Stop> stops = Collections.emptyList();

    public void setStops(List<WamTripStops.Stop> newStops) {
        this.stops = newStops == null
                ? Collections.<WamTripStops.Stop>emptyList()
                : new ArrayList<>(newStops);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_trip_stop, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        WamTripStops.Stop stop = this.stops.get(position);
        int count = this.stops.size();
        holder.name.setText(stop.name);
        holder.meta.setText(WamTripStops.rowLabel(position, count) + " · "
                + WamTripStops.arrivalText(stop.arrtSeconds));
        holder.itemView.setContentDescription(
                WamTripStops.rowDescription(position, count, stop));
    }

    @Override
    public int getItemCount() {
        return this.stops.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView meta;

        Holder(View view) {
            super(view);
            this.name = (TextView) view.findViewById(R.id.trip_stop_name);
            this.meta = (TextView) view.findViewById(R.id.trip_stop_meta);
        }
    }
}
