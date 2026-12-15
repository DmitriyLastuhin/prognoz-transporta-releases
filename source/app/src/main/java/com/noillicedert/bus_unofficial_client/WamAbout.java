package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.wam.license.LicenseUi;
/* loaded from: classes.dex */
public final class WamAbout {
    public static final int MENU_ID = 2131392377;
    private static final String TITLE = "О приложении";

    /* loaded from: classes.dex */
    public static final class ContactClick implements View.OnClickListener {
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            try {
                String str = (String) view.getTag();
                if (str == null) {
                    return;
                }
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(str));
                intent.addFlags(268435456);
                view.getContext().startActivity(intent);
            } catch (Throwable th) {
            }
        }
    }

    public static void show(Activity activity) {
        try {
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            int padding = dp(activity, 20);
            content.setPadding(padding, dp(activity, 8), padding, 0);

            addText(activity, content,
                    "Неофициальное приложение для пассажиров городского транспорта: "
                            + "прогноз прибытия к остановке, избранные остановки, маршруты "
                            + "и транспорт на карте рядом.",
                    false);
            addText(activity, content,
                    "Приложение прежде всего разрабатывалось для незрячих пассажиров: "
                            + "весь интерфейс рассчитан на работу с программой экранного "
                            + "доступа TalkBack.",
                    false);
            addText(activity, content, "Разработчик: Дмитрий Ластухин", true);

            String version = versionText(activity);
            if (version.length() > 0) {
                addText(activity, content, "Версия приложения: " + version, true);
                addCopyButton(activity, content,
                        "Скопировать версию",
                        "Скопировать версию приложения в буфер обмена",
                        "Версия приложения",
                        version);
            }

            String status = LicenseUi.status(activity);
            String license = status;
            String device = "";
            int deviceIndex = status.indexOf("ID устройства:");
            if (deviceIndex >= 0) {
                license = status.substring(0, deviceIndex).trim();
                device = status.substring(deviceIndex).trim();
            }
            if (license.length() > 0) {
                addText(activity, content, license.replace("\n", " "), true);
                addCopyButton(activity, content,
                        "Скопировать лицензию",
                        "Скопировать состояние лицензии в буфер обмена",
                        "Лицензия",
                        license);
            }
            if (device.length() > 0) {
                addText(activity, content, device, true);
                String deviceId = device;
                int colon = device.indexOf(':');
                if (colon >= 0) {
                    deviceId = device.substring(colon + 1).trim();
                }
                addCopyButton(activity, content,
                        "Скопировать ID устройства",
                        "Скопировать ID устройства в буфер обмена",
                        "ID устройства",
                        deviceId);
            }

            ScrollView scrollView = new ScrollView(activity);
            scrollView.addView(content, new ScrollView.LayoutParams(-1, -2));
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(0, 0, 0, 0);
            root.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
            root.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));

            Button button = new Button(activity);
            button.setText("Проверить обновления");
            button.setContentDescription("Проверить обновления приложения");
            button.setAllCaps(false);
            button.setOnClickListener(new WamUpdateButton(activity));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, -2);
            buttonParams.topMargin = dp(activity, 12);
            root.addView(button, buttonParams);
            LicenseUi.addButton(activity, root);

            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(TITLE)
                    .setView(root)
                    .setPositiveButton("Закрыть", (DialogInterface.OnClickListener) null)
                    .show();
            WamDialogA11y.styleButtons(dialog, activity);
        } catch (Throwable th) {
        }
    }

    private static TextView addText(Activity activity, LinearLayout parent, String text, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(2, 16.0f);
        view.setFocusable(true);
        view.setImportantForAccessibility(1);
        view.setPadding(0, dp(activity, 4), 0, dp(activity, 4));
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        parent.addView(view, new LinearLayout.LayoutParams(-1, -2));
        return view;
    }

    private static void addCopyButton(final Activity activity, LinearLayout parent,
                                      String text, String description,
                                      final String label, final String value) {
        Button button = new Button(activity);
        button.setText(text);
        button.setContentDescription(description);
        button.setAllCaps(false);
        button.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                copy(activity, label, value);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(activity, 2);
        parent.addView(button, params);
    }

    private static void copy(Activity activity, String label, String value) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
            String message = "Скопировано: " + label;
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
            activity.getWindow().getDecorView().announceForAccessibility(message);
        } catch (Throwable th) {
            Toast.makeText(activity, "Не удалось скопировать", Toast.LENGTH_SHORT).show();
        }
    }

    private static int dp(Activity activity, int i) {
        return (int) ((i * activity.getResources().getDisplayMetrics().density) + 0.5f);
    }

    private WamAbout() {
    }

    public static void addMenuItem(Activity activity) {
        try {
            View findViewById = activity.findViewById(R.id.navigation_view);
            if (findViewById == null) {
                return;
            }
            Object invoke = findViewById.getClass().getMethod("getMenu", new Class[0]).invoke(findViewById, new Object[0]);
            if (!(invoke instanceof Menu)) {
                return;
            }
            ((Menu) invoke).add(0, MENU_ID, 100, TITLE).setCheckable(false).setIcon(R.drawable.all_about_24dp);
        } catch (Throwable th) {
        }
    }

    private static String versionText(Activity activity) {
        try {
            PackageInfo packageInfo = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            if (packageInfo.versionName == null) {
                return "";
            }
            return packageInfo.versionName + " (" + packageInfo.versionCode + ")";
        } catch (Throwable th) {
            return "";
        }
    }
}
