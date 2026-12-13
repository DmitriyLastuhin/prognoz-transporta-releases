package com.noillicedert.bus_unofficial_client.activities;

import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.snackbar.Snackbar;
import com.noillicedert.bus_unofficial_client.R;
import com.noillicedert.bus_unofficial_client.entities.NewRoute;
import com.noillicedert.bus_unofficial_client.entities.RoutesList;
import com.noillicedert.bus_unofficial_client.recycler.RouteCheckBoxesAdapter;
import com.noillicedert.bus_unofficial_client.utils.db.CityDatabaseHelper;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.anko.AnkoAsyncContext;
import org.jetbrains.anko.AsyncKt;
/* JADX INFO: Access modifiers changed from: package-private */
/* compiled from: EditRoutesListActivity.kt */
/* loaded from: classes.dex */
public final class EditRoutesListActivity$menuListener$1 implements Toolbar.OnMenuItemClickListener {
    final /* synthetic */ EditRoutesListActivity this$0;

    /* JADX INFO: Access modifiers changed from: package-private */
    public EditRoutesListActivity$menuListener$1(EditRoutesListActivity editRoutesListActivity) {
        this.this$0 = editRoutesListActivity;
    }

    @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
    public final boolean onMenuItemClick(MenuItem menuItem) {
        Integer valueOf = menuItem != null ? Integer.valueOf(menuItem.getItemId()) : null;
        if (valueOf != null && valueOf.intValue() == R.id.action_save) {
            Snackbar.make(EditRoutesListActivity.access$getRoutesHolder$p(this.this$0), "Сохранение…", -2).show();
            AsyncKt.doAsync$default(this.this$0, null, new Function1<AnkoAsyncContext<EditRoutesListActivity>, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity$menuListener$1.1

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ Unit invoke(AnkoAsyncContext<EditRoutesListActivity> ankoAsyncContext) {
                    invoke2(ankoAsyncContext);
                    return Unit.INSTANCE;
                }

                /* renamed from: invoke  reason: avoid collision after fix types in other method */
                public final void invoke2(AnkoAsyncContext<EditRoutesListActivity> receiver) {
                    Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
                    final String obj = EditRoutesListActivity.access$getEditText$p(EditRoutesListActivity$menuListener$1.this.this$0).getText().toString();
                    RoutesList routesList = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity$menuListener$1.this.this$0).getRoutesList();
                    if (routesList.getId() == -1) {
                        EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity$menuListener$1.this.this$0).setRoutesList(new RoutesList(EditRoutesListActivity.access$getCityDB$p(EditRoutesListActivity$menuListener$1.this.this$0).insertRoutesList(obj), obj));
                        routesList = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity$menuListener$1.this.this$0).getRoutesList();
                    } else if (!Intrinsics.areEqual(obj, routesList.getName())) {
                        routesList.setName(obj);
                        EditRoutesListActivity.access$getCityDB$p(EditRoutesListActivity$menuListener$1.this.this$0).updateRoutesList(routesList);
                    }
                    ArrayList arrayList = new ArrayList();
                    Iterator it = EditRoutesListActivity.access$getMAdapters$p(EditRoutesListActivity$menuListener$1.this.this$0).iterator();
                    while (it.hasNext()) {
                        RouteCheckBoxesAdapter adapter = (RouteCheckBoxesAdapter) it.next();
                        Intrinsics.checkExpressionValueIsNotNull(adapter, "adapter");
                        arrayList.addAll(adapter.getCheckedRoutes());
                    }
                    ArrayList<NewRoute> arrayList2 = new ArrayList<>();
                    ArrayList<NewRoute> arrayList3 = new ArrayList<>();
                    int size = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity$menuListener$1.this.this$0).getRoutesByType().size();
                    for (int i = 0; i < size; i++) {
                        Iterator<NewRoute> it2 = EditRoutesListActivity.access$getMEditModel$p(EditRoutesListActivity$menuListener$1.this.this$0).getRoutesByType().valueAt(i).iterator();
                        while (it2.hasNext()) {
                            NewRoute next = it2.next();
                            if (routesList.contains(next)) {
                                if (!arrayList.contains(next)) {
                                    arrayList3.add(next);
                                }
                            } else if (arrayList.contains(next)) {
                                arrayList2.add(next);
                            }
                        }
                    }
                    EditRoutesListActivity.access$getCityDB$p(EditRoutesListActivity$menuListener$1.this.this$0).optimizedRoutesToRLInsert(routesList.getId(), arrayList2);
                    if (arrayList3.size() > 0) {
                        CityDatabaseHelper access$getCityDB$p = EditRoutesListActivity.access$getCityDB$p(EditRoutesListActivity$menuListener$1.this.this$0);
                        long id = routesList.getId();
                        NewRoute newRoute = arrayList3.get(0);
                        Intrinsics.checkExpressionValueIsNotNull(newRoute, "routesToDelete[0]");
                        access$getCityDB$p.deleteRoutesFromRoutesList(id, newRoute.getType(), arrayList3);
                    }
                    AsyncKt.uiThread(receiver, new Function1<EditRoutesListActivity, Unit>() { // from class: com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity.menuListener.1.1.1
                        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */

                        @Override // kotlin.jvm.functions.Function1
                        public /* bridge */ /* synthetic */ Unit invoke(EditRoutesListActivity editRoutesListActivity) {
                            invoke2(editRoutesListActivity);
                            return Unit.INSTANCE;
                        }

                        /* renamed from: invoke  reason: avoid collision after fix types in other method */
                        public final void invoke2(EditRoutesListActivity it3) {
                            Intrinsics.checkParameterIsNotNull(it3, "it");
                            Snackbar.make(EditRoutesListActivity.access$getRoutesHolder$p(EditRoutesListActivity$menuListener$1.this.this$0), "Список " + obj + "  сохранён", 0).show();
                        }
                    });
                }
            }, 1, null);
            return false;
        }
        return false;
    }
}
