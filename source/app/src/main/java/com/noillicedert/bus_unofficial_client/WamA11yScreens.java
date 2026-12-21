package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.ImageView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import com.noillicedert.bus_unofficial_client.activities.HomeActivity;
/* loaded from: classes.dex */
public final class WamA11yScreens {
    static final RecyclerView.OnChildAttachStateChangeListener ROWS = new Rows();

    /* loaded from: classes.dex */
    static final class Rows implements RecyclerView.OnChildAttachStateChangeListener {
        Rows() {
        }

        @Override // androidx.recyclerview.widget.RecyclerView.OnChildAttachStateChangeListener
        public void onChildViewAttachedToWindow(View view) {
            WamA11yScreens.fixTree(view);
            ViewParent parent = view.getParent();
            if (parent instanceof View) {
                WamMiddleA11y.recheck((View) parent);
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.OnChildAttachStateChangeListener
        public void onChildViewDetachedFromWindow(View view) {
        }
    }

    private WamA11yScreens() {
    }

    public static void fixActivity(Activity activity) {
        View decorView;
        try {
            Window window = activity.getWindow();
            if (window == null || (decorView = window.getDecorView()) == null) {
                return;
            }
            String titleFor = titleFor(activity.getClass().getName());
            if (titleFor != null && !titleFor.equals(activity.getTitle())) {
                activity.setTitle(titleFor);
            }
            fixTree(decorView);
            WamA11yX.fixActivity(activity);
            homeNav(activity);
        } catch (Throwable th) {
        }
    }

    public static void fixTree(View view) {
        if (view != null) {
            try {
                walk(view, 0);
            } catch (Throwable th) {
            }
        }
    }

    private static void homeNav(Activity activity) {
        try {
            if (activity instanceof HomeActivity) {
                return;
            }
            View findViewById = activity.findViewById(R.id.toolbar);
            if (findViewById instanceof Toolbar) {
                return;
            }
            ((Toolbar) findViewById).setNavigationContentDescription("Меню");
        } catch (Throwable th) {
        }
    }

    private static boolean isLive(int i) {
        return i == R.id.errorText || i == R.id.no_lists || i == R.id.no_routes || i == R.id.no_stops || i == R.id.no_transport || i == R.id.tv_info;
    }

    private static void enlargeToolbarOverflow(View view) {
        try {
            if (!(view instanceof ImageView)
                    || !"Другие параметры".contentEquals(view.getContentDescription())) {
                return;
            }
            ViewParent parent = view.getParent();
            if (!(parent instanceof ViewGroup)) {
                return;
            }
            int size = Math.round(48.0f * view.getResources().getDisplayMetrics().density);
            if (view.getMinimumWidth() != size) {
                view.setMinimumWidth(size);
            }
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null && params.width != size) {
                params.width = size;
                view.setLayoutParams(params);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String labelFor(int i) {
        if (i == R.id.btn_next) {
            return "Дальше";
        }
        if (i == R.id.btn_request) {
            return "Запросить";
        }
        if (i == R.id.bubble_moreinfo) {
            return "Подробнее";
        }
        if (i == R.id.but_check_updates) {
            return "Обновить данные";
        }
        if (i == R.id.favicon) {
            return "Избранное";
        }
        if (i == R.id.forecast_more) {
            return "Показать все рейсы";
        }
        if (i == R.id.imageButton) {
            return "Показать прогноз";
        }
        if (i == R.id.stop_favorite) {
            return "Избранное";
        }
        return null;
    }

    private static String titleFor(String str) {
        if (str == null) {
            return null;
        }
        if ("com.noillicedert.bus_unofficial_client.activities.HomeActivity".equals(str)) {
            // Заголовок окна главного экрана зависит от раздела и ставится в
            // HomeActivity.showFragment(). Нельзя принудительно писать
            // «Главный экран» для «Избранных» или «Списков маршрутов».
            return null;
        }
        if ("com.noillicedert.bus_unofficial_client.activities.ForecastActivity".equals(str)) {
            return "Прогноз остановки";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.MapActivity".equals(str)) {
            return "Карта";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.SearchActivity".equals(str)) {
            return "Поиск остановок";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.CityPickerActivity".equals(str)) {
            return "Выбор города";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.TransportRoutesActivity".equals(str)) {
            return "Маршруты";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.TransportMapLocationActivity".equals(str)) {
            return "Карта транспорта";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.TransportLocationActivity".equals(str)) {
            return "Ближайший транспорт";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.TripStopsActivity".equals(str)) {
            return "Следующие остановки";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.UnknownRouteActivity".equals(str)) {
            return "Неизвестный маршрут";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.EditFavoriteStop".equals(str)) {
            return "Избранная остановка";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.EditRoutesListActivity".equals(str)) {
            return "Список маршрутов";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.PrefActivity".equals(str)) {
            return "Настройки";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.SupportActivity".equals(str)) {
            return "Поддержка";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.HelpActivity".equals(str)) {
            return "Помощь";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.AboutActivity".equals(str)) {
            return "О приложении";
        }
        if ("com.noillicedert.bus_unofficial_client.activities.TestStopFindActivity".equals(str)) {
            return "Проверка поиска";
        }
        return null;
    }

    private static void walk(View view, int i) {
        if (view == null || i > 64) {
            return;
        }
        WamA11yX.apply(view);
        enlargeToolbarOverflow(view);
        int id = view.getId();
        String labelFor = labelFor(id);
        if (labelFor != null && view.getContentDescription() == null) {
            view.setContentDescription(labelFor);
        }
        if (isLive(id)) {
            view.setAccessibilityLiveRegion(1);
        }
        if ((view instanceof ImageView) && view.getContentDescription() == null) {
            if (view.isClickable()) {
                view.setContentDescription("Кнопка");
            } else {
                view.setImportantForAccessibility(2);
            }
        }
        if (view instanceof RecyclerView) {
            RecyclerView recyclerView = (RecyclerView) view;
            RecyclerView.OnChildAttachStateChangeListener onChildAttachStateChangeListener = ROWS;
            recyclerView.removeOnChildAttachStateChangeListener(onChildAttachStateChangeListener);
            recyclerView.addOnChildAttachStateChangeListener(onChildAttachStateChangeListener);
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                walk(viewGroup.getChildAt(i2), i + 1);
            }
        }
    }
}
