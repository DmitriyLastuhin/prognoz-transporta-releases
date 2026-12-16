package com.noillicedert.bus_unofficial_client.recycler;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yActions;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.entities.NearStop;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopId;
import com.noillicedert.bus_unofficial_client.recycler.NearestAdapter;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import java.util.ArrayList;
/* loaded from: classes.dex */
public class NearestAdapter extends RecyclerView.Adapter<NearestAdapter.ViewHolder> {
    private static Drawable filledStar;
    private static Drawable outlinedStar;
    private ViewHolder.RecyclerItemClicks mClicks;
    private ArrayList<NearStop> mDataSet;

    public NearestAdapter(ArrayList<NearStop> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks, Context context) {
        this.mDataSet = arrayList;
        this.mClicks = recyclerItemClicks;
        filledStar = Storage.getColoredDrawable(context, R.drawable.all_starfilled_24dp, R.color.favorite);
        outlinedStar = Storage.getThemedDrawable(context, R.drawable.all_staroutlined_24dp);
        setHasStableIds(true);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        StopId stopId = this.mDataSet.get(i).getStop().getStopId();
        return (((long) stopId.getIntType()) << 32) ^ (stopId.getId() & 0xffffffffL);
    }

    public void changeData(ArrayList<NearStop> arrayList) {
        DiffUtil.DiffResult calculateDiff = DiffUtil.calculateDiff(new NearestStopDiffCallback(this.mDataSet, arrayList));
        this.mDataSet = arrayList;
        calculateDiff.dispatchUpdatesTo(this);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_nearest, viewGroup, false), this.mClicks);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        NearStop nearStop = this.mDataSet.get(i);
        NewStop stop = nearStop.getStop();
        int distance = nearStop.getDistance();
        viewHolder.isFav = nearStop.isFavorite();
        viewHolder.nameText.setText(stop.getName());
        viewHolder.descriptionText.setText(stop.getDescr());
        viewHolder.distance.setText(viewHolder.distance.getContext().getString(R.string.nearest_icon_text, Integer.valueOf(distance)));
        viewHolder.stop = stop;
        String distanceText = viewHolder.distance.getText() == null
                ? "" : viewHolder.distance.getText().toString().replace('\n', ' ').trim();
        ImageView imageView = viewHolder.favIcon;
        String favoriteLabel = favoriteLabel(stop, distanceText, viewHolder.isFav);
        if (viewHolder.isFav) {
            imageView.setImageDrawable(filledStar);
        } else {
            imageView.setImageDrawable(outlinedStar);
        }
        setDescriptionIfChanged(imageView, favoriteLabel);
        WamA11yActions.setFavoriteAction(viewHolder.itemView, imageView, favoriteLabel);
    }

    private static String favoriteLabel(NewStop stop, String distanceText, boolean favorite) {
        StringBuilder sb = new StringBuilder(favorite
                ? "Убрать остановку " : "Добавить остановку ");
        sb.append(stop.getName());
        String descr = stop.getDescr() == null ? "" : stop.getDescr().trim();
        String distance = distanceText == null ? "" : distanceText.trim();
        if (descr.length() > 0 || distance.length() > 0) {
            sb.append(" (");
            if (descr.length() > 0) {
                sb.append(descr);
            }
            if (distance.length() > 0) {
                if (descr.length() > 0) {
                    sb.append(", ");
                }
                sb.append(distance);
            }
            sb.append(")");
        }
        sb.append(favorite ? " из избранного" : " в избранное");
        return sb.toString();
    }

    private static void setDescriptionIfChanged(ImageView view, String description) {
        CharSequence current = view.getContentDescription();
        if (current == null || !description.contentEquals(current)) {
            view.setContentDescription(description);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mDataSet.size();
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView descriptionText;
        TextView distance;
        ImageView favIcon;
        boolean isFav;
        RecyclerItemClicks mItemClicks;
        TextView nameText;
        public NewStop stop;

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onAddToFavorites(NewStop newStop);

            void onViewClick(View view, NewStop newStop);
        }

        public ViewHolder(View view, RecyclerItemClicks recyclerItemClicks) {
            super(view);
            this.nameText = (TextView) view.findViewById(R.id.item_name);
            this.descriptionText = (TextView) view.findViewById(R.id.item_description);
            this.distance = (TextView) view.findViewById(R.id.distanceText);
            Storage.setTextViewBackground(this.distance, Storage.getTransportDrawable(ContextCompat.getColor(this.distance.getContext(), R.color.accent)));
            this.distance.setTextColor(WamLowVision.BLACK);
            if (WamLowVision.isEnabled(this.distance.getContext())) {
                Storage.setTextViewBackground(this.distance, Storage.getTransportDrawable(WamLowVision.HIGH_CONTRAST_ACCENT));
            }
            view.setOnClickListener(this);
            this.mItemClicks = recyclerItemClicks;
            ImageView imageView = (ImageView) view.findViewById(R.id.favicon);
            this.favIcon = imageView;
            imageView.setContentDescription("Добавить в избранное");
            this.favIcon.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$NearestAdapter$ViewHolder$dUIzlj_hG-fU11zBXx4k3d4Zp98
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    NearestAdapter.ViewHolder.lambda$new$0(NearestAdapter.ViewHolder.this, view2);
                }
            });
        }

        public static /* synthetic */ void lambda$new$0(ViewHolder viewHolder, View view) {
            ImageView imageView = (ImageView) view;
            if (viewHolder.isFav) {
                imageView.setImageDrawable(NearestAdapter.outlinedStar);
            } else {
                imageView.setImageDrawable(NearestAdapter.filledStar);
            }
            viewHolder.isFav = !viewHolder.isFav;
            String distanceText = viewHolder.distance.getText() == null
                    ? "" : viewHolder.distance.getText().toString().replace('\n', ' ').trim();
            String label = NearestAdapter.favoriteLabel(
                    viewHolder.stop, distanceText, viewHolder.isFav);
            viewHolder.favIcon.setContentDescription(label);
            WamA11yActions.setFavoriteAction(viewHolder.itemView, viewHolder.favIcon, label);
            viewHolder.mItemClicks.onAddToFavorites(viewHolder.stop);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.mItemClicks.onViewClick(view, this.stop);
        }
    }
}
