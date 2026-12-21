package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.content.res.Resources;
import android.database.DataSetObserver;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import androidx.appcompat.view.menu.ActionMenuItemView;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
/* loaded from: classes.dex */
public final class WamA11yX {
    private static WeakReference<ListView> sLastList;
    private static Runnable sPending;
    private static int sIdForecastMore = -1;
    private static int sIdStopFavorite = -1;
    private static int sIdFavicon = -1;
    private static int sIdSearchList = -1;
    private static int sIdTabHost = -1;
    private static final WeakHashMap<Object, Boolean> sWatched = new WeakHashMap<>();
    private static final DataSetObserver OBS = new DataSetObserver() { // from class: com.noillicedert.bus_unofficial_client.WamA11yX.1
        @Override // android.database.DataSetObserver
        public void onChanged() {
            final ListView listView = WamA11yX.sLastList == null ? null : (ListView) WamA11yX.sLastList.get();
            if (listView == null) {
                return;
            }
            listView.post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamA11yX.1.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        WamA11yX.walkAll(listView, 0);
                    } catch (Throwable th) {
                    }
                    WamA11yX.announceCount(listView);
                }
            });
        }

        @Override // android.database.DataSetObserver
        public void onInvalidated() {
        }
    };

    private WamA11yX() {
    }

    public static void fixActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            String name = activity.getClass().getName();
            if (name.endsWith("activities.SearchActivity")) {
                fixSearch(activity);
            } else if (name.endsWith("activities.ForecastActivity")) {
                fixTabs(activity);
            }
        } catch (Throwable th) {
        }
    }

    public static void apply(View view) {
        if (view == null) {
            return;
        }
        try {
            if (sIdFavicon == -1) {
                init(view.getResources(), view.getContext().getPackageName());
            }
            if (view instanceof ActionMenuItemView) {
                WamA11yActions.hideTooltipFromTalkBack(view);
            }
            int id = view.getId();
            if (id == 0) {
                return;
            }
            if (id == sIdForecastMore) {
                ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                int dp = dp(view, 56);
                int dp2 = dp(view, 48);
                if (layoutParams != null && (layoutParams.width != dp || layoutParams.height != dp2)) {
                    layoutParams.width = dp;
                    layoutParams.height = dp2;
                    view.setLayoutParams(layoutParams);
                }
            } else if (id == sIdStopFavorite) {
                minSize(view);
                ViewGroup.LayoutParams layoutParams2 = view.getLayoutParams();
                if (layoutParams2 instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams2;
                    int dp3 = dp(view, 24);
                    if (marginLayoutParams.topMargin != dp3) {
                        marginLayoutParams.topMargin = dp3;
                        view.setLayoutParams(marginLayoutParams);
                    }
                }
            } else if (id == sIdFavicon) {
                ViewGroup.LayoutParams layoutParams3 = view.getLayoutParams();
                if (layoutParams3 != null && layoutParams3.width > 0) {
                    int dp4 = dp(view, 48);
                    if (layoutParams3.width < dp4) {
                        layoutParams3.width = dp4;
                        view.setLayoutParams(layoutParams3);
                    }
                    return;
                }
                minSize(view);
            }
        } catch (Throwable th) {
        }
    }

    private static void init(Resources resources, String str) {
        sIdForecastMore = resources.getIdentifier("forecast_more", "id", str);
        sIdStopFavorite = resources.getIdentifier("stop_favorite", "id", str);
        sIdFavicon = resources.getIdentifier("favicon", "id", str);
        sIdSearchList = resources.getIdentifier("search_list", "id", str);
        sIdTabHost = resources.getIdentifier("TabHost02", "id", str);
        if (sIdFavicon == 0) {
            sIdFavicon = -2;
        }
        if (sIdSearchList == 0) {
            sIdSearchList = -2;
        }
        if (sIdTabHost == 0) {
            sIdTabHost = -2;
        }
    }

    private static void minSize(View view) {
        int dp = dp(view, 48);
        if (view.getMinimumWidth() != dp || view.getMinimumHeight() != dp) {
            view.setMinimumWidth(dp);
            view.setMinimumHeight(dp);
        }
    }

    private static int dp(View view, int i) {
        return Math.round(i * view.getResources().getDisplayMetrics().density);
    }

    private static void fixSearch(Activity activity) {
        final ListView listView = (ListView) activity.findViewById(sIdSearchList);
        if (listView == null) {
            return;
        }
        sLastList = new WeakReference<>(listView);
        watch(listView.getAdapter(), listView);
        listView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.noillicedert.bus_unofficial_client.WamA11yX.2
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                try {
                    WamA11yX.watch(listView.getAdapter(), listView);
                    WamA11yX.walkAll(listView, 0);
                } catch (Throwable th) {
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void watch(ListAdapter listAdapter, ListView listView) {
        try {
            if ((listAdapter instanceof BaseAdapter) && !sWatched.containsKey(listAdapter)) {
                sWatched.put(listAdapter, Boolean.TRUE);
                ((BaseAdapter) listAdapter).registerDataSetObserver(OBS);
                sLastList = new WeakReference<>(listView);
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void walkAll(View view, int i) {
        if (view == null || i > 32) {
            return;
        }
        apply(view);
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                walkAll(viewGroup.getChildAt(i2), i + 1);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void announceCount(final ListView listView) {
        try {
            if (sPending != null) {
                listView.removeCallbacks(sPending);
            }
            final long elapsedRealtime = SystemClock.elapsedRealtime();
            sPending = new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamA11yX.3
                @Override // java.lang.Runnable
                public void run() {
                    String str;
                    try {
                        if (SystemClock.elapsedRealtime() - elapsedRealtime < 400) {
                            return;
                        }
                        int count = listView.getCount();
                        if (count == 0) {
                            str = "Ничего не найдено";
                        } else if (count == 1) {
                            str = "Найдена 1 остановка";
                        } else if (count >= 2 && count <= 4) {
                            str = "Найдено " + count + " остановки";
                        } else {
                            str = "Найдено " + count + " остановок";
                        }
                        listView.announceForAccessibility(str);
                    } catch (Throwable th) {
                    }
                }
            };
            listView.postDelayed(sPending, 500L);
        } catch (Throwable th) {
        }
    }

    private static void fixTabs(Activity activity) {
        final TabHost tabHost = (TabHost) activity.findViewById(sIdTabHost);
        if (tabHost == null) {
            return;
        }
        syncTabs(tabHost);
        tabHost.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.noillicedert.bus_unofficial_client.WamA11yX.4
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                try {
                    WamA11yX.syncTabs(tabHost);
                } catch (Throwable th) {
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void syncTabs(TabHost tabHost) {
        View findViewById = tabHost.findViewById(16908307);
        if (!(findViewById instanceof TabWidget)) {
            return;
        }
        TabWidget tabWidget = (TabWidget) findViewById;
        int currentTab = tabHost.getCurrentTab();
        int childCount = tabWidget.getChildCount();
        int i = 0;
        while (i < childCount) {
            View childAt = tabWidget.getChildAt(i);
            if (childAt != null) {
                String labelOf = labelOf(childAt);
                if (labelOf == null) {
                    if (i == 0) {
                        labelOf = "Список";
                    } else {
                        labelOf = i == 1 ? "Карта" : "Вкладка " + (i + 1);
                    }
                }
                boolean z = i == currentTab;
                if (Build.VERSION.SDK_INT >= 30) {
                    setIfChanged(childAt, labelOf);
                    // Состояние выбранной вкладки TalkBack уже берёт из
                    // selected и роли «Вкладка». Явный stateDescription
                    // «выбрана» заставлял его повторять состояние дважды:
                    // «выбрана. выбрано.». Поэтому очищаем его.
                    setState(childAt, "");
                } else {
                    if (z) {
                        labelOf = labelOf + ", выбрана";
                    }
                    setIfChanged(childAt, labelOf);
                }
                if (childAt.isSelected() != z) {
                    childAt.setSelected(z);
                }
            }
            i++;
        }
    }

    private static void setIfChanged(View view, String str) {
        CharSequence contentDescription = view.getContentDescription();
        if (contentDescription == null || !str.contentEquals(contentDescription)) {
            view.setContentDescription(str);
        }
    }

    private static void setState(View view, String str) {
        try {
            CharSequence stateDescription = view.getStateDescription();
            if (stateDescription != null && str.contentEquals(stateDescription)) {
                return;
            }
            view.setStateDescription(str);
        } catch (Throwable th) {
        }
    }

    private static String labelOf(View view) {
        CharSequence text;
        if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null && text.length() > 0) {
            return text.toString();
        }
        if ((view instanceof ViewGroup) && !(view instanceof ImageView)) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                String labelOf = labelOf(viewGroup.getChildAt(i));
                if (labelOf != null) {
                    return labelOf;
                }
            }
            return null;
        }
        return null;
    }
}
