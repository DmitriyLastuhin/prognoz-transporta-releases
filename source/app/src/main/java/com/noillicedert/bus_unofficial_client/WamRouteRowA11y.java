package com.noillicedert.bus_unofficial_client;

import android.view.View;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamRouteRowA11y {
    private WamRouteRowA11y() {
    }

    public static void label(View view, TextView textView, TextView textView2, TextView textView3) {
        if (view == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        add(sb, text(textView));
        add(sb, text(textView2));
        add(sb, text(textView3));
        if (sb.length() == 0) {
            return;
        }
        view.setContentDescription(sb.toString());
        view.setFocusable(true);
        view.setImportantForAccessibility(1);
        hide(textView);
        hide(textView2);
        hide(textView3);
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
            sb.append(", ");
        }
        sb.append(trim);
    }

    private static void hide(View view) {
        if (view != null) {
            view.setImportantForAccessibility(2);
        }
    }

    private static String text(TextView textView) {
        CharSequence text;
        if (textView == null || (text = textView.getText()) == null) {
            return null;
        }
        return text.toString();
    }
}
