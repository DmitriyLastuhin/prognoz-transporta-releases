package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.Html;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Раздел «Поддержка»: сюда перенесены контакты разработчика из «О приложении».
 * Все кнопки озвучиваются TalkBack: у каждой есть текст и contentDescription.
 */
public final class WamSupport {

    public static final int MENU_ID = 2131392379;
    private static final String TITLE = "Поддержка";

    private static final String INTRO =
            "Напишите разработчику, если нужна помощь: установка и обновление, добавление города, "
                    + "ошибка в прогнозе, вопрос по лицензии или предложение по приложению.<br/><br/>"
                    + "Удобнее всего — Telegram или почта. Ответит Дмитрий Ластухин.";

    private WamSupport() {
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
            ((Menu) invoke).add(0, MENU_ID, 98, TITLE).setCheckable(false).setIcon(R.drawable.all_support_24dp);
        } catch (Throwable th) {
        }
    }

    public static void show(Activity activity) {
        try {
            float f = activity.getResources().getDisplayMetrics().density;
            int i = (int) ((24.0f * f) + 0.5f);

            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(i, i, i, i);

            TextView textView = new TextView(activity);
            textView.setText(Html.fromHtml(INTRO));
            textView.setTextSize(2, 16.0f);
            textView.setFocusable(true);
            textView.setImportantForAccessibility(1);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));

            WamContactsHeading.add(activity, linearLayout);

            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setPadding(0, (int) ((8.0f * f) + 0.5f), 0, 0);
            linearLayout2.addView(contactButton(activity, "Почта", "mailto:lastuhin@yandex.ru", "Написать на почту"), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(contactButton(activity, "Telegram", "https://t.me/Lastuhin", "Открыть Telegram"), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(contactButton(activity, "ВКонтакте", "https://vk.com/lastuhin", "Открыть ВКонтакте"), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(contactButton(activity, "Макс", "https://max.ru/u/f9LHodD0cOLkuOTA0QCcZ-2rpOutpEAL9i4VJwa5W5D6huIf9P9q1aVCUZo", "Открыть Макс"), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));

            new AlertDialog.Builder(activity)
                    .setTitle(TITLE)
                    .setView(linearLayout)
                    .setPositiveButton("Закрыть", (DialogInterface.OnClickListener) null)
                    .show();
        } catch (Throwable th) {
        }
    }

    private static Button contactButton(Context context, String str, String str2, String str3) {
        Button button = new Button(context);
        button.setText(str);
        button.setContentDescription(str3);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(0, 0, 0, 0);
        button.setTextSize(2, 14.0f);
        button.setTag(str2);
        button.setOnClickListener(new WamAbout.ContactClick());
        return button;
    }
}
