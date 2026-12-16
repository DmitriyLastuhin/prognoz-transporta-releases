package com.noillicedert.bus_unofficial_client.fragments;

import android.content.Context;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import com.noillicedert.bus_unofficial_client.WamMapA11y;
import com.noillicedert.bus_unofficial_client.activities.TransportMapLocationActivity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.entities.TransportMarkerInfo;
import com.noillicedert.bus_unofficial_client.utils.CoordsDownloader;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.TransportIconCreator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.api.IGeoPoint;
import org.osmdroid.bonuspack.clustering.RadiusMarkerClusterer;
import org.osmdroid.bonuspack.routing.Road;
import org.osmdroid.bonuspack.routing.RoadManager;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.Projection;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.TilesOverlay;
import org.osmdroid.views.overlay.infowindow.MarkerInfoWindow;
/* loaded from: classes.dex */
public class TransportMapFragment extends Fragment {
    private GeoPoint centerPoint;
    private ArrayList<Transport> forecastTransport;
    private Marker locationMarker;
    private OnFragmentInteractionListener mListener;
    private MapView mapView;
    private HashMap<String, TransportMarkerInfo> markerTransport;
    private Marker selectedStopMarker;
    private Marker stopMarker;
    private ArrayList<Marker> stopMarkers;
    private HashMap<String, Marker> vehicleMarkers;
    private double zoom = -1.0d;

    /* loaded from: classes.dex */
    public interface OnFragmentInteractionListener {
        void markerClicked(NewStop newStop);

        void markerClicked(TransportMarkerInfo transportMarkerInfo, Transport transport, NewRoute newRoute);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$drawUserLocation$3(Marker marker, MapView mapView) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$onStart$0(Marker marker, MapView mapView) {
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        if (this.mapView == null) {
            this.mapView = new MapView(getContext());
            this.mapView.setTileSource(TileSourceFactory.MAPNIK);
            if (WamLowVision.isEnabled(getContext())) {
                TilesOverlay tiles = this.mapView.getOverlayManager().getTilesOverlay();
                if (tiles != null) {
                    tiles.setColorFilter(WamLowVision.isDark(getContext())
                            ? TilesOverlay.INVERT_COLORS : WamLowVision.highContrastMapFilter());
                }
            }
            this.mapView.setClickable(true);
            this.mapView.setMultiTouchControls(true);
            this.mapView.getController().setZoom(15.0d);
            this.mapView.setMaxZoomLevel(Double.valueOf(21.0d));
            this.mapView.setBuiltInZoomControls(false);
            MapView mapView = this.mapView;
            ((FrameLayout) getView().findViewById(R.id.map_holder)).addView(mapView);
            mapView.setContentDescription(WamMapA11y.mapDescription(getActivity()));
            if (getActivity() instanceof TransportMapLocationActivity) {
                mapView.setImportantForAccessibility(2);
            }
            drawOverlays();
            this.stopMarker = new Marker(this.mapView);
            this.stopMarker.setIcon(ResourcesCompat.getDrawable(getContext().getResources(), R.drawable.ic_spotbus, null));
            this.stopMarker.setAnchor(0.5f, 1.0f);
            this.stopMarker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportMapFragment$WmfyKd3Wd5G6k8O768Bpw0aYSv0
                @Override // org.osmdroid.views.overlay.Marker.OnMarkerClickListener
                public final boolean onMarkerClick(Marker marker, MapView mapView2) {
                    return TransportMapFragment.lambda$onStart$0(marker, mapView2);
                }
            });
        }
    }

    private void drawOverlays() {
        if (this.forecastTransport != null) {
            drawForecastTransport();
        }
        if (this.centerPoint != null) {
            setCenter();
        }
        if (this.markerTransport != null) {
            drawMarkerTransport();
        }
        if (this.zoom > 0.0d) {
            setZoomLevel();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_transport_map, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            this.mListener = (OnFragmentInteractionListener) context;
            return;
        }
        throw new RuntimeException(context.toString() + " must implement OnFragmentInteractionListener");
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.mListener = null;
    }

    public void clearVehicles() {
        if (this.mapView != null) {
            this.mapView.getOverlays().clear();
        }
    }

    public void setVehicles(ArrayList<Transport> arrayList) {
        this.forecastTransport = arrayList;
        if (this.mapView != null) {
            drawForecastTransport();
        }
    }

    public void setCenter(GeoPoint geoPoint) {
        this.centerPoint = geoPoint;
        if (this.mapView != null) {
            setCenter();
        }
    }

    public void setZoom(double d) {
        this.zoom = d;
        if (this.mapView == null || this.zoom <= 0.0d) {
            return;
        }
        setZoomLevel();
    }

    public double getZoom() {
        return this.mapView.getZoomLevelDouble();
    }

    public void zoomIn() {
        if (this.mapView == null || !this.mapView.canZoomIn()) {
            return;
        }
        this.mapView.getController().zoomIn();
    }

    public void zoomOut() {
        if (this.mapView == null || !this.mapView.canZoomOut()) {
            return;
        }
        this.mapView.getController().zoomOut();
    }

    public GeoPoint getCenterPoint() {
        IGeoPoint mapCenter = this.mapView.getMapCenter();
        if (mapCenter.getLongitude() == -180.0d) {
            return null;
        }
        return new GeoPoint(mapCenter.getLatitude(), mapCenter.getLongitude());
    }

    public void setMarkerTransport(ArrayList<TransportMarkerInfo> arrayList) {
        this.markerTransport = new HashMap<>();
        Iterator<TransportMarkerInfo> it = arrayList.iterator();
        while (it.hasNext()) {
            TransportMarkerInfo next = it.next();
            this.markerTransport.put(next.getVehId(), next);
        }
    }

    private void setCenter() {
        this.mapView.getController().setCenter(this.centerPoint);
    }

    public void setStopPosition(GeoPoint geoPoint) {
        if (!this.mapView.getOverlays().contains(this.stopMarker)) {
            this.mapView.getOverlays().add(this.stopMarker);
        }
        this.stopMarker.setPosition(geoPoint);
    }

    private void setZoomLevel() {
        this.mapView.getController().setZoom(this.zoom);
    }

    private void drawForecastTransport() {
        TransportIconCreator transportIconCreator = TransportIconCreator.getInstance(this.mapView.getContext());
        if (transportIconCreator == null) {
            return;
        }
        Iterator<Transport> it = this.forecastTransport.iterator();
        while (it.hasNext()) {
            final Transport next = it.next();
            Marker marker = new Marker(this.mapView);
            NewRoute newRoute = next.route;
            marker.setPosition(next.getCoords());
            marker.setIcon(transportIconCreator.createDrawable(newRoute.getIntType(), newRoute.getNum(), next.isFut(), next.dir));
            marker.setSnippet(next.stop);
            marker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportMapFragment$QeRnKx2hEOnxa5WiSXtZBB_FL2s
                @Override // org.osmdroid.views.overlay.Marker.OnMarkerClickListener
                public final boolean onMarkerClick(Marker marker2, MapView mapView) {
                    return TransportMapFragment.lambda$drawForecastTransport$1(TransportMapFragment.this, next, marker2, mapView);
                }
            });
            this.mapView.getOverlays().add(marker);
        }
    }

    public static /* synthetic */ boolean lambda$drawForecastTransport$1(TransportMapFragment transportMapFragment, Transport transport, Marker marker, MapView mapView) {
        transportMapFragment.mListener.markerClicked(null, transport, transport.route);
        return false;
    }

    public void drawRoutesCoordinates(NewRoute newRoute) {
        clearRoutesCoordinates();
        String fetchOrDownload = CoordsDownloader.fetchOrDownload(getContext(), newRoute.getRouteId());
        if (fetchOrDownload == null) {
            new DownloadCoordsTask().execute(newRoute);
        } else {
            drawRoutePolyline(newRoute, fetchOrDownload);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawRoutePolyline(NewRoute newRoute, String str) {
        ArrayList arrayList = new ArrayList();
        try {
            JSONArray jSONArray = new JSONArray(str);
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                arrayList.add(new GeoPoint(jSONObject.getInt("lat"), jSONObject.getInt("lng")));
            }
            Road road = new Road(arrayList);
            Context context = getContext();
            if (context == null) {
                return;
            }
            this.mapView.getOverlays().add(0, RoadManager.buildRoadOverlay(road, Storage.getTransportColor(context, newRoute), 10.0f));
            this.mapView.invalidate();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void drawPolyline(Road road) {
        if (road == null || this.mapView == null) {
            return;
        }
        clearRoutesCoordinates();
        this.mapView.getOverlays().add(0, RoadManager.buildRoadOverlay(road, -16711681, 10.0f));
        this.mapView.invalidate();
    }

    public void clearRoutesCoordinates() {
        List<Overlay> overlays = this.mapView.getOverlays();
        if (overlays.size() == 0) {
            return;
        }
        if (overlays.get(0) instanceof Polyline) {
            overlays.remove(0);
        }
        this.mapView.invalidate();
    }

    private void drawMarkerTransport() {
        this.vehicleMarkers = new HashMap<>();
        Context context = getContext();
        for (TransportMarkerInfo transportMarkerInfo : this.markerTransport.values()) {
            transportInfoToMarker(context, transportMarkerInfo);
        }
    }

    private void transportInfoToMarker(Context context, final TransportMarkerInfo transportMarkerInfo) {
        TransportIconCreator transportIconCreator = TransportIconCreator.getInstance(context);
        if (transportIconCreator == null) {
            return;
        }
        Marker marker = new Marker(this.mapView);
        NewRoute route = transportMarkerInfo.getRoute();
        marker.setPosition(transportMarkerInfo.getPosition());
        marker.setIcon(transportIconCreator.createDrawable(route.getIntType(), route.getNum(), true, transportMarkerInfo.getDirectionAngle()));
        marker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportMapFragment$gzjbhsHG6UOUPi5ZBlOS5u44Ess
            @Override // org.osmdroid.views.overlay.Marker.OnMarkerClickListener
            public final boolean onMarkerClick(Marker marker2, MapView mapView) {
                return TransportMapFragment.lambda$transportInfoToMarker$2(TransportMapFragment.this, transportMarkerInfo, marker2, mapView);
            }
        });
        this.mapView.getOverlays().add(marker);
        this.vehicleMarkers.put(transportMarkerInfo.getVehId(), marker);
    }

    public static /* synthetic */ boolean lambda$transportInfoToMarker$2(TransportMapFragment transportMapFragment, TransportMarkerInfo transportMarkerInfo, Marker marker, MapView mapView) {
        if (transportMapFragment.markerTransport.containsKey(transportMarkerInfo.getVehId())) {
            transportMarkerInfo = transportMapFragment.markerTransport.get(transportMarkerInfo.getVehId());
        }
        transportMapFragment.mListener.markerClicked(transportMarkerInfo, null, transportMarkerInfo.getRoute());
        return false;
    }

    public void drawStop(NewStop newStop, int i) {
        if (this.stopMarkers == null) {
            this.stopMarkers = new ArrayList<>();
        }
        Context context = getContext();
        if (context == null) {
            return;
        }
        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_spotbus);
        Marker marker = new Marker(this.mapView);
        marker.setInfoWindow(new MarkerInfoWindow(R.layout.map_info_stop, this.mapView));
        ((TextView) marker.getInfoWindow().getView().findViewById(R.id.time)).setText(i + "");
        marker.setSubDescription(newStop.getDescr());
        marker.setPosition(newStop.getCoord());
        marker.setTitle(newStop.getName());
        marker.setIcon(drawable);
        marker.setAnchor(0.5f, 1.0f);
        this.mapView.getOverlays().add(marker);
        this.stopMarkers.add(marker);
    }

    public void clearStops() {
        if (this.selectedStopMarker != null && this.mapView != null) {
            this.mapView.getOverlays().remove(this.selectedStopMarker);
            this.selectedStopMarker = null;
        }
        if (this.stopMarkers != null) {
            Iterator<Marker> it = this.stopMarkers.iterator();
            while (it.hasNext()) {
                it.next().closeInfoWindow();
            }
            this.mapView.getOverlays().removeAll(this.stopMarkers);
            this.stopMarkers.clear();
        }
    }

    public void invalidate() {
        if (this.mapView != null) {
            this.mapView.invalidate();
        }
    }

    public void drawUserLocation(Location location) {
        if (this.locationMarker == null) {
            Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_map_location);
            this.locationMarker = new Marker(this.mapView);
            this.locationMarker.setIcon(drawable);
            this.locationMarker.setAnchor(0.5f, 1.0f);
            this.locationMarker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportMapFragment$w_yTqik1BNHveUOBdx0tLBbKi34
                @Override // org.osmdroid.views.overlay.Marker.OnMarkerClickListener
                public final boolean onMarkerClick(Marker marker, MapView mapView) {
                    return TransportMapFragment.lambda$drawUserLocation$3(marker, mapView);
                }
            });
        }
        GeoPoint geoPoint = new GeoPoint(location);
        this.mapView.getController().setCenter(geoPoint);
        if (!this.mapView.getOverlays().contains(this.locationMarker)) {
            this.mapView.getOverlays().add(this.locationMarker);
        }
        this.locationMarker.setPosition(geoPoint);
    }

    public void updateMarkerLocationWithAnimation(ArrayList<TransportMarkerInfo> arrayList) {
        TransportIconCreator transportIconCreator = TransportIconCreator.getInstance(getContext());
        if (transportIconCreator == null) {
            return;
        }
        Iterator<TransportMarkerInfo> it = arrayList.iterator();
        while (it.hasNext()) {
            TransportMarkerInfo next = it.next();
            if (this.markerTransport.containsKey(next.getVehId())) {
                Marker marker = this.vehicleMarkers.get(next.getVehId());
                marker.setIcon(transportIconCreator.createDrawable(next.getRoute().getIntType(), next.getRoute().getNum(), true, next.getDirectionAngle()));
                animateMarker(marker, next.getPosition());
            } else {
                transportInfoToMarker(getContext(), next);
            }
            this.markerTransport.put(next.getVehId(), next);
        }
        HashSet hashSet = new HashSet();
        long currentTime = TransportMarkerInfo.currentTime();
        for (Map.Entry<String, TransportMarkerInfo> entry : this.markerTransport.entrySet()) {
            if (entry.getValue().isExpired(currentTime)) {
                hashSet.add(entry.getKey());
                this.mapView.getOverlays().remove(this.vehicleMarkers.remove(entry.getKey()));
            }
        }
        Iterator it2 = hashSet.iterator();
        while (it2.hasNext()) {
            this.markerTransport.remove((String) it2.next());
        }
    }

    public void addClusteredStops(ArrayList<NewStop> arrayList) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        RadiusMarkerClusterer radiusMarkerClusterer = new RadiusMarkerClusterer(context);
        radiusMarkerClusterer.getTextPaint().setTextSize(45.0f);
        radiusMarkerClusterer.setIcon(((BitmapDrawable) ContextCompat.getDrawable(context, R.drawable.ic_cluster)).getBitmap());
        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_spotbus);
        Iterator<NewStop> it = arrayList.iterator();
        while (it.hasNext()) {
            NewStop next = it.next();
            Marker marker = new Marker(this.mapView);
            marker.setPosition(next.getCoord());
            marker.setIcon(drawable);
            marker.setAnchor(0.5f, 1.0f);
            marker.setRelatedObject(next);
            marker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() { // from class: com.noillicedert.bus_unofficial_client.fragments.-$$Lambda$TransportMapFragment$cAeGWQSiwaUrvMsshgfK2VswqLc
                @Override // org.osmdroid.views.overlay.Marker.OnMarkerClickListener
                public final boolean onMarkerClick(Marker marker2, MapView mapView) {
                    return TransportMapFragment.lambda$addClusteredStops$4(TransportMapFragment.this, marker2, mapView);
                }
            });
            radiusMarkerClusterer.add(marker);
        }
        radiusMarkerClusterer.setMaxClusteringZoomLevel(16);
        this.mapView.getOverlays().add(radiusMarkerClusterer);
    }

    public static /* synthetic */ boolean lambda$addClusteredStops$4(TransportMapFragment transportMapFragment, Marker marker, MapView mapView) {
        NewStop stop = (NewStop) marker.getRelatedObject();
        transportMapFragment.highlightStop(stop);
        if (transportMapFragment.mListener != null) {
            transportMapFragment.mListener.markerClicked(stop);
            return false;
        }
        return false;
    }

    /** Показывает, какая именно остановка выбрана на карте. */
    private void highlightStop(NewStop stop) {
        if (this.mapView == null || stop == null) {
            return;
        }
        try {
            if (this.selectedStopMarker == null) {
                this.selectedStopMarker = new Marker(this.mapView);
                this.selectedStopMarker.setAnchor(0.5f, 0.5f);
                this.selectedStopMarker.setIcon(ResourcesCompat.getDrawable(
                        this.mapView.getContext().getResources(), R.drawable.ic_stop_selected, null));
                this.selectedStopMarker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() {
                    @Override
                    public boolean onMarkerClick(Marker marker, MapView mapView) {
                        return true;
                    }
                });
                this.mapView.getOverlays().add(this.selectedStopMarker);
            }
            this.selectedStopMarker.setPosition(stop.getCoord());
            this.selectedStopMarker.setRelatedObject(stop);
            this.selectedStopMarker.setEnabled(true);
            this.mapView.invalidate();
        } catch (Throwable ignored) {
        }
    }

    private void animateMarker(final Marker marker, final GeoPoint geoPoint) {
        final Handler handler = new Handler();
        final long uptimeMillis = SystemClock.uptimeMillis();
        Projection projection = this.mapView.getProjection();
        Point pixels = projection.toPixels(marker.getPosition(), null);
        final IGeoPoint fromPixels = projection.fromPixels(pixels.x, pixels.y);
        final LinearInterpolator linearInterpolator = new LinearInterpolator();
        handler.post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.1
            @Override // java.lang.Runnable
            public void run() {
                float interpolation = linearInterpolator.getInterpolation(((float) (SystemClock.uptimeMillis() - uptimeMillis)) / 500.0f);
                double d = interpolation;
                double longitude = geoPoint.getLongitude();
                Double.isNaN(d);
                double d2 = 1.0f - interpolation;
                double longitude2 = fromPixels.getLongitude();
                Double.isNaN(d2);
                double d3 = (longitude * d) + (longitude2 * d2);
                double latitude = geoPoint.getLatitude();
                Double.isNaN(d);
                double latitude2 = fromPixels.getLatitude();
                Double.isNaN(d2);
                marker.setPosition(new GeoPoint((latitude * d) + (d2 * latitude2), d3));
                if (d < 1.0d) {
                    handler.postDelayed(this, 15L);
                }
                TransportMapFragment.this.mapView.postInvalidate();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class DownloadCoordsTask extends AsyncTask<NewRoute, String, String> {
        private NewRoute route;

        private DownloadCoordsTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(NewRoute... newRouteArr) {
            this.route = newRouteArr[0];
            Context context = TransportMapFragment.this.getContext();
            if (context == null) {
                return null;
            }
            return CoordsDownloader.getRunnableForDownload(context, this.route.getRouteId());
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            if (str != null) {
                TransportMapFragment.this.drawRoutePolyline(this.route, str);
            }
        }
    }
}
