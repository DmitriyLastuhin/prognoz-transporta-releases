package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamHeaderA11y {
    private static final int ID_SUBTITLE = 2131361949;
    private static final int ID_TITLE = 2131361950;
    private static final int ID_TOOLBAR = 2131362139;

    private WamHeaderA11y() {
    }

    public static void installStopHeader(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            View findViewById = activity.findViewById(R.id.toolbarF);
            TextView textView = (TextView) activity.findViewById(R.id.forecast_toolbar_title);
            TextView textView2 = (TextView) activity.findViewById(R.id.forecast_toolbar_subtitle);
            compose("Остановка", textView, textView2);
            if (findViewById == null) {
                return;
            }
            checkFocusable(findViewById, textView, textView2);
        } catch (Throwable th) {
        }
    }

    public static void labelCity(TextView textView) {
        if (textView == null) {
            return;
        }
        try {
            textView.setFocusable(true);
            textView.setClickable(true);
            textView.setImportantForAccessibility(1);
            textView.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.noillicedert.bus_unofficial_client.WamHeaderA11y.1
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                    accessibilityNodeInfo.setContentDescription(WamHeaderA11y.compose("Сменить город", view instanceof TextView ? WamHeaderA11y.textOf((TextView) view) : null, null));
                }
            });
        } catch (Throwable th) {
        }
    }

    private static void checkFocusable(View view, final TextView textView, final TextView textView2) {
        view.setFocusable(true);
        view.setImportantForAccessibility(1);
        hide(textView);
        hide(textView2);
        view.setContentDescription(compose("Остановка", textView, textView2));
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.noillicedert.bus_unofficial_client.WamHeaderA11y.2
            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view2, AccessibilityNodeInfo accessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(view2, accessibilityNodeInfo);
                accessibilityNodeInfo.setContentDescription(WamHeaderA11y.compose("Остановка", textView, textView2));
            }
        });
    }

    private static void sayOnce(Activity activity, View viewParam, final String str) {
        try {
            final View view;
            if (activity.getWindow() != null) {
                view = activity.getWindow().getDecorView();
            } else {
                view = viewParam;
            }
            if (view == null) {
                return;
            }
            view.postDelayed(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamHeaderA11y.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        view.announceForAccessibility(str);
                    } catch (Throwable th) {
                    }
                }
            }, 800L);
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String compose(String str, Object obj, Object obj2) {
        StringBuilder sb = new StringBuilder();
        add(sb, str, "");
        add(sb, piece(obj), sb.length() > 0 ? ": " : "");
        add(sb, piece(obj2), sb.length() > 0 ? ", " : "");
        return sb.toString();
    }

    private static String piece(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof TextView) {
            return textOf((TextView) obj);
        }
        return obj.toString();
    }

    private static void add(StringBuilder sb, String str, String str2) {
        if (str == null) {
            return;
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(str2);
        }
        sb.append(trim);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String textOf(TextView textView) {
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
