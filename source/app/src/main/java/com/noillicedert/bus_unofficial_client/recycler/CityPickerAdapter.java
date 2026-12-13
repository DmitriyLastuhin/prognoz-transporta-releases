package com.noillicedert.bus_unofficial_client.recycler;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamRowText;
import com.noillicedert.bus_unofficial_client.entities.CityUrl;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class CityPickerAdapter extends RecyclerView.Adapter<CityPickerAdapter.ViewHolder> {
    private ViewHolder.RecyclerItemClicks mClicks;
    public ArrayList<CityUrl> mDataset;

    public CityPickerAdapter(ArrayList<CityUrl> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks) {
        this.mDataset = arrayList;
        this.mClicks = recyclerItemClicks;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_city, viewGroup, false), this.mClicks);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        CityUrl cityUrl = this.mDataset.get(i);
        viewHolder.city = cityUrl;
        viewHolder.itemView.setContentDescription(WamRowText.join(cityUrl.getName(), null));
        viewHolder.nameText.setText(cityUrl.getName());
        viewHolder.descriptionText.setText(cityUrl.getUrl());
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mDataset.size();
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public CityUrl city;
        public TextView descriptionText;
        public RecyclerItemClicks mItemClicks;
        public TextView nameText;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onViewClick(View view, CityUrl cityUrl);
        }

        public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.nameText = (TextView) view.findViewById(R.id.name);
            this.descriptionText = (TextView) view.findViewById(R.id.description);
            this.mItemClicks = recyclerItemClicks;
            view.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.mItemClicks.onViewClick(view, this.city);
        }
    }
}
