package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.noillicedert.bus_unofficial_client.activities.TransportMapLocationActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.lang.reflect.Field;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
/* loaded from: classes.dex */
public final class WamMapA11y {
    private static final String COORDS_DOWNLOADER = "com.noillicedert.bus_unofficial_client.utils.CoordsDownloader";
    private static final int ID_FAB_LOCATION = 2131361927;
    private static final int ID_FAB_ZOOM_IN = 2131361928;
    private static final int ID_FAB_ZOOM_OUT = 2131361929;
    private static final int ID_MAP_CONTAINER = 2131361982;
    private static final int ID_STOP_FAB_ZOOM_IN = 2131361931;
    private static final int ID_STOP_FAB_ZOOM_OUT = 2131361932;
    private static final int ID_STOP_MAP_CONTAINER = 2131361981;
    private static final int ID_STOP_MAP_TAB = 2131361992;
    private static final double ROUTE_RADIUS_M = 50.0d;
    private static final String STOP_VEHICLES_TAG = "wam_stop_vehicles_button";
    private static final String T_NEW_ROUTE = "com.noillicedert.bus_unofficial_client.entities.NewRoute";
    private static final String T_TRANSPORT = "com.noillicedert.bus_unofficial_client.entities.Transport";
    private static final String T_TRANSPORT_INFO = "com.noillicedert.bus_unofficial_client.entities.TransportMarkerInfo";
    private static List<Item> allItems;
    private static AlertDialog dialog;
    private static ListView listView;
    private static Set<String> routeKeys;
    private static String routeLabel;
    private static EditText search;
    private static TextView status;
    private static AlertDialog vehiclesDialog;
    private static ListView vehiclesList;
    private static TextView vehiclesStatus;
    private static ArrayList<Item> shown = new ArrayList<>();
    private static String query = "";
    private static ArrayList<Object> vehiclesShown = new ArrayList<>();

    public static void installVehicleMap(Activity activity) {
        if (activity == null) {
            return;
        }
        labelFab(activity, R.id.fh_fab_zoom_in, "Приблизить карту");
        labelFab(activity, R.id.fh_fab_zoom_out, "Отдалить карту");
        labelFab(activity, R.id.fab_location, "Моё местоположение");
        labelVehicleMap(activity);
    }

    private static void labelVehicleMap(Activity activity) {
        try {
            View findViewById = activity.findViewById(R.id.map_holder);
            if (findViewById != null) {
                findViewById.setContentDescription("Карта транспорта. Значки машин на карте не читаются. Для списка машин вернитесь на предыдущий экран.");
                findViewById.setImportantForAccessibility(1);
                hideMapViews(findViewById);
            }
        } catch (Throwable th) {
        }
    }

    public static CharSequence mapDescription(Activity activity) {
        return activity instanceof TransportMapLocationActivity ? "Карта транспорта. Значки машин на карте не читаются. Для списка машин вернитесь на предыдущий экран." : "Карта остановок";
    }

    private WamMapA11y() {
    }

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        labelFab(activity, R.id.fab_zoom_in, "Приблизить карту");
        labelFab(activity, R.id.fab_zoom_out, "Отдалить карту");
        labelFab(activity, R.id.fab_location, "Моё местоположение");
        labelMap(activity);
        try {
            addStopsButton(activity);
        } catch (Throwable th) {
        }
    }

    private static void labelFab(Activity activity, int i, String str) {
        try {
            View findViewById = activity.findViewById(i);
            if (findViewById != null) {
                findViewById.setContentDescription(str);
                findViewById.setImportantForAccessibility(1);
                if (findViewById instanceof FloatingActionButton
                        && !WamLowVision.isEnabled(activity)) {
                    // В обычной теме светлый значок на оранжевом FAB даёт
                    // всего 1,6–1,9:1. Затемняем фон и оставляем белый значок:
                    // контраст пары #FFFFFF / #B45309 — около 5:1.
                    FloatingActionButton fab = (FloatingActionButton) findViewById;
                    fab.setBackgroundTintList(ColorStateList.valueOf(0xFFB45309));
                    fab.setImageTintList(ColorStateList.valueOf(0xFFFFFFFF));
                }
            }
        } catch (Throwable th) {
        }
    }

    private static void labelMap(Activity activity) {
        try {
            View findViewById = activity.findViewById(R.id.layout_of_map_view);
            if (findViewById != null) {
                findViewById.setContentDescription("Карта города. Значки остановок на карте не читаются. Для выбора остановки используйте кнопку «Список остановок».");
                findViewById.setImportantForAccessibility(1);
                hideMapViews(findViewById);
            }
        } catch (Throwable th) {
        }
    }

    private static int dp(Activity activity, int i) {
        return (int) TypedValue.applyDimension(1, i, activity.getResources().getDisplayMetrics());
    }

    private static int actionBarSize(Activity activity) {
        try {
            TypedValue typedValue = new TypedValue();
            if (activity.getTheme().resolveAttribute(16843499, typedValue, true)) {
                return TypedValue.complexToDimensionPixelSize(typedValue.data, activity.getResources().getDisplayMetrics());
            }
        } catch (Throwable th) {
        }
        return dp(activity, 56);
    }

    private static void addStopsButton(final Activity activity) {
        Button button = new Button(activity);
        button.setText("Список остановок");
        button.setAllCaps(false);
        button.setContentDescription("Список остановок. Открыть проговариваемый список всех остановок этого города");
        button.setTextColor(-1);
        button.setBackgroundColor(-2287078);
        button.setFocusable(true);
        button.setClickable(true);
        button.setMinHeight(dp(activity, 48));
        button.setMinimumHeight(dp(activity, 48));
        button.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        WamLowVision.styleOverlayButton(button);
        button.setImportantForAccessibility(1);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WamMapA11y.showStops(activity);
            }
        });
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 8388659;
        final int baseTop = actionBarSize(activity) + dp(activity, 8);
        layoutParams.topMargin = baseTop;
        layoutParams.leftMargin = dp(activity, 8);
        activity.addContentView(button, layoutParams);
        // Кнопка добавляется поверх content view и не получает отступ корня
        // Activity. Учитываем строку состояния сами, иначе она наезжает на
        // заголовок и кнопку «Назад».
        ViewCompat.setOnApplyWindowInsetsListener(button,
                new androidx.core.view.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
                        ViewGroup.LayoutParams params = view.getLayoutParams();
                        if (params instanceof FrameLayout.LayoutParams) {
                            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) params;
                            int topInset = 0;
                            if (android.os.Build.VERSION.SDK_INT >= 35) {
                                topInset = insets.getInsets(
                                        WindowInsetsCompat.Type.statusBars()
                                                | WindowInsetsCompat.Type.displayCutout()).top;
                            }
                            int wanted = baseTop + topInset;
                            if (lp.topMargin != wanted) {
                                lp.topMargin = wanted;
                                view.setLayoutParams(lp);
                            }
                        }
                        return insets;
                    }
                });
        ViewCompat.requestApplyInsets(button);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object call(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        try {
            return obj.getClass().getMethod(str, new Class[0]).invoke(obj, new Object[0]);
        } catch (Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String text(Object obj) {
        if (obj == null) {
            return "";
        }
        return String.valueOf(obj).trim();
    }

    private static List<Object> loadStops(Activity activity) {
        try {
            Object invoke = activity.getClass().getMethod("access$getMapModel$p", activity.getClass()).invoke(null, activity);
            if (invoke != null) {
                Object call = call(invoke, "getStops");
                if ((call instanceof List) && !((List) call).isEmpty()) {
                    return (List) call;
                }
            }
            Object invoke2 = activity.getClass().getMethod("access$getCityDB$p", activity.getClass()).invoke(null, activity);
            if (invoke2 != null) {
                Object call2 = call(invoke2, "getAllStations");
                if (call2 instanceof List) {
                    return (List) call2;
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private static List<Object> loadRoutes(Activity activity) {
        Object invoke = null;
        try {
            invoke = activity.getClass().getMethod("access$getCityDB$p", activity.getClass()).invoke(null, activity);
        } catch (Throwable th) {
        }
        if (invoke == null) {
            return null;
        }
        Object call = call(invoke, "getAllRoutes");
        if (call instanceof List) {
            return (List) call;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String normalize(String str) {
        if (str == null) {
            return "";
        }
        return str.toLowerCase(new Locale("ru", "RU")).replace((char) 1105, (char) 1077).trim();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String label(Item item) {
        if (item.description.length() == 0) {
            return item.name;
        }
        return item.name + ", " + item.description;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showStops(Activity activity) {
        String str = null;
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        List<Object> loadStops = loadStops(activity);
        if (loadStops == null || loadStops.isEmpty()) {
            Toast.makeText(activity, "Остановки ещё загружаются. Попробуйте ещё раз через пару секунд.", 0).show();
            return;
        }
        ArrayList arrayList = new ArrayList(loadStops.size());
        for (int i5 = 0; i5 < loadStops.size(); i5++) {
            Object obj = loadStops.get(i5);
            if (obj != null) {
                String text = text(call(obj, "getName"));
                String text2 = text(call(obj, "getDescr"));
                if (text.length() != 0 || text2.length() != 0) {
                    if (text.length() != 0) {
                        str = text;
                    } else {
                        str = "Без названия";
                    }
                    try {
                        Object call = call(obj, "getCoord");
                        Object call2 = call(call, "getLatitudeE6");
                        Object call3 = call(call, "getLongitudeE6");
                        if (!(call2 instanceof Integer)) {
                            i = 0;
                        } else {
                            i = ((Integer) call2).intValue();
                        }
                        try {
                            if (!(call3 instanceof Integer)) {
                                i4 = 0;
                            } else {
                                i4 = ((Integer) call3).intValue();
                            }
                            i3 = i4;
                            i2 = i;
                        } catch (Throwable th) {
                            i2 = i;
                            i3 = 0;
                            arrayList.add(new Item(obj, str, text2, i2, i3, str + "|" + i2 + "|" + i3));
                        }
                    } catch (Throwable th2) {
                        i = 0;
                    }
                    arrayList.add(new Item(obj, str, text2, i2, i3, str + "|" + i2 + "|" + i3));
                }
            }
        }
        if (arrayList.isEmpty()) {
            Toast.makeText(activity, "В этом городе пока нет остановок.", 0).show();
            return;
        }
        final Collator collator = Collator.getInstance(new Locale("ru", "RU"));
        Collections.sort(arrayList, new Comparator<Item>() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.2
            @Override // java.util.Comparator
            public int compare(Item item, Item item2) {
                return collator.compare(WamMapA11y.label(item), WamMapA11y.label(item2));
            }
        });
        allItems = arrayList;
        shown = new ArrayList<>(arrayList);
        query = "";
        routeKeys = null;
        routeLabel = null;
        openDialog(activity);
    }

    private static void openDialog(final Activity activity) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 16), dp(activity, 4), dp(activity, 16), 0);
        search = new EditText(activity);
        search.setSingleLine(true);
        search.setInputType(1);
        search.setHint("Поиск по названию");
        search.setImportantForAccessibility(1);
        search.addTextChangedListener(new TextWatcher() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                String unused = WamMapA11y.query = charSequence == null ? "" : charSequence.toString();
                WamMapA11y.rebuild(activity);
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }
        });
        linearLayout.addView(search, new LinearLayout.LayoutParams(-1, -2));
        status = new TextView(activity);
        status.setTextSize(14.0f);
        status.setPadding(0, dp(activity, 4), 0, dp(activity, 4));
        status.setAccessibilityLiveRegion(1);
        linearLayout.addView(status, new LinearLayout.LayoutParams(-1, -2));
        listView = new ListView(activity);
        linearLayout.addView(listView, new LinearLayout.LayoutParams(-1, listHeight(activity)));
        final boolean lowVision = WamLowVision.isEnabled(activity);
        final Button closeButton;
        final Button routeButton;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Остановки");
        // В режиме слабовидящих системная панель кнопок при крупном шрифте
        // складывает кнопки друг под друга и обрезает нижнюю. Своя строка всегда
        // остаётся горизонтальной.
        if (lowVision) {
            closeButton = lowVisionDialogButton(activity, "Закрыть");
            routeButton = lowVisionDialogButton(activity, "Маршрут…");
            LinearLayout buttonRow = new LinearLayout(activity);
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);
            buttonRow.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
            buttonRow.addView(closeButton, new LinearLayout.LayoutParams(0, -2, 1.0f));
            buttonRow.addView(routeButton, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
            root.addView(buttonRow, new LinearLayout.LayoutParams(-1, -2));
            WamInsets.padBottom(root);
            rebuild(activity);
            builder.setView(root);
        } else {
            closeButton = null;
            routeButton = null;
            WamInsets.padBottom(linearLayout);
            rebuild(activity);
            builder.setView(linearLayout);
            builder.setPositiveButton("Маршрут…", (DialogInterface.OnClickListener) null);
            builder.setNegativeButton("Закрыть", (DialogInterface.OnClickListener) null);
        }
        dialog = builder.create();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.4
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                AlertDialog unused = WamMapA11y.dialog = null;
                ListView unused2 = WamMapA11y.listView = null;
                EditText unused3 = WamMapA11y.search = null;
                TextView unused4 = WamMapA11y.status = null;
            }
        });
        dialog.show();
        if (lowVision) {
            closeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (WamMapA11y.dialog != null) {
                        WamMapA11y.dialog.dismiss();
                    }
                }
            });
            routeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    WamMapA11y.routePicker(activity);
                }
            });
        } else {
            WamDialogA11y.styleButtons(dialog, activity);
            dialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    WamMapA11y.routePicker(activity);
                }
            });
        }
        listView.requestFocus();
    }

    private static Button lowVisionDialogButton(Activity activity, String text) {
        Button button = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(18.0f);
        button.setMinHeight(dp(activity, 64));
        button.setMinimumHeight(dp(activity, 64));
        button.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
        button.setSingleLine(false);
        WamDialogA11y.styleButton(button, activity);
        return button;
    }

    private static int listHeight(Activity activity) {
        int i = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.55f);
        int dp = dp(activity, 460);
        int dp2 = dp(activity, 180);
        if (i > dp) {
            i = dp;
        }
        if (i >= dp2) {
            return i;
        }
        return dp2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void rebuild(final Activity activity) {
        if (allItems == null) {
            return;
        }
        String normalize = normalize(query);
        ArrayList<Item> arrayList = new ArrayList<>();
        for (int i = 0; i < allItems.size(); i++) {
            Item item = allItems.get(i);
            if ((routeKeys == null || routeKeys.contains(item.key)) && (normalize.length() <= 0 || item.search.indexOf(normalize) >= 0)) {
                arrayList.add(item);
            }
        }
        shown = arrayList;
        ArrayList arrayList2 = new ArrayList(arrayList.size());
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            arrayList2.add(label(arrayList.get(i2)));
        }
        if (listView != null) {
            listView.setAdapter((ListAdapter) new ArrayAdapter(activity, 17367043, arrayList2));
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.6
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> adapterView, View view, int i3, long j) {
                    if (i3 >= 0 && i3 < WamMapA11y.shown.size()) {
                        Item item2 = (Item) WamMapA11y.shown.get(i3);
                        if (WamMapA11y.dialog != null) {
                            WamMapA11y.dialog.dismiss();
                        }
                        WamMapA11y.choose(activity, item2);
                    }
                }
            });
            if (arrayList.isEmpty()) {
                listView.setContentDescription("Список пуст");
            } else {
                listView.setContentDescription(null);
            }
        }
        updateStatus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateStatus() {
        if (status == null || allItems == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (routeLabel != null) {
            sb.append("Маршрут ").append(routeLabel).append(". ");
        }
        if (routeKeys == null && normalize(query).length() == 0) {
            sb.append("Всего ").append(allItems.size());
        } else if (shown.isEmpty()) {
            sb.append("Ничего не найдено из ").append(allItems.size());
        } else {
            sb.append("Показано ").append(shown.size()).append(" из ").append(allItems.size());
        }
        status.setText(sb.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void choose(Activity activity, Item item) {
        String str;
        Object call = call(item.stop, "getCoord");
        try {
            Object invoke = activity.getClass().getMethod("access$getMapFragment$p", activity.getClass()).invoke(null, activity);
            if (invoke != null && call != null) {
                invoke.getClass().getMethod("setCenter", call.getClass()).invoke(invoke, call);
            }
        } catch (Throwable th) {
        }
        try {
            activity.getClass().getMethod("markerClicked", item.stop.getClass()).invoke(activity, item.stop);
        } catch (Throwable th2) {
        }
        if (item.description.length() == 0) {
            str = item.name;
        } else {
            str = item.name + ". " + item.description;
        }
        try {
            activity.getWindow().getDecorView().postDelayed(new Announcer(activity, str), 450L);
        } catch (Throwable th3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Announcer implements Runnable {
        private final Activity activity;
        private final String spoken;

        Announcer(Activity activity, String str) {
            this.activity = activity;
            this.spoken = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                this.activity.getWindow().getDecorView().announceForAccessibility("Остановка " + this.spoken);
            } catch (Throwable th) {
            }
        }
    }

    public static String typeName(int i) {
        switch (i) {
            case 1:
                return "автобус";
            case 2:
                return "маршрутка";
            case 4:
                return "троллейбус";
            case 8:
                return "трамвай";
            default:
                return "транспорт";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int numericPart(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char charAt = str.charAt(i);
            if (charAt >= '0' && charAt <= '9') {
                sb.append(charAt);
            } else if (sb.length() > 0) {
                break;
            }
        }
        if (sb.length() == 0) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(sb.toString());
        } catch (Throwable th) {
            return Integer.MAX_VALUE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void routePicker(final Activity activity) {
        int i;
        List<Object> loadRoutes = loadRoutes(activity);
        int i2 = 0;
        if (loadRoutes == null || loadRoutes.isEmpty()) {
            Toast.makeText(activity, "Маршруты ещё загружаются. Попробуйте ещё раз через пару секунд.", 0).show();
            return;
        }
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i3 = 0; i3 < loadRoutes.size(); i3++) {
            Object obj = loadRoutes.get(i3);
            if (obj != null) {
                String text = text(call(obj, "getNum"));
                if (text.length() != 0) {
                    Object call = call(call(obj, "getRouteId"), "getIntType");
                    if (!(call instanceof Integer)) {
                        i = 0;
                    } else {
                        i = ((Integer) call).intValue();
                    }
                    arrayList.add(obj);
                    arrayList2.add(text + ", " + typeName(i));
                }
            }
        }
        int size = arrayList.size();
        int[] iArr = new int[size];
        for (int i4 = 0; i4 < size; i4++) {
            iArr[i4] = i4;
        }
        final Collator collator = Collator.getInstance(new Locale("ru", "RU"));
        final Integer[] numArr = new Integer[size];
        for (int i5 = 0; i5 < size; i5++) {
            numArr[i5] = Integer.valueOf(iArr[i5]);
        }
        Collections.sort(Arrays.asList(numArr), new Comparator<Integer>() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.7
            @Override // java.util.Comparator
            public int compare(Integer num, Integer num2) {
                int routeIntType = WamMapA11y.routeIntType(arrayList.get(num.intValue()));
                int routeIntType2 = WamMapA11y.routeIntType(arrayList.get(num2.intValue()));
                if (routeIntType != routeIntType2) {
                    return routeIntType < routeIntType2 ? -1 : 1;
                }
                String text2 = WamMapA11y.text(WamMapA11y.call(arrayList.get(num.intValue()), "getNum"));
                String text3 = WamMapA11y.text(WamMapA11y.call(arrayList.get(num2.intValue()), "getNum"));
                int numericPart = WamMapA11y.numericPart(text2);
                int numericPart2 = WamMapA11y.numericPart(text3);
                if (numericPart != numericPart2) {
                    return numericPart < numericPart2 ? -1 : 1;
                }
                return collator.compare(text2, text3);
            }
        });
        String[] strArr = new String[size + 1];
        strArr[0] = "Все маршруты";
        while (i2 < size) {
            int i6 = i2 + 1;
            strArr[i6] = (String) arrayList2.get(numArr[i2].intValue());
            i2 = i6;
        }
        AlertDialog filterDialog = new AlertDialog.Builder(activity).setTitle("Фильтр по маршруту").setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                if (i7 == 0) {
                    Set unused = WamMapA11y.routeKeys = null;
                    String unused2 = WamMapA11y.routeLabel = null;
                    WamMapA11y.rebuild(activity);
                    return;
                }
                WamMapA11y.applyRoute(activity, arrayList.get(numArr[i7 - 1].intValue()));
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
        WamDialogA11y.styleButtons(filterDialog, activity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int routeIntType(Object obj) {
        Object call = call(call(obj, "getRouteId"), "getIntType");
        if (call instanceof Integer) {
            return ((Integer) call).intValue();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void applyRoute(final Activity activity, final Object obj) {
        final String str = text(call(obj, "getNum")) + ", " + typeName(routeIntType(obj));
        if (status != null) {
            status.setText("Загружаю маршрут " + str + "…");
        }
        final Handler handler = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.9
            @Override // java.lang.Runnable
            public void run() {
                final Set stopsOnRoute = WamMapA11y.stopsOnRoute(activity, obj);
                handler.post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (WamMapA11y.dialog == null) {
                            return;
                        }
                        if (stopsOnRoute == null) {
                            if (WamMapA11y.status != null) {
                                WamMapA11y.updateStatus();
                            }
                            Toast.makeText(activity, "Не удалось загрузить маршрут. Попробуйте ещё раз.", 0).show();
                            return;
                        }
                        Set unused = WamMapA11y.routeKeys = stopsOnRoute;
                        String unused2 = WamMapA11y.routeLabel = str;
                        WamMapA11y.rebuild(activity);
                        if (stopsOnRoute.isEmpty()) {
                            Toast.makeText(activity, "Около этого маршрута остановки не нашлись.", 0).show();
                        }
                    }
                });
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Set<String> stopsOnRoute(Activity activity, Object obj) {
        String routeCoords;
        JSONArray jSONArray;
        int length;
        try {
            Object call = call(obj, "getRouteId");
            if (call == null || (routeCoords = routeCoords(activity, call)) == null || (length = (jSONArray = new JSONArray(routeCoords)).length()) == 0) {
                return null;
            }
            double[] dArr = new double[length];
            double[] dArr2 = new double[length];
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                dArr[i] = jSONObject.getInt("lat") / 1000000.0d;
                dArr2[i] = jSONObject.getInt("lng") / 1000000.0d;
            }
            List<Item> list = allItems;
            HashSet hashSet = new HashSet();
            if (list == null) {
                return hashSet;
            }
            for (int i2 = 0; i2 < list.size(); i2++) {
                Item item = list.get(i2);
                if ((item.lat != 0 || item.lng != 0) && distanceToPolyline(item.lat / 1000000.0d, item.lng / 1000000.0d, dArr, dArr2) <= ROUTE_RADIUS_M) {
                    hashSet.add(item.key);
                }
            }
            return hashSet;
        } catch (Throwable th) {
            return null;
        }
    }

    private static String routeCoords(Context context, Object obj) {
        Class<?> cls = null;
        Object invoke = null;
        try {
            cls = Class.forName(COORDS_DOWNLOADER);
            invoke = cls.getMethod("fetchOrDownload", Context.class, obj.getClass()).invoke(null, context, obj);
        } catch (Throwable th) {
        }
        if (!(invoke instanceof String)) {
            try {
                Object invoke2 = cls.getMethod("getRunnableForDownload", Context.class, obj.getClass()).invoke(null, context, obj);
                if (invoke2 instanceof String) {
                    return (String) invoke2;
                }
            } catch (Throwable th) {
            }
            return null;
        }
        return (String) invoke;
    }

    private static double distanceToPolyline(double d, double d2, double[] dArr, double[] dArr2) {
        int i = 0;
        if (dArr.length == 1) {
            return distanceToSegment(d, d2, dArr[0], dArr2[0], dArr[0], dArr2[0]);
        }
        double d3 = Double.MAX_VALUE;
        while (true) {
            int i2 = i + 1;
            if (i2 < dArr.length) {
                double distanceToSegment = distanceToSegment(d, d2, dArr[i], dArr2[i], dArr[i2], dArr2[i2]);
                if (distanceToSegment < d3) {
                    d3 = distanceToSegment;
                }
                if (d3 > 5.0d) {
                    i = i2;
                } else {
                    return d3;
                }
            } else {
                return d3;
            }
        }
    }

    private static double distanceToSegment(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7;
        double cos = Math.cos(0.017453292519943295d * d);
        double d8 = (d4 - d2) * cos * 111320.0d;
        double d9 = (d3 - d) * 111320.0d;
        double d10 = (((d6 - d2) * cos) * 111320.0d) - d8;
        double d11 = ((d5 - d) * 111320.0d) - d9;
        double d12 = (d10 * d10) + (d11 * d11);
        double d13 = 0.0d;
        if (d12 <= 0.0d) {
            d7 = 0.0d;
        } else {
            d7 = (-((d8 * d10) + (d9 * d11))) / d12;
        }
        if (d7 >= 0.0d) {
            d13 = 1.0d;
            if (d7 <= 1.0d) {
                d13 = d7;
            }
        }
        double d14 = d8 + (d10 * d13);
        double d15 = d9 + (d13 * d11);
        return Math.sqrt((d14 * d14) + (d15 * d15));
    }

    public static void installStopMap(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            if (activity.findViewById(R.id.map_tab) == null) {
                return;
            }
            labelFab(activity, R.id.fh_fab_zoom_in, "Приблизить карту");
            labelFab(activity, R.id.fh_fab_zoom_out, "Отдалить карту");
            labelStopMap(activity);
            try {
                addVehiclesButton(activity);
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
        }
    }

    private static String stopTitle(Activity activity) {
        Object fieldValue = fieldValue(activity, "stop");
        if (fieldValue == null) {
            return "";
        }
        return text(call(fieldValue, "getName"));
    }

    private static void labelStopMap(Activity activity) {
        try {
            View findViewById = activity.findViewById(R.id.layout_for_map);
            if (findViewById == null) {
                return;
            }
            String stopTitle = stopTitle(activity);
            StringBuilder sb = new StringBuilder("Карта остановки");
            if (stopTitle.length() > 0) {
                sb.append(" «").append(stopTitle).append("»");
            }
            sb.append(". Значки маршрутов и машин на карте не читаются. ").append("Для списка машин используйте кнопку «Транспорт на карте».");
            findViewById.setContentDescription(sb.toString());
            findViewById.setImportantForAccessibility(1);
            hideMapViews(findViewById);
        } catch (Throwable th) {
        }
    }

    /**
     * Убирает саму карту из обхода TalkBack. Описание контейнера остаётся,
     * а карта и её внутренние элементы больше не перехватывают фокус.
     */
    private static void hideMapViews(final View view) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        final ViewGroup group = (ViewGroup) view;
        group.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                group.post(new Runnable() {
                    @Override
                    public void run() {
                        hideMapViewsNow(group);
                    }
                });
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
            }
        });
        group.postDelayed(new Runnable() {
            @Override
            public void run() {
                hideMapViewsNow(group);
            }
        }, 400L);
        group.postDelayed(new Runnable() {
            @Override
            public void run() {
                hideMapViewsNow(group);
            }
        }, 1500L);
        group.postDelayed(new Runnable() {
            @Override
            public void run() {
                hideMapViewsNow(group);
            }
        }, 3000L);
    }

    private static void hideMapViewsNow(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                hideMapViewsNow((ViewGroup) child);
            }
            child.setImportantForAccessibility(2);
            child.setFocusable(false);
            child.setContentDescription(null);
        }
    }

    private static void addVehiclesButton(final Activity activity) {
        View findViewById = activity.findViewById(R.id.map_tab);
        if (!(findViewById instanceof ViewGroup)) {
            return;
        }
        ViewGroup viewGroup = (ViewGroup) findViewById;
        if (viewGroup.findViewWithTag(STOP_VEHICLES_TAG) != null) {
            return;
        }
        Button button = new Button(activity);
        button.setText("Транспорт на карте");
        button.setAllCaps(false);
        button.setContentDescription("Транспорт на карте. Открыть проговариваемый список машин, которые сейчас нарисованы на карте");
        button.setTextColor(-1);
        button.setBackgroundColor(-2287078);
        button.setFocusable(true);
        button.setClickable(true);
        button.setMinHeight(dp(activity, 48));
        button.setMinimumHeight(dp(activity, 48));
        button.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        WamLowVision.styleOverlayButton(button);
        button.setImportantForAccessibility(1);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WamMapA11y.showVehicles(activity);
            }
        });
        FrameLayout frameLayout = new FrameLayout(activity);
        frameLayout.setTag(STOP_VEHICLES_TAG);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 8388659;
        layoutParams.topMargin = dp(activity, 8);
        layoutParams.leftMargin = dp(activity, 8);
        frameLayout.addView(button, layoutParams);
        viewGroup.addView(frameLayout, new ViewGroup.LayoutParams(-1, -1));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Object fieldValue(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        for (Class<?> cls = obj.getClass(); cls != null; cls = cls.getSuperclass()) {
            try {
                Field declaredField = cls.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField.get(obj);
            } catch (NoSuchFieldException e) {
            } catch (Throwable th) {
                return null;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int intValue(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        return Integer.MAX_VALUE;
    }

    private static ArrayList<Object> loadVehicles(Activity activity) {
        ArrayList<Object> arrayList = new ArrayList<>();
        Object fieldValue = fieldValue(fieldValue(activity, "mapFragment"), "forecastTransport");
        if (!(fieldValue instanceof List) || ((List) fieldValue).isEmpty()) {
            fieldValue = fieldValue(activity, "transportForMap");
        }
        if (!(fieldValue instanceof List)) {
            return arrayList;
        }
        List list = (List) fieldValue;
        for (int i = 0; i < list.size(); i++) {
            Object obj = list.get(i);
            if (obj != null && obj.getClass().getName().equals(T_TRANSPORT)) {
                arrayList.add(obj);
            }
        }
        Collections.sort(arrayList, new Comparator<Object>() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.11
            @Override // java.util.Comparator
            public int compare(Object obj2, Object obj3) {
                int intValue = WamMapA11y.intValue(WamMapA11y.call(obj2, "getTime"));
                int intValue2 = WamMapA11y.intValue(WamMapA11y.call(obj3, "getTime"));
                if (intValue != intValue2) {
                    return intValue < intValue2 ? -1 : 1;
                }
                int numericPart = WamMapA11y.numericPart(WamMapA11y.text(WamMapA11y.call(WamMapA11y.fieldValue(obj2, "route"), "getNum")));
                int numericPart2 = WamMapA11y.numericPart(WamMapA11y.text(WamMapA11y.call(WamMapA11y.fieldValue(obj3, "route"), "getNum")));
                if (numericPart != numericPart2) {
                    return numericPart < numericPart2 ? -1 : 1;
                }
                return WamMapA11y.text(WamMapA11y.fieldValue(obj2, "gosNum")).compareToIgnoreCase(WamMapA11y.text(WamMapA11y.fieldValue(obj3, "gosNum")));
            }
        });
        return arrayList;
    }

    private static String vehicleLabel(Object obj) {
        int intValue;
        Object fieldValue = fieldValue(obj, "route");
        int intValue2 = intValue(call(fieldValue, "getIntType"));
        String text = text(call(fieldValue, "getNum"));
        String text2 = text(fieldValue(obj, "gosNum"));
        String text3 = text(fieldValue(obj, "min"));
        String text4 = text(fieldValue(obj, "stop"));
        StringBuilder sb = new StringBuilder(capitalize(typeName(intValue2)));
        if (text.length() > 0) {
            sb.append(" ").append(text);
        }
        if (text3.length() == 0 && (intValue = intValue(call(obj, "getTime"))) != Integer.MAX_VALUE && intValue >= 0) {
            text3 = String.valueOf(intValue);
        }
        if (text3.length() > 0) {
            sb.append(", примерно через ").append(text3).append(" мин.");
        }
        if (text2.length() > 0) {
            sb.append(", машина ").append(text2);
        }
        if (text4.length() > 0) {
            sb.append(", остановка ").append(text4);
        }
        return sb.toString();
    }

    private static String capitalize(String str) {
        if (str == null || str.length() == 0) {
            return "";
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showVehicles(Activity activity) {
        ArrayList<Object> loadVehicles = loadVehicles(activity);
        if (loadVehicles.isEmpty()) {
            Toast.makeText(activity, "На карте сейчас нет машин. Прогноз обновляется автоматически — попробуйте через пару минут.", 1).show();
        } else {
            openVehiclesDialog(activity, loadVehicles);
        }
    }

    private static void openVehiclesDialog(final Activity activity, ArrayList<Object> arrayList) {
        vehiclesShown = arrayList;
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), 0);
        vehiclesStatus = new TextView(activity);
        vehiclesStatus.setTextSize(14.0f);
        vehiclesStatus.setPadding(0, 0, 0, dp(activity, 4));
        vehiclesStatus.setAccessibilityLiveRegion(1);
        linearLayout.addView(vehiclesStatus, new LinearLayout.LayoutParams(-1, -2));
        vehiclesList = new ListView(activity);
        linearLayout.addView(vehiclesList, new LinearLayout.LayoutParams(-1, listHeight(activity)));
        WamInsets.padBottom(linearLayout);
        fillVehicles(activity);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Транспорт на карте");
        builder.setView(linearLayout);
        builder.setPositiveButton("Обновить", (DialogInterface.OnClickListener) null);
        builder.setNegativeButton("Закрыть", (DialogInterface.OnClickListener) null);
        vehiclesDialog = builder.create();
        vehiclesDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.12
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                AlertDialog unused = WamMapA11y.vehiclesDialog = null;
                ListView unused2 = WamMapA11y.vehiclesList = null;
                TextView unused3 = WamMapA11y.vehiclesStatus = null;
            }
        });
        vehiclesDialog.show();
        WamDialogA11y.styleButtons(vehiclesDialog, activity);
        vehiclesDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WamMapA11y.refreshVehicles(activity);
            }
        });
        vehiclesList.requestFocus();
    }

    private static void fillVehicles(final Activity activity) {
        ArrayList arrayList = new ArrayList(vehiclesShown.size());
        for (int i = 0; i < vehiclesShown.size(); i++) {
            arrayList.add(vehicleLabel(vehiclesShown.get(i)));
        }
        if (vehiclesList != null) {
            vehiclesList.setAdapter((ListAdapter) new ArrayAdapter(activity, 17367043, arrayList));
            vehiclesList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.noillicedert.bus_unofficial_client.WamMapA11y.14
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> adapterView, View view, int i2, long j) {
                    if (i2 >= 0 && i2 < WamMapA11y.vehiclesShown.size()) {
                        Object obj = WamMapA11y.vehiclesShown.get(i2);
                        if (WamMapA11y.vehiclesDialog != null) {
                            WamMapA11y.vehiclesDialog.dismiss();
                        }
                        WamMapA11y.openVehicle(activity, obj);
                    }
                }
            });
            vehiclesList.setContentDescription(arrayList.isEmpty() ? "Список пуст" : null);
        }
        updateVehiclesStatus(arrayList.size());
    }

    private static void updateVehiclesStatus(int i) {
        if (vehiclesStatus == null) {
            return;
        }
        if (i == 0) {
            vehiclesStatus.setText("На карте сейчас нет машин.");
        } else if (i == 1) {
            vehiclesStatus.setText("На карте одна машина. Выберите её, чтобы открыть карточку.");
        } else {
            vehiclesStatus.setText("Машин на карте: " + i + ". Выберите машину, чтобы открыть карточку.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshVehicles(Activity activity) {
        vehiclesShown = loadVehicles(activity);
        fillVehicles(activity);
        if (vehiclesStatus != null && !vehiclesShown.isEmpty()) {
            vehiclesStatus.setText("Обновлено. Машин на карте: " + vehiclesShown.size() + ".");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openVehicle(Activity activity, Object obj) {
        Object fieldValue = fieldValue(obj, "route");
        if (fieldValue == null) {
            return;
        }
        try {
            activity.getClass().getMethod("markerClicked", Class.forName(T_TRANSPORT_INFO), Class.forName(T_TRANSPORT), Class.forName(T_NEW_ROUTE)).invoke(activity, null, obj, fieldValue);
        } catch (Throwable th) {
        }
        try {
            activity.getWindow().getDecorView().postDelayed(new Spoken(activity, "Открыта карточка машины. " + vehicleLabel(obj)), 450L);
        } catch (Throwable th2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Spoken implements Runnable {
        private final Activity activity;
        private final String spoken;

        Spoken(Activity activity, String str) {
            this.activity = activity;
            this.spoken = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                this.activity.getWindow().getDecorView().announceForAccessibility(this.spoken);
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static final class Item {
        final String description;
        final String key;
        final int lat;
        final int lng;
        final String name;
        final String search;
        final Object stop;

        Item(Object obj, String str, String str2, int i, int i2, String str3) {
            this.stop = obj;
            this.name = str;
            this.description = str2;
            this.lat = i;
            this.lng = i2;
            this.key = str3;
            this.search = WamMapA11y.normalize(str);
        }

        public String toString() {
            return this.description.length() == 0 ? this.name : this.name + ", " + this.description;
        }
    }
}
