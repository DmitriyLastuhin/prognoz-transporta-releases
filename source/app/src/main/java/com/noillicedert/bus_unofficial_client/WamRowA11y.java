package com.noillicedert.bus_unofficial_client;

import android.os.Build;
import android.view.View;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamRowA11y {
    private static final int ID_DESCR = 2131362105;
    private static final int ID_GOS = 2131362107;
    private static final int ID_GROUP = 2131362161;
    private static final int ID_NAME = 2131362108;
    private static final int ID_PROGRESS = 2131362035;
    private static final int ID_TIME = 2131362109;

    private WamRowA11y() {
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x004f A[Catch: all -> 0x00fb, TryCatch #0 {all -> 0x00fb, blocks: (B:5:0x0006, B:7:0x0043, B:13:0x004f, B:14:0x0060, B:16:0x0063, B:31:0x00b9, B:19:0x006c, B:21:0x006f, B:24:0x0076, B:26:0x007e, B:27:0x0095, B:29:0x009b, B:30:0x00b6, B:33:0x00be, B:35:0x00c4, B:36:0x00c9, B:40:0x00d5, B:42:0x00ed, B:39:0x00d1), top: B:46:0x0006 }] */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00cf  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00d1 A[Catch: all -> 0x00fb, TryCatch #0 {all -> 0x00fb, blocks: (B:5:0x0006, B:7:0x0043, B:13:0x004f, B:14:0x0060, B:16:0x0063, B:31:0x00b9, B:19:0x006c, B:21:0x006f, B:24:0x0076, B:26:0x007e, B:27:0x0095, B:29:0x009b, B:30:0x00b6, B:33:0x00be, B:35:0x00c4, B:36:0x00c9, B:40:0x00d5, B:42:0x00ed, B:39:0x00d1), top: B:46:0x0006 }] */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00ed A[Catch: all -> 0x00fb, TRY_LEAVE, TryCatch #0 {all -> 0x00fb, blocks: (B:5:0x0006, B:7:0x0043, B:13:0x004f, B:14:0x0060, B:16:0x0063, B:31:0x00b9, B:19:0x006c, B:21:0x006f, B:24:0x0076, B:26:0x007e, B:27:0x0095, B:29:0x009b, B:30:0x00b6, B:33:0x00be, B:35:0x00c4, B:36:0x00c9, B:40:0x00d5, B:42:0x00ed, B:39:0x00d1), top: B:46:0x0006 }] */
    /* JADX WARN: Removed duplicated region for block: B:54:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void apply(View view) {
        if (view == null) {
            return;
        }
        try {
            TextView textView = textView(view, R.id.stop_name);
            TextView textView2 = textView(view, R.id.stop_description);
            TextView textView3 = textView(view, R.id.stop_gos_num);
            TextView textView4 = textView(view, R.id.stop_time);
            View findViewById2 = view.findViewById(R.id.veh_str);
            View findViewById3 = view.findViewById(R.id.progressBar);
            StringBuilder sb = new StringBuilder();
            add(sb, textOf(textView));
            add(sb, textOf(textView2));
            if (findViewById2 == null || findViewById2.getVisibility() == 0) {
                String[] lines = lines(textOf(textView3));
                String[] lines2 = lines(textOf(textView4));
                for (int i = 0; i < lines.length; i++) {
                    String str = lines[i];
                    if (str.length() == 0) {
                        continue;
                    }
                    String str2 = i < lines2.length ? lines2[i] : "";
                    if (i == 0 && "Сейчас".equals(str2)) {
                        add(sb, "Сейчас на остановке: " + str);
                    } else if (str2.length() > 0) {
                        add(sb, str + ", " + str2);
                    } else {
                        add(sb, str);
                    }
                }
            }
            if (findViewById3 != null && findViewById3.getVisibility() == 0) {
                add(sb, "Загрузка");
            }
            String sb2 = sb.length() != 0 ? sb.toString() : null;
            view.setContentDescription(sb2);
            hide(textView);
            hide(textView2);
            hide(textView3);
            hide(textView4);
            View findViewById = view.findViewById(R.id.imageButton);
            if (findViewById != null) {
                findViewById.setContentDescription(WamRowText.join("Показать прогноз", sb2));
                findViewById.setImportantForAccessibility(1);
            }
        } catch (Throwable th) {
        }
    }

    private static TextView textView(View view, int i) {
        View findViewById = view.findViewById(i);
        if (findViewById instanceof TextView) {
            return (TextView) findViewById;
        }
        return null;
    }

    private static String textOf(TextView textView) {
        CharSequence text;
        if (textView == null || (text = textView.getText()) == null) {
            return null;
        }
        return text.toString();
    }

    private static String[] lines(String str) {
        if (str == null) {
            return new String[0];
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return new String[0];
        }
        return trim.split("\n");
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

    private static void hide(View view) {
        if (view != null && Build.VERSION.SDK_INT >= 16) {
            view.setImportantForAccessibility(2);
        }
    }
}
