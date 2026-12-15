package com.noillicedert.bus_unofficial_client.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentTransaction;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.entities.NewCity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.NewStop;
import com.noillicedert.bus_unofficial_client.entities.StopWithSegment;
import com.noillicedert.bus_unofficial_client.entities.Transport;
import com.noillicedert.bus_unofficial_client.entities.TransportMarkerInfo;
import com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment;
import com.noillicedert.bus_unofficial_client.utils.DistanceCalculator;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.bonuspack.routing.Road;
import org.osmdroid.util.GeoPoint;
/* loaded from: classes.dex */
public class TestStopFindActivity extends WamLowVisionActivity implements TransportMapFragment.OnFragmentInteractionListener {
    private CityDatabaseHelper cityDB;
    private EditText edit;
    private TransportMapFragment fragment;
    private ArrayList<NewStop> stops;

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(NewStop newStop) {
    }

    @Override // com.noillicedert.bus_unofficial_client.fragments.TransportMapFragment.OnFragmentInteractionListener
    public void markerClicked(TransportMarkerInfo transportMarkerInfo, Transport transport, NewRoute newRoute) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_test_stop_find);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        GlobalDatabaseHelper globalDatabaseHelper = new GlobalDatabaseHelper(this);
        String currentCityId = GlobalDatabaseHelper.getCurrentCityId(this);
        NewCity cityInfo = globalDatabaseHelper.getCityInfo(currentCityId);
        this.cityDB = CityDatabaseHelper.getInstance(this, currentCityId);
        this.fragment = new TransportMapFragment();
        this.fragment.setCenter(new GeoPoint(cityInfo.getLat(), cityInfo.getLng()));
        FragmentTransaction beginTransaction = getSupportFragmentManager().beginTransaction();
        beginTransaction.replace(R.id.layout_for_map, this.fragment);
        beginTransaction.setTransition(4097);
        beginTransaction.commit();
        this.stops = this.cityDB.getAllStations();
        this.edit = (EditText) findViewById(R.id.editText2);
        findViewById(R.id.btn_next).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.TestStopFindActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String[] split = TestStopFindActivity.this.edit.getText().toString().split("-");
                String str = split[0];
                String str2 = split[1];
                int parseInt = Integer.parseInt(split[2]);
                TestStopFindActivity.this.DrawInfo(TestStopFindActivity.this.cityDB.getAllRoutesWithNum(str, str2).get(parseInt));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void DrawInfo(NewRoute newRoute) {
        this.fragment.clearStops();
        ArrayList arrayList = new ArrayList();
        Iterator<StopWithSegment> it = getRouteStops(newRoute).iterator();
        while (it.hasNext()) {
            StopWithSegment next = it.next();
            if (next.isLeft() || newRoute.isFirstOrLastStop(next.getStop().getStopId().getId())) {
                arrayList.add(next.getStop());
            }
        }
        Iterator it2 = arrayList.iterator();
        while (it2.hasNext()) {
            NewStop newStop = (NewStop) it2.next();
            this.fragment.drawStop(newStop, newStop.getId());
        }
    }

    private ArrayList<StopWithSegment> getRouteStops(NewRoute newRoute) {
        ArrayList<StopWithSegment> arrayList = new ArrayList<>();
        String coords = this.cityDB.getCoords(newRoute.getRouteId());
        if (coords == null) {
            this.fragment.drawRoutesCoordinates(newRoute);
            return arrayList;
        }
        ArrayList<GeoPoint> arrayList2 = new ArrayList<>();
        try {
            JSONArray jSONArray = new JSONArray(coords);
            arrayList2.add(jsonToPoint(jSONArray.getJSONObject(0)));
            arrayList2.add(jsonToPoint(jSONArray.getJSONObject(1)));
            processSegment(arrayList, arrayList2, jSONArray, 1, newRoute.getFromStId());
            for (int i = 2; i < jSONArray.length() - 1; i++) {
                processSegment(arrayList, arrayList2, jSONArray, i, -1);
            }
            processSegment(arrayList, arrayList2, jSONArray, jSONArray.length() - 1, newRoute.getToStId());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        this.fragment.drawPolyline(new Road(arrayList2));
        return arrayList;
    }

    private void processSegment(ArrayList<StopWithSegment> arrayList, ArrayList<GeoPoint> arrayList2, JSONArray jSONArray, int i, int i2) throws JSONException {
        GeoPoint jsonToPoint = jsonToPoint(jSONArray.getJSONObject(i - 1));
        GeoPoint jsonToPoint2 = jsonToPoint(jSONArray.getJSONObject(i));
        Iterator<StopWithSegment> it = findNearestStops(jsonToPoint, jsonToPoint2, i2).iterator();
        while (it.hasNext()) {
            StopWithSegment next = it.next();
            if (!arrayList.contains(next)) {
                arrayList.add(next);
            } else {
                int indexOf = arrayList.indexOf(next);
                if (arrayList.get(indexOf).isWorseThan(next)) {
                    arrayList.set(indexOf, next);
                }
            }
        }
        arrayList2.add(jsonToPoint2);
    }

    private ArrayList<StopWithSegment> findNearestStops(GeoPoint geoPoint, GeoPoint geoPoint2, int i) {
        ArrayList<StopWithSegment> arrayList = new ArrayList<>();
        Iterator<NewStop> it = this.stops.iterator();
        while (it.hasNext()) {
            NewStop next = it.next();
            double calcDistance = calcDistance(geoPoint, geoPoint2, next.getCoord());
            if (next.getStopId().getId() == i) {
                arrayList.add(0, new StopWithSegment(next, geoPoint, geoPoint2, calcDistance));
            } else if (calcDistance < 17.0d) {
                arrayList.add(new StopWithSegment(next, geoPoint, geoPoint2, calcDistance));
            }
        }
        return arrayList;
    }

    private double calcDistance(GeoPoint geoPoint, GeoPoint geoPoint2, GeoPoint geoPoint3) {
        return DistanceCalculator.pointToSegment(geoPoint3, geoPoint, geoPoint2);
    }

    private GeoPoint jsonToPoint(JSONObject jSONObject) throws JSONException {
        return new GeoPoint(jSONObject.getInt("lat"), jSONObject.getInt("lng"));
    }
}
