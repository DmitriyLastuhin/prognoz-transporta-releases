package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamContactsHeading {
    private WamContactsHeading() {
    }

    public static void add(Context context, LinearLayout linearLayout) {
        TextView textView = new TextView(context);
        textView.setText("Контакты для связи с разработчиком");
        textView.setContentDescription("Контакты для связи с разработчиком");
        textView.setTextSize(16.0f);
        textView.setFocusable(true);
        textView.setFocusableInTouchMode(true);
        textView.setImportantForAccessibility(1);
        textView.setPadding(0, 0, 0, (int) ((context.getResources().getDisplayMetrics().density * 8.0f) + 0.5f));
        linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
    }
}
