package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Показывает полный текст свободной лицензии, встроенный в APK.
 */
public final class WamLicenseInfo {
    private WamLicenseInfo() {
    }

    public static void addButton(final Activity activity, LinearLayout parent) {
        Button button = new Button(activity);
        button.setText("Лицензия GPL-3.0-only");
        button.setContentDescription("Открыть текст лицензии GPL-3.0-only");
        button.setAllCaps(false);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                show(activity);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(activity, 8);
        parent.addView(button, params);
    }

    private static void show(Activity activity) {
        try {
            TextView text = new TextView(activity);
            text.setText(readLicense(activity));
            WamLinks.makeClickable(text);
            text.setTextSize(2, 16.0f);
            text.setFocusable(true);
            text.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            int padding = dp(activity, 20);
            text.setPadding(padding, dp(activity, 8), padding, padding);

            ScrollView scroll = new ScrollView(activity);
            scroll.setFillViewport(false);
            scroll.setFocusable(false);
            scroll.setFocusableInTouchMode(false);
            scroll.addView(text, new ScrollView.LayoutParams(-1, -2));

            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle("GNU GPL v3.0 only")
                    .setView(scroll)
                    .setPositiveButton("Закрыть", null)
                    .setCancelable(true)
                    .show();
            WamDialogA11y.styleButtons(dialog, activity);
        } catch (Throwable ignored) {
            WamDebug.toast(activity, "Не удалось открыть текст лицензии.");
        }
    }

    private static String readLicense(Activity activity) throws Exception {
        InputStream input = activity.getAssets().open("LICENSE");
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) > 0) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), "UTF-8");
        } finally {
            input.close();
        }
    }

    private static int dp(Activity activity, int value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }
}
