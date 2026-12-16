package com.noillicedert.bus_unofficial_client.fragments;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.widget.TextViewCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamInsets;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamRouteRowA11y;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.activities.TransportLocationActivity;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.TransportRouteItem;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class TransportRoutesFragment extends Fragment {
    private TransportAdapter.ViewHolder.RecyclerItemClicks mClicks;
    private ArrayList<TransportRouteItem> mItems;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        RecyclerView recyclerView = (RecyclerView) layoutInflater.inflate(R.layout.fragment_stop_picker, viewGroup, false);
        this.mItems = getArguments().getParcelableArrayList("data");
        this.mClicks = new TransportAdapter.ViewHolder.RecyclerItemClicks() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportRoutesFragment$7jkewSl162NuNCqsGqsfrje5K7U
            @Override // com.noillicedert.bus_unofficial_client.fragments.TransportRoutesFragment.TransportAdapter.ViewHolder.RecyclerItemClicks
            public final void onViewClick(RouteId routeId) {
                TransportLocationActivity.start(TransportRoutesFragment.this.getContext(), routeId, false);
            }
        };
        setupRecyclerView(recyclerView);
        return recyclerView;
    }

    protected void setupRecyclerView(RecyclerView recyclerView) {
        Context context = recyclerView.getContext();
        if (WamLowVision.isEnabled(context)) {
            int extra = (int) (32.0f * context.getResources().getDisplayMetrics().density + 0.5f);
            recyclerView.setPadding(recyclerView.getPaddingLeft(), recyclerView.getPaddingTop(),
                    recyclerView.getPaddingRight(), recyclerView.getPaddingBottom() + extra);
        }
        WamInsets.padBottom(recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setHasFixedSize(true);
        boolean z = WamSettings.isNightNow(context);
        ArrayList<TransportRouteItem> arrayList = this.mItems;
        if (arrayList == null || arrayList.size() == 0) {
            recyclerView.setContentDescription("Маршрутов не найдено");
            return;
        }
        int textColor = Storage.getTransportColor(context, arrayList.get(0).routeType, true);
        int strokeColor = Storage.getTransportColor(context, arrayList.get(0).routeType, z);
        recyclerView.setAdapter(new TransportAdapter(this.mItems, this.mClicks, textColor,
                Storage.getTransportRouteDrawable(strokeColor)));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
    }

    /* loaded from: classes.dex */
    public static class TransportAdapter extends RecyclerView.Adapter<TransportAdapter.ViewHolder> {
        private ViewHolder.RecyclerItemClicks mClicks;
        private int mColor;
        private Drawable mDrawable;
        private ArrayList<TransportRouteItem> mItems;

        TransportAdapter(ArrayList<TransportRouteItem> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks, int i, Drawable drawable) {
            this.mItems = arrayList;
            this.mClicks = recyclerItemClicks;
            this.mColor = i;
            this.mDrawable = drawable;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_transport, viewGroup, false), this.mClicks);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ViewHolder viewHolder, int i) {
            TransportRouteItem transportRouteItem = this.mItems.get(i);
            viewHolder.routeId = transportRouteItem.routeId;
            viewHolder.routeType = transportRouteItem.routeType;
            viewHolder.textView1.setText(transportRouteItem.first);
            viewHolder.textView2.setText(transportRouteItem.second);
            viewHolder.routeNum.setText(transportRouteItem.routeNum);
            WamRouteRowA11y.label(viewHolder.itemView, viewHolder.routeNum, viewHolder.textView1, viewHolder.textView2);
            if (WamLowVision.isEnabled(viewHolder.routeNum.getContext())) {
                WamLowVision.styleRouteBadge(viewHolder.routeNum);
            } else {
                viewHolder.routeNum.setTextColor(this.mColor);
                Storage.setTextViewBackground(viewHolder.routeNum, this.mDrawable);
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.mItems.size();
        }

        /* loaded from: classes.dex */
        public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
            RecyclerItemClicks mItemClicks;
            public int routeId;
            TextView routeNum;
            public int routeType;
            TextView textView1;
            TextView textView2;

            /* loaded from: classes.dex */
            public interface RecyclerItemClicks {
                void onViewClick(RouteId routeId);
            }

            public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
                super(view);
                this.textView1 = (TextView) view.findViewById(R.id.tr_item_text1);
                this.textView2 = (TextView) view.findViewById(R.id.tr_item_text2);
                this.routeNum = (TextView) view.findViewById(R.id.num_icon);
                TextViewCompat.setAutoSizeTextTypeWithDefaults(this.routeNum, 1);
                TextViewCompat.setAutoSizeTextTypeUniformWithPresetSizes(this.routeNum, new int[]{18, 22, 26}, 2);
                this.mItemClicks = recyclerItemClicks;
                view.setOnClickListener(this);
            }

            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                this.mItemClicks.onViewClick(new RouteId(this.routeId, this.routeType));
            }
        }
    }
}
