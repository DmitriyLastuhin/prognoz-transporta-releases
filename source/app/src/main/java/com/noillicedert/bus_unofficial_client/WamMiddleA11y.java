package com.noillicedert.bus_unofficial_client;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.lang.ref.WeakReference;
/* loaded from: classes.dex */
public final class WamMiddleA11y {
    private static boolean sGenerated;
    private static long sLastAt;
    private static String sLastText;
    private static String sNum;
    private static WeakReference sRoot;
    private static int sType;

    /* loaded from: classes.dex */
    public static final class Post implements Runnable {
        private final WeakReference root;

        public Post(View view) {
            this.root = new WeakReference(view);
        }

        @Override // java.lang.Runnable
        public void run() {
            View view;
            View findViewById;
            try {
                WeakReference weakReference = this.root;
                if (weakReference == null || (view = (View) weakReference.get()) == null || (findViewById = view.findViewById(R.id.recycler)) == null) {
                    return;
                }
                WamMiddleA11y.recheck(findViewById);
                WamMiddleA11y.announceIfChanged(view);
            } catch (Throwable th) {
            }
        }
    }

    private WamMiddleA11y() {
    }

    public static void announce(View view, View view2) {
        String trim;
        if (view != null) {
            try {
                CharSequence contentDescription = view.getContentDescription();
                if (contentDescription == null || (trim = trim(contentDescription.toString())) == null) {
                    return;
                }
                long elapsedRealtime = SystemClock.elapsedRealtime();
                if (!trim.equals(sLastText) || elapsedRealtime - sLastAt < 2000) {
                    sLastText = trim;
                    sLastAt = elapsedRealtime;
                    view.announceForAccessibility(trim);
                }
            } catch (Throwable th) {
            }
        }
    }

    public static void announceIfChanged(View view) {
        CharSequence contentDescription;
        String trim;
        if (view != null) {
            try {
                View findViewById = view.findViewById(R.id.no_transport);
                if ((findViewById != null && findViewById.getVisibility() == 0) || (contentDescription = view.getContentDescription()) == null || (trim = trim(contentDescription.toString())) == null || trim.equals(sLastText)) {
                    return;
                }
                sLastText = trim;
                sLastAt = SystemClock.elapsedRealtime();
                view.announceForAccessibility(trim);
            } catch (Throwable th) {
            }
        }
    }

    private static String kindOf(int i) {
        return i == 4 ? "Троллейбус" : i == 8 ? "Трамвай" : i == 2 ? "Маршрутка" : i == 1 ? "Автобус" : "Транспорт";
    }

    public static void post(View view) {
        if (view != null) {
            try {
                view.post(new Post(view));
            } catch (Throwable th) {
            }
        }
    }

    public static void recheck(View view) {
        View view2;
        try {
            WeakReference weakReference = sRoot;
            if (weakReference == null || (view2 = (View) weakReference.get()) == null || view == null || view2.findViewById(R.id.recycler) != view) {
                return;
            }
            update(view2, (ViewGroup) view2.findViewById(R.id.chip_group), sType, sNum, view2.findViewById(R.id.no_transport), view, sGenerated);
        } catch (Throwable th) {
        }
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

    public static void update(View view, ViewGroup viewGroup, int i, String str, View view2, View view3, boolean z) {
        String trim;
        CharSequence contentDescription;
        String trim2;
        if (view != null) {
            try {
                sRoot = new WeakReference(view);
                sType = i;
                sNum = str;
                sGenerated = z;
                String kindOf = kindOf(i);
                String trim3 = trim(str);
                if (trim3 != null) {
                    kindOf = kindOf + " " + trim3;
                }
                StringBuilder sb = new StringBuilder();
                int i2 = 0;
                if (viewGroup != null) {
                    int childCount = viewGroup.getChildCount();
                    for (int i3 = 0; i3 < childCount; i3++) {
                        View childAt = viewGroup.getChildAt(i3);
                        String trim4 = trim(textOf(childAt));
                        if (trim4 != null) {
                            i2++;
                            if (childAt != null) {
                                childAt.setContentDescription(kindOf + ". госномер " + trim4);
                            }
                            if (i2 <= 4) {
                                if (sb.length() > 0) {
                                    sb.append(", ");
                                }
                                sb.append(trim4);
                            }
                        }
                    }
                }
                if (i2 > 0) {
                    kindOf = kindOf + ". " + (z ? "номер" : "госномер") + (i2 == 1 ? " " : "а ") + ((Object) sb);
                    if (i2 > 4) {
                        kindOf = kindOf + ", всего " + i2 + " машин";
                    }
                    if (z) {
                        kindOf = kindOf + ", некоторые номера сгенерированы автоматически";
                    }
                } else {
                    if (view3 != null && view3.getVisibility() == 0) {
                        ViewGroup viewGroup2 = (ViewGroup) view3;
                        int childCount2 = viewGroup2.getChildCount();
                        for (int i4 = 0; i4 < childCount2; i4++) {
                            View childAt2 = viewGroup2.getChildAt(i4);
                            if (childAt2 != null && (contentDescription = childAt2.getContentDescription()) != null && (trim2 = trim(contentDescription.toString())) != null) {
                                kindOf = kindOf + ". Ближайший: " + trim2;
                                break;
                            }
                        }
                    }
                    if (view2 != null && view2.getVisibility() == 0 && (trim = trim(textOf(view2))) != null) {
                        kindOf = kindOf + ". " + trim;
                    }
                }
                view.setContentDescription(kindOf);
                view.setFocusable(true);
                view.setImportantForAccessibility(1);
                if (view2 == null || i2 <= 0 || trim(textOf(view2)) == null) {
                    return;
                }
                view2.setVisibility(8);
            } catch (Throwable th) {
            }
        }
    }
}
