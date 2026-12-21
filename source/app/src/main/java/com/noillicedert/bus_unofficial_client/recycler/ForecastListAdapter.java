package com.noillicedert.bus_unofficial_client.recycler;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamA11yActions;
import com.noillicedert.bus_unofficial_client.activities.TripStopsActivity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
/* loaded from: classes.dex */
public class ForecastListAdapter extends RecyclerView.Adapter<ForecastListAdapter.ViewHolder> {
    private Drawable downDrawable;
    private ViewHolder.RecyclerItemClicks mClicks;
    private boolean mDark;
    private final String cityId;
    private ArrayList<ArrayList<Transport>> mDataset;
    private HashMap<RouteId, Boolean> openedPositions = new HashMap<>();
    /** Ключи рейсов, у которых раскрыты подробности. */
    private final HashSet<String> expandedTrips = new HashSet<>();
    private Drawable upDrawable;

    public ArrayList getDataset() {
        return this.mDataset;
    }

    public ForecastListAdapter(ArrayList<ArrayList<Transport>> arrayList, ViewHolder.RecyclerItemClicks recyclerItemClicks, Context context, boolean z, String cityId) {
        this.mDataset = arrayList;
        this.mClicks = recyclerItemClicks;
        this.mDark = z;
        this.cityId = cityId == null ? "" : cityId;
        this.upDrawable = Storage.getThemedDrawable(context, R.drawable.all_up_24dp,
                android.R.attr.textColorPrimary);
        this.downDrawable = Storage.getThemedDrawable(context, R.drawable.all_down_24dp,
                android.R.attr.textColorPrimary);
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
        ArrayList<Transport> trips = this.mDataset.get(i);
        Transport transport = trips.get(0);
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
        viewHolder.bindMainDetails(this, transport);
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
        if (trips.size() > 1) {
            viewHolder.fillHolder(this, trips.subList(1, trips.size()));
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
            setTripDetailsAction(viewHolder.itemView, viewHolder.detailsButton, transport,
                    this.expandedTrips.contains(WamTripDetails.key(transport)));
            return;
        }
        viewHolder.closeDropDown();
        viewHolder.button.setVisibility(4);
        viewHolder.updateButtonA11y();
        WamA11yActions.clearAction(viewHolder.itemView, R.id.action_show_all_trips);
        setTripDetailsAction(viewHolder.itemView, viewHolder.detailsButton, transport,
                this.expandedTrips.contains(WamTripDetails.key(transport)));
    }

    /**
     * Действие TalkBack «Подробности рейса» на строке рейса: ближайшего в строке
     * маршрута или одного из дополнительных рейсов. Подпись меняется вместе с
     * кнопкой, чтобы после раскрытия действие называлось «Свернуть подробности».
     */
    private void setTripDetailsAction(final View actionHost, final View toggle,
                                      Transport transport, boolean expanded) {
        if (actionHost == null || toggle == null) {
            return;
        }
        WamA11yActions.setAction(actionHost, R.id.action_trip_details,
                WamTripDetails.toggleSpeech(transport, expanded), new Runnable() {
                    @Override
                    public void run() {
                        toggle.performClick();
                    }
                });
    }

    /** Раскрыть или свернуть подробности одного рейса. */
    private void toggleTrip(View actionHost, View toggle, TextView details,
                            Button stopsButton, Transport transport) {
        if (transport == null) {
            return;
        }
        String key = WamTripDetails.key(transport);
        boolean expanded = !this.expandedTrips.contains(key);
        if (expanded) {
            this.expandedTrips.add(key);
        } else {
            this.expandedTrips.remove(key);
        }
        if (toggle instanceof ImageButton) {
            WamTripDetails.bindIconToggle((ImageButton) toggle, transport, expanded);
        } else if (toggle instanceof Button) {
            WamTripDetails.bindTextToggle((Button) toggle, transport, expanded);
        }
        WamTripDetails.bindDetails(details, transport, expanded,
                details == null ? null : details.getContext());
        WamTripDetails.bindStopsButton(stopsButton, transport, expanded);
        setTripDetailsAction(actionHost, toggle, transport, expanded);
        if (expanded && toggle != null && details != null) {
            CharSequence text = details.getText();
            if (text != null && text.length() > 0) {
                toggle.announceForAccessibility(text);
            }
        }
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
        public ImageButton detailsButton;
        public Button stopsButton;
        public TextView detailsText;
        Transport mainTransport;
        private Drawable down;
        private DropDownClick dropDownClick;
        boolean isOpen;
        Context mContext;
        TextView nameTv;
        TextView numberTv;
        public NewRoute route;
        TextView stopTv;
        private final LinearLayout tabLayout;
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
            this.detailsButton = (ImageButton) view.findViewById(R.id.forecast_details);
            this.detailsText = (TextView) view.findViewById(R.id.forecast_details_text);
            this.stopsButton = (Button) view.findViewById(R.id.forecast_stops_button);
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
            this.tabLayout = (LinearLayout) view.findViewById(R.id.forecast_table);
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

        /** Связать кнопку-значок и текст подробностей с ближайшим рейсом строки. */
        void bindMainDetails(final ForecastListAdapter adapter, final Transport transport) {
            this.mainTransport = transport;
            if (this.detailsButton == null || this.detailsText == null) {
                return;
            }
            boolean expanded = adapter.expandedTrips.contains(WamTripDetails.key(transport));
            WamTripDetails.bindIconToggle(this.detailsButton, transport, expanded);
            WamTripDetails.bindDetails(this.detailsText, transport, expanded, this.mContext);
            final Button stops = this.stopsButton;
            if (stops != null) {
                stops.setId(WamTripDetails.stopsButtonViewId(transport));
                WamTripDetails.bindStopsButton(stops, transport, expanded);
                stops.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        TripStopsActivity.start(view.getContext(), transport, adapter.cityId);
                    }
                });
            }
            this.detailsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    adapter.toggleTrip(ForecastListAdapter.ViewHolder.this.itemView,
                            ForecastListAdapter.ViewHolder.this.detailsButton,
                            ForecastListAdapter.ViewHolder.this.detailsText,
                            ForecastListAdapter.ViewHolder.this.stopsButton,
                            ForecastListAdapter.ViewHolder.this.mainTransport);
                }
            });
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

        void fillHolder(final ForecastListAdapter adapter, List<Transport> list) {
            addFirstRow();
            for (Transport transport : list) {
                View block = LayoutInflater.from(this.mContext).inflate(
                        R.layout.list_item_forecast_trip, this.tabLayout, false);
                TextView numberTv = (TextView) block.findViewById(R.id.forecast_trip_number);
                TextView timeTv = (TextView) block.findViewById(R.id.forecast_trip_time);
                TextView stopTv = (TextView) block.findViewById(R.id.forecast_trip_stop);
                numberTv.setText(transport.gosNum);
                timeTv.setText(transport.wamText(this.mContext));
                stopTv.setText(transport.stop);
                View summary = block.findViewById(R.id.forecast_trip_summary);
                summary.setId(WamTripDetails.summaryViewId(transport));
                WamForecastA11y.applyRowNoNumber(summary, numberTv, timeTv, stopTv);
                WamForecastA11y.appendDirection(summary, transport.direction);
                final Button toggle = (Button) block.findViewById(R.id.forecast_trip_details_button);
                final TextView details = (TextView) block.findViewById(R.id.forecast_trip_details_text);
                final Button stops = (Button) block.findViewById(R.id.forecast_trip_stops_button);
                toggle.setId(WamTripDetails.toggleViewId(transport));
                details.setId(WamTripDetails.detailsViewId(transport));
                if (stops != null) {
                    stops.setId(WamTripDetails.stopsButtonViewId(transport));
                }
                boolean expanded = adapter.expandedTrips.contains(WamTripDetails.key(transport));
                WamTripDetails.bindTextToggle(toggle, transport, expanded);
                WamTripDetails.bindDetails(details, transport, expanded, this.mContext);
                WamTripDetails.bindStopsButton(stops, transport, expanded);
                adapter.setTripDetailsAction(summary, toggle, transport, expanded);
                final Transport trip = transport;
                toggle.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        adapter.toggleTrip(summary, toggle, details, stops, trip);
                    }
                });
                if (stops != null) {
                    stops.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            TripStopsActivity.start(view.getContext(), trip, adapter.cityId);
                        }
                    });
                }
                this.tabLayout.addView(block);
            }
        }

        void reset() {
            this.tabLayout.removeAllViews();
        }

        void addFirstRow() {
            LinearLayout row = new LinearLayout(this.mContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            TextView number = makeHeaderCell("Номер");
            TextView time = makeHeaderCell("Время");
            TextView stop = makeHeaderCell("Текущая остановка");
            row.addView(number);
            row.addView(time);
            row.addView(stop);
            WamForecastA11y.applyRow(row, number, time, stop);
            this.tabLayout.addView(row);
        }

        private TextView makeHeaderCell(String text) {
            TextView cell = new TextView(this.mContext);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            layoutParams.setMargins(10, 0, 0, 0);
            cell.setLayoutParams(layoutParams);
            cell.setText(text);
            return cell;
        }
    }
}
