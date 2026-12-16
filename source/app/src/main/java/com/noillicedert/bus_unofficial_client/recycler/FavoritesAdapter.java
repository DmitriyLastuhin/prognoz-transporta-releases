package com.noillicedert.bus_unofficial_client.recycler;

import android.util.SparseBooleanArray;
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
import com.noillicedert.bus_unofficial_client.entities.FavoriteStop;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import java.util.ArrayList;
import java.util.Iterator;
/* loaded from: classes.dex */
public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.ViewHolder> {
    private ArrayList<FavoriteStop> mDataset;
    private OnAdapterListener mListener;
    private SparseBooleanArray mSelected = new SparseBooleanArray();

    /* loaded from: classes.dex */
    public interface OnAdapterListener {
        void onSelectionChanged(int i);

        void onStopDelete(StopId stopId);

        void onStopRename(StopId stopId);

        void onStopSelected(StopId stopId);
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener, Toolbar.OnMenuItemClickListener {
        TextView descriptionText;
        RecyclerItemClicks mItemClicks;
        TextView nameText;
        NewStop stop;
        Toolbar toolbar;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onLongClick(int i);

            void onMenuItemSelect(MenuItem menuItem, NewStop newStop);

            void onStopClick(int i, NewStop newStop);
        }

        public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.nameText = (TextView) view.findViewById(R.id.item_name);
            this.descriptionText = (TextView) view.findViewById(R.id.item_description);
            this.mItemClicks = recyclerItemClicks;
            view.setLongClickable(true);
            this.toolbar = (Toolbar) view.findViewById(R.id.item_toolbar);
            this.toolbar.inflateMenu(R.menu.item_fav_stop);
            MenuTintUtils.tintAllIcons(this.toolbar.getMenu(), this.nameText.getContext());
            this.toolbar.setOnMenuItemClickListener(this);
            this.toolbar.setOnClickListener(this);
            view.setOnClickListener(this);
            view.setOnLongClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.mItemClicks.onStopClick(getAdapterPosition(), this.stop);
        }

        @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
        public boolean onMenuItemClick(MenuItem menuItem) {
            this.mItemClicks.onMenuItemSelect(menuItem, this.stop);
            return false;
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            if (this.mItemClicks != null) {
                this.mItemClicks.onLongClick(getAdapterPosition());
                return true;
            }
            return true;
        }
    }

    public FavoritesAdapter(ArrayList<FavoriteStop> arrayList, OnAdapterListener onAdapterListener) {
        this.mDataset = arrayList;
        this.mListener = onAdapterListener;
    }

    public void updateDataset(ArrayList<FavoriteStop> arrayList) {
        DiffUtil.DiffResult calculateDiff = DiffUtil.calculateDiff(new FavoriteStopDiffCallback(this.mDataset, arrayList));
        this.mDataset = arrayList;
        calculateDiff.dispatchUpdatesTo(this);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_favorites, viewGroup, false), new ViewHolder.RecyclerItemClicks() { // from class: com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.1
            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.ViewHolder.RecyclerItemClicks
            public void onStopClick(int i2, NewStop newStop) {
                int selectedCount = FavoritesAdapter.this.getSelectedCount();
                if (selectedCount == 0) {
                    FavoritesAdapter.this.mListener.onStopSelected(newStop.getStopId());
                } else if (FavoritesAdapter.this.mSelected.get(i2)) {
                    FavoritesAdapter.this.mSelected.put(i2, false);
                    FavoritesAdapter.this.mListener.onSelectionChanged(selectedCount - 1);
                } else {
                    FavoritesAdapter.this.mSelected.put(i2, true);
                    FavoritesAdapter.this.mListener.onSelectionChanged(selectedCount + 1);
                }
                FavoritesAdapter.this.notifyItemChanged(i2);
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.ViewHolder.RecyclerItemClicks
            public void onMenuItemSelect(MenuItem menuItem, NewStop newStop) {
                if (FavoritesAdapter.this.mListener == null) {
                    return;
                }
                if (menuItem != null && menuItem.getItemId() == R.id.action_delete) {
                    FavoritesAdapter.this.mListener.onStopDelete(newStop.getStopId());
                    return;
                }
                FavoritesAdapter.this.mListener.onStopRename(newStop.getStopId());
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.FavoritesAdapter.ViewHolder.RecyclerItemClicks
            public void onLongClick(int i2) {
                if (FavoritesAdapter.this.getSelectedCount() == 0) {
                    FavoritesAdapter.this.mSelected.put(i2, true);
                    FavoritesAdapter.this.mListener.onSelectionChanged(1);
                    FavoritesAdapter.this.notifyItemChanged(i2);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getSelectedCount() {
        int i = 0;
        for (int i2 = 0; i2 < this.mSelected.size(); i2++) {
            if (this.mSelected.valueAt(i2)) {
                i++;
            }
        }
        return i;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        FavoriteStop favoriteStop = this.mDataset.get(i);
        viewHolder.nameText.setText(favoriteStop.getNameToDisplay());
        viewHolder.descriptionText.setText(favoriteStop.getDescriptionToDisplay());
        String rowDescription = WamRowText.join(
                favoriteStop.getNameToDisplay(), favoriteStop.getDescriptionToDisplay());
        viewHolder.itemView.setContentDescription(rowDescription);
        String context = rowDescription == null ? favoriteStop.getNameToDisplay() : rowDescription;
        MenuItem editItem = viewHolder.toolbar.getMenu().findItem(R.id.action_edit);
        if (editItem != null) {
            editItem.setContentDescription("Редактировать остановку " + context);
        }
        MenuItem deleteItem = viewHolder.toolbar.getMenu().findItem(R.id.action_delete);
        if (deleteItem != null) {
            deleteItem.setContentDescription("Удалить остановку " + context + " из избранного");
        }
        WamA11yActions.clearActionTooltips(viewHolder.toolbar,
                R.id.action_edit, R.id.action_delete);
        viewHolder.stop = favoriteStop;
        viewHolder.itemView.setActivated(this.mSelected.get(i));
        final int position = i;
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_rename_favorite,
                "Переименовать остановку " + context,
                new Runnable() {
                    @Override
                    public void run() {
                        viewHolder.mItemClicks.onMenuItemSelect(null, favoriteStop);
                    }
                });
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_select_favorite,
                "Выбрать остановку " + context + " для действий",
                new Runnable() {
                    @Override
                    public void run() {
                        viewHolder.mItemClicks.onLongClick(position);
                    }
                });
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_delete_favorite,
                "Удалить остановку " + context + " из избранного",
                new Runnable() {
                    @Override
                    public void run() {
                        FavoritesAdapter.this.mListener.onStopDelete(favoriteStop.getStopId());
                    }
                });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.mDataset == null) {
            return 0;
        }
        return this.mDataset.size();
    }

    public ArrayList<FavoriteStop> getDataset() {
        return this.mDataset;
    }

    public void clearSelection() {
        this.mSelected.clear();
        notifyDataSetChanged();
    }

    public void deleteSelectedItems() {
        ArrayList<Integer> selectedItems = getSelectedItems();
        for (int size = selectedItems.size() - 1; size >= 0; size--) {
            this.mDataset.remove(this.mDataset.get(selectedItems.get(size).intValue()));
            notifyItemRemoved(selectedItems.get(size).intValue());
        }
        this.mSelected.clear();
        this.mListener.onSelectionChanged(0);
    }

    private ArrayList<Integer> getSelectedItems() {
        ArrayList<Integer> arrayList = new ArrayList<>();
        for (int i = 0; i < this.mSelected.size(); i++) {
            if (this.mSelected.valueAt(i)) {
                arrayList.add(Integer.valueOf(this.mSelected.keyAt(i)));
            }
        }
        return arrayList;
    }

    public void moveItemsUp() {
        Iterator<Integer> it = getSelectedItems().iterator();
        while (it.hasNext()) {
            Integer next = it.next();
            if (next.intValue() != 0) {
                this.mDataset.add(next.intValue() - 1, this.mDataset.remove(next.intValue()));
                notifyItemMoved(next.intValue(), next.intValue() - 1);
                this.mSelected.put(next.intValue() - 1, true);
                this.mSelected.put(next.intValue(), false);
            }
        }
    }

    public void moveItemsDown() {
        ArrayList<Integer> selectedItems = getSelectedItems();
        for (int size = selectedItems.size() - 1; size >= 0; size--) {
            int intValue = selectedItems.get(size).intValue();
            if (intValue != this.mDataset.size() - 1) {
                int i = intValue + 1;
                this.mDataset.add(i, this.mDataset.remove(intValue));
                notifyItemMoved(intValue, i);
                this.mSelected.put(intValue, false);
                this.mSelected.put(i, true);
            }
        }
    }
}
