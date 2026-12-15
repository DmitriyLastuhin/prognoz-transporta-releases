package com.wam.license;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.text.Editable;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.noillicedert.bus_unofficial_client.WamDebug;
import com.wam.license.WamLicense;
/* loaded from: classes.dex */
public final class LicenseUi {
    private static final long DAY_MS = 86400000;
    private static final long TRIAL_MS = 432000000;

    public static void announce(Context context, String str) {
        try {
            ((Activity) context).getWindow().getDecorView().announceForAccessibility(str);
        } catch (Throwable unused) {
        }
    }

    private LicenseUi() {
    }

    public static String status(Context context) {
        String str;
        try {
            str = WamLicense.deviceId(context);
        } catch (Throwable th) {
            str = "";
        }
        try {
            WamLicense.State load = WamLicense.load(context);
            long currentTimeMillis = System.currentTimeMillis();
            long j = load == null ? 0L : load.last;
            if (j <= 0 || currentTimeMillis + DAY_MS >= j) {
                j = currentTimeMillis;
            }
            String str2 = load == null ? null : load.code;
            if (str2 != null) {
                int checkCodeAt = WamLicense.checkCodeAt(context, str2, j);
                if (checkCodeAt == 1) {
                    String termText = WamLicense.termText(context);
                    return "Лицензия активирована.\n" + (termText != null ? termText + "\n" : "") + idLine(str);
                } else if (checkCodeAt == 2) {
                    return "Срок лицензии истёк. Введите новый код активации.\n" + idLine(str);
                }
            }
            long j2 = load == null ? 0L : load.first;
            if (j2 > 0) {
                currentTimeMillis = j2;
            }
            long j3 = TRIAL_MS - (j - currentTimeMillis);
            if (j3 > 0) {
                return "Пробный период: осталось " + (((j3 + DAY_MS) - 1) / DAY_MS) + " дн.\n" + idLine(str);
            }
            return "Пробный период завершён. Введите код активации.\n" + idLine(str);
        } catch (Throwable th2) {
            return "Состояние лицензии недоступно.\n" + idLine(str);
        }
    }

    public static String withStatus(Context context, String str) {
        String replace = status(context).replace("\n", "<br/>");
        if (str == null) {
            str = "";
        }
        return str + "<b>Лицензия:</b><br/>" + replace + "<br/><br/>";
    }

    public static void addButton(final Activity activity, LinearLayout linearLayout) {
        try {
            Button button = new Button(activity);
            button.setText("Лицензия");
            button.setAllCaps(false);
            button.setContentDescription("Лицензия: состояние и ввод кода активации");
            button.setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.LicenseUi.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    LicenseUi.open(activity);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(activity, 8);
            linearLayout.addView(button, layoutParams);
        } catch (Throwable th) {
        }
    }

    private static boolean isActive(Context context) {
        try {
            WamLicense.State load = WamLicense.load(context);
            if (load != null && load.code != null) {
                long currentTimeMillis = System.currentTimeMillis();
                if (load.last > 0 && DAY_MS + currentTimeMillis < load.last) {
                    currentTimeMillis = load.last;
                }
                return WamLicense.checkCodeAt(context, load.code, currentTimeMillis) == 1;
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    public static void open(final Activity activity) {
        final Context applicationContext = activity.getApplicationContext();
        try {
            final String deviceId = WamLicense.deviceId(applicationContext);
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            int dp = dp(activity, 20);
            linearLayout.setPadding(dp, dp(activity, 8), dp, 0);
            final TextView textView = new TextView(activity);
            textView.setText(status(applicationContext));
            textView.setTextSize(2, 16.0f);
            textView.setPadding(dp(activity, 8), 0, dp(activity, 8), 0);
            textView.setFocusable(true);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
            if (!isActive(applicationContext)) {
                final EditText editText = new EditText(activity);
                editText.setHint("Код активации, например ABCD-EFGH");
                editText.setSingleLine(true);
                editText.setInputType(4097);
                editText.setContentDescription("Поле для кода активации, 8 символов");
                editText.setMinHeight(dp(activity, 56));
                editText.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
                final Button button = new Button(activity);
                button.setText("Скопировать ID устройства");
                styleButton(button, activity);
                button.setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.LicenseUi.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        try {
                            ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("ID устройства", deviceId));
                            String str = "ID устройства скопирован: " + deviceId;
                            Toast.makeText(activity, str, 0).show();
                            LicenseUi.announce(activity, str);
                        } catch (Throwable th) {
                            String str2 = "ID устройства: " + deviceId;
                            Toast.makeText(activity, str2, 1).show();
                            LicenseUi.announce(activity, str2);
                        }
                    }
                });
                linearLayout.addView(button, new LinearLayout.LayoutParams(-1, -2));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = dp(activity, 12);
                linearLayout.addView(editText, layoutParams);
                final Button button2 = new Button(activity);
                button2.setText("Вставить из буфера");
                styleButton(button2, activity);
                button2.setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.LicenseUi.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        try {
                            ClipboardManager clipboardManager = (ClipboardManager) activity.getSystemService("clipboard");
                            if (clipboardManager != null && clipboardManager.hasPrimaryClip() && clipboardManager.getPrimaryClip() != null && clipboardManager.getPrimaryClip().getItemCount() > 0) {
                                CharSequence coerceToText = clipboardManager.getPrimaryClip().getItemAt(0).coerceToText(activity);
                                editText.setText(coerceToText == null ? "" : coerceToText.toString().trim());
                                editText.setSelection(editText.getText().length());
                                LicenseUi.announce(activity, "Код вставлен.");
                                return;
                            }
                            Toast.makeText(activity, "Буфер обмена пуст.", 0).show();
                            LicenseUi.announce(activity, "Буфер обмена пуст.");
                        } catch (Throwable th) {
                            Activity activity2 = activity;
                            Toast.makeText(activity2, "Не удалось прочитать буфер обмена.", 0).show();
                            LicenseUi.announce(activity2, "Не удалось прочитать буфер обмена.");
                        }
                    }
                });
                final Button button3 = new Button(activity);
                button3.setText("Активировать");
                styleButton(button3, activity);
                button3.setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.LicenseUi.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        int i;
                        Editable text = editText.getText();
                        String obj = text == null ? "" : text.toString();
                        try {
                            i = WamLicense.checkCode(applicationContext, obj);
                        } catch (Throwable th) {
                            i = 0;
                        }
                        if (i != 1) {
                            Toast.makeText(activity, "Код не подходит для этого устройства или истёк. Нужен код из 8 символов, вида XXXX-XXXX.", 1).show();
                            LicenseUi.announce(activity, "Код не подходит для этого устройства или истёк. Нужен код из 8 символов, вида XXXX-XXXX.");
                            return;
                        }
                        try {
                            WamLicense.State load = WamLicense.load(applicationContext);
                            String normalize = WamLicense.normalize(obj);
                            if (!normalize.startsWith(WamDebug.TAG)) {
                                normalize = WamDebug.TAG + normalize;
                            }
                            load.code = normalize;
                            WamLicense.save(applicationContext, load);
                            textView.setText(LicenseUi.status(applicationContext));
                            editText.setVisibility(8);
                            button3.setVisibility(8);
                            button2.setVisibility(8);
                            button.setVisibility(8);
                            Toast.makeText(activity, "Код принят, спасибо!", 0).show();
                            LicenseUi.announce(activity, LicenseUi.status(applicationContext));
                        } catch (Throwable th2) {
                            Toast.makeText(activity, "Не удалось сохранить код. Попробуйте ещё раз.", 1).show();
                            LicenseUi.announce(activity, "Не удалось сохранить код. Попробуйте ещё раз.");
                        }
                    }
                });
                linearLayout.addView(button2, new LinearLayout.LayoutParams(-1, -2));
                linearLayout.addView(button3, new LinearLayout.LayoutParams(-1, -2));
                showDialog(activity, linearLayout);
                return;
            }
            showDialog(activity, linearLayout);
        } catch (Throwable th) {
            Toast.makeText(activity, "Не удалось определить ID устройства.", 1).show();
        }
    }

    private static void styleButton(Button button, Context context) {
        button.setAllCaps(false);
        button.setSingleLine(false);
        button.setMaxLines(2);
        button.setEllipsize(null);
        button.setMinHeight(dp(context, 56));
        button.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
    }

    private static void showDialog(Activity activity, LinearLayout linearLayout) {
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        scrollView.setFocusable(false);
        scrollView.setFocusableInTouchMode(false);
        scrollView.addView(linearLayout);
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("Лицензия").setView(scrollView).setPositiveButton("Закрыть", new DialogInterface.OnClickListener() { // from class: com.wam.license.LicenseUi.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        }).setCancelable(true).show();
        WamLicense.styleDialogButtons(dialog, activity);
    }

    private static String idLine(String str) {
        if (str == null || str.length() == 0) {
            return "ID устройства не определён.";
        }
        return "ID устройства: " + str;
    }

    private static int dp(Context context, int i) {
        return (int) ((i * context.getResources().getDisplayMetrics().density) + 0.5f);
    }
}
