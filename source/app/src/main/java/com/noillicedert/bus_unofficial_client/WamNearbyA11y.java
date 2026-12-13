package com.noillicedert.bus_unofficial_client;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
/* loaded from: classes.dex */
public final class WamNearbyA11y {
    private static final int MAX_NUMBERS = 4;

    private WamNearbyA11y() {
    }

    public static void label(View view, ViewGroup viewGroup, int i, String str, View view2, boolean z) {
        if (view2 != null) {
            try {
                view2.setAccessibilityLiveRegion(1);
            } catch (Throwable th) {
            }
        }
        if (view == null) {
            return;
        }
        String kindOf = kindOf(i);
        StringBuilder sb = new StringBuilder(kindOf);
        String trim = trim(str);
        if (trim != null) {
            sb.append(' ').append(trim);
        }
        String str2 = z ? "номер " : "госномер ";
        StringBuilder sb2 = new StringBuilder();
        int i2 = 0;
        if (viewGroup != null) {
            int i3 = 0;
            while (i2 < viewGroup.getChildCount()) {
                View childAt = viewGroup.getChildAt(i2);
                String trim2 = trim(textOf(childAt));
                if (trim2 != null) {
                    i3++;
                    if (i3 <= 4) {
                        if (sb2.length() > 0) {
                            sb2.append(", ");
                        }
                        sb2.append(trim2);
                    }
                    if (childAt != null) {
                        childAt.setContentDescription(kindOf + ", " + str2 + trim2);
                    }
                }
                i2++;
            }
            i2 = i3;
        }
        if (i2 == 0) {
            String visibleText = visibleText(view2);
            if (visibleText != null) {
                sb.append(", ").append(visibleText);
            }
        } else {
            if (z) {
                sb.append(i2 == 1 ? ", номер " : ", номера ");
            } else {
                sb.append(i2 == 1 ? ", госномер " : ", госномера ");
            }
            sb.append((CharSequence) sb2);
            if (i2 > 4) {
                sb.append(", всего ").append(i2).append(" машин");
            }
            if (z) {
                sb.append(", некоторые номера сгенерированы автоматически");
            }
        }
        view.setContentDescription(sb.toString());
        view.setFocusable(true);
        view.setImportantForAccessibility(1);
    }

    private static String kindOf(int i) {
        if (i == 4) {
            return "Троллейбус";
        }
        if (i == 8) {
            return "Трамвай";
        }
        if (i == 2) {
            return "Маршрутка";
        }
        if (i == 1) {
            return "Автобус";
        }
        return "Транспорт";
    }

    private static String visibleText(View view) {
        if (view == null || view.getVisibility() != 0) {
            return null;
        }
        return trim(textOf(view));
    }

    private static String textOf(View view) {
        CharSequence text;
        if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null) {
            return text.toString();
        }
        return null;
    }

    private static String trim(String str) {
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return null;
        }
        return trim;
    }
}
