package com.noillicedert.bus_unofficial_client.recycler;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.core.widget.CompoundButtonCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamMapA11y;
import com.noillicedert.bus_unofficial_client.WamRowText;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import java.util.ArrayList;
import java.util.List;
/* loaded from: classes.dex */
public class RouteCheckBoxesAdapter extends RecyclerView.Adapter<RouteCheckBoxesAdapter.ViewHolder> {
    private ColorStateList color;
    private ArrayList<NewRoute> mChecked;
    private ViewHolder.RecyclerItemClicks mClicks;
    private ArrayList<NewRoute> mDataset;

    /* loaded from: classes.dex */
    public interface OnChecboxesSelected {
        void allChecked();

        void nonAllChecked();
    }

    public RouteCheckBoxesAdapter(ArrayList<NewRoute> arrayList, List<NewRoute> list, int i, final OnChecboxesSelected onChecboxesSelected) {
        this.mDataset = arrayList;
        this.mChecked = new ArrayList<>(list);
        if (isAllChecked()) {
            onChecboxesSelected.allChecked();
        }
        this.mClicks = new ViewHolder.RecyclerItemClicks() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$RouteCheckBoxesAdapter$EXLDL-IIvwrbDDADFtBtdIGamhk
            @Override // com.noillicedert.bus_unofficial_client.recycler.RouteCheckBoxesAdapter.ViewHolder.RecyclerItemClicks
            public final void onItemClick(NewRoute newRoute, boolean z) {
                RouteCheckBoxesAdapter.lambda$new$0(RouteCheckBoxesAdapter.this, onChecboxesSelected, newRoute, z);
            }
        };
        this.color = new ColorStateList(new int[][]{new int[]{16842910}}, new int[]{i});
    }

    public static /* synthetic */ void lambda$new$0(RouteCheckBoxesAdapter routeCheckBoxesAdapter, OnChecboxesSelected onChecboxesSelected, NewRoute newRoute, boolean z) {
        if (routeCheckBoxesAdapter.mChecked.contains(newRoute)) {
            routeCheckBoxesAdapter.mChecked.remove(newRoute);
        } else {
            routeCheckBoxesAdapter.mChecked.add(newRoute);
        }
        if (routeCheckBoxesAdapter.isAllChecked()) {
            onChecboxesSelected.allChecked();
        } else {
            onChecboxesSelected.nonAllChecked();
        }
    }

    private boolean isAllChecked() {
        return this.mChecked.size() == this.mDataset.size();
    }

    public ArrayList<NewRoute> getCheckedRoutes() {
        return this.mChecked;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_route_checkbox, viewGroup, false), this.color, this.mClicks);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        NewRoute newRoute = this.mDataset.get(i);
        viewHolder.route = newRoute;
        viewHolder.checkBox.setText(newRoute.getNum());
        viewHolder.checkBox.setContentDescription(WamRowText.join(newRoute.getNum(), WamMapA11y.typeName(newRoute.getIntType())));
        viewHolder.checkBox.setChecked(isChecked(newRoute));
    }

    public void checkAll() {
        this.mChecked.clear();
        this.mChecked.addAll(this.mDataset);
        notifyDataSetChanged();
    }

    public void unCheckAll() {
        this.mChecked.clear();
        notifyDataSetChanged();
    }

    private boolean isChecked(NewRoute newRoute) {
        return this.mChecked.contains(newRoute);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mDataset.size();
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public AppCompatCheckBox checkBox;
        private RecyclerItemClicks itemClicks;
        public NewRoute route;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onItemClick(NewRoute newRoute, boolean z);
        }

        public ViewHolder(View view, ColorStateList colorStateList, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.itemClicks = recyclerItemClicks;
            this.checkBox = (AppCompatCheckBox) view.findViewById(R.id.checkBox);
            CompoundButtonCompat.setButtonTintList(this.checkBox, colorStateList);
            this.checkBox.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.itemClicks.onItemClick(this.route, this.checkBox.isChecked());
        }
    }
}
