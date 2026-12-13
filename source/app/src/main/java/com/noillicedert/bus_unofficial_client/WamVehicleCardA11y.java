package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamVehicleCardA11y {
    private static final int ID_ROUTE_FROM = 2131362048;
    private static final int ID_ROUTE_GOS = 2131362049;
    private static final int ID_ROUTE_LAST = 2131362050;
    private static final int ID_ROUTE_NAME = 2131362051;
    private static final int ID_ROUTE_STOP = 2131362052;
    private static final int ID_ROUTE_TIME = 2131362053;
    private static final int ID_ROUTE_TO = 2131362054;
    private static final int ID_UPDATE_TIME = 2131362159;

    private WamVehicleCardA11y() {
    }

    public static void update(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            label(activity, R.id.route_name, "Маршрут: ");
            label(activity, R.id.route_from, "Откуда: ");
            label(activity, R.id.route_to, "Куда: ");
            label(activity, R.id.route_stop, "Остановка: ");
            label(activity, R.id.route_gos, "Машина: ");
            label(activity, R.id.route_time, "До прибытия: ");
            label(activity, R.id.route_last, "Данные обновлены: ");
            label(activity, R.id.update_time, "Обновлено: ");
        } catch (Throwable th) {
        }
    }

    private static void label(Activity activity, int i, String str) {
        try {
            View findViewById = activity.findViewById(i);
            if (!(findViewById instanceof TextView)) {
                return;
            }
            TextView textView = (TextView) findViewById;
            CharSequence text = textView.getText();
            if (text != null && text.length() != 0) {
                textView.setContentDescription(str + text.toString());
                textView.setImportantForAccessibility(1);
                return;
            }
            textView.setContentDescription(null);
        } catch (Throwable th) {
        }
    }

    public static void labelForecast(TableLayout tableLayout) {
        if (tableLayout == null) {
            return;
        }
        try {
            tableLayout.setContentDescription("Прогноз по остановкам");
            tableLayout.setImportantForAccessibility(1);
            int childCount = tableLayout.getChildCount();
            for (int i = 0; i < childCount; i++) {
                labelRow(tableLayout.getChildAt(i));
            }
        } catch (Throwable th) {
        }
    }

    private static void labelRow(View view) {
        try {
            if (!(view instanceof TableRow)) {
                return;
            }
            ViewGroup viewGroup = (ViewGroup) view;
            if (viewGroup.getChildCount() < 2) {
                return;
            }
            View childAt = viewGroup.getChildAt(0);
            View childAt2 = viewGroup.getChildAt(1);
            if ((childAt instanceof TextView) && (childAt2 instanceof TextView)) {
                String trim = ((TextView) childAt).getText().toString().trim();
                String trim2 = ((TextView) childAt2).getText().toString().trim();
                if (trim.length() == 0) {
                    return;
                }
                if (trim2.length() != 0) {
                    if (Character.isDigit(trim2.charAt(0))) {
                        trim = trim + ", примерно через " + trim2;
                    } else {
                        trim = trim + ": " + trim2;
                    }
                }
                view.setContentDescription(trim);
                view.setFocusable(true);
                view.setImportantForAccessibility(1);
                childAt.setImportantForAccessibility(2);
                childAt2.setImportantForAccessibility(2);
            }
        } catch (Throwable th) {
        }
    }
}
