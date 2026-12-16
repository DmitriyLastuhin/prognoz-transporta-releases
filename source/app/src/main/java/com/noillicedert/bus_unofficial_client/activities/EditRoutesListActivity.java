package com.noillicedert.bus_unofficial_client.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.Group;
import androidx.core.widget.CompoundButtonCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.WamSettings;
import com.noillicedert.bus_unofficial_client.WamRowText;
import com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RouteId;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.recycler.RouteCheckBoxesAdapter;
import com.noillicedert.bus_unofficial_client.utils.MenuTintUtils;
import com.noillicedert.bus_unofficial_client.utils.Storage;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import com.noillicedert.bus_unofficial_client.utils.db.GlobalDatabaseHelper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import kotlin.TypeCastException;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.anko.AnkoAsyncContext;
import org.jetbrains.anko.AsyncKt;
/* compiled from: EditRoutesListActivity.kt */
/* loaded from: classes.dex */
public final class EditRoutesListActivity extends WamLowVisionActivity {
    public static final Companion Companion = new Companion(null);
    private CityDatabaseHelper cityDB;
    private EditText editText;
    private ArrayList<RouteCheckBoxesAdapter> mAdapters;
    private EdithModel mEditModel;
    private final Toolbar.OnMenuItemClickListener menuListener = new EditRoutesListActivity$menuListener$1(this);
    private ProgressBar progressBar;
    private Group rlViews;
    private LinearLayout routesHolder;

    public static final void showActivity(Context context) {
        Companion.showActivity$default(Companion, context, 0L, false, 6, null);
    }

    public static final /* synthetic */ CityDatabaseHelper access$getCityDB$p(EditRoutesListActivity editRoutesListActivity) {
        CityDatabaseHelper cityDatabaseHelper = editRoutesListActivity.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        return cityDatabaseHelper;
    }

    public static final /* synthetic */ EditText access$getEditText$p(EditRoutesListActivity editRoutesListActivity) {
        EditText editText = editRoutesListActivity.editText;
        if (editText == null) {
            Intrinsics.throwUninitializedPropertyAccessException("editText");
        }
        return editText;
    }

    public static final /* synthetic */ ArrayList access$getMAdapters$p(EditRoutesListActivity editRoutesListActivity) {
        ArrayList<RouteCheckBoxesAdapter> arrayList = editRoutesListActivity.mAdapters;
        if (arrayList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mAdapters");
        }
        return arrayList;
    }

    public static final /* synthetic */ EdithModel access$getMEditModel$p(EditRoutesListActivity editRoutesListActivity) {
        EdithModel edithModel = editRoutesListActivity.mEditModel;
        if (edithModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mEditModel");
        }
        return edithModel;
    }

    public static final /* synthetic */ ProgressBar access$getProgressBar$p(EditRoutesListActivity editRoutesListActivity) {
        ProgressBar progressBar = editRoutesListActivity.progressBar;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("progressBar");
        }
        return progressBar;
    }

    public static final /* synthetic */ Group access$getRlViews$p(EditRoutesListActivity editRoutesListActivity) {
        Group group = editRoutesListActivity.rlViews;
        if (group == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rlViews");
        }
        return group;
    }

    public static final /* synthetic */ LinearLayout access$getRoutesHolder$p(EditRoutesListActivity editRoutesListActivity) {
        LinearLayout linearLayout = editRoutesListActivity.routesHolder;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("routesHolder");
        }
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (WamSettings.isNightNow(this)) {
            setTheme(R.style.DarkAppTheme);
        }
        super.onCreate(bundle);
        setContentView(R.layout.activity_edit_routes_list);
        View findViewById = findViewById(R.id.routes_holder);
        Intrinsics.checkExpressionValueIsNotNull(findViewById, "findViewById(R.id.routes_holder)");
        this.routesHolder = (LinearLayout) findViewById;
        View findViewById2 = findViewById(R.id.editText);
        Intrinsics.checkExpressionValueIsNotNull(findViewById2, "findViewById(R.id.editText)");
        this.editText = (EditText) findViewById2;
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOnMenuItemClickListener(this.menuListener);
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        View findViewById3 = findViewById(R.id.progressBar);
        Intrinsics.checkExpressionValueIsNotNull(findViewById3, "findViewById(R.id.progressBar)");
        this.progressBar = (ProgressBar) findViewById3;
        View findViewById4 = findViewById(R.id.rl_views);
        Intrinsics.checkExpressionValueIsNotNull(findViewById4, "findViewById(R.id.rl_views)");
        this.rlViews = (Group) findViewById4;
        this.mAdapters = new ArrayList<>();
        ViewModel viewModel = ViewModelProviders.of(this).get(EdithModel.class);
        Intrinsics.checkExpressionValueIsNotNull(viewModel, "ViewModelProviders.of(th…>(EdithModel::class.java)");
        this.mEditModel = (EdithModel) viewModel;
        final boolean booleanExtra = getIntent().getBooleanExtra("newlist", true);
        final long longExtra = getIntent().getLongExtra("rlId", -1L);
        EditRoutesListActivity editRoutesListActivity = this;
        CityDatabaseHelper cityDatabaseHelper = CityDatabaseHelper.getInstance(editRoutesListActivity, GlobalDatabaseHelper.getCurrentCityId(editRoutesListActivity));
        Intrinsics.checkExpressionValueIsNotNull(cityDatabaseHelper, "CityDatabaseHelper.getIn…r.getCurrentCityId(this))");
        this.cityDB = cityDatabaseHelper;
        AsyncKt.doAsync$default(this, null, new Function1<AnkoAsyncContext<EditRoutesListActivity>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity$onCreate$3
            /* JADX INFO: Access modifiers changed from: package-private */
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<EditRoutesListActivity> ankoAsyncContext) {
                invoke2(ankoAsyncContext);
                return Unit.INSTANCE;
            }

            /* renamed from: invoke  reason: avoid collision after fix types in other method */
            public final void invoke2(AnkoAsyncContext<EditRoutesListActivity> receiver) {
                RoutesList routesList;
                SparseArray<ArrayList<NewRoute>> routesByType;
                ArrayList<NewRoute> checkedRoutes;
                Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                if (!EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).isInitialized()) {
                    EditRoutesListActivity.EdithModel access$getMEditModel$p = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this);
                    if (booleanExtra) {
                        routesList = new RoutesList(-1L, "");
                    } else {
                        routesList = EditRoutesListActivity.access$getCityDB$p(EditRoutesListActivity.this).getRoutesList(longExtra);
                        Intrinsics.checkExpressionValueIsNotNull(routesList, "cityDB.getRoutesList(rlId)");
                    }
                    access$getMEditModel$p.setRoutesList(routesList);
                    EditRoutesListActivity.EdithModel access$getMEditModel$p2 = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this);
                    routesByType = EditRoutesListActivity.this.getRoutesByType();
                    access$getMEditModel$p2.setRoutesByType(routesByType);
                    EditRoutesListActivity.EdithModel access$getMEditModel$p3 = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this);
                    checkedRoutes = EditRoutesListActivity.this.getCheckedRoutes(EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).getRoutesByType());
                    access$getMEditModel$p3.setCheckedRoutes(checkedRoutes);
                    EditRoutesListActivity.EdithModel access$getMEditModel$p4 = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this);
                    String name = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).getRoutesList().getName();
                    Intrinsics.checkExpressionValueIsNotNull(name, "mEditModel.routesList.name");
                    access$getMEditModel$p4.setRlName(name);
                }
                final SparseArray<ArrayList<NewRoute>> routesByType2 = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).getRoutesByType();
                AsyncKt.uiThread(receiver, new Function1<EditRoutesListActivity, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity$onCreate$3.1
                    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */

                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Unit invoke(EditRoutesListActivity editRoutesListActivity2) {
                        invoke2(editRoutesListActivity2);
                        return Unit.INSTANCE;
                    }

                    /* renamed from: invoke  reason: avoid collision after fix types in other method */
                    public final void invoke2(EditRoutesListActivity it) {
                        RouteCheckBoxesAdapter addCheckboxesForType;
                        Intrinsics.checkParameterIsNotNull(it, "it");
                        String rlName = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).getRlName();
                        EditRoutesListActivity.access$getEditText$p(EditRoutesListActivity.this).setText(rlName);
                        EditRoutesListActivity.access$getEditText$p(EditRoutesListActivity.this).setSelection(rlName.length());
                        int size = routesByType2.size();
                        for (int i = 0; i < size; i++) {
                            int keyAt = routesByType2.keyAt(i);
                            ArrayList access$getMAdapters$p = EditRoutesListActivity.access$getMAdapters$p(EditRoutesListActivity.this);
                            EditRoutesListActivity editRoutesListActivity2 = EditRoutesListActivity.this;
                            Object obj = routesByType2.get(keyAt);
                            Intrinsics.checkExpressionValueIsNotNull(obj, "routesByType[type]");
                            addCheckboxesForType = editRoutesListActivity2.addCheckboxesForType((ArrayList) obj, EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity.this).getCheckedRoutes(keyAt));
                            access$getMAdapters$p.add(addCheckboxesForType);
                        }
                        EditRoutesListActivity.access$getProgressBar$p(EditRoutesListActivity.this).setVisibility(8);
                        EditRoutesListActivity.access$getRlViews$p(EditRoutesListActivity.this).setVisibility(0);
                    }
                });
            }
        }, 1, null);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkParameterIsNotNull(menu, "menu");
        getMenuInflater().inflate(R.menu.edit_routes_list, menu);
        MenuTintUtils.tintAllIcons(menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        Intrinsics.checkParameterIsNotNull(item, "item");
        finish();
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        ArrayList<NewRoute> arrayList = new ArrayList<>();
        ArrayList<RouteCheckBoxesAdapter> arrayList2 = this.mAdapters;
        if (arrayList2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mAdapters");
        }
        Iterator<RouteCheckBoxesAdapter> it = arrayList2.iterator();
        while (it.hasNext()) {
            RouteCheckBoxesAdapter adapter = it.next();
            Intrinsics.checkExpressionValueIsNotNull(adapter, "adapter");
            arrayList.addAll(adapter.getCheckedRoutes());
        }
        EdithModel edithModel = this.mEditModel;
        if (edithModel == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mEditModel");
        }
        edithModel.setCheckedRoutes(arrayList);
        EdithModel edithModel2 = this.mEditModel;
        if (edithModel2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mEditModel");
        }
        EditText editText = this.editText;
        if (editText == null) {
            Intrinsics.throwUninitializedPropertyAccessException("editText");
        }
        edithModel2.setRlName(editText.getText().toString());
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final SparseArray<ArrayList<NewRoute>> getRoutesByType() {
        SparseArray sparseArray = new SparseArray();
        CityDatabaseHelper cityDatabaseHelper = this.cityDB;
        if (cityDatabaseHelper == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cityDB");
        }
        Iterator<NewRoute> it = cityDatabaseHelper.getAllRoutes().iterator();
        while (it.hasNext()) {
            NewRoute route = it.next();
            Intrinsics.checkExpressionValueIsNotNull(route, "route");
            int intType = route.getIntType();
            TreeMap treeMap = (TreeMap) sparseArray.get(intType, null);
            if (treeMap == null) {
                treeMap = new TreeMap(Storage.getRouteNumComparator());
                sparseArray.put(intType, treeMap);
            }
            String routeNum = route.getNum();
            Intrinsics.checkExpressionValueIsNotNull(routeNum, "routeNum");
            treeMap.put(routeNum, route);
        }
        SparseArray<ArrayList<NewRoute>> sparseArray2 = new SparseArray<>();
        int size = sparseArray.size();
        for (int i = 0; i < size; i++) {
            sparseArray2.put(sparseArray.keyAt(i), new ArrayList<>(((TreeMap) sparseArray.valueAt(i)).values()));
        }
        return sparseArray2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final ArrayList<NewRoute> getCheckedRoutes(SparseArray<ArrayList<NewRoute>> sparseArray) {
        ArrayList<NewRoute> arrayList = new ArrayList<>();
        int size = sparseArray.size();
        for (int i = 0; i < size; i++) {
            Iterator<NewRoute> it = sparseArray.valueAt(i).iterator();
            while (it.hasNext()) {
                NewRoute next = it.next();
                EdithModel edithModel = this.mEditModel;
                if (edithModel == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mEditModel");
                }
                if (edithModel.getRoutesList().contains(next)) {
                    arrayList.add(next);
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final RouteCheckBoxesAdapter addCheckboxesForType(ArrayList<NewRoute> arrayList, List<NewRoute> list) {
        NewRoute newRoute = arrayList.get(0);
        Intrinsics.checkExpressionValueIsNotNull(newRoute, "all[0]");
        int intType = newRoute.getIntType();
        EditRoutesListActivity editRoutesListActivity = this;
        int transportColor = Storage.getTransportColor(editRoutesListActivity, intType);
        String routeNameOfType = Storage.getRouteNameOfType(editRoutesListActivity, intType, false);
        ColorStateList colorStateList = new ColorStateList(new int[][]{new int[]{16842910}}, new int[]{transportColor});
        LinearLayout linearLayout = this.routesHolder;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("routesHolder");
        }
        final AppCompatCheckBox appCompatCheckBox = new AppCompatCheckBox(linearLayout.getContext());
        String str = routeNameOfType;
        appCompatCheckBox.setText(str);
        appCompatCheckBox.setContentDescription(WamRowText.join(str, "выбрать все"));
        int checkHeight = Math.round(48.0f
                * linearLayout.getContext().getResources().getDisplayMetrics().density);
        appCompatCheckBox.setMinHeight(checkHeight);
        appCompatCheckBox.setMinimumHeight(checkHeight);
        CompoundButtonCompat.setButtonTintList(appCompatCheckBox, colorStateList);
        LinearLayout linearLayout2 = this.routesHolder;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("routesHolder");
        }
        linearLayout2.addView(appCompatCheckBox);
        LinearLayout linearLayout3 = this.routesHolder;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("routesHolder");
        }
        RecyclerView recyclerView = new RecyclerView(linearLayout3.getContext());
        recyclerView.setLayoutManager(new GridLayoutManager(editRoutesListActivity, 5));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        final RouteCheckBoxesAdapter routeCheckBoxesAdapter = new RouteCheckBoxesAdapter(arrayList, list, transportColor, new RouteCheckBoxesAdapter.OnChecboxesSelected() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity$addCheckboxesForType$adapter$1
            @Override // com.noillicedert.bus_unofficial_client.recycler.RouteCheckBoxesAdapter.OnChecboxesSelected
            public void allChecked() {
                appCompatCheckBox.setChecked(true);
            }

            @Override // com.noillicedert.bus_unofficial_client.recycler.RouteCheckBoxesAdapter.OnChecboxesSelected
            public void nonAllChecked() {
                appCompatCheckBox.setChecked(false);
            }
        });
        recyclerView.setAdapter(routeCheckBoxesAdapter);
        recyclerView.setNestedScrollingEnabled(false);
        LinearLayout linearLayout4 = this.routesHolder;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("routesHolder");
        }
        linearLayout4.addView(recyclerView);
        appCompatCheckBox.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity$addCheckboxesForType$1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                if (view == null) {
                    throw new TypeCastException("null cannot be cast to non-null type android.widget.CompoundButton");
                }
                if (((CompoundButton) view).isChecked()) {
                    routeCheckBoxesAdapter.checkAll();
                } else {
                    routeCheckBoxesAdapter.unCheckAll();
                }
            }
        });
        return routeCheckBoxesAdapter;
    }

    /* compiled from: EditRoutesListActivity.kt */
    /* loaded from: classes.dex */
    public static final class EdithModel extends ViewModel {
        public ArrayList<NewRoute> checkedRoutes;
        public String rlName;
        public SparseArray<ArrayList<NewRoute>> routesByType;
        public RoutesList routesList;

        public final RoutesList getRoutesList() {
            RoutesList routesList = this.routesList;
            if (routesList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("routesList");
            }
            return routesList;
        }

        public final void setRoutesList(RoutesList routesList) {
            Intrinsics.checkParameterIsNotNull(routesList, "<set-?>");
            this.routesList = routesList;
        }

        public final SparseArray<ArrayList<NewRoute>> getRoutesByType() {
            SparseArray<ArrayList<NewRoute>> sparseArray = this.routesByType;
            if (sparseArray == null) {
                Intrinsics.throwUninitializedPropertyAccessException("routesByType");
            }
            return sparseArray;
        }

        public final void setRoutesByType(SparseArray<ArrayList<NewRoute>> sparseArray) {
            Intrinsics.checkParameterIsNotNull(sparseArray, "<set-?>");
            this.routesByType = sparseArray;
        }

        public final void setCheckedRoutes(ArrayList<NewRoute> arrayList) {
            Intrinsics.checkParameterIsNotNull(arrayList, "<set-?>");
            this.checkedRoutes = arrayList;
        }

        public final String getRlName() {
            String str = this.rlName;
            if (str == null) {
                Intrinsics.throwUninitializedPropertyAccessException("rlName");
            }
            return str;
        }

        public final void setRlName(String str) {
            Intrinsics.checkParameterIsNotNull(str, "<set-?>");
            this.rlName = str;
        }

        public final boolean isInitialized() {
            EdithModel edithModel = this;
            return (edithModel.routesList == null || edithModel.routesByType == null || edithModel.checkedRoutes == null) ? false : true;
        }

        public final List<NewRoute> getCheckedRoutes(int i) {
            ArrayList<NewRoute> arrayList = this.checkedRoutes;
            if (arrayList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("checkedRoutes");
            }
            ArrayList arrayList2 = new ArrayList();
            for (Object obj : arrayList) {
                RouteId routeId = ((NewRoute) obj).getRouteId();
                Intrinsics.checkExpressionValueIsNotNull(routeId, "route.routeId");
                if (routeId.getIntType() == i) {
                    arrayList2.add(obj);
                }
            }
            return arrayList2;
        }
    }

    /* compiled from: EditRoutesListActivity.kt */
    /* loaded from: classes.dex */
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public static /* bridge */ /* synthetic */ void showActivity$default(Companion companion, Context context, long j, boolean z, int i, Object obj) {
            if ((i & 2) != 0) {
                j = 0;
            }
            if ((i & 4) != 0) {
                z = true;
            }
            companion.showActivity(context, j, z);
        }

        public final void showActivity(Context context, long j, boolean z) {
            Intrinsics.checkParameterIsNotNull(context, "context");
            Intent intent = new Intent(context, EditRoutesListActivity.class);
            intent.putExtra("newlist", z);
            intent.putExtra("rlId", j);
            context.startActivity(intent);
        }
    }
}
