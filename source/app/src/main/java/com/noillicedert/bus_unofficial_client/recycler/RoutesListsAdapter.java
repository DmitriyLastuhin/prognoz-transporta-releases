package com.noillicedert.bus_unofficial_client.recycler;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yActions;
import com.noillicedert.bus_unofficial_client.WamRowText;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class RoutesListsAdapter extends RecyclerView.Adapter<RoutesListsAdapter.ViewHolder> {
    private ViewHolder.RecyclerItemClicks mClicks;
    private ArrayList<RoutesList> mDataset;

    public RoutesListsAdapter(ArrayList<RoutesList> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks) {
        this.mDataset = arrayList;
        this.mClicks = recyclerItemClicks;
    }

    public void setDataset(ArrayList<RoutesList> arrayList) {
        DiffUtil.DiffResult calculateDiff = DiffUtil.calculateDiff(new RoutesListDiffCallback(this.mDataset, arrayList));
        this.mDataset = arrayList;
        calculateDiff.dispatchUpdatesTo(this);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_routes_list, viewGroup, false), this.mClicks);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        RoutesList routesList = this.mDataset.get(i);
        viewHolder.nameText.setText(routesList.getName());
        viewHolder.descriptionText.setText(routesList.getDescription());
        viewHolder.itemView.setContentDescription(WamRowText.join(routesList.getName(), routesList.getDescription()));
        String listName = routesList.getName() == null ? "" : routesList.getName();
        MenuItem infoItem = viewHolder.toolbar.getMenu().findItem(R.id.action_routes);
        if (infoItem != null) {
            infoItem.setContentDescription("Маршруты списка " + listName);
        }
        MenuItem editMenuItem = viewHolder.toolbar.getMenu().findItem(R.id.action_edit);
        if (editMenuItem != null) {
            editMenuItem.setContentDescription("Редактировать список " + listName);
        }
        MenuItem deleteMenuItem = viewHolder.toolbar.getMenu().findItem(R.id.action_delete);
        if (deleteMenuItem != null) {
            deleteMenuItem.setContentDescription("Удалить список " + listName);
        }
        WamA11yActions.clearActionTooltips(viewHolder.toolbar,
                R.id.action_routes, R.id.action_edit, R.id.action_delete);
        viewHolder.list = routesList;
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_edit_routes_list,
                "Изменить название списка " + routesList.getName(),
                new Runnable() {
                    @Override
                    public void run() {
                        viewHolder.itemClicks.onEdit(routesList);
                    }
                });
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_delete_routes_list,
                "Удалить список " + routesList.getName(),
                new Runnable() {
                    @Override
                    public void run() {
                        viewHolder.itemClicks.onDelete(routesList);
                    }
                });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mDataset.size();
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, Toolbar.OnMenuItemClickListener {
        public TextView descriptionText;
        private RecyclerItemClicks itemClicks;
        public RoutesList list;
        public TextView nameText;
        public Toolbar toolbar;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onDelete(RoutesList routesList);

            void onEdit(RoutesList routesList);

            void onItemClick(RoutesList routesList);

            void onShowInfo(RoutesList routesList);
        }

        public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.nameText = (TextView) view.findViewById(R.id.item_name);
            this.descriptionText = (TextView) view.findViewById(R.id.item_description);
            this.itemClicks = recyclerItemClicks;
            view.setOnClickListener(this);
            this.toolbar = (Toolbar) view.findViewById(R.id.item_toolbar);
            this.toolbar.inflateMenu(R.menu.routes_list_item);
            MenuTintUtils.tintAllIcons(this.toolbar.getMenu(), this.nameText.getContext());
            this.toolbar.setOnMenuItemClickListener(this);
            this.toolbar.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.itemClicks.onItemClick(this.list);
        }

        @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
        public boolean onMenuItemClick(MenuItem menuItem) {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.action_delete) {
                this.itemClicks.onDelete(this.list);
                return false;
            } else if (itemId == R.id.action_edit) {
                this.itemClicks.onEdit(this.list);
                return false;
            } else if (itemId != R.id.action_routes) {
                return false;
            } else {
                this.itemClicks.onShowInfo(this.list);
                return false;
            }
        }
    }
}
