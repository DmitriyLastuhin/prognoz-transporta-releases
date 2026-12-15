package com.noillicedert.bus_unofficial_client.recycler;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yActions;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.recycler.ForecastListAdapter;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
/* loaded from: classes.dex */
public class ForecastListAdapter extends RecyclerView.Adapter<ForecastListAdapter.ViewHolder> {
    private Drawable downDrawable;
    private ViewHolder.RecyclerItemClicks mClicks;
    private boolean mDark;
    private ArrayList<ArrayList<Transport>> mDataset;
    private HashMap<RouteId, Boolean> openedPositions = new HashMap<>();
    private Drawable upDrawable;

    public ArrayList getDataset() {
        return this.mDataset;
    }

    public ForecastListAdapter(ArrayList<ArrayList<Transport>> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks, Context context, boolean z) {
        this.mDataset = arrayList;
        this.mClicks = recyclerItemClicks;
        this.mDark = z;
        this.upDrawable = Storage.getThemedDrawable(context, R.drawable.all_up_24dp);
        this.downDrawable = Storage.getThemedDrawable(context, R.drawable.all_down_24dp);
        setHasStableIds(true);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        Transport transport = this.mDataset.get(i).get(0);
        long type = transport.route.getIntType();
        return (type << 32) ^ (transport.route.getId() & 0xffffffffL);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        ViewHolder viewHolder = new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_forecast, viewGroup, false), this.mClicks, new ViewHolder.DropDownClick() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$ForecastListAdapter$93SjDZ2WwcYhxguuGnDcGF5fm_4
            @Override // com.noillicedert.bus_unofficial_client.recycler.ForecastListAdapter.ViewHolder.DropDownClick
            public final void onDrop(RouteId routeId, boolean z) {
                ForecastListAdapter.this.openedPositions.put(routeId, Boolean.valueOf(z));
            }
        });
        viewHolder.up = this.upDrawable;
        viewHolder.down = this.downDrawable;
        viewHolder.initButtonClick();
        return viewHolder;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        Transport transport = this.mDataset.get(i).get(0);
        NewRoute newRoute = transport.route;
        viewHolder.reset();
        TextView textView = viewHolder.nameTv;
        textView.setText(newRoute.getType() + "-" + newRoute.getNum());
        setColor(newRoute.getIntType(), viewHolder.nameTv);
        boolean z = true;
        viewHolder.timeTv.setText(transport.wamText(viewHolder.itemView.getContext()));
        viewHolder.numberTv.setText(transport.gosNum);
        viewHolder.stopTv.setText(transport.stop);
        WamForecastA11y.applyNoNumber(viewHolder.itemView, viewHolder.nameTv, viewHolder.numberTv, viewHolder.stopTv, viewHolder.timeTv);
        WamForecastA11y.appendDirection(viewHolder.itemView, transport.direction);
        viewHolder.route = newRoute;
        viewHolder.updateButtonA11y();
        viewHolder.updateReminderA11y();
        final ViewHolder reminderHolder = viewHolder;
        WamA11yActions.setAction(viewHolder.itemView, R.id.action_reminder,
                "Напоминание о маршруте " + newRoute.getType() + "-" + newRoute.getNum(),
                new Runnable() {
                    @Override
                    public void run() {
                        ForecastListAdapter.this.mClicks.onReminderClick(reminderHolder.route);
                    }
                });
        ArrayList<Transport> arrayList = this.mDataset.get(i);
        if (arrayList.size() > 1) {
            viewHolder.fillHolder(arrayList.subList(1, arrayList.size()));
            viewHolder.isOpen = this.openedPositions.containsKey(newRoute.getRouteId())
                    && this.openedPositions.get(newRoute.getRouteId()).booleanValue();
            if (viewHolder.isOpen) {
                viewHolder.openDropDown();
            } else {
                viewHolder.closeDropDown();
            }
            viewHolder.button.setVisibility(0);
            viewHolder.updateButtonA11y();
            final ViewHolder holder = viewHolder;
            String allTripsLabel = (viewHolder.isOpen ? "Скрыть" : "Показать")
                    + " все рейсы маршрута " + newRoute.getType() + "-" + newRoute.getNum();
            WamA11yActions.setAction(viewHolder.itemView, R.id.action_show_all_trips,
                    allTripsLabel, new Runnable() {
                        @Override
                        public void run() {
                            holder.button.performClick();
                        }
                    });
            return;
        }
        viewHolder.closeDropDown();
        viewHolder.button.setVisibility(8);
        viewHolder.updateButtonA11y();
        WamA11yActions.clearAction(viewHolder.itemView, R.id.action_show_all_trips);
    }

    private void setColor(int i, TextView textView) {
        Storage.setTextViewBackground(textView, Storage.getTransportDrawable(Storage.getTransportColor(textView.getContext(), i, this.mDark)));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mDataset.size();
    }

    public void updateData(ArrayList<ArrayList<Transport>> arrayList) {
        DiffUtil.DiffResult calculateDiff = DiffUtil.calculateDiff(new StopForecastDiffCallback(this.mDataset, arrayList));
        this.mDataset = arrayList;
        calculateDiff.dispatchUpdatesTo(this);
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageButton button;
        public ImageButton reminder;
        private Drawable down;
        private DropDownClick dropDownClick;
        boolean isOpen;
        Context mContext;
        TextView nameTv;
        TextView numberTv;
        public NewRoute route;
        TextView stopTv;
        private final TableLayout tabLayout;
        TextView timeTv;
        private Drawable up;

        /* loaded from: classes.dex */
        public interface DropDownClick {
            void onDrop(RouteId routeId, boolean z);
        }

        /* loaded from: classes.dex */
        public interface RecyclerItemClicks {
            void onItemClick(NewRoute newRoute);

            void onReminderClick(NewRoute newRoute);
        }

        public ViewHolder(View view, final RecyclerItemClicks recyclerItemClicks, DropDownClick dropDownClick) {
            super(view);
            this.mContext = view.getContext();
            this.nameTv = (TextView) view.findViewById(R.id.forecast_name);
            this.timeTv = (TextView) view.findViewById(R.id.forecast_time);
            this.stopTv = (TextView) view.findViewById(R.id.forecast_stop);
            this.numberTv = (TextView) view.findViewById(R.id.forecast_number);
            ImageButton imageButton = (ImageButton) view.findViewById(R.id.forecast_more);
            this.button = imageButton;
            imageButton.setContentDescription("Показать все рейсы");
            ImageButton reminderButton = (ImageButton) view.findViewById(R.id.forecast_reminder);
            this.reminder = reminderButton;
            if (reminderButton != null) {
                reminderButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view2) {
                        if (ForecastListAdapter.ViewHolder.this.route != null) {
                            recyclerItemClicks.onReminderClick(ForecastListAdapter.ViewHolder.this.route);
                        }
                    }
                });
            }
            this.tabLayout = (TableLayout) view.findViewById(R.id.forecast_table);
            this.dropDownClick = dropDownClick;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$ForecastListAdapter$ViewHolder$_cM5FGiV75l4Ktr6r1MRSW0cUQU
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    recyclerItemClicks.onItemClick(ForecastListAdapter.ViewHolder.this.route);
                }
            });
        }

        void initButtonClick() {
            this.button.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.recycler.-$$Lambda$ForecastListAdapter$ViewHolder$AT4Z7Fm9ZC8iHEYoszuSPJ2uJr8
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ForecastListAdapter.ViewHolder.lambda$initButtonClick$1(ForecastListAdapter.ViewHolder.this, view);
                }
            });
        }

        public static /* synthetic */ void lambda$initButtonClick$1(ViewHolder viewHolder, View view) {
            if (viewHolder.isOpen) {
                viewHolder.closeDropDown();
                viewHolder.isOpen = false;
            } else {
                viewHolder.openDropDown();
                viewHolder.isOpen = true;
            }
            viewHolder.updateButtonA11y();
            viewHolder.dropDownClick.onDrop(viewHolder.route.getRouteId(), viewHolder.isOpen);
        }

        void openDropDown() {
            this.tabLayout.setVisibility(0);
            ImageButton imageButton = this.button;
            imageButton.setImageDrawable(this.up);
            updateButtonA11y();
        }

        void closeDropDown() {
            this.tabLayout.setVisibility(8);
            ImageButton imageButton = this.button;
            imageButton.setImageDrawable(this.down);
            updateButtonA11y();
        }

        void updateButtonA11y() {
            if (this.button == null) {
                return;
            }
            String routeName = this.route == null
                    ? ""
                    : this.route.getType() + "-" + this.route.getNum();
            String suffix = routeName.length() == 0 ? "" : " маршрута " + routeName;
            this.button.setContentDescription(this.isOpen
                    ? "Скрыть все рейсы" + suffix
                    : "Показать все рейсы" + suffix);
        }

        void updateReminderA11y() {
            if (this.reminder == null) {
                return;
            }
            String routeName = this.route == null
                    ? ""
                    : this.route.getType() + "-" + this.route.getNum();
            String suffix = routeName.length() == 0 ? "" : " о маршруте " + routeName;
            this.reminder.setContentDescription("Напоминание" + suffix);
        }

        void fillHolder(List<Transport> list) {
            addFirstRow();
            for (Transport transport : list) {
                TableRow tableRow = new TableRow(this.mContext);
                TextView textView = new TextView(this.mContext);
                TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(-2, -2, 1.0f);
                layoutParams.setMargins(10, 0, 0, 0);
                textView.setText(transport.gosNum);
                textView.setLayoutParams(layoutParams);
                TextView textView2 = new TextView(this.mContext);
                textView2.setText(transport.wamText(textView2.getContext()));
                textView2.setLayoutParams(layoutParams);
                TextView textView3 = new TextView(this.mContext);
                textView3.setText(transport.stop);
                textView3.setLayoutParams(layoutParams);
                tableRow.addView(textView);
                tableRow.addView(textView2);
                tableRow.addView(textView3);
                this.tabLayout.addView(tableRow);
                WamForecastA11y.applyRowNoNumber(tableRow, textView, textView2, textView3);
                WamForecastA11y.appendDirection(tableRow, transport.direction);
            }
        }

        void reset() {
            this.tabLayout.removeAllViews();
        }

        void addFirstRow() {
            TableRow tableRow = new TableRow(this.mContext);
            TextView textView = new TextView(this.mContext);
            TableRow.LayoutParams layoutParams = new TableRow.LayoutParams(-2, -2, 1.0f);
            layoutParams.setMargins(10, 0, 0, 0);
            textView.setText("Номер");
            textView.setLayoutParams(layoutParams);
            TextView textView2 = new TextView(this.mContext);
            textView2.setText("Время");
            textView2.setLayoutParams(layoutParams);
            TextView textView3 = new TextView(this.mContext);
            textView3.setText("Текущая остановка");
            textView3.setLayoutParams(layoutParams);
            tableRow.addView(textView);
            tableRow.addView(textView2);
            tableRow.addView(textView3);
            WamForecastA11y.applyRow(tableRow, textView, textView2, textView3);
            this.tabLayout.addView(tableRow);
        }
    }
}
