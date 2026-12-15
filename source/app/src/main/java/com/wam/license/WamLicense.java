package com.wam.license;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.noillicedert.bus_unofficial_client.WamDebug;
import com.noillicedert.bus_unofficial_client.WamLowVision;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
/* loaded from: classes.dex */
public final class WamLicense {
    private static final long DAY_MS = 86400000;
    private static final long EPOCH_2026_MS = 1767225600000L;
    private static final String K_CODE = "code";
    private static final String K_FIRST = "first";
    private static final String K_LAST = "last";
    private static final int LIFETIME = 4095;
    private static final String PREFS = "wam_license";
    private static final String STATE_FILE = "wl_state.dat";
    private static final long TRIAL_MS = 432000000;
    private static final byte[] SECRET = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static final char[] ALPH = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();

    private static void announce(Context context, String str) {
        try {
            ((Activity) context).getWindow().getDecorView().announceForAccessibility(str);
        } catch (Throwable unused) {
        }
    }

    private static void labelTrial(AlertDialog alertDialog) {
        try {
            alertDialog.getButton(-1).setContentDescription("Продолжить работу с пробным периодом");
            alertDialog.getButton(-2).setContentDescription("Ввести код активации");
        } catch (Throwable unused) {
        }
    }

    private WamLicense() {
    }

    public static void enforce(Activity activity) {
        boolean showActivation;
        try {
            Context applicationContext = activity.getApplicationContext();
            long currentTimeMillis = System.currentTimeMillis();
            State load = load(applicationContext);
            if (load.first == 0) {
                load.first = currentTimeMillis;
            }
            boolean z = load.last > 0 && DAY_MS + currentTimeMillis < load.last;
            if (currentTimeMillis > load.last) {
                load.last = currentTimeMillis;
            }
            save(applicationContext, load);
            if (z) {
                currentTimeMillis = load.last;
            }
            boolean z2 = (load.code == null ? 0 : checkCodeAt(applicationContext, load.code, currentTimeMillis)) == 1;
            long j = TRIAL_MS - (currentTimeMillis - load.first);
            if (z2) {
                return;
            }
            if (z) {
                showActivation = showActivation(activity, applicationContext, rollbackText(applicationContext), false);
            } else if (j > 0) {
                showActivation = showWelcome(activity, applicationContext, j);
            } else {
                showActivation = showActivation(activity, applicationContext, expiredText(applicationContext), false);
            }
            if (!showActivation) {
                close(activity);
            }
        } catch (Throwable th) {
            close(activity);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void close(Activity activity) {
        try {
            activity.finish();
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String deviceId(Context context) {
        String str;
        try {
            str = Settings.Secure.getString(context.getContentResolver(), "android_id");
        } catch (Throwable th) {
            str = null;
        }
        if (str == null) {
            str = "";
        }
        String b32 = b32(sha256(("wam-bus-1:" + str).getBytes()), 5);
        return b32.substring(0, 4) + "-" + b32.substring(4, 8);
    }

    private static int deviceBits(Context context) {
        String replace = deviceId(context).replace("-", "");
        int i = 0;
        for (int i2 = 0; i2 < 4; i2++) {
            int val = val(replace.charAt(i2));
            if (val < 0) {
                return 0;
            }
            i = (i << 5) | val;
        }
        return i;
    }

    private static int shortDeviceBits(Context context) {
        String replace = deviceId(context).replace("-", "");
        int i = 0;
        for (int i2 = 0; i2 < 3; i2++) {
            int val = val(replace.charAt(i2));
            if (val < 0) {
                return -1;
            }
            i = (i << 5) | val;
        }
        return (i >> 3) & LIFETIME;
    }

    private static int monthIndexAt(long j) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(j);
            return ((calendar.get(1) - 2026) * 12) + calendar.get(2);
        } catch (Throwable th) {
            return 0;
        }
    }

    private static int todayDaysAt(long j) {
        long j2 = (j / DAY_MS) - 20454;
        if (j2 < 0) {
            j2 = 0;
        }
        if (j2 > 4094) {
            j2 = 4094;
        }
        return (int) j2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int checkCode(Context context, String str) {
        return checkCodeAt(context, str, System.currentTimeMillis());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int checkCodeAt(Context context, String str, long j) {
        String normalize = normalize(str);
        if (normalize.startsWith(WamDebug.TAG)) {
            normalize = normalize.substring(3);
        }
        if (normalize.length() == 8) {
            return checkShort(context, normalize, j);
        }
        if (normalize.length() == 15) {
            return checkLegacy(context, normalize, j);
        }
        return 0;
    }

    private static int checkShort(Context context, String str, long j) {
        byte[] unb32 = unb32(str, 5);
        if (unb32 == null) {
            return 0;
        }
        byte[] bArr = new byte[3];
        System.arraycopy(unb32, 0, bArr, 0, 3);
        byte[] hmac = hmac(bArr);
        if (hmac[0] != unb32[3] || hmac[1] != unb32[4]) {
            return 0;
        }
        int i = ((bArr[0] & 255) << 16) | ((bArr[1] & 255) << 8) | (bArr[2] & 255);
        int i2 = (i >> 12) & LIFETIME;
        if ((i & LIFETIME) != shortDeviceBits(context)) {
            return 0;
        }
        return (i2 == LIFETIME || monthIndexAt(j) <= i2) ? 1 : 2;
    }

    private static int checkLegacy(Context context, String str, long j) {
        byte[] unb32 = unb32(str, 9);
        if (unb32 == null) {
            return 0;
        }
        byte[] bArr = new byte[5];
        System.arraycopy(unb32, 0, bArr, 0, 5);
        byte[] hmac = hmac(bArr);
        for (int i = 0; i < 4; i++) {
            if (hmac[i] != unb32[i + 5]) {
                return 0;
            }
        }
        long j2 = 0;
        for (int i2 = 0; i2 < 5; i2++) {
            j2 = (j2 << 8) | (bArr[i2] & 255);
        }
        int i3 = (int) ((j2 >> 24) & 4095);
        int i4 = (int) ((j2 >> 4) & 1048575);
        if (((int) ((j2 >> 36) & 15)) != 1 || i4 != deviceBits(context)) {
            return 0;
        }
        if (i3 == LIFETIME || todayDaysAt(j) <= i3) {
            return 1;
        }
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String termText(Context context) {
        byte[] unb32;
        try {
            State load = load(context);
            if (load.code == null) {
                return null;
            }
            long currentTimeMillis = System.currentTimeMillis();
            long j = 0;
            if (load.last > 0 && currentTimeMillis + DAY_MS < load.last) {
                currentTimeMillis = load.last;
            }
            if (checkCodeAt(context, load.code, currentTimeMillis) != 1) {
                return null;
            }
            String normalize = normalize(load.code);
            if (normalize.startsWith(WamDebug.TAG)) {
                normalize = normalize.substring(3);
            }
            if (normalize.length() == 8) {
                byte[] unb322 = unb32(normalize, 5);
                if (unb322 == null) {
                    return null;
                }
                int i = (((unb322[2] & 255) | (((unb322[0] & 255) << 16) | ((unb322[1] & 255) << 8))) >> 12) & LIFETIME;
                if (i == LIFETIME) {
                    return "Срок действия: бессрочно.";
                }
                int i2 = (i / 12) + 2026;
                int i3 = i % 12;
                return "Срок действия: до " + lastDayOfMonth(i2, i3) + "." + twoDigits(i3 + 1) + "." + i2 + ".";
            } else if (normalize.length() != 15 || (unb32 = unb32(normalize, 9)) == null) {
                return null;
            } else {
                for (int i4 = 0; i4 < 5; i4++) {
                    j = (unb32[i4] & 255) | (j << 8);
                }
                int i5 = (int) ((j >> 24) & 4095);
                if (i5 == LIFETIME) {
                    return "Срок действия: бессрочно.";
                }
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.US);
                simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                return "Срок действия: до " + simpleDateFormat.format(new Date((i5 * DAY_MS) + EPOCH_2026_MS)) + ".";
            }
        } catch (Throwable th) {
            return null;
        }
    }

    private static int lastDayOfMonth(int i, int i2) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.clear();
            calendar.set(i, i2, 1);
            return calendar.getActualMaximum(5);
        } catch (Throwable th) {
            return 31;
        }
    }

    private static String twoDigits(int i) {
        return i < 10 ? "0" + i : String.valueOf(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String expiredText(Context context) {
        return "Пробный период завершён.\n\nЧтобы продолжить пользоваться приложением, введите код активации.\n\nКод — 8 символов, вида XXXX-XXXX.\n\nID устройства: " + deviceId(context) + "\n\nКод выдаётся владельцем приложения.";
    }

    private static String rollbackText(Context context) {
        return "Похоже, дата на устройстве переводилась назад, поэтому пробный период завершён.\n\nВведите код активации, чтобы продолжить.\n\nКод — 8 символов, вида XXXX-XXXX.\n\nID устройства: " + deviceId(context) + "\n\nКод выдаётся владельцем приложения.";
    }

    private static LinearLayout body(Activity activity, String str) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        int applyDimension = (int) TypedValue.applyDimension(1, 16.0f, activity.getResources().getDisplayMetrics());
        linearLayout.setPadding(applyDimension, applyDimension / 2, applyDimension, 0);
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(2, 16.0f);
        textView.setPadding(dp(activity, 8), 0, dp(activity, 8), 0);
        linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
        return linearLayout;
    }

    static void styleDialogButtons(AlertDialog dialog, Context context) {
        try {
            if (dialog == null || context == null || !WamLowVision.isEnabled(context)) {
                return;
            }
            int color = WamLowVision.isDark(context) ? -1 : -16777216;
            int[] ids = {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL};
            for (int id : ids) {
                Button button = dialog.getButton(id);
                if (button != null) {
                    button.setTextColor(color);
                    button.setAllCaps(false);
                    button.setMinHeight(dp(context, 48));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(1, value, context.getResources().getDisplayMetrics());
    }

    private static ScrollView scroll(Activity activity, View view) {
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        scrollView.setFocusable(false);
        scrollView.setFocusableInTouchMode(false);
        scrollView.addView(view, new ScrollView.LayoutParams(-1, -2));
        return scrollView;
    }

    private static Button copyButton(final Activity activity, final Context context) {
        Button button = new Button(activity);
        button.setText("Скопировать ID устройства");
        button.setContentDescription("Скопировать ID устройства в буфер обмена");
        button.setAllCaps(false);
        button.setSingleLine(false);
        button.setMaxLines(2);
        button.setEllipsize(null);
        button.setMinHeight(dp(activity, 56));
        button.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.WamLicense.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WamLicense.copyDeviceId(activity, context);
            }
        });
        return button;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void copyDeviceId(Activity activity, Context context) {
        String str = null;
        try {
            String deviceId = deviceId(context);
            str = deviceId;
            ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("ID устройства", deviceId));
            Toast.makeText(activity, "ID устройства " + deviceId + " скопирован", 1).show();
            announce(activity, "ID устройства скопирован: " + str);
        } catch (Throwable th) {
            try {
                Toast.makeText(activity, "Не удалось скопировать ID", 0).show();
                announce(activity, str != null ? "ID устройства: " + str : "Не удалось скопировать ID");
            } catch (Throwable th2) {
            }
        }
    }

    private static boolean showWelcome(final Activity activity, final Context context, long j) {
        try {
            LinearLayout body = body(activity, "Пробный период: " + (((j + DAY_MS) - 1) / DAY_MS) + " дней.\n\nID устройства: " + deviceId(context) + "\n\nЕсли у вас уже есть код активации, его можно ввести сейчас.");
            body.addView(copyButton(activity, context), new LinearLayout.LayoutParams(-1, -2));
            AlertDialog trial = new AlertDialog.Builder(activity).setTitle("Пробный период").setView(scroll(activity, body)).setPositiveButton("Продолжить", (DialogInterface.OnClickListener) null).setNeutralButton("Ввести код", new DialogInterface.OnClickListener() { // from class: com.wam.license.WamLicense.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                    if (!WamLicense.showActivation(activity, context, WamLicense.expiredText(context), true)) {
                        WamLicense.close(activity);
                    }
                }
            }).setCancelable(false).show();
            labelTrial(trial);
            styleDialogButtons(trial, activity);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean showActivation(final Activity activity, final Context context, String str, final boolean z) {
        try {
            final EditText editText = new EditText(activity);
            editText.setHint("Код, например 7K4M-2QZ9");
            editText.setContentDescription("Поле для ввода кода активации, 8 символов");
            editText.setSingleLine(true);
            editText.setInputType(4097);
            editText.setMinHeight(dp(activity, 56));
            editText.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
            LinearLayout body = body(activity, str);
            body.addView(copyButton(activity, context), new LinearLayout.LayoutParams(-1, -2));
            body.addView(editText, new LinearLayout.LayoutParams(-1, -2));
            final AlertDialog create = new AlertDialog.Builder(activity).setTitle("Активация").setView(scroll(activity, body)).setPositiveButton("Активировать", (DialogInterface.OnClickListener) null).setNegativeButton(z ? "Отмена" : "Закрыть приложение", new DialogInterface.OnClickListener() { // from class: com.wam.license.WamLicense.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (!z) {
                        activity.finish();
                    }
                }
            }).setCancelable(false).create();
            create.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.wam.license.WamLicense.4
                @Override // android.content.DialogInterface.OnShowListener
                public void onShow(DialogInterface dialogInterface) {
                    create.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.wam.license.WamLicense.4.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            String obj = editText.getText() == null ? "" : editText.getText().toString();
                            if (WamLicense.checkCode(context, obj) == 1) {
                                State load = WamLicense.load(context);
                                load.code = WamLicense.normalize(obj);
                                if (!load.code.startsWith(WamDebug.TAG)) {
                                    load.code = WamDebug.TAG + load.code;
                                }
                                WamLicense.save(context, load);
                                create.dismiss();
                                Toast.makeText(activity, "Код принят, спасибо!", 1).show();
                                return;
                            }
                            Toast.makeText(activity, "Код не подходит для этого устройства или истёк. Нужен код из 8 символов, вида XXXX-XXXX.", 1).show();
                        }
                    });
                }
            });
            create.show();
            styleDialogButtons(create, activity);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static final class State {
        String code;
        long first;
        long last;

        State() {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static State load(Context context) {
        State state = new State();
        try {
            SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
            state.first = sharedPreferences.getLong(K_FIRST, 0L);
            state.last = sharedPreferences.getLong(K_LAST, 0L);
            state.code = sharedPreferences.getString(K_CODE, null);
        } catch (Throwable th) {
        }
        try {
            File file = new File(context.getFilesDir(), STATE_FILE);
            if (file.exists()) {
                byte[] readAll = readAll(file);
                for (int i = 0; i < readAll.length; i++) {
                    readAll[i] = (byte) (readAll[i] ^ 90);
                }
                String[] split = new String(readAll, "UTF-8").split("\\|", -1);
                if (split.length >= 3) {
                    long parseLong = parseLong(split[0]);
                    long parseLong2 = parseLong(split[1]);
                    String str = split[2];
                    if (parseLong > state.first) {
                        state.first = parseLong;
                    }
                    if (parseLong2 > state.last) {
                        state.last = parseLong2;
                    }
                    if ((state.code == null || state.code.length() == 0) && str.length() > 0) {
                        state.code = str;
                    }
                }
            }
        } catch (Throwable th2) {
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void save(Context context, State state) {
        try {
            SharedPreferences.Editor edit = context.getSharedPreferences(PREFS, 0).edit();
            edit.putLong(K_FIRST, state.first);
            edit.putLong(K_LAST, state.last);
            if (state.code != null) {
                edit.putString(K_CODE, state.code);
            }
            edit.commit();
        } catch (Throwable th) {
        }
        try {
            byte[] bytes = (state.first + "|" + state.last + "|" + (state.code == null ? "" : state.code)).getBytes("UTF-8");
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) (bytes[i] ^ 90);
            }
            FileOutputStream fileOutputStream = new FileOutputStream(new File(context.getFilesDir(), STATE_FILE));
            fileOutputStream.write(bytes);
            fileOutputStream.close();
        } catch (Throwable th2) {
        }
    }

    private static long parseLong(String str) {
        try {
            return Long.parseLong(str.trim());
        } catch (Throwable th) {
            return 0L;
        }
    }

    private static byte[] readAll(File file) throws Exception {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int read = fileInputStream.read(bArr);
                if (read > 0) {
                    byteArrayOutputStream.write(bArr, 0, read);
                } else {
                    return byteArrayOutputStream.toByteArray();
                }
            }
        } finally {
            fileInputStream.close();
        }
    }

    private static byte[] sha256(byte[] bArr) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(bArr);
        } catch (Throwable th) {
            return new byte[32];
        }
    }

    private static byte[] hmac(byte[] bArr) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            return mac.doFinal(bArr);
        } catch (Throwable th) {
            return new byte[32];
        }
    }

    private static String b32(byte[] bArr, int i) {
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < i; i4++) {
            i3 = (i3 << 8) | (bArr[i4] & 255);
            i2 += 8;
            while (i2 >= 5) {
                sb.append(ALPH[(i3 >> (i2 - 5)) & 31]);
                i2 -= 5;
            }
        }
        if (i2 > 0) {
            sb.append(ALPH[(i3 << (5 - i2)) & 31]);
        }
        return sb.toString();
    }

    private static byte[] unb32(String str, int i) {
        byte[] bArr = new byte[i];
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        for (int i5 = 0; i5 < str.length(); i5++) {
            int val = val(str.charAt(i5));
            if (val < 0) {
                return null;
            }
            i3 = (i3 << 5) | val;
            i4 += 5;
            if (i4 >= 8) {
                if (i2 >= i) {
                    return null;
                }
                bArr[i2] = (byte) ((i3 >> (i4 - 8)) & 255);
                i4 -= 8;
                i2++;
            }
        }
        if (i2 == i) {
            return bArr;
        }
        return null;
    }

    private static int val(char c) {
        if (c == 'O') {
            c = '0';
        } else if (c == 'I' || c == 'L') {
            c = '1';
        }
        for (int i = 0; i < ALPH.length; i++) {
            if (ALPH[i] == c) {
                return i;
            }
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String normalize(String str) {
        if (str == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String upperCase = str.toUpperCase(Locale.US);
        for (int i = 0; i < upperCase.length(); i++) {
            char charAt = upperCase.charAt(i);
            if (charAt >= '0' && charAt <= '9') {
                sb.append(charAt);
            } else if (charAt >= 'A' && charAt <= 'Z') {
                sb.append(charAt);
            }
        }
        return sb.toString();
    }
}
