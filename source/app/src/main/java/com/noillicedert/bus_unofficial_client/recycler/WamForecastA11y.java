package com.noillicedert.bus_unofficial_client.recycler;

import android.view.View;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamForecastA11y {
    public static void applyNoNumber(View view, TextView textView, TextView textView2, TextView textView3, TextView textView4) {
        fillNoNumber(view, textView, textView2, textView3, textView4);
    }

    public static void applyRowNoNumber(View view, TextView textView, TextView textView2, TextView textView3) {
        fillNoNumberRow(view, textView, textView2, textView3);
    }

    private static void fillNoNumber(View view, TextView textView, TextView textView2, TextView textView3, TextView textView4) {
        if (view == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            add(sb, routeOf(textOf(textView)));
            add(sb, boardOf(textOf(textView2)));
            add(sb, textOf(textView3));
            add(sb, timeOf(textOf(textView4)));
            view.setContentDescription(sb.length() == 0 ? null : sb.toString());
            view.setFocusable(true);
            hide(textView);
            hide(textView2);
            hide(textView3);
            hide(textView4);
        } catch (Throwable th) {
        }
    }

    private static void fillNoNumberRow(View view, TextView textView, TextView textView2, TextView textView3) {
        if (view == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            add(sb, "следующий рейс");
            add(sb, boardOf(textOf(textView)));
            add(sb, textOf(textView3));
            add(sb, timeOf(textOf(textView2)));
            view.setContentDescription(sb.length() == 0 ? null : sb.toString());
            view.setFocusable(true);
            hide(textView);
            hide(textView2);
            hide(textView3);
        } catch (Throwable th) {
        }
    }

    /** Дополняет описание строки направлением машины, когда оно пришло из API. */
    public static void appendDirection(View view, String direction) {
        if (view == null || direction == null) {
            return;
        }
        String text = direction.trim();
        if (text.length() == 0) {
            return;
        }
        try {
            CharSequence description = view.getContentDescription();
            String base = description == null ? "" : description.toString();
            if (base.contains(text)) {
                return;
            }
            view.setContentDescription(base.length() == 0
                    ? "направление " + text
                    : base + ". направление " + text);
        } catch (Throwable ignored) {
        }
    }

    private static String boardOf(String str) {
        if (str == null) {
            return null;
        }
        String text = str.trim();
        return text.length() == 0 ? null : "борт " + text;
    }

    private static String timeOf(String str) {
        int i;
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        boolean z = false;
        if (trim.startsWith("~")) {
            z = true;
            trim = trim.substring(1).trim();
        }
        if (trim.endsWith("мин.")) {
            trim = trim.substring(0, trim.length() - 4).trim();
        } else if (trim.endsWith("мин")) {
            trim = trim.substring(0, trim.length() - 3).trim();
        }
        if (trim.startsWith("<")) {
            return "меньше минуты";
        }
        String str2 = "минут";
        try {
            i = Integer.parseInt(trim);
        } catch (NumberFormatException unused) {
            i = -1;
        }
        if (i < 0) {
            return trim;
        }
        int i2 = i % 10;
        int i3 = i % 100;
        if (i2 == 1 && i3 != 11) {
            str2 = "минута";
        } else if (i2 >= 2 && i2 <= 4 && (i3 < 12 || i3 > 14)) {
            str2 = "минуты";
        }
        StringBuilder sb = new StringBuilder();
        if (z) {
            sb.append("примерно ");
        }
        sb.append(trim);
        sb.append(" ");
        sb.append(str2);
        return sb.toString();
    }

    private WamForecastA11y() {
    }

    public static void apply(View view, TextView textView, TextView textView2, TextView textView3, TextView textView4) {
        fill(view, textView, textView2, textView3, textView4);
    }

    public static void applyRow(View view, TextView textView, TextView textView2, TextView textView3) {
        fill(view, textView, textView2, textView3, null);
    }

    private static void fill(View view, TextView textView, TextView textView2, TextView textView3, TextView textView4) {
        if (view == null) {
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            add(sb, routeOf(textOf(textView)));
            add(sb, textOf(textView2));
            add(sb, textOf(textView3));
            add(sb, timeOf(textOf(textView4)));
            view.setContentDescription(sb.length() == 0 ? null : sb.toString());
            view.setFocusable(true);
            hide(textView);
            hide(textView2);
            hide(textView3);
            hide(textView4);
        } catch (Throwable th) {
        }
    }

    public static String routeOf(String str) {
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        String[] strArr = {"Тр", "А", "М", "Т"};
        String[] strArr2 = {"трамвай", "автобус", "маршрутка", "троллейбус"};
        for (int i = 0; i < 4; i++) {
            String str2 = strArr[i] + "-";
            if (trim.startsWith(str2)) {
                String trim2 = trim.substring(str2.length()).trim();
                return trim2.length() == 0 ? strArr2[i] : strArr2[i] + " " + trim2;
            }
        }
        return trim;
    }

    private static void add(StringBuilder sb, String str) {
        if (str == null) {
            return;
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return;
        }
        if (sb.length() > 0) {
            char charAt = sb.charAt(sb.length() - 1);
            if (charAt == '.' || charAt == '!' || charAt == '?') {
                sb.append(' ');
            } else {
                sb.append(". ");
            }
        }
        sb.append(trim);
    }

    private static String textOf(TextView textView) {
        CharSequence text;
        if (textView == null || (text = textView.getText()) == null) {
            return null;
        }
        return text.toString();
    }

    private static void hide(View view) {
        if (view != null) {
            view.setImportantForAccessibility(2);
        }
    }
}
